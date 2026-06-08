package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.ListView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity() {

    private lateinit var listViewBooks: ListView
    private lateinit var fabAddBook: FloatingActionButton
    private lateinit var searchViewBooks: SearchView
    private lateinit var toolbar: Toolbar
    private lateinit var adapter: BookAdapter

    private val books = mutableListOf<Book>()

    private val addEditBookLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                val data = result.data!!

                val isDeleted = data.getBooleanExtra("IS_DELETED", false)
                val bookIdToUpdate = data.getLongExtra("BOOK_ID_TO_UPDATE", -1L)
                val book = data.getParcelableExtra<Book>("BOOK_DATA")
                val isNewBook = data.getBooleanExtra("IS_NEW_BOOK", false)

                if (isDeleted) {
                    books.removeAll { it.id == bookIdToUpdate }
                } else if (book != null) {
                    if (isNewBook) {
                        books.add(book)
                    } else {
                        val index = books.indexOfFirst { it.id == bookIdToUpdate }
                        if (index != -1) {
                            books[index] = book
                        }
                    }
                }

                saveBooks()
                adapter.updateBooks(books)
                searchViewBooks.setQuery("", false)
                searchViewBooks.clearFocus()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        toolbar = findViewById(R.id.toolbar)
        listViewBooks = findViewById(R.id.ListViewBooks)
        fabAddBook = findViewById(R.id.fabAddBook)
        searchViewBooks = findViewById(R.id.searchViewBooks)

        setSupportActionBar(toolbar)
        supportActionBar?.title = "Мои книги"

        loadBooks()

        adapter = BookAdapter(this, books)
        listViewBooks.adapter = adapter

        fabAddBook.setOnClickListener {
            val intent = Intent(this, AddEditBookActivity::class.java)
            addEditBookLauncher.launch(intent)
        }

        listViewBooks.setOnItemClickListener { _, _, position, _ ->
            val book = adapter.getItem(position) as Book
            val intent = Intent(this, AddEditBookActivity::class.java)
            intent.putExtra("BOOK_DATA", book)
            addEditBookLauncher.launch(intent)
        }

        searchViewBooks.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                adapter.filter(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter(newText.orEmpty())
                return true
            }
        })
    }

    private fun saveBooks() {
        val sharedPreferences = getSharedPreferences("BOOKS_STORAGE", MODE_PRIVATE)
        val json = Gson().toJson(books)
        sharedPreferences.edit().putString("BOOKS_LIST", json).apply()
    }

    private fun loadBooks() {
        val sharedPreferences = getSharedPreferences("BOOKS_STORAGE", MODE_PRIVATE)
        val json = sharedPreferences.getString("BOOKS_LIST", null)

        if (!json.isNullOrEmpty()) {
            val type = object : TypeToken<MutableList<Book>>() {}.type
            val loadedBooks: MutableList<Book> = Gson().fromJson(json, type)
            books.clear()
            books.addAll(loadedBooks)
        }
    }
}
