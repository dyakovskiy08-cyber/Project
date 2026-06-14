package com.example.myapplication.database

import com.example.myapplication.Book

class BookRepository(
    private val dao: BookDao
) {

    // =========================================
    // ПОЛУЧИТЬ ВСЕ КНИГИ
    // =========================================

    suspend fun getAllBooks(): List<Book> =
        dao.getAllBooks().map { it.toBook() }

    // =========================================
    // ПОЛУЧИТЬ КНИГУ ПО ID
    // =========================================

    suspend fun getBookById(
        id: Long
    ): Book? =
        dao.getBookById(id)?.toBook()

    // =========================================
    // ДОБАВИТЬ КНИГУ
    // =========================================

    suspend fun insertBook(
        book: Book
    ) {
        dao.insertBook(
            book.toEntity()
        )
    }

    // =========================================
    // ДОБАВИТЬ НЕСКОЛЬКО КНИГ
    // =========================================

    suspend fun insertBooks(
        books: List<Book>
    ) {
        dao.insertBooks(
            books.map { it.toEntity() }
        )
    }

    // =========================================
    // ОБНОВИТЬ КНИГУ
    // =========================================

    suspend fun updateBook(
        book: Book
    ) {
        dao.updateBook(
            book.toEntity()
        )
    }

    // =========================================
    // УДАЛИТЬ КНИГУ
    // =========================================

    suspend fun deleteBook(
        book: Book
    ) {
        dao.deleteBook(
            book.toEntity()
        )
    }

    // =========================================
    // УДАЛИТЬ ПО ID
    // =========================================

    suspend fun deleteBookById(
        id: Long
    ) {
        dao.deleteBookById(id)
    }

    // =========================================
    // ПОИСК
    // =========================================

    suspend fun searchBooks(
        query: String
    ): List<Book> =
        dao.searchBooks(query)
            .map { it.toBook() }

    // =========================================
    // ИЗБРАННОЕ
    // =========================================

    suspend fun getFavorites(): List<Book> =
        dao.getFavoriteBooks()
            .map { it.toBook() }

    // =========================================
    // ХОЧУ ПРОЧИТАТЬ
    // =========================================

    suspend fun getPlanned(): List<Book> =
        dao.getPlannedBooks()
            .map { it.toBook() }

    // =========================================
    // ЧИТАЮ
    // =========================================

    suspend fun getReading(): List<Book> =
        dao.getReadingBooks()
            .map { it.toBook() }

    // =========================================
    // ПРОЧИТАНО
    // =========================================

    suspend fun getFinished(): List<Book> =
        dao.getFinishedBooks()
            .map { it.toBook() }

    // =========================================
    // СТАТИСТИКА
    // =========================================

    suspend fun getBooksCount(): Int =
        dao.getBooksCount()

    suspend fun getTotalPages(): Int =
        dao.getTotalPages() ?: 0

    suspend fun getReadPages(): Int =
        dao.getReadPages() ?: 0

    // =========================================
    // ОЧИСТИТЬ БИБЛИОТЕКУ
    // =========================================

    suspend fun clearLibrary() {
        dao.clearLibrary()
    }
}