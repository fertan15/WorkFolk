package com.example.workfolk.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.workfolk.core.database.dao.SavedGigDao
import com.example.workfolk.core.database.dao.SearchHistoryDao
import com.example.workfolk.core.database.entity.SavedGigEntity
import com.example.workfolk.core.database.entity.SearchHistoryEntity

@Database(
    entities = [
        SavedGigEntity::class,
        SearchHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun savedGigDao(): SavedGigDao

    abstract fun searchHistoryDao(): SearchHistoryDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "workfolk.db"
                ).build()

                INSTANCE = instance

                instance
            }
        }
    }
}