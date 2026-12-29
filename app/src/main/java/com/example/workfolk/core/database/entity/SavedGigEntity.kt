package com.example.workfolk.core.database.entity

import androidx.room.Entity

@Entity(
    tableName = "saved_gigs",
    primaryKeys = ["userId", "gigId"]
)
data class SavedGigEntity(
    val userId: String,
    val gigId: String,
    val title: String,
    val freelancerName: String,
    val priceBasic: Double,
    val thumbnailUrl: String?,
    val deliveryDays: Int,
    val savedAt: Long = System.currentTimeMillis()
)