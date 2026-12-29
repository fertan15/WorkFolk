package com.example.workfolk.core.utils

import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ErrorHandler {

    fun getMessage(error: Throwable): String {

        return when (error) {

            is CancellationException -> throw error

            is HttpException -> {
                getHttpMessage(error.code())
            }

            is UnknownHostException ->
                "Periksa koneksi internet kamu."

            is ConnectException ->
                "Tidak dapat terhubung ke server."

            is SocketTimeoutException ->
                "Koneksi terlalu lama. Silakan coba lagi."

            is JsonParseException ->
                "Format data dari server tidak sesuai."

            is IOException ->
                "Terjadi gangguan saat mengakses data."

            else ->
                "Terjadi kesalahan. Silakan coba lagi."
        }
    }

    fun getHttpMessage(code: Int): String {

        return when (code) {

            400 -> "Data yang dimasukkan tidak valid."

            401 -> "Sesi telah berakhir. Silakan login kembali."

            403 -> "Kamu tidak memiliki akses."

            404 -> "Data tidak ditemukan."

            409 -> "Data sudah tersedia atau telah berubah."

            413 -> "Ukuran file terlalu besar."

            422 -> "Periksa kembali data yang dimasukkan."

            429 -> "Terlalu banyak permintaan. Coba lagi nanti."

            500 -> "Terjadi kesalahan pada server."

            502 -> "Server tidak dapat dihubungi."

            503 -> "Layanan sedang tidak tersedia."

            else -> "Terjadi kesalahan pada permintaan."
        }
    }
}