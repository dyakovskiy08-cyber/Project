package com.example.myapplication

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Book(

    // =========================================
    // ID
    // =========================================

    val id: Long = System.currentTimeMillis(),

    // =========================================
    // ОСНОВНАЯ ИНФОРМАЦИЯ
    // =========================================

    var title: String = "",
    var author: String = "",
    var genre: String = "",
    var description: String = "",

    // =========================================
    // ДОПОЛНИТЕЛЬНАЯ ИНФОРМАЦИЯ
    // =========================================

    var series: String = "",
    var publisher: String = "",
    var publishYear: String = "",
    var isbn: String = "",

    // =========================================
    // ЧТЕНИЕ
    // =========================================

    var totalPages: Int = 0,
    var readPages: Int = 0,

    // =========================================
    // ОЦЕНКА
    // =========================================

    var rating: Float = 0f,
    var favorite: Boolean = false,

    // =========================================
    // ОБЛОЖКА
    // =========================================

    var imageUri: String? = null,
    var imageUrl: String = "",

    // =========================================
    // LITRES
    // =========================================

    var litresUrl: String = "",

    // =========================================
    // ФАЙЛ КНИГИ
    // =========================================

    var filePath: String? = null,

    // =========================================
    // ДАТЫ
    // =========================================

    var dateAdded: Long = System.currentTimeMillis(),
    var dateFinished: Long? = null

) : Parcelable {

    // =========================================
    // ПРОГРЕСС ЧТЕНИЯ
    // =========================================

    val progressPercent: Int
        get() {
            if (totalPages <= 0) return 0

            return readPages
                .coerceAtMost(totalPages) * 100 / totalPages
        }

    // =========================================
    // СТАТУСЫ
    // =========================================

    val isRead: Boolean
        get() = totalPages > 0 && readPages >= totalPages

    val isReading: Boolean
        get() = readPages > 0 && readPages < totalPages

    val isPlanned: Boolean
        get() = readPages == 0

    // =========================================
    // ТЕКСТОВЫЙ СТАТУС
    // =========================================

    val status: String
        get() = when {
            isRead -> "Прочитано"
            isReading -> "Читаю"
            else -> "Хочу прочитать"
        }

    // =========================================
    // ОБНОВЛЕНИЕ ПРОГРЕССА
    // =========================================

    fun updateProgress(pagesRead: Int) {

        readPages = pagesRead.coerceIn(
            minimumValue = 0,
            maximumValue = totalPages
        )

        dateFinished = if (isRead) {
            System.currentTimeMillis()
        } else {
            null
        }
    }

    // =========================================
    // ИЗБРАННОЕ
    // =========================================

    fun toggleFavorite() {
        favorite = !favorite
    }
}