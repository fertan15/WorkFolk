package com.example.workfolk.core.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.workfolk.core.database.entity.SearchHistoryEntity

@Dao
interface SearchHistoryDao {

    @Upsert
    suspend fun saveSearch(history: SearchHistoryEntity)

    @Query("""
        SELECT * FROM search_history
        WHERE userId = :userId
        ORDER BY searchedAt DESC
        LIMIT 10
    """)
    fun getSearchHistory(
        userId: String
    ): LiveData<List<SearchHistoryEntity>>

    @Query("""
        DELETE FROM search_history
        WHERE userId = :userId
        AND keyword = :keyword
    """)
    suspend fun removeSearch(
        userId: String,
        keyword: String
    )

    @Query("""
        DELETE FROM search_history
        WHERE userId = :userId
    """)
    suspend fun clearHistory(userId: String)

    @Query("""
        SELECT COUNT(*) FROM search_history
        WHERE userId = :userId
    """)
    suspend fun getHistoryCount(userId: String): Int
}