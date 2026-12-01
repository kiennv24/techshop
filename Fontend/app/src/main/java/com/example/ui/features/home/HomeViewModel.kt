package com.example.ui.features.home

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.dto.response.ProductResponse
import com.example.data.remote.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val apiService = RetrofitClient.getApiService(application)

    private val _productsList = mutableStateOf<List<ProductResponse>>(emptyList())
    val productsList: State<List<ProductResponse>> = _productsList

    private val _flashSaleList = mutableStateOf<List<ProductResponse>>(emptyList())
    val flashSaleList: State<List<ProductResponse>> = _flashSaleList

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    private val _selectedSort = mutableStateOf("popular")
    val selectedSort: State<String> = _selectedSort

    private val _discountedOnly = mutableStateOf(false)
    val discountedOnly: State<Boolean> = _discountedOnly

    private var currentCategoryId: Long = 0L
    private var currentKeyword: String = ""
    private var loaded = false
    private var fetchJob: Job? = null
    private var searchDebounceJob: Job? = null

    fun fetchProductsIfNeeded() {
        if (loaded) return
        loaded = true
        fetchProducts(categoryId = 0L)
        fetchFlashSale()
    }

    fun refreshAll() {
        fetchProducts(categoryId = currentCategoryId, keyword = currentKeyword, sort = _selectedSort.value)
        fetchFlashSale()
    }

    fun fetchFlashSale() {
        viewModelScope.launch {
            try {
                val response = apiService.getProducts(
                    page = 0,
                    size = 12,
                    discountedOnly = true,
                    sort = "discount"
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    _flashSaleList.value = response.body()?.data?.content ?: emptyList()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun selectSort(sort: String) {
        if (_selectedSort.value == sort) return
        _selectedSort.value = sort
        fetchProducts(categoryId = currentCategoryId, keyword = currentKeyword, sort = sort)
    }

    fun toggleDiscountedOnly(onlyDiscounted: Boolean) {
        _discountedOnly.value = onlyDiscounted
        fetchProducts(categoryId = currentCategoryId, keyword = currentKeyword, sort = _selectedSort.value)
    }

    fun fetchProducts(
        categoryId: Long = currentCategoryId,
        keyword: String = currentKeyword,
        sort: String = _selectedSort.value
    ) {
        currentCategoryId = categoryId
        currentKeyword = keyword
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val response = apiService.getProducts(
                    page = 0,
                    size = 60,
                    categoryId = if (categoryId > 0L) categoryId else null,
                    keyword = keyword.trim().ifBlank { null },
                    discountedOnly = _discountedOnly.value,
                    sort = sort
                )

                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    if (apiResponse.success) {
                        _productsList.value = apiResponse.data?.content ?: emptyList()
                    } else {
                        _errorMessage.value = apiResponse.message ?: "Không thể tải danh sách sản phẩm"
                    }
                } else {
                    _errorMessage.value = "Không thể kết nối đến máy chủ hệ thống"
                }
            } catch (e: Exception) {
                if (e !is kotlinx.coroutines.CancellationException) {
                    _errorMessage.value = e.localizedMessage ?: "Lỗi kết nối mạng cục bộ"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun searchProducts(keyword: String) {
        currentKeyword = keyword
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(300L)
            fetchProducts(categoryId = currentCategoryId, keyword = keyword, sort = _selectedSort.value)
        }
    }
}
