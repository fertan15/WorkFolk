package com.example.workfolk.core.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {

    private val locale = Locale("id", "ID")

    private fun parseDate(value: String?): Date? {

        if (value.isNullOrBlank()) return null

        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )

        for (pattern in patterns) {

            try {

                val parser = SimpleDateFormat(
                    pattern,
                    Locale.US
                )

                parser.timeZone = TimeZone.getTimeZone("UTC")
                parser.isLenient = false

                val date = parser.parse(value)

                if (date != null) return date

            } catch (e: java.text.ParseException) {
                continue
            }
        }

        return null
    }

    fun formatDate(value: String?): String {

        val date = parseDate(value) ?: return "-"

        val formatter = SimpleDateFormat(
            "dd MMMM yyyy",
            locale
        )

        return formatter.format(date)
    }

    fun formatDateTime(value: String?): String {

        val date = parseDate(value) ?: return "-"

        val formatter = SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            locale
        )

        return formatter.format(date)
    }

    fun formatTime(value: String?): String {

        val date = parseDate(value) ?: return "-"

        val formatter = SimpleDateFormat(
            "HH:mm",
            locale
        )

        return formatter.format(date)
    }

    fun formatTimestamp(timestamp: Long): String {

        val formatter = SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            locale
        )

        return formatter.format(Date(timestamp))
    }

    fun formatDuration(days: Int): String {
        return "$days hari"
    }
}