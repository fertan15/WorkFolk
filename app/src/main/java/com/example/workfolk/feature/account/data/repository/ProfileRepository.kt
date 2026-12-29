package com.example.workfolk.feature.account.data.repository

import com.example.workfolk.core.model.User
import com.example.workfolk.core.network.ApiResponse
import com.example.workfolk.core.network.RetrofitClient
import com.example.workfolk.feature.account.data.api.ProfileApiService
import com.example.workfolk.feature.account.data.model.UpdateProfileRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import retrofit2.HttpException
import retrofit2.Response
import java.util.UUID

class ProfileRepository(
    private val api: ProfileApiService =
        RetrofitClient.create(ProfileApiService::class.java)
) {

    suspend fun getMyProfile(): User = withContext(Dispatchers.IO) {

        val response = api.getMyProfile()

        handleResponse(response)
    }

    suspend fun getUserProfile(
        userId: String
    ): User = withContext(Dispatchers.IO) {

        val id = userId.trim()

        require(id.isNotEmpty()) {
            "User ID is required."
        }

        require(
            runCatching {
                UUID.fromString(id).toString().equals(
                    id,
                    ignoreCase = true
                )
            }.getOrDefault(false)
        ) {
            "Invalid user ID format."
        }

        val response = api.getUserProfile(id)

        handleResponse(response)
    }

    suspend fun updateProfile(
        name: String? = null,
        bio: String? = null,
        skills: List<String>? = null
    ): User = withContext(Dispatchers.IO) {

        val cleanName = name?.trim()

        val cleanBio = bio?.trim()

        val cleanSkills = skills
            ?.map { it.trim() }
            ?.distinct()

        validateProfile(
            cleanName,
            cleanBio,
            cleanSkills
        )

        val request = UpdateProfileRequest(
            name = cleanName,
            bio = cleanBio,
            skills = cleanSkills
        )

        val response = api.updateProfile(request)

        handleResponse(response)
    }

    suspend fun uploadAvatar(
        avatar: MultipartBody.Part
    ): User = withContext(Dispatchers.IO) {

        val response = api.uploadAvatar(avatar)

        handleResponse(response)
    }

    private fun validateProfile(
        name: String?,
        bio: String?,
        skills: List<String>?
    ) {

        require(
            name != null ||
                    bio != null ||
                    skills != null
        ) {
            "At least one profile field must be provided."
        }

        if (name != null) {

            require(name.length in 2..100) {
                "Name must contain 2 to 100 characters."
            }
        }

        if (bio != null) {

            require(bio.length <= 1000) {
                "Bio cannot exceed 1000 characters."
            }
        }

        if (skills != null) {

            require(skills.size <= 20) {
                "Maximum 20 skills are allowed."
            }

            require(skills.all { it.length in 1..50 }) {
                "Each skill must contain 1 to 50 characters."
            }
        }
    }

    private fun handleResponse(
        response: Response<ApiResponse<User>>
    ): User {

        if (!response.isSuccessful) {
            throw HttpException(response)
        }

        val body = response.body()
            ?: throw IllegalStateException(
                "Server returned an empty response."
            )

        if (!body.success) {
            throw IllegalStateException(
                body.message
            )
        }

        return body.data
            ?: throw IllegalStateException(
                "Profile data is unavailable."
            )
    }
}