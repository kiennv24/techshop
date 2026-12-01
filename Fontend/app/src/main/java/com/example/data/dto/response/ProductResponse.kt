package com.example.data.dto.response

import com.google.gson.annotations.SerializedName
import kotlin.math.roundToLong

data class ProductResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("price") val price: Double?,
    @SerializedName("discount") val discount: Int? = 0,
    @SerializedName("stock") val stock: Int? = 100,
    @SerializedName("image") val image: String?,
    @SerializedName("shopName") val shopName: String? = null,
    @SerializedName("eta") val eta: String? = null,
    @SerializedName("rating") val rating: Double?,
    @SerializedName("reviewCount") val reviewCount: Long? = 0,
    @SerializedName("sold") val sold: Int?,
    @SerializedName("category") val category: CategoryResponse?
) {
    fun hasDiscount(): Boolean = (discount ?: 0) > 0

    fun effectivePrice(): Double {
        val base = price ?: 0.0
        val disc = (discount ?: 0).coerceIn(0, 99)
        return if (disc > 0) {
            (base * (100 - disc) / 100.0).roundToLong().toDouble()
        } else {
            base
        }
    }
}