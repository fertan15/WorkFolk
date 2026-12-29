package com.example.workfolk.core.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val bio: String? = null,
    val skills: List<String> = emptyList(),
    val avatarUrl: String? = null,
    val ratingAvg: Double? = null,
    val reviewCount: Int = 0,
    val aiReviewSummary: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)