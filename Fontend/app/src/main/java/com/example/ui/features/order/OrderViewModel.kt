package com.example.ui.features.order

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.dto.response.OrderResponse
import com.example.data.repository.OrderRepository
import com.example.untils.ApiErrorParser
import com.example.untils.TokenManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class OrderViewModel(
    application: Application,
    private val orderRepository: OrderRepository
) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val tokenManager = TokenManager(context)

    var orderList = mutableStateOf<List<OrderResponse>>(emptyList())
    var isLoading = mutableStateOf(false)
    var errorMsg = mutableStateOf<String?>(null)

    var orderDetail = mutableStateOf<OrderResponse?>(null)
        private set

    private var fetchJob: Job? = null

    /**
     * 4 tab trạng thái chuẩn:
     * 0 -> pending (Chờ xác nhận)
     * 1 -> shipping (Đang giao)
     * 2 -> delivered (Đã giao)
     * 3 -> cancelled (Đã hủy)
     * -1 -> all (Tất cả - dùng cho Lịch sử đơn hàng)
     */
    fun fetchOrders(tabIndex: Int) {
        val userId = tokenManager.getUserId()
        if (userId <= 0) {
            errorMsg.value = "Bạn cần đăng nhập để xem đơn hàng"
            return
        }

        val status = when (tabIndex) {
            0 -> "pending"
            1 -> "shipping"
            2 -> "delivered"
            3 -> "cancelled"
            else -> "all"
        }

        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            isLoading.value = true
            errorMsg.value = null
            try {
                val response = orderRepository.getUserOrders(userId, status)
                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    if (apiResponse.success) {
                        orderList.value = apiResponse.data ?: emptyList()
                    } else {
                        errorMsg.value = apiResponse.message ?: "Không thể tải danh sách đơn hàng"
                    }
                } else {
                    errorMsg.value = "Không thể kết nối đến máy chủ"
                }
            } catch (e: Exception) {
                if (e !is kotlinx.coroutines.CancellationException) {
                    errorMsg.value = e.localizedMessage ?: "Lỗi kết nối hệ thống"
                    orderList.value = emptyList()
                }
            } finally {
                isLoading.value = false
            }
        }
    }

    fun cancelOrder(orderId: Long, currentTabIndex: Int? = null, onComplete: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            isLoading.value = true
            errorMsg.value = null
            try {
                val response = orderRepository.updateOrderStatus(orderId, "cancelled")
                if (response.isSuccessful && response.body()?.success == true) {
                    isLoading.value = false
                    loadOrderDetail(orderId)
                    currentTabIndex?.let { fetchOrders(it) }
                    onComplete?.invoke(true)
                } else {
                    isLoading.value = false
                    errorMsg.value = response.body()?.message
                        ?: ApiErrorParser.parseError(response, "Không thể hủy đơn hàng vào lúc này")
                    onComplete?.invoke(false)
                }
            } catch (e: Exception) {
                isLoading.value = false
                errorMsg.value = "Lỗi kết nối: ${e.localizedMessage}"
                onComplete?.invoke(false)
            }
        }
    }

    fun confirmTransfer(orderId: Long, onComplete: ((Boolean, String?) -> Unit)? = null) {
        viewModelScope.launch {
            isLoading.value = true
            errorMsg.value = null
            try {
                val response = orderRepository.confirmTransfer(orderId)
                if (response.isSuccessful && response.body()?.success == true) {
                    isLoading.value = false
                    loadOrderDetail(orderId)
                    onComplete?.invoke(true, response.body()?.message)
                } else {
                    isLoading.value = false
                    val msg = response.body()?.message
                        ?: ApiErrorParser.parseError(response, "Không thể gửi xác nhận chuyển khoản")
                    errorMsg.value = msg
                    onComplete?.invoke(false, msg)
                }
            } catch (e: Exception) {
                isLoading.value = false
                val msg = "Lỗi kết nối: ${e.localizedMessage}"
                errorMsg.value = msg
                onComplete?.invoke(false, msg)
            }
        }
    }

    fun loadOrderDetail(orderId: Long) {
        viewModelScope.launch {
            isLoading.value = true
            errorMsg.value = null
            try {
                val response = orderRepository.getOrderById(orderId)
                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    if (apiResponse.success) {
                        orderDetail.value = apiResponse.data
                    } else {
                        errorMsg.value = apiResponse.message ?: "Không thể tải chi tiết đơn hàng"
                    }
                } else {
                    errorMsg.value = "Lỗi kết nối đến máy chủ"
                }
            } catch (e: Exception) {
                errorMsg.value = e.localizedMessage ?: "Sự cố kết nối mạng"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun clearOrderDetail() {
        orderDetail.value = null
    }

    fun clearOrdersBeforeTabChange() {
        orderList.value = emptyList()
    }
}
