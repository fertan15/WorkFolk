package com.example.workfolk.core.database.entity

import androidx.room.Entity

@Entity(
    tableName = "search_history",
    primaryKeys = ["userId", "keyword"]
)
data class SearchHistoryEntity(
    val userId: String,
    val keyword: String,
    val searchedAt: Long = System.currentTimeMillis()
)