package com.example.data.dto.response

import com.google.gson.annotations.SerializedName

data class OrderResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("totalPrice") val totalPrice: Double,
    @SerializedName("shippingFee") val shippingFee: Double? = 0.0,
    @SerializedName("discountAmount") val discountAmount: Double? = 0.0,
    @SerializedName("voucherCode") val voucherCode: String? = null,
    @SerializedName("note") val note: String? = null,
    @SerializedName("phoneNumber") val phoneNumber: String? = null,
    @SerializedName("status") val status: String?,
    @SerializedName("shippingAddress") val shippingAddress: String?,
    @SerializedName("paymentMethod") val paymentMethod: String?,
    @SerializedName("paymentStatus") val paymentStatus: String? = "UNPAID",
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("vietQrUrl") val vietQrUrl: String? = null,
    @SerializedName("bankId") val bankId: String? = null,
    @SerializedName("bankAccountNo") val bankAccountNo: String? = null,
    @SerializedName("bankAccountName") val bankAccountName: String? = null,
    @SerializedName("transferContent") val transferContent: String? = null,
    @SerializedName("items") val items: List<OrderItemResponse>?
)
data class OrderItemResponse(
    @SerializedName("productId") val productId: Long,
    @SerializedName("productName") val productName: String?,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("price") val price: Double,
    @SerializedName("productImage") val productImage: String?
)