package com.example.myapplication

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView

class BookAdapter(
    private val context: Context,
    private var books: List<Book>
) : BaseAdapter() {

    private var filteredBooks: List<Book> = books

    override fun getCount(): Int = filteredBooks.size

    override fun getItem(position: Int): Any = filteredBooks[position]

    override fun getItemId(position: Int): Long = filteredBooks[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(
            R.layout.list_item_book,
            parent,
            false
        )

        val book = filteredBooks[position]

        val title: TextView = view.findViewById(R.id.textBookTitle)
        val author: TextView = view.findViewById(R.id.textBookAuthor)
        val status: TextView = view.findViewById(R.id.textBookReadStatus)
        val pages: TextView = view.findViewById(R.id.textBookPages)
        val description: TextView = view.findViewById(R.id.textBookDescription)
        val image: ImageView = view.findViewById(R.id.imgSmallCover)

        title.text = book.title
        author.text = book.author

        status.text = if (book.isRead) "Прочитано" else "Не прочитано"
        status.setTextColor(
            if (book.isRead) {
                0xFF4CAF50.toInt()
            } else {
                0xFFF44336.toInt()
            }
        )

        pages.text = if (book.totalPages > 0) {
            "Страницы: ${book.readPages} из ${book.totalPages}"
        } else {
            "Страницы не указаны"
        }

        if (book.description.isNotEmpty()) {
            description.visibility = View.VISIBLE
            description.text = book.description
        } else {
            description.visibility = View.GONE
        }

        if (book.imageUri != null) {
            image.setImageURI(Uri.parse(book.imageUri))
        } else {
            image.setImageResource(R.drawable.qqq)
        }

        return view
    }

    fun updateBooks(newBooks: List<Book>) {
        books = newBooks
        filteredBooks = newBooks
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        val searchText = query.trim()

        filteredBooks = if (searchText.isEmpty()) {
            books
        } else {
            books.filter { book ->
                book.title.contains(searchText, ignoreCase = true) ||
                        book.author.contains(searchText, ignoreCase = true) ||
                        book.description.contains(searchText, ignoreCase = true)
            }
        }

        notifyDataSetChanged()
    }
}
