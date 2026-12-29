package com.example.workfolk.core.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {

    private val locale = Locale("id", "ID")

    fun toRupiah(amount: Number?): String {

        if (amount == null) return "-"

        val formatter = NumberFormat.getNumberInstance(locale)

        formatter.maximumFractionDigits = 0

        return "Rp${formatter.format(amount)}"
    }

    fun formatRange(
        min: Number?,
        max: Number?
    ): String {

        if (min == null || max == null) return "-"

        return "${toRupiah(min)} - ${toRupiah(max)}"
    }

    fun formatNumber(amount: Number?): String {

        if (amount == null) return "-"

        val formatter = NumberFormat.getNumberInstance(locale)

        formatter.maximumFractionDigits = 0

        return formatter.format(amount)
    }
}