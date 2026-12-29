package com.example.workfolk.core.utils

import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object AuthErrorHandler {

    fun getMessage(error: Throwable): String {

        return when (error) {

            is HttpException -> {

                when (error.code()) {

                    400 -> "Data yang dimasukkan tidak valid"

                    401 -> "Email atau password salah"

                    403 -> "Kamu tidak memiliki akses"

                    404 -> "Data tidak ditemukan"

                    409 -> "Email sudah terdaftar"

                    422 -> "Periksa kembali data yang dimasukkan"

                    429 -> "Terlalu banyak permintaan. Coba lagi nanti"

                    500 -> "Terjadi kesalahan pada server"

                    503 -> "Server sedang tidak tersedia"

                    else -> "Terjadi kesalahan"
                }
            }

            is UnknownHostException ->
                "Periksa koneksi internet kamu"

            is ConnectException ->
                "Tidak dapat terhubung ke server"

            is SocketTimeoutException ->
                "Koneksi ke server terlalu lama"

            else ->
                "Terjadi kesalahan. Silakan coba lagi"
        }
    }
}