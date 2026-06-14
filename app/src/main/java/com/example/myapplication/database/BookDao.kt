package com.example.myapplication.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface BookDao {

    // =========================================
    // ПОЛУЧЕНИЕ ДАННЫХ
    // =========================================

    @Query(
        """
        SELECT *
        FROM books
        ORDER BY dateAdded DESC
        """
    )
    suspend fun getAllBooks(): List<BookEntity>

    @Query(
        """
        SELECT *
        FROM books
        WHERE id = :bookId
        LIMIT 1
        """
    )
    suspend fun getBookById(
        bookId: Long
    ): BookEntity?

    // =========================================
    // ДОБАВЛЕНИЕ
    // =========================================

    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insertBook(
        book: BookEntity
    )

    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insertBooks(
        books: List<BookEntity>
    )

    // =========================================
    // ОБНОВЛЕНИЕ
    // =========================================

    @Update
    suspend fun updateBook(
        book: BookEntity
    )

    // =========================================
    // УДАЛЕНИЕ
    // =========================================

    @Delete
    suspend fun deleteBook(
        book: BookEntity
    )

    @Query(
        """
        DELETE FROM books
        WHERE id = :bookId
        """
    )
    suspend fun deleteBookById(
        bookId: Long
    )

    @Query(
        """
        DELETE FROM books
        """
    )
    suspend fun clearLibrary()

    // =========================================
    // ПОИСК
    // =========================================

    @Query(
        """
        SELECT *
        FROM books
        WHERE title LIKE '%' || :query || '%'
        ORDER BY title ASC
        """
    )
    suspend fun searchBooks(
        query: String
    ): List<BookEntity>

    // =========================================
    // ИЗБРАННОЕ
    // =========================================

    @Query(
        """
        SELECT *
        FROM books
        WHERE favorite = 1
        ORDER BY rating DESC
        """
    )
    suspend fun getFavoriteBooks(): List<BookEntity>

    // =========================================
    // ХОЧУ ПРОЧИТАТЬ
    // =========================================

    @Query(
        """
        SELECT *
        FROM books
        WHERE readPages = 0
        ORDER BY dateAdded DESC
        """
    )
    suspend fun getPlannedBooks(): List<BookEntity>

    // =========================================
    // ЧИТАЮ
    // =========================================

    @Query(
        """
        SELECT *
        FROM books
        WHERE readPages > 0
          AND readPages < totalPages
        ORDER BY title ASC
        """
    )
    suspend fun getReadingBooks(): List<BookEntity>

    // =========================================
    // ПРОЧИТАНО
    // =========================================

    @Query(
        """
        SELECT *
        FROM books
        WHERE totalPages > 0
          AND readPages >= totalPages
        ORDER BY dateFinished DESC
        """
    )
    suspend fun getFinishedBooks(): List<BookEntity>

    // =========================================
    // СТАТИСТИКА
    // =========================================

    @Query(
        """
        SELECT COUNT(*)
        FROM books
        """
    )
    suspend fun getBooksCount(): Int

    @Query(
        """
        SELECT SUM(totalPages)
        FROM books
        """
    )
    suspend fun getTotalPages(): Int?

    @Query(
        """
        SELECT SUM(readPages)
        FROM books
        """
    )
    suspend fun getReadPages(): Int?
}