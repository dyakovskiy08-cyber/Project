package com.example.myapplication

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.database.BookDatabase
import com.example.myapplication.database.BookRepository
import com.example.myapplication.network.LitresParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddEditBookActivity : AppCompatActivity() {

    companion object {
        private const val EXTRA_BOOK = "BOOK_DATA"
    }

    // =========================================
    // БАЗА ДАННЫХ
    // =========================================

    private lateinit var repository: BookRepository

    // =========================================
    // ЭЛЕМЕНТЫ ИНТЕРФЕЙСА
    // =========================================

    private lateinit var imageBook: ImageView

    private lateinit var etTitle: EditText
    private lateinit var etAuthor: EditText
    private lateinit var etGenre: EditText
    private lateinit var etDescription: EditText

    private lateinit var etPages: EditText
    private lateinit var etReadPages: EditText

    private lateinit var etLitresUrl: EditText

    private lateinit var ratingBar: RatingBar
    private lateinit var checkFavorite: CheckBox

    private lateinit var textProgress: TextView
    private lateinit var textSelectedFile: TextView

    private lateinit var progressBar: ProgressBar

    // =========================================
    // ДАННЫЕ
    // =========================================

    private var currentBook: Book? = null

    private var selectedImageUri: String? = null
    private var selectedBookFile: String? = null

    private var loadedCoverUrl: String = ""

    // =========================================
    // ЖИЗНЕННЫЙ ЦИКЛ
    // =========================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_add_edit_book
        )

        initDatabase()
        initViews()
        loadBook()
        initButtons()
    }

    // =========================================
    // ИНИЦИАЛИЗАЦИЯ БАЗЫ ДАННЫХ
    // =========================================

    private fun initDatabase() {

        repository = BookRepository(
            BookDatabase
                .getDatabase(this)
                .bookDao()
        )
    }

    // =========================================
    // ИНИЦИАЛИЗАЦИЯ VIEW
    // =========================================

    private fun initViews() {

        imageBook =
            findViewById(R.id.imageBook)

        etTitle =
            findViewById(R.id.etTitle)

        etAuthor =
            findViewById(R.id.etAuthor)

        etGenre =
            findViewById(R.id.etGenre)

        etDescription =
            findViewById(R.id.etDescription)

        etPages =
            findViewById(R.id.etPages)

        etReadPages =
            findViewById(R.id.etReadPages)

        etLitresUrl =
            findViewById(R.id.etLitresUrl)

        ratingBar =
            findViewById(R.id.ratingBar)

        checkFavorite =
            findViewById(R.id.checkFavorite)

        progressBar =
            findViewById(R.id.progressBarReading)

        textProgress =
            findViewById(R.id.textProgressPercent)

        textSelectedFile =
            findViewById(R.id.textSelectedFile)
    }

    // =========================================
    // ЗАГРУЗКА КНИГИ
    // =========================================

    private fun loadBook() {

        currentBook =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

                intent.getParcelableExtra(
                    EXTRA_BOOK,
                    Book::class.java
                )

            } else {

                @Suppress("DEPRECATION")
                intent.getParcelableExtra(
                    EXTRA_BOOK
                )
            }

        currentBook?.let { book ->

            etTitle.setText(book.title)
            etAuthor.setText(book.author)
            etGenre.setText(book.genre)
            etDescription.setText(book.description)

            etPages.setText(
                book.totalPages.toString()
            )

            etReadPages.setText(
                book.readPages.toString()
            )

            etLitresUrl.setText(
                book.litresUrl
            )

            ratingBar.rating =
                book.rating

            checkFavorite.isChecked =
                book.favorite

            selectedImageUri =
                book.imageUri

            selectedBookFile =
                book.filePath

            updateProgress()

            try {

                if (!selectedImageUri.isNullOrEmpty()) {

                    imageBook.setImageURI(
                        Uri.parse(
                            selectedImageUri
                        )
                    )
                }

            } catch (_: Exception) {
            }
        }
    }

    // =========================================
    // КНОПКИ
    // =========================================

    private fun initButtons() {

        findViewById<Button>(
            R.id.btnChooseImage
        ).setOnClickListener {

            imagePicker.launch(
                "image/*"
            )
        }

        findViewById<Button>(
            R.id.btnChooseBookFile
        ).setOnClickListener {

            bookPicker.launch(
                arrayOf(
                    "application/pdf",
                    "application/epub+zip",
                    "*/*"
                )
            )
        }

        findViewById<Button>(
            R.id.btnSave
        ).setOnClickListener {
            saveBook()
        }

        findViewById<Button>(
            R.id.btnDelete
        ).setOnClickListener {
            deleteBook()
        }

        findViewById<Button>(
            R.id.btnLoadLitres
        ).setOnClickListener {
            loadFromLitres()
        }
    }

    // =========================================
    // ВЫБОР ИЗОБРАЖЕНИЯ
    // =========================================

    private val imagePicker =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            uri ?: return@registerForActivityResult

            selectedImageUri =
                uri.toString()

            imageBook.setImageURI(uri)
        }

    // =========================================
    // ВЫБОР ФАЙЛА КНИГИ
    // =========================================

    private val bookPicker =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->

            uri ?: return@registerForActivityResult

            selectedBookFile =
                uri.toString()

            textSelectedFile.text =
                uri.lastPathSegment
                    ?: "Файл выбран"
        }

    // =========================================
    // СОХРАНЕНИЕ
    // =========================================

    private fun saveBook() {

        val title =
            etTitle.text.toString().trim()

        if (title.isBlank()) {

            etTitle.error =
                "Введите название"

            return
        }

        val totalPages =
            etPages.text.toString()
                .toIntOrNull() ?: 0

        val readPages =
            etReadPages.text.toString()
                .toIntOrNull() ?: 0

        if (totalPages in 1..<readPages
        ) {

            Toast.makeText(
                this,
                "Прочитано больше чем страниц",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val book = Book(

            id = currentBook?.id
                ?: System.currentTimeMillis(),

            title = title,

            author =
                etAuthor.text.toString(),

            genre =
                etGenre.text.toString(),

            description =
                etDescription.text.toString(),

            totalPages =
                totalPages,

            readPages =
                readPages,

            rating =
                ratingBar.rating,

            favorite =
                checkFavorite.isChecked,

            imageUri =
                selectedImageUri,

            imageUrl =
                loadedCoverUrl,

            litresUrl =
                etLitresUrl.text.toString(),

            filePath =
                selectedBookFile,

            dateAdded =
                currentBook?.dateAdded
                    ?: System.currentTimeMillis(),

            dateFinished =
                currentBook?.dateFinished
        )

        lifecycleScope.launch {

            if (currentBook == null) {

                repository.insertBook(book)

            } else {

                repository.updateBook(book)
            }

            finish()
        }
    }

    // =========================================
    // УДАЛЕНИЕ
    // =========================================

    private fun deleteBook() {

        val book =
            currentBook ?: return

        lifecycleScope.launch {

            repository.deleteBook(book)

            finish()
        }
    }

    // =========================================
    // ПРОГРЕСС ЧТЕНИЯ
    // =========================================

    @SuppressLint("SetTextI18n")
    private fun updateProgress() {

        val total =
            etPages.text.toString()
                .toIntOrNull() ?: 0

        val read =
            etReadPages.text.toString()
                .toIntOrNull() ?: 0

        val percent =
            if (total > 0) {
                read * 100 / total
            } else {
                0
            }

        progressBar.progress =
            percent

        textProgress.text =
            "Прогресс: $percent%"
    }

    // =========================================
    // ЗАГРУЗКА ИЗ LITRES
    // =========================================

    private fun loadFromLitres() {

        var url =
            etLitresUrl.text.toString().trim()

        if (url.isBlank()) {

            Toast.makeText(
                this,
                "Введите ссылку",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (!url.startsWith("http")) {
            url = "https://$url"
        }

        lifecycleScope.launch(
            Dispatchers.IO
        ) {

            try {

                val info =
                    LitresParser.parse(url)

                withContext(
                    Dispatchers.Main
                ) {

                    if (info.title.isNotBlank()) {
                        etTitle.setText(info.title)
                    }

                    if (info.author.isNotBlank()) {
                        etAuthor.setText(info.author)
                    }

                    if (info.genre.isNotBlank()) {
                        etGenre.setText(info.genre)
                    }

                    if (info.description.isNotBlank()) {
                        etDescription.setText(
                            info.description
                        )
                    }

                    loadedCoverUrl =
                        info.coverUrl

                    if (info.pages > 0) {

                        etPages.setText(
                            info.pages.toString()
                        )

                        updateProgress()
                    }

                    Toast.makeText(
                        this@AddEditBookActivity,
                        "Данные книги загружены",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                withContext(
                    Dispatchers.Main
                ) {

                    Toast.makeText(
                        this@AddEditBookActivity,
                        "Ошибка: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}