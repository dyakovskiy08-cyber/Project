package com.example.myapplication

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BookAdapter(
    private val onBookClick: (Book) -> Unit,
    private val onFavoriteClick: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    // =========================================
    // ДАННЫЕ
    // =========================================

    private val books = mutableListOf<Book>()

    // =========================================
    // VIEW HOLDER
    // =========================================

    inner class BookViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        val title: TextView =
            itemView.findViewById(R.id.textBookTitle)

        val author: TextView =
            itemView.findViewById(R.id.textBookAuthor)

        val genre: TextView =
            itemView.findViewById(R.id.textBookGenre)

        val progressText: TextView =
            itemView.findViewById(R.id.textBookPages)

        val status: TextView =
            itemView.findViewById(R.id.textBookStatus)

        val rating: TextView =
            itemView.findViewById(R.id.textBookRating)

        val progressBar: ProgressBar =
            itemView.findViewById(R.id.bookProgressBar)

        val favoriteButton: ImageButton =
            itemView.findViewById(R.id.btnFavorite)
    }

    // =========================================
    // СОЗДАНИЕ VIEW HOLDER
    // =========================================

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BookViewHolder {

        val view = LayoutInflater
            .from(parent.context)
            .inflate(
                R.layout.list_item_book,
                parent,
                false
            )

        return BookViewHolder(view)
    }

    // =========================================
    // ЗАПОЛНЕНИЕ ЭЛЕМЕНТА СПИСКА
    // =========================================

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(
        holder: BookViewHolder,
        position: Int
    ) {

        val book = books[position]

        holder.title.text =
            book.title

        holder.author.text =
            book.author.ifBlank {
                "Автор неизвестен"
            }

        holder.genre.text =
            book.genre.ifBlank {
                "Жанр не указан"
            }

        holder.status.text =
            book.status

        holder.rating.text =
            "⭐ ${book.rating}"

        holder.progressText.text =
            "${book.readPages}/${book.totalPages} стр. (${book.progressPercent}%)"

        holder.progressBar.progress =
            book.progressPercent

        // =========================================
        // ИЗБРАННОЕ
        // =========================================

        holder.favoriteButton.setImageResource(
            if (book.favorite) {
                android.R.drawable.btn_star_big_on
            } else {
                android.R.drawable.btn_star_big_off
            }
        )

        // =========================================
        // ОБРАБОТКА НАЖАТИЙ
        // =========================================

        holder.itemView.setOnClickListener {
            onBookClick(book)
        }

        holder.favoriteButton.setOnClickListener {
            onFavoriteClick(book)
        }
    }

    // =========================================
    // КОЛИЧЕСТВО ЭЛЕМЕНТОВ
    // =========================================

    override fun getItemCount(): Int =
        books.size

    // =========================================
    // ОБНОВЛЕНИЕ СПИСКА
    // =========================================

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(
        newBooks: List<Book>
    ) {

        books.clear()
        books.addAll(newBooks)

        notifyDataSetChanged()
    }

    // =========================================
    // ПОЛУЧИТЬ КНИГУ ПО ПОЗИЦИИ
    // =========================================

    fun getBook(
        position: Int
    ): Book = books[position]
}