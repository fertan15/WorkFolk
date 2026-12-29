package com.example.workfolk.shared.component

import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.workfolk.R
import java.util.Locale

private fun TextView.dp(value: Int): Int {

    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        resources.displayMetrics
    ).toInt()
}

fun TextView.setStatusBadge(status: String?) {

    val normalizedStatus =
        status?.uppercase(Locale.ROOT)

    val badge = when (normalizedStatus) {

        "OPEN" -> Triple(
            "Terbuka",
            R.color.wf_success,
            R.color.wf_success_bg
        )

        "PENDING" -> Triple(
            "Menunggu",
            R.color.wf_warning,
            R.color.wf_warning_bg
        )

        "IN_PROGRESS" -> Triple(
            "Dikerjakan",
            R.color.wf_info,
            R.color.wf_info_bg
        )

        "DELIVERED" -> Triple(
            "Hasil Dikirim",
            R.color.wf_info,
            R.color.wf_info_bg
        )

        "COMPLETED" -> Triple(
            "Selesai",
            R.color.wf_success,
            R.color.wf_success_bg
        )

        "CANCELLED" -> Triple(
            "Dibatalkan",
            R.color.wf_error,
            R.color.wf_error_bg
        )

        "ACCEPTED" -> Triple(
            "Diterima",
            R.color.wf_success,
            R.color.wf_success_bg
        )

        "REJECTED" -> Triple(
            "Ditolak",
            R.color.wf_error,
            R.color.wf_error_bg
        )

        "WITHDRAWN" -> Triple(
            "Ditarik",
            R.color.wf_text_secondary,
            R.color.wf_surface_variant
        )

        else -> Triple(
            status ?: "-",
            R.color.wf_text_secondary,
            R.color.wf_surface_variant
        )
    }

    text = badge.first

    setTextColor(
        ContextCompat.getColor(
            context,
            badge.second
        )
    )

    background = GradientDrawable().apply {

        shape = GradientDrawable.RECTANGLE

        cornerRadius = dp(20).toFloat()

        setColor(
            ContextCompat.getColor(
                context,
                badge.third
            )
        )
    }

    setPadding(
        dp(12),
        dp(6),
        dp(12),
        dp(6)
    )

    setTextSize(
        TypedValue.COMPLEX_UNIT_SP,
        12f
    )
}