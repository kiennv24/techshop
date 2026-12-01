package com.example.data.dto.response

import com.google.gson.annotations.SerializedName
import kotlin.math.min
import kotlin.math.roundToLong

data class VoucherResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("code") val code: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("discountType") val discountType: String,
    @SerializedName("discountValue") val discountValue: Double,
    @SerializedName("maxDiscountAmount") val maxDiscountAmount: Double?,
    @SerializedName("minOrderValue") val minOrderValue: Double
) {
    fun calculateDiscount(subtotal: Double): Double {
        if (subtotal < minOrderValue) return 0.0
        return when (discountType.uppercase()) {
            "FIXED" -> discountValue
            "PERCENT" -> {
                val pct = (subtotal * discountValue / 100.0).roundToLong().toDouble()
                if (maxDiscountAmount != null) min(pct, maxDiscountAmount) else pct
            }
            "FREESHIP" -> discountValue
            else -> 0.0
        }
    }
}
