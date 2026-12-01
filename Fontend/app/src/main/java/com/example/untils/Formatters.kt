package com.example.untils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object Formatters {
    private val vndFormat = DecimalFormat("#,###", DecimalFormatSymbols(Locale.forLanguageTag("vi-VN")))

    fun formatCurrency(amount: Double?): String {
        val value = (amount ?: 0.0).coerceAtLeast(0.0)
        return "${vndFormat.format(value.toLong())}đ"
    }

    fun formatSold(sold: Int?): String {
        val count = sold ?: 0
        return if (count >= 1000) {
            String.format(Locale.US, "%.1fk", count / 1000.0)
        } else {
            count.toString()
        }
    }

    fun formatDateTime(iso: String?): String {
        if (iso.isNullOrBlank()) return "Vừa xong"
        return try {
            val clean = iso.replace("T", " ").substringBefore(".")
            val parts = clean.split(" ")
            val dateParts = parts[0].split("-")
            if (dateParts.size == 3) {
                val timePart = if (parts.size > 1) parts[1].take(5) else ""
                "${dateParts[2]}/${dateParts[1]}/${dateParts[0]} $timePart".trim()
            } else {
                clean
            }
        } catch (_: Exception) {
            iso
        }
    }
}
