package com.example.workfolk.core.model

data class HealthResponse(
    val success: Boolean,
    val status: String,
    val database: String,
    val environment: String,
    val aiConfigured: Boolean
)