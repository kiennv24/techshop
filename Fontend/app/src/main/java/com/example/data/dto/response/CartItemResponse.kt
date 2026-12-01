package com.example.data.dto.response

import com.google.gson.annotations.SerializedName
import kotlin.math.roundToLong

data class CartItemResponse(
    @SerializedName("id")
    val id: Long,

    @SerializedName("productId")
    val productId: Long,

    @SerializedName("productName")
    val productName: String,

    @SerializedName("productImage")
    val productImage: String?,

    @SerializedName("price")
    val price: Double,

    @SerializedName("quantity")
    val quantity: Int,

    @SerializedName("discount")
    val discount: Int? = 0,

    @SerializedName("stock")
    val stock: Int? = 100,

    @SerializedName("shopName")
    val shopName: String? = null
) {
    fun hasDiscount(): Boolean = (discount ?: 0) > 0

    fun effectivePrice(): Double {
        val disc = (discount ?: 0).coerceIn(0, 99)
        return if (disc > 0) {
            (price * (100 - disc) / 100.0).roundToLong().toDouble()
        } else {
            price
        }
    }
}