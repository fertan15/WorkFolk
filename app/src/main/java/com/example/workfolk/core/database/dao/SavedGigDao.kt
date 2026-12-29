package com.example.workfolk.core.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.workfolk.core.database.entity.SavedGigEntity

@Dao
interface SavedGigDao {

    @Upsert
    suspend fun saveGig(gig: SavedGigEntity)

    @Query("""
        SELECT * FROM saved_gigs
        WHERE userId = :userId
        ORDER BY savedAt DESC
    """)
    fun getSavedGigs(
        userId: String
    ): LiveData<List<SavedGigEntity>>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM saved_gigs
            WHERE userId = :userId
            AND gigId = :gigId
        )
    """)
    fun isGigSaved(
        userId: String,
        gigId: String
    ): LiveData<Boolean>

    @Query("""
        DELETE FROM saved_gigs
        WHERE userId = :userId
        AND gigId = :gigId
    """)
    suspend fun removeGig(
        userId: String,
        gigId: String
    )

    @Query("""
        DELETE FROM saved_gigs
        WHERE userId = :userId
    """)
    suspend fun clearSavedGigs(userId: String)

    @Query("""
        SELECT COUNT(*) FROM saved_gigs
        WHERE userId = :userId
    """)
    suspend fun getSavedGigCount(userId: String): Int
}