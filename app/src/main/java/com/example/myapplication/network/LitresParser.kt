package com.example.myapplication.network

import android.util.Log
import org.json.JSONObject
import org.jsoup.Jsoup

object LitresParser {

    // =========================================
    // ПАРСИНГ КНИГИ
    // =========================================

    fun parse(
        url: String
    ): LitresBookInfo {

        val document = Jsoup
            .connect(url)
            .userAgent(
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"
            )
            .referrer(
                "https://www.google.com"
            )
            .timeout(20_000)
            .get()

        var title = ""
        var author = ""
        var genre = ""
        var description = ""
        var coverUrl = ""
        var pages = 0

        // =========================================
        // OPEN GRAPH
        // =========================================

        title = document
            .select("meta[property=og:title]")
            .attr("content")

        description = document
            .select("meta[property=og:description]")
            .attr("content")

        coverUrl = document
            .select("meta[property=og:image]")
            .attr("content")

        // =========================================
        // JSON-LD
        // =========================================

        val jsonScripts = document.select(
            "script[type=application/ld+json]"
        )

        jsonScripts.forEach { element ->

            try {

                val json =
                    JSONObject(element.data())

                val type =
                    json.optString("@type")

                if (!type.contains("Book", true)) {
                    return@forEach
                }

                if (title.isBlank()) {
                    title =
                        json.optString("name")
                }

                if (description.isBlank()) {
                    description =
                        json.optString("description")
                }

                json.optJSONObject("author")
                    ?.let { authorObject ->

                        author =
                            authorObject.optString(
                                "name"
                            )
                    }

                json.optJSONArray("genre")
                    ?.let { genreArray ->

                        if (genreArray.length() > 0) {

                            genre =
                                genreArray.getString(0)
                        }
                    }

            } catch (_: Exception) {
            }
        }

        // =========================================
        // ОЧИСТКА НАЗВАНИЯ
        // =========================================

        title = title
            .substringBefore("—")
            .replace(
                "купить книгу",
                "",
                true
            )
            .replace(
                "скачать книгу",
                "",
                true
            )
            .replace(
                "читать онлайн",
                "",
                true
            )
            .trim()

        // =========================================
        // ПОИСК КОЛИЧЕСТВА СТРАНИЦ
        // =========================================

        val pageRegex =
            Regex("(\\d+)\\s*стр")

        val pageMatch =
            pageRegex.find(
                document.text()
            )

        if (pageMatch != null) {

            pages =
                pageMatch.groupValues[1]
                    .toIntOrNull()
                    ?: 0
        }

        // =========================================
        // ЛОГ
        // =========================================

        Log.d(
            "LITRES",
            "TITLE=$title AUTHOR=$author GENRE=$genre"
        )

        // =========================================
        // РЕЗУЛЬТАТ
        // =========================================

        return LitresBookInfo(

            title = title,

            author = author,

            genre = genre,

            description = description,

            coverUrl = coverUrl,

            pages = pages
        )
    }
}