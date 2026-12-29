package com.example.workfolk.core.network

import android.content.Context
import com.example.workfolk.BuildConfig
import com.example.workfolk.core.session.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private lateinit var sessionManager: SessionManager

    fun initialize(context: Context) {
        sessionManager = SessionManager(
            context.applicationContext
        )
    }

    private val logging = HttpLoggingInterceptor().apply {

        redactHeader("Authorization")

        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val client: OkHttpClient by lazy {

        check(::sessionManager.isInitialized) {
            "RetrofitClient belum diinisialisasi"
        }

        OkHttpClient.Builder()
            .connectTimeout(
                BuildConfig.API_TIMEOUT.toLong(),
                TimeUnit.SECONDS
            )
            .readTimeout(
                BuildConfig.API_TIMEOUT.toLong(),
                TimeUnit.SECONDS
            )
            .writeTimeout(
                BuildConfig.API_TIMEOUT.toLong(),
                TimeUnit.SECONDS
            )
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(logging)
            .build()
    }

    private val retrofit: Retrofit by lazy {

        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }

    fun <T> create(service: Class<T>): T {
        return retrofit.create(service)
    }

    fun getSessionManager(): SessionManager {
        return sessionManager
    }
}