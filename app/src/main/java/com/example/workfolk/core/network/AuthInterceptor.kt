package com.example.workfolk.core.network

import com.example.workfolk.BuildConfig
import com.example.workfolk.core.session.SessionManager
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    private val baseUrl = BuildConfig.BASE_URL.toHttpUrl()

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val request = chain.request()

        val sameServer =
            request.url.scheme == baseUrl.scheme &&
                    request.url.host == baseUrl.host &&
                    request.url.port == baseUrl.port

        val path = request.url.encodedPath

        val isAuthRequest =
            path.endsWith("/auth/login") ||
                    path.endsWith("/auth/register")

        if (!sameServer || isAuthRequest) {
            return chain.proceed(request)
        }

        val token = sessionManager.getToken()

        if (token.isNullOrBlank()) {
            return chain.proceed(request)
        }

        val authenticatedRequest = request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}