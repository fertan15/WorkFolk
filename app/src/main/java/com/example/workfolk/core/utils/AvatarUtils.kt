package com.example.workfolk.core.utils

import android.content.ContentResolver
import android.graphics.BitmapFactory
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.IOException

object AvatarUtils {

    const val MAX_FILE_SIZE = 5 * 1024 * 1024

    class FileTooLargeException : Exception()

    class InvalidImageException : Exception()

    data class AvatarData(
        val bytes: ByteArray,
        val mimeType: String,
        val fileName: String
    )

    fun readImage(
        resolver: ContentResolver,
        uri: Uri
    ): AvatarData {

        val output = ByteArrayOutputStream()

        val input = resolver.openInputStream(uri)
            ?: throw IOException("Unable to open image.")

        input.use { stream ->

            val buffer = ByteArray(8192)

            var totalBytes = 0

            while (true) {

                val count = stream.read(buffer)

                if (count == -1) break

                totalBytes += count

                if (totalBytes > MAX_FILE_SIZE) {
                    throw FileTooLargeException()
                }

                output.write(buffer, 0, count)
            }
        }

        val bytes = output.toByteArray()

        if (bytes.isEmpty()) {
            throw InvalidImageException()
        }

        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            options
        )

        if (options.outWidth <= 0 || options.outHeight <= 0) {
            throw InvalidImageException()
        }

        val mimeType = options.outMimeType
            ?: throw InvalidImageException()

        val extension = when (mimeType) {

            "image/jpeg" -> "jpg"

            "image/png" -> "png"

            "image/webp" -> "webp"

            else -> throw InvalidImageException()
        }

        return AvatarData(
            bytes = bytes,
            mimeType = mimeType,
            fileName = "avatar_${System.currentTimeMillis()}.$extension"
        )
    }

    fun createMultipart(
        avatar: AvatarData
    ): MultipartBody.Part {

        val requestBody = avatar.bytes.toRequestBody(
            avatar.mimeType.toMediaType()
        )

        return MultipartBody.Part.createFormData(
            "avatar",
            avatar.fileName,
            requestBody
        )
    }
}