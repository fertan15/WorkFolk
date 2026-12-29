package com.example.workfolk.feature.account.data.model

data class UpdateProfileRequest(
    val name: String? = null,
    val bio: String? = null,
    val skills: List<String>? = null
)