package com.example.workfolk

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.workfolk.core.model.User
import com.example.workfolk.core.network.ApiResponse
import com.example.workfolk.feature.account.data.api.ProfileApiService
import com.example.workfolk.feature.account.data.model.UpdateProfileRequest
import com.example.workfolk.feature.account.data.repository.ProfileRepository
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.Assert.*
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.UUID
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class ProfileApiTest {

    data class TestAuthResponse(
        val user: User,
        val token: String
    )

    data class TestRegisterRequest(
        val name: String,
        val email: String,
        val password: String,
        val role: String,
        val bio: String,
        val skills: List<String>
    )

    interface TestAuthApi {

        @POST("auth/register")
        suspend fun register(
            @Body request: TestRegisterRequest
        ): Response<ApiResponse<TestAuthResponse>>
    }

    companion object {

        private lateinit var repository: ProfileRepository

        private lateinit var profileApi: ProfileApiService

        private lateinit var publicApi: ProfileApiService

        private lateinit var testUser: User

        private fun createRetrofit(
            token: String? = null
        ): Retrofit {

            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)

            if (token != null) {

                client.addInterceptor { chain ->

                    val request = chain.request()
                        .newBuilder()
                        .header(
                            "Authorization",
                            "Bearer $token"
                        )
                        .build()

                    chain.proceed(request)
                }
            }

            return Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .client(client.build())
                .addConverterFactory(
                    GsonConverterFactory.create()
                )
                .build()
        }

        @JvmStatic
        @BeforeClass
        fun setup() {

            runBlocking {

                check(
                    BuildConfig.ENVIRONMENT.equals(
                        "development",
                        ignoreCase = true
                    )
                ) {
                    "Only run this test in development."
                }

                val publicRetrofit = createRetrofit()

                val authApi = publicRetrofit.create(
                    TestAuthApi::class.java
                )

                publicApi = publicRetrofit.create(
                    ProfileApiService::class.java
                )

                val randomId = UUID.randomUUID().toString()

                val request = TestRegisterRequest(
                    name = "WorkFolk Profile Test",
                    email = "profile.$randomId@example.com",
                    password = "Test-${UUID.randomUUID()}!",
                    role = "FREELANCER",
                    bio = "Profile testing account",
                    skills = listOf(
                        "Kotlin",
                        "Android"
                    )
                )
                val response = authApi.register(request)

                check(response.isSuccessful) {
                    "Registration failed. HTTP ${response.code()}"
                }

                val authData = requireNotNull(
                    response.body()?.data
                ) {
                    "Registration data is empty."
                }

                testUser = authData.user

                check(authData.token.isNotBlank())

                val authenticatedRetrofit =
                    createRetrofit(authData.token)

                profileApi = authenticatedRetrofit.create(
                    ProfileApiService::class.java
                )

                repository = ProfileRepository(profileApi)
            }
        }
    }

    @Test
    fun getMyProfile_success() = runBlocking {

        val user = repository.getMyProfile()

        assertEquals(testUser.id, user.id)

        assertEquals(testUser.email, user.email)

        assertEquals("FREELANCER", user.role)
    }

    @Test
    fun getPublicProfile_success() = runBlocking {

        val publicRepository = ProfileRepository(publicApi)

        val user = publicRepository.getUserProfile(
            testUser.id
        )

        assertEquals(testUser.id, user.id)

        assertEquals("FREELANCER", user.role)
    }

    @Test
    fun updateProfile_success() = runBlocking {

        val user = repository.updateProfile(
            name = "Updated Freelancer",
            bio = "Android Application Developer",
            skills = listOf(
                "Kotlin",
                "Android Studio",
                "Figma"
            )
        )

        assertEquals(
            "Updated Freelancer",
            user.name
        )

        assertEquals(
            "Android Application Developer",
            user.bio
        )

        assertEquals(3, user.skills.size)

        assertTrue(user.skills.contains("Kotlin"))

        val savedUser = repository.getMyProfile()

        assertEquals(user.name, savedUser.name)

        assertEquals(user.bio, savedUser.bio)

        assertEquals(user.skills, savedUser.skills)
    }

    @Test
    fun updateBioOnly_success() = runBlocking {

        val before = repository.getMyProfile()

        val updated = repository.updateProfile(
            bio = "Updated bio only"
        )

        assertEquals(
            "Updated bio only",
            updated.bio
        )

        assertEquals(before.name, updated.name)

        assertEquals(before.email, updated.email)

        assertEquals(before.skills, updated.skills)
    }

    @Test
    fun clearSkills_success() = runBlocking {

        repository.updateProfile(
            skills = listOf("Kotlin", "Figma")
        )

        val updated = repository.updateProfile(
            skills = emptyList()
        )

        assertTrue(updated.skills.isEmpty())

        val savedUser = repository.getMyProfile()

        assertTrue(savedUser.skills.isEmpty())
    }

    @Test
    fun invalidName_rejected() = runBlocking {

        val error = runCatching {

            repository.updateProfile(
                name = "A"
            )

        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun invalidBio_rejected() = runBlocking {

        val error = runCatching {

            repository.updateProfile(
                bio = "A".repeat(1001)
            )

        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun tooManySkills_rejected() = runBlocking {

        val skills = (1..21).map {
            "Skill $it"
        }

        val error = runCatching {

            repository.updateProfile(
                skills = skills
            )

        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun invalidUserId_rejected() = runBlocking {

        val error = runCatching {

            repository.getUserProfile(
                "invalid-user-id"
            )

        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun emptyUpdate_rejected() = runBlocking {

        val error = runCatching {

            repository.updateProfile()

        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun unauthorizedProfile_rejected() = runBlocking {

        val response = publicApi.getMyProfile()

        assertFalse(response.isSuccessful)

        assertEquals(401, response.code())

        response.errorBody()?.close()

        Unit
    }

    @Test
    fun backendInvalidName_rejected() = runBlocking {

        val response = profileApi.updateProfile(
            UpdateProfileRequest(
                name = "A"
            )
        )

        assertFalse(response.isSuccessful)

        assertEquals(400, response.code())

        response.errorBody()?.close()

        Unit
    }
}