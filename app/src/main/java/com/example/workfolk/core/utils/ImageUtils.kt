package com.example.workfolk.core.utils

import android.widget.ImageView
import coil.load
import coil.transform.CircleCropTransformation
import coil.transform.RoundedCornersTransformation
import com.example.workfolk.BuildConfig
import com.example.workfolk.R
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object ImageUtils {

    private fun resolveUrl(url: String?): String? {

        if (url.isNullOrBlank()) return null

        val baseUrl = BuildConfig.BASE_URL.toHttpUrl()

        val imageUrl = url.toHttpUrlOrNull()

        if (imageUrl == null) {

            return baseUrl.resolve(
                "/" + url.trimStart('/')
            )?.toString()
        }

        if (
            imageUrl.host == "localhost" ||
            imageUrl.host == "127.0.0.1"
        ) {

            return imageUrl.newBuilder()
                .scheme(baseUrl.scheme)
                .host(baseUrl.host)
                .port(baseUrl.port)
                .build()
                .toString()
        }

        return imageUrl.toString()
    }

    fun loadImage(
        imageView: ImageView,
        url: String?
    ) {

        imageView.load(resolveUrl(url)) {

            crossfade(true)

            placeholder(R.drawable.bg_image_placeholder)

            error(R.drawable.bg_image_placeholder)

            fallback(R.drawable.bg_image_placeholder)
        }
    }

    fun loadAvatar(
        imageView: ImageView,
        url: String?
    ) {

        imageView.load(resolveUrl(url)) {

            crossfade(true)

            placeholder(R.drawable.ic_profile)

            error(R.drawable.ic_profile)

            fallback(R.drawable.ic_profile)

            transformations(
                CircleCropTransformation()
            )
        }
    }

    fun loadThumbnail(
        imageView: ImageView,
        url: String?
    ) {

        val radius = imageView.resources.getDimension(
            R.dimen.wf_radius_medium
        )

        imageView.load(resolveUrl(url)) {

            crossfade(true)

            placeholder(R.drawable.bg_image_placeholder)

            error(R.drawable.bg_image_placeholder)

            fallback(R.drawable.bg_image_placeholder)

            transformations(
                RoundedCornersTransformation(radius)
            )
        }
    }
}