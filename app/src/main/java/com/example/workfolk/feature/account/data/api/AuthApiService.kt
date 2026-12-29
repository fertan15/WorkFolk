package com.example.workfolk.feature.account.data.api

import com.example.workfolk.core.model.User
import com.example.workfolk.core.network.ApiResponse
import com.example.workfolk.feature.account.data.model.AuthResponse
import com.example.workfolk.feature.account.data.model.LoginRequest
import com.example.workfolk.feature.account.data.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<AuthResponse>>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<AuthResponse>>

    @GET("auth/me")
    suspend fun getCurrentUser():
            Response<ApiResponse<User>>
}