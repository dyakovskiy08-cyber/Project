package com.example.myapplication

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.textfield.TextInputEditText

class AddEditBookActivity : AppCompatActivity() {

    private lateinit var toolbarAddEdit: Toolbar

    private lateinit var etTitle: TextInputEditText
    private lateinit var etAuthor: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var etTotalPages: TextInputEditText
    private lateinit var etReadPages: TextInputEditText

    private lateinit var cbRead: CheckBox
    private lateinit var imgCover: ImageView
    private lateinit var btnDelete: Button
    private lateinit var btnSave: Button

    private var selectedImageUri: String? = null
    private var currentBook: Book? = null

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                try {
                    contentResolver.takePersistableUriPermission(
                        it,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                }

                selectedImageUri = it.toString()
                imgCover.setImageURI(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_book)

        toolbarAddEdit = findViewById(R.id.toolbarAddEdit)

        etTitle = findViewById(R.id.editTextBookTitle)
        etAuthor = findViewById(R.id.editTextBookAuthor)
        etDescription = findViewById(R.id.editTextBookDescription)
        etTotalPages = findViewById(R.id.editTextTotalPages)
        etReadPages = findViewById(R.id.editTextReadPages)

        cbRead = findViewById(R.id.checkBoxRead)
        imgCover = findViewById(R.id.imageBookCover)
        btnDelete = findViewById(R.id.buttonDeleteBook)
        btnSave = findViewById(R.id.buttonSaveBook)

        setSupportActionBar(toolbarAddEdit)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Добавить книгу"

        toolbarAddEdit.setNavigationOnClickListener {
            finish()
        }

        currentBook = intent.getParcelableExtra("BOOK_DATA")

        currentBook?.let { book ->
            supportActionBar?.title = "Редактировать книгу"

            etTitle.setText(book.title)
            etAuthor.setText(book.author)
            etDescription.setText(book.description)
            etTotalPages.setText(if (book.totalPages > 0) book.totalPages.toString() else "")
            etReadPages.setText(if (book.readPages > 0) book.readPages.toString() else "")

            cbRead.isChecked = book.isRead
            selectedImageUri = book.imageUri

            book.imageUri?.let {
                imgCover.setImageURI(Uri.parse(it))
            }

            btnDelete.visibility = View.VISIBLE
        }

        imgCover.setOnClickListener {
            pickImage.launch("image/*")
        }

        btnSave.setOnClickListener {
            sendResult(isDelete = false)
        }

        btnDelete.setOnClickListener {
            sendResult(isDelete = true)
        }
    }

    private fun sendResult(isDelete: Boolean) {
        val title = etTitle.text.toString().trim()
        val author = etAuthor.text.toString().trim()
        val description = etDescription.text.toString().trim()

        val totalPages = etTotalPages.text.toString().trim().toIntOrNull() ?: 0
        var readPages = etReadPages.text.toString().trim().toIntOrNull() ?: 0

        if (!isDelete && (title.isEmpty() || author.isEmpty())) {
            Toast.makeText(this, "Заполните название и автора", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isDelete && totalPages > 0 && readPages > totalPages) {
            readPages = totalPages
        }

        val intent = Intent().apply {
            putExtra("IS_DELETED", isDelete)
            putExtra("BOOK_ID_TO_UPDATE", currentBook?.id ?: -1L)

            if (!isDelete) {
                val book = Book(
                    id = currentBook?.id ?: System.currentTimeMillis(),
                    title = title,
                    author = author,
                    description = description,
                    totalPages = totalPages,
                    readPages = readPages,
                    isRead = cbRead.isChecked || (totalPages > 0 && readPages >= totalPages),
                    imageUri = selectedImageUri
                )

                putExtra("BOOK_DATA", book)
                putExtra("IS_NEW_BOOK", currentBook == null)
            }
        }

        setResult(Activity.RESULT_OK, intent)
        finish()
    }
}
