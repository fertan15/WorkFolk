package com.example.workfolk.core.network

import com.google.gson.JsonObject

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?,
    val meta: JsonObject? = null
)