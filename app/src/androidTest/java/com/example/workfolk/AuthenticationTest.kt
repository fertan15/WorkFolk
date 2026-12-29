package com.example.workfolk

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.workfolk.core.network.AuthInterceptor
import com.example.workfolk.core.session.SessionManager
import com.example.workfolk.feature.account.data.api.AuthApiService
import com.example.workfolk.feature.account.data.repository.AuthRepository
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class AuthenticationTest {

    private lateinit var sessionManager: SessionManager
    private lateinit var repository: AuthRepository
    private lateinit var api: AuthApiService

    private val password = "Password123!"

    @Before
    fun setup() {

        val context =
            InstrumentationRegistry.getInstrumentation().targetContext

        sessionManager = SessionManager(
            context,
            isTesting = true
        )

        sessionManager.clearSession()

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .build()

        api = Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(AuthApiService::class.java)

        repository = AuthRepository(api, sessionManager)
    }

    @After
    fun cleanup() {
        sessionManager.clearSession()
    }

    @Test
    fun testRegisterClientAndLogin() {

        runBlocking {

            val email = "client-${UUID.randomUUID()}@example.com"

            val registeredUser = repository.register(
                name = "Workfolk Test Client",
                email = email,
                password = password,
                role = "CLIENT"
            )

            assertEquals("CLIENT", registeredUser.role)
            assertTrue(repository.isLoggedIn())
            assertTrue(repository.isClient())

            repository.logout()

            assertFalse(repository.isLoggedIn())

            val loggedInUser = repository.login(
                email = email,
                password = password
            )

            assertEquals(registeredUser.id, loggedInUser.id)
            assertEquals(email, loggedInUser.email)
            assertNotNull(sessionManager.getToken())

            val currentUser = repository.getCurrentUser()

            assertEquals(loggedInUser.id, currentUser.id)
        }
    }

    @Test
    fun testRegisterFreelancer() {

        runBlocking {

            val email = "freelancer-${UUID.randomUUID()}@example.com"

            val user = repository.register(
                name = "Workfolk Test Freelancer",
                email = email,
                password = password,
                role = "FREELANCER",
                bio = "Graphic Designer",
                skills = listOf("Photoshop", "Illustrator")
            )

            assertEquals("FREELANCER", user.role)
            assertTrue(repository.isFreelancer())
            assertFalse(repository.isClient())
            assertEquals(user.id, repository.getUserId())

            val currentUser = repository.getCurrentUser()

            assertEquals(user.id, currentUser.id)
        }
    }

    @Test
    fun testInvalidLogin() {

        runBlocking {

            try {

                repository.login(
                    email = "invalid-${UUID.randomUUID()}@example.com",
                    password = "WrongPassword123"
                )

                fail("Login seharusnya gagal")

            } catch (e: HttpException) {

                assertEquals(401, e.code())
                assertFalse(repository.isLoggedIn())
            }
        }
    }

    @Test
    fun testUnauthorizedAccess() {

        runBlocking {

            val response = api.getCurrentUser()

            assertEquals(401, response.code())
        }
    }

    @Test
    fun testInvalidToken() {

        runBlocking {

            sessionManager.saveSession(
                token = "invalid-test-token",
                userId = "test-user",
                name = "Test User",
                role = "CLIENT"
            )

            try {

                repository.getCurrentUser()

                fail("Token tidak valid seharusnya ditolak")

            } catch (e: HttpException) {

                assertEquals(401, e.code())
                assertFalse(repository.isLoggedIn())
            }
        }
    }

    @Test
    fun testSaveSession() {

        sessionManager.saveSession(
            token = "dummy-test-token",
            userId = "user123",
            name = "Test User",
            role = "CLIENT"
        )

        assertEquals(
            "dummy-test-token",
            sessionManager.getToken()
        )

        assertEquals("user123", sessionManager.getUserId())
        assertEquals("Test User", sessionManager.getUserName())
        assertEquals("CLIENT", sessionManager.getRole())
        assertTrue(sessionManager.isLoggedIn())
    }

    @Test
    fun testLogout() {

        runBlocking {

            sessionManager.saveSession(
                token = "dummy-test-token",
                userId = "user123",
                name = "Test User",
                role = "CLIENT"
            )

            assertTrue(repository.isLoggedIn())

            repository.logout()

            assertFalse(repository.isLoggedIn())
            assertNull(sessionManager.getToken())
            assertNull(sessionManager.getUserId())
            assertNull(sessionManager.getRole())
        }
    }

    @Test
    fun testSessionPersistence() {

        val context =
            InstrumentationRegistry.getInstrumentation().targetContext

        sessionManager.saveSession(
            token = "dummy-test-token",
            userId = "user123",
            name = "Test User",
            role = "FREELANCER"
        )

        val newSessionManager = SessionManager(
            context,
            isTesting = true
        )

        assertEquals(
            "user123",
            newSessionManager.getUserId()
        )

        assertTrue(newSessionManager.isFreelancer())
        assertTrue(newSessionManager.isLoggedIn())
    }
}