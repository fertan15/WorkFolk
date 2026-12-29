package com.example.workfolk.feature.account.data.repository

import com.example.workfolk.core.model.User
import com.example.workfolk.core.network.RetrofitClient
import com.example.workfolk.core.session.SessionManager
import com.example.workfolk.feature.account.data.api.AuthApiService
import com.example.workfolk.feature.account.data.model.AuthResponse
import com.example.workfolk.feature.account.data.model.LoginRequest
import com.example.workfolk.feature.account.data.model.RegisterRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class AuthRepository(
    private val api: AuthApiService =
        RetrofitClient.create(AuthApiService::class.java),

    private val sessionManager: SessionManager =
        RetrofitClient.getSessionManager()
) {

    private fun saveSession(data: AuthResponse) {

        sessionManager.saveSession(
            token = data.token,
            userId = data.user.id,
            name = data.user.name,
            role = data.user.role
        )
    }

    suspend fun login(
        email: String,
        password: String
    ): User = withContext(Dispatchers.IO) {

        val request = LoginRequest(
            email = email.trim(),
            password = password
        )

        val response = api.login(request)

        if (!response.isSuccessful) {
            throw HttpException(response)
        }

        val data = response.body()?.data
            ?: error("Data login tidak ditemukan")

        saveSession(data)

        data.user
    }

    suspend fun register(
        name: String,
        email: String,
        password: String,
        role: String,
        bio: String? = null,
        skills: List<String> = emptyList()
    ): User = withContext(Dispatchers.IO) {

        val request = RegisterRequest(
            name = name.trim(),
            email = email.trim(),
            password = password,
            role = role,
            bio = bio,
            skills = skills
        )

        val response = api.register(request)

        if (!response.isSuccessful) {
            throw HttpException(response)
        }

        val data = response.body()?.data
            ?: error("Data register tidak ditemukan")

        saveSession(data)

        data.user
    }

    suspend fun getCurrentUser(): User =
        withContext(Dispatchers.IO) {

            val response = api.getCurrentUser()

            if (response.code() == 401) {
                sessionManager.clearSession()
                throw HttpException(response)
            }

            if (!response.isSuccessful) {
                throw HttpException(response)
            }

            response.body()?.data
                ?: error("Data pengguna tidak ditemukan")
        }

    suspend fun isLoggedIn(): Boolean =
        withContext(Dispatchers.IO) {
            sessionManager.isLoggedIn()
        }

    suspend fun getUserId(): String? =
        withContext(Dispatchers.IO) {
            sessionManager.getUserId()
        }

    suspend fun getUserName(): String? =
        withContext(Dispatchers.IO) {
            sessionManager.getUserName()
        }

    suspend fun getRole(): String? =
        withContext(Dispatchers.IO) {
            sessionManager.getRole()
        }

    suspend fun isClient(): Boolean =
        withContext(Dispatchers.IO) {
            sessionManager.isClient()
        }

    suspend fun isFreelancer(): Boolean =
        withContext(Dispatchers.IO) {
            sessionManager.isFreelancer()
        }

    suspend fun logout() {
        withContext(Dispatchers.IO) {
            sessionManager.clearSession()
        }
    }
}