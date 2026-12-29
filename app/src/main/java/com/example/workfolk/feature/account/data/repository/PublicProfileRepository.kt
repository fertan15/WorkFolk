package com.example.workfolk.feature.account.data.repository

import com.example.workfolk.core.network.RetrofitClient
import com.example.workfolk.feature.account.data.api.*

class PublicProfileRepository(
    private val profiles: ProfileRepository = ProfileRepository(),
    private val api: PublicProfileApi = RetrofitClient.create(PublicProfileApi::class.java)
) {
    suspend fun profile(id: String) = profiles.getUserProfile(id).also {
        require(it.role == "FREELANCER" && it.id.equals(id, true))
    }

    suspend fun gigs(id: String, page: Int) = api.gigs(id, page)

    suspend fun reviews(id: String, page: Int) = api.reviews(id, page)

    suspend fun summary(id: String): String =
        api.summarize(id).data.aiReviewSummary.trim().also { check(it.isNotBlank()) }
}
