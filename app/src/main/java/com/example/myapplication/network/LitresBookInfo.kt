package com.example.myapplication.network

data class LitresBookInfo(

    // =========================================
    // ОСНОВНАЯ ИНФОРМАЦИЯ
    // =========================================

    val title: String = "",
    val author: String = "",
    val genre: String = "",
    val description: String = "",

    // =========================================
    // ОБЛОЖКА
    // =========================================

    val coverUrl: String = "",

    // =========================================
    // ДОПОЛНИТЕЛЬНАЯ ИНФОРМАЦИЯ
    // =========================================

    val pages: Int = 0
)