package com.example.myapplication

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.database.BookDatabase
import com.example.myapplication.database.BookRepository
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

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

    private lateinit var recyclerBooks: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var tabLayout: TabLayout

    private lateinit var totalProgressBar: ProgressBar

    private lateinit var textBooksCount: TextView
    private lateinit var textReadingCount: TextView
    private lateinit var textFinishedCount: TextView
    private lateinit var textProgress: TextView

    // =========================================
    // ДАННЫЕ
    // =========================================

    private lateinit var adapter: BookAdapter

    private val allBooks = mutableListOf<Book>()

    private var currentTab = 0

    // =========================================
    // ЖИЗНЕННЫЙ ЦИКЛ
    // =========================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        initDatabase()
        initViews()
        initRecycler()
        setupTabs()
        initTabs()
        initSearch()
        loadBooks()

        findViewById<FloatingActionButton>(R.id.fabAddBook)
            .setOnClickListener {

                addBookLauncher.launch(
                    Intent(
                        this,
                        AddEditBookActivity::class.java
                    )
                )
            }
    }

    // =========================================
    // ИНИЦИАЛИЗАЦИЯ БАЗЫ ДАННЫХ
    // =========================================

    private fun initDatabase() {

        val database =
            BookDatabase.getDatabase(this)

        repository =
            BookRepository(database.bookDao())
    }

    // =========================================
    // ИНИЦИАЛИЗАЦИЯ VIEW
    // =========================================

    private fun initViews() {

        recyclerBooks =
            findViewById(R.id.recyclerBooks)

        searchView =
            findViewById(R.id.searchView)

        tabLayout =
            findViewById(R.id.tabLayout)

        totalProgressBar =
            findViewById(R.id.totalProgressBar)

        textBooksCount =
            findViewById(R.id.textBooksCount)

        textReadingCount =
            findViewById(R.id.textReadingCount)

        textFinishedCount =
            findViewById(R.id.textFinishedCount)

        textProgress =
            findViewById(R.id.textProgress)
    }

    // =========================================
    // RECYCLER VIEW
    // =========================================

    private fun initRecycler() {

        adapter = BookAdapter(

            onBookClick = { book ->

                val intent = Intent(
                    this,
                    AddEditBookActivity::class.java
                )

                intent.putExtra(
                    EXTRA_BOOK,
                    book
                )

                addBookLauncher.launch(intent)
            },

            onFavoriteClick = { book ->

                lifecycleScope.launch {

                    book.toggleFavorite()

                    repository.updateBook(book)

                    loadBooks()
                }
            }
        )

        recyclerBooks.layoutManager =
            LinearLayoutManager(this)

        recyclerBooks.adapter =
            adapter
    }

    // =========================================
    // SVG ВКЛАДКИ
    // =========================================

    private fun setupTabs() {

        tabLayout.removeAllTabs()

        tabLayout.addTab(
            tabLayout.newTab()
                .setIcon(R.drawable.ic_book_all)
        )

        tabLayout.addTab(
            tabLayout.newTab()
                .setIcon(R.drawable.ic_wishlist)
        )

        tabLayout.addTab(
            tabLayout.newTab()
                .setIcon(R.drawable.ic_reading)
        )

        tabLayout.addTab(
            tabLayout.newTab()
                .setIcon(R.drawable.ic_finished)
        )

        tabLayout.addTab(
            tabLayout.newTab()
                .setIcon(R.drawable.ic_favorite)
        )
    }

    // =========================================
    // ОБРАБОТКА ВКЛАДОК
    // =========================================

    private fun initTabs() {

        tabLayout.addOnTabSelectedListener(
            object : TabLayout.OnTabSelectedListener {

                override fun onTabSelected(
                    tab: TabLayout.Tab?
                ) {

                    currentTab =
                        tab?.position ?: 0

                    filterBooks(
                        searchView.query.toString()
                    )
                }

                override fun onTabUnselected(
                    tab: TabLayout.Tab?
                ) = Unit

                override fun onTabReselected(
                    tab: TabLayout.Tab?
                ) = Unit
            }
        )
    }

    // =========================================
    // ПОИСК
    // =========================================

    private fun initSearch() {

        searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(
                    query: String?
                ): Boolean = true

                override fun onQueryTextChange(
                    newText: String?
                ): Boolean {

                    filterBooks(
                        newText.orEmpty()
                    )

                    return true
                }
            }
        )
    }

    // =========================================
    // ЗАГРУЗКА КНИГ
    // =========================================

    private fun loadBooks() {

        lifecycleScope.launch {

            allBooks.clear()

            allBooks.addAll(
                repository.getAllBooks()
            )

            filterBooks(
                searchView.query.toString()
            )

            updateStatistics()
        }
    }

    // =========================================
    // ФИЛЬТРАЦИЯ КНИГ
    // =========================================

    private fun filterBooks(
        query: String
    ) {

        var filtered =
            allBooks.toList()

        filtered = when (currentTab) {

            // Хочу прочитать
            1 ->
                filtered.filter {
                    it.isPlanned
                }

            // Читаю
            2 ->
                filtered.filter {
                    it.isReading
                }

            // Прочитано
            3 ->
                filtered.filter {
                    it.isRead
                }

            // Избранное
            4 ->
                filtered.filter {
                    it.favorite
                }

            // Все книги
            else ->
                filtered
        }

        if (query.isNotBlank()) {

            filtered =
                filtered.filter {

                    it.title.contains(
                        query,
                        ignoreCase = true
                    ) ||

                            it.author.contains(
                                query,
                                ignoreCase = true
                            )
                }
        }

        adapter.submitList(filtered)
    }

    // =========================================
    // СТАТИСТИКА
    // =========================================

    @SuppressLint("SetTextI18n")
    private fun updateStatistics() {

        val totalBooks =
            allBooks.size

        val readingBooks =
            allBooks.count {
                it.isReading
            }

        val finishedBooks =
            allBooks.count {
                it.isRead
            }

        val totalPages =
            allBooks.sumOf {
                it.totalPages
            }

        val readPages =
            allBooks.sumOf {
                it.readPages
            }

        val progress =
            if (totalPages > 0) {
                readPages * 100 / totalPages
            } else {
                0
            }

        textBooksCount.text =
            "Книг: $totalBooks"

        textReadingCount.text =
            "Читаю: $readingBooks"

        textFinishedCount.text =
            "Прочитано: $finishedBooks"

        textProgress.text =
            "Общий прогресс: $progress%"

        totalProgressBar.progress =
            progress
    }

    // =========================================
    // РЕЗУЛЬТАТ ДОБАВЛЕНИЯ КНИГИ
    // =========================================

    private val addBookLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            loadBooks()
        }
}