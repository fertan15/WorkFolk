package com.example.workfolk.feature.account.data.model

import com.example.workfolk.core.model.User

data class AuthResponse(
    val user: User,
    val token: String
)