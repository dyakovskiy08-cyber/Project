package com.example.myapplication.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BookEntity::class],
    version = 3,
    exportSchema = false
)
abstract class BookDatabase : RoomDatabase() {

    // =========================================
    // DAO
    // =========================================

    abstract fun bookDao(): BookDao

    companion object {

        // =========================================
        // SINGLETON
        // =========================================

        @Volatile
        private var INSTANCE: BookDatabase? = null

        private const val DATABASE_NAME = "books_database"

        // =========================================
        // ПОЛУЧИТЬ ЭКЗЕМПЛЯР БАЗЫ
        // =========================================

        fun getDatabase(
            context: Context
        ): BookDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BookDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}