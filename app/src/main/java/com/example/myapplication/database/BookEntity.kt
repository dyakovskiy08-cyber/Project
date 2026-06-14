package com.example.myapplication.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.Book

@Entity(tableName = "books")
data class BookEntity(

    // =========================================
    // ID
    // =========================================

    @PrimaryKey
    val id: Long,

    // =========================================
    // ОСНОВНАЯ ИНФОРМАЦИЯ
    // =========================================

    val title: String,
    val author: String,
    val genre: String,
    val description: String,

    // =========================================
    // ДОПОЛНИТЕЛЬНАЯ ИНФОРМАЦИЯ
    // =========================================

    val series: String,
    val publisher: String,
    val publishYear: String,
    val isbn: String,

    // =========================================
    // ПРОГРЕСС ЧТЕНИЯ
    // =========================================

    val totalPages: Int,
    val readPages: Int,

    // =========================================
    // РЕЙТИНГ И ИЗБРАННОЕ
    // =========================================

    val rating: Float,
    val favorite: Boolean,

    // =========================================
    // ОБЛОЖКА
    // =========================================

    val imageUri: String?,
    val imageUrl: String,

    // =========================================
    // LITRES
    // =========================================

    val litresUrl: String,

    // =========================================
    // ФАЙЛ КНИГИ
    // =========================================

    val filePath: String?,

    // =========================================
    // ДАТЫ
    // =========================================

    val dateAdded: Long,
    val dateFinished: Long?

)


// =========================================
// MAPPERS
// =========================================

fun BookEntity.toBook(): Book {

    return Book(
        id = id,

        title = title,
        author = author,
        genre = genre,
        description = description,

        series = series,
        publisher = publisher,
        publishYear = publishYear,
        isbn = isbn,

        totalPages = totalPages,
        readPages = readPages,

        rating = rating,
        favorite = favorite,

        imageUri = imageUri,
        imageUrl = imageUrl,

        litresUrl = litresUrl,

        filePath = filePath,

        dateAdded = dateAdded,
        dateFinished = dateFinished
    )
}

fun Book.toEntity(): BookEntity {

    return BookEntity(
        id = id,

        title = title,
        author = author,
        genre = genre,
        description = description,

        series = series,
        publisher = publisher,
        publishYear = publishYear,
        isbn = isbn,

        totalPages = totalPages,
        readPages = readPages,

        rating = rating,
        favorite = favorite,

        imageUri = imageUri,
        imageUrl = imageUrl,

        litresUrl = litresUrl,

        filePath = filePath,

        dateAdded = dateAdded,
        dateFinished = dateFinished
    )
}