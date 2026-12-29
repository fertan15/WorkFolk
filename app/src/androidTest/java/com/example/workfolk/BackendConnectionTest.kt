package com.example.workfolk

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.workfolk.core.network.HealthApiService
import com.example.workfolk.core.network.RetrofitClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackendConnectionTest {

    private val api = RetrofitClient.create(
        HealthApiService::class.java
    )

    private val tag = "WORKFOLK_TEST"

    @Test
    fun testBackendConnection() {

        runBlocking {

            val response = api.checkHealth()

            Log.d(tag, "Base URL: ${BuildConfig.BASE_URL}")
            Log.d(tag, "HTTP Code: ${response.code()}")

            assertTrue(
                "Backend tidak merespons dengan benar",
                response.code() == 200 || response.code() == 503
            )

            Log.d(tag, "Backend connection successful")
        }
    }

    @Test
    fun testDatabaseConnection() {

        runBlocking {

            val response = api.checkHealth()
            val body = response.body()

            Log.d(tag, "Database: ${body?.database}")
            Log.d(tag, "Status: ${body?.status}")
            Log.d(tag, "Environment: ${body?.environment}")
            Log.d(tag, "Gemini: ${body?.aiConfigured}")

            assertEquals(200, response.code())
            assertNotNull(body)
            assertEquals(true, body?.success)
            assertEquals("ok", body?.status)
            assertEquals("connected", body?.database)

            Log.d(tag, "Database connection successful")
        }
    }

    @Test
    fun testGetGigs() {

        runBlocking {

            val response = api.getGigs()
            val body = response.body()

            Log.d(tag, "HTTP Code: ${response.code()}")
            Log.d(tag, "Message: ${body?.message}")
            Log.d(tag, "Total Gigs: ${body?.data?.size}")

            assertTrue(response.isSuccessful)
            assertNotNull(body)
            assertEquals(true, body?.success)
            assertNotNull(body?.data)

            body?.data?.forEach { gig ->
                Log.d(tag, "Gig: ${gig.get("title")}")
            }

            Log.d(tag, "Get gigs successful")
        }
    }
}