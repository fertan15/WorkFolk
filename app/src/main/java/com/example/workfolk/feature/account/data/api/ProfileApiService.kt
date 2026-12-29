package com.example.workfolk.feature.account.data.api

import com.example.workfolk.core.model.User
import com.example.workfolk.core.network.ApiResponse
import com.example.workfolk.feature.account.data.model.UpdateProfileRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ProfileApiService {

    @GET("users/me")
    suspend fun getMyProfile(): Response<ApiResponse<User>>

    @PATCH("users/me")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<ApiResponse<User>>

    @GET("users/{id}")
    suspend fun getUserProfile(
        @Path("id") userId: String
    ): Response<ApiResponse<User>>

    @Multipart
    @POST("users/me/avatar")
    suspend fun uploadAvatar(
        @Part avatar: MultipartBody.Part
    ): Response<ApiResponse<User>>
}