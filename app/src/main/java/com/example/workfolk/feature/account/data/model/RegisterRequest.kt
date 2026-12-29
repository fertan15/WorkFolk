package com.example.workfolk.feature.account.data.model

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String,
    val bio: String? = null,
    val skills: List<String> = emptyList()
)