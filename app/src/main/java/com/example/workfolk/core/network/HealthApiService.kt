package com.example.workfolk.core.network

import com.example.workfolk.core.model.HealthResponse
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.GET

interface HealthApiService {

    @GET("/health")
    suspend fun checkHealth(): Response<HealthResponse>

    @GET("gigs")
    suspend fun getGigs(): Response<ApiResponse<List<JsonObject>>>
}