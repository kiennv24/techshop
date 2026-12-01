package com.example.ui.features.cart

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.dto.response.CartItemResponse
import com.example.data.dto.response.OrderItemResponse
import com.example.data.repository.CartRepository
import com.example.untils.TokenManager
import kotlinx.coroutines.launch

class CartViewModel(
    application: Application,
    private val repository: CartRepository
) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val tokenManager = TokenManager(context)

    var cartItems = mutableStateOf<List<CartItemResponse>>(emptyList())
        private set
    var selectedProductIds = mutableStateOf<Set<Long>>(emptySet())
        private set
    var isLoading = mutableStateOf(false)
        private set
    var errorMessage = mutableStateOf<String?>(null)
        private set

    var buyNowItem = mutableStateOf<CartItemResponse?>(null)
        private set

    private var hasInitializedSelection = false

    fun loadCart() {
        val userId = tokenManager.getUserId()
        if (userId <= 0) {
            cartItems.value = emptyList()
            selectedProductIds.value = emptySet()
            return
        }

        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                val response = repository.getCart(userId)
                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    if (apiResponse.success) {
                        val loaded = apiResponse.data ?: emptyList()
                        cartItems.value = loaded
                        val availableIds = loaded.map { it.productId }.toSet()
                        selectedProductIds.value = if (!hasInitializedSelection) {
                            hasInitializedSelection = true
                            availableIds
                        } else {
                            selectedProductIds.value.intersect(availableIds)
                        }
                    } else {
                        errorMessage.value = apiResponse.message ?: "Không thể tải giỏ hàng"
                    }
                } else {
                    errorMessage.value = "Lỗi kết nối Server mạng"
                }
            } catch (e: Exception) {
                errorMessage.value = e.localizedMessage ?: "Không thể tải giỏ hàng"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun toggleItemSelection(productId: Long, checked: Boolean) {
        selectedProductIds.value = if (checked) {
            selectedProductIds.value + productId
        } else {
            selectedProductIds.value - productId
        }
    }

    fun toggleSelectAll(selectAll: Boolean) {
        selectedProductIds.value = if (selectAll) {
            cartItems.value.map { it.productId }.toSet()
        } else {
            emptySet()
        }
    }

    fun getSelectedCartItems(): List<CartItemResponse> {
        val selected = selectedProductIds.value
        return cartItems.value.filter { selected.contains(it.productId) }
    }

    fun updateQuantity(productId: Long, quantity: Int) {
        val userId = tokenManager.getUserId()
        if (userId <= 0) {
            errorMessage.value = "Bạn cần đăng nhập để cập nhật giỏ hàng"
            return
        }

        val originalList = cartItems.value
        cartItems.value = originalList.map { item ->
            if (item.productId == productId) item.copy(quantity = quantity) else item
        }

        viewModelScope.launch {
            try {
                val response = repository.updateQuantity(userId, productId, quantity)
                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    if (!apiResponse.success) {
                        cartItems.value = originalList
                        errorMessage.value = apiResponse.message ?: "Không thể cập nhật số lượng"
                    }
                } else {
                    cartItems.value = originalList
                    errorMessage.value = "Lỗi kết nối mạng khi cập nhật"
                }
            } catch (e: Exception) {
                cartItems.value = originalList
                errorMessage.value = e.localizedMessage ?: "Không thể cập nhật số lượng"
            }
        }
    }

    fun removeItem(productId: Long) {
        val userId = tokenManager.getUserId()
        if (userId <= 0) {
            errorMessage.value = "Bạn cần đăng nhập để thao tác giỏ hàng"
            return
        }

        val originalList = cartItems.value
        cartItems.value = originalList.filter { it.productId != productId }
        selectedProductIds.value = selectedProductIds.value - productId

        viewModelScope.launch {
            try {
                val response = repository.deleteItem(userId, productId)
                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    if (!apiResponse.success) {
                        cartItems.value = originalList
                        errorMessage.value = apiResponse.message ?: "Không thể xóa sản phẩm"
                    }
                } else {
                    cartItems.value = originalList
                    errorMessage.value = "Lỗi kết nối mạng khi xóa sản phẩm"
                }
            } catch (e: Exception) {
                cartItems.value = originalList
                errorMessage.value = e.localizedMessage ?: "Không thể xóa sản phẩm"
            }
        }
    }

    fun addToCart(productId: Long, quantity: Int) {
        val userId = tokenManager.getUserId()
        if (userId <= 0) {
            errorMessage.value = "Vui lòng đăng nhập để thêm vào giỏ hàng"
            return
        }

        viewModelScope.launch {
            try {
                val requestBody = mapOf(
                    "productId" to productId,
                    "quantity" to quantity
                )
                val response = repository.addToCart(userId, requestBody)
                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    if (apiResponse.success) {
                        selectedProductIds.value = selectedProductIds.value + productId
                        loadCart()
                    } else {
                        errorMessage.value = apiResponse.message ?: "Không thể thêm vào giỏ hàng"
                    }
                } else {
                    errorMessage.value = "Server từ chối yêu cầu (Lỗi: ${response.code()})"
                }
            } catch (e: Exception) {
                errorMessage.value = e.localizedMessage ?: "Lỗi kết nối mạng khi thêm giỏ hàng"
            }
        }
    }

    fun buyAgain(items: List<OrderItemResponse>, onComplete: () -> Unit) {
        val userId = tokenManager.getUserId()
        if (userId <= 0 || items.isEmpty()) return

        viewModelScope.launch {
            try {
                for (item in items) {
                    val body = mapOf("productId" to item.productId, "quantity" to item.quantity.coerceAtLeast(1))
                    repository.addToCart(userId, body)
                    selectedProductIds.value = selectedProductIds.value + item.productId
                }
                loadCart()
                onComplete()
            } catch (e: Exception) {
                errorMessage.value = e.localizedMessage ?: "Không thể mua lại đơn hàng"
            }
        }
    }

    fun setBuyNowItem(
        productId: Long,
        productName: String?,
        productImage: String?,
        price: Double?,
        discount: Int? = 0,
        stock: Int? = 100,
        shopName: String? = null,
        quantity: Int = 1
    ) {
        buyNowItem.value = CartItemResponse(
            id = 0L,
            productId = productId,
            productName = productName ?: "",
            productImage = productImage ?: "",
            price = price ?: 0.0,
            quantity = quantity,
            discount = discount ?: 0,
            stock = stock ?: 100,
            shopName = shopName
        )
    }

    fun clearBuyNowItem() {
        buyNowItem.value = null
    }

    fun resetSessionState() {
        cartItems.value = emptyList()
        selectedProductIds.value = emptySet()
        buyNowItem.value = null
        hasInitializedSelection = false
    }
}
