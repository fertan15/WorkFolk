package com.example.workfolk.feature.account.data.api

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class PublicResult<T>(val data: T, val meta: PublicPages?)
data class PublicPages(val totalPages: Int)
data class PublicGig(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val priceBasic: Double,
    val deliveryDays: Int,
    val thumbnailUrl: String?
)
data class ReviewAuthor(val name: String)
data class PublicReview(
    val id: String,
    val rating: Int,
    val comment: String?,
    val client: ReviewAuthor?,
    val createdAt: String
)
data class ReviewList(val reviews: List<PublicReview>)
data class GeneratedSummary(val aiReviewSummary: String)

interface PublicProfileApi {
    @GET("gigs")
    suspend fun gigs(
        @Query("freelancerId") id: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int = 4,
        @Query("isActive") active: Boolean = true
    ): PublicResult<List<PublicGig>>

    @GET("reviews/freelancer/{id}")
    suspend fun reviews(
        @Path("id") id: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int = 5
    ): PublicResult<ReviewList>

    @POST("ai/summarize-reviews/{id}")
    suspend fun summarize(@Path("id") id: String): PublicResult<GeneratedSummary>
}
