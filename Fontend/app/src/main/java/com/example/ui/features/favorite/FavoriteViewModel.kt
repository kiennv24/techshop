package com.example.ui.features.favorite

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.dto.response.ProductResponse
import com.example.data.repository.FavoriteRepository
import com.example.untils.TokenManager
import kotlinx.coroutines.launch

class FavoriteViewModel(
    application: Application,
    private val repository: FavoriteRepository
) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application.applicationContext)

    var favoriteProducts = mutableStateOf<List<ProductResponse>>(emptyList())
        private set

    var favoriteIds = mutableStateOf<Set<Long>>(emptySet())
        private set

    var isLoading = mutableStateOf(false)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun loadFavoriteIds() {
        val userId = tokenManager.getUserId()
        if (userId <= 0) {
            favoriteIds.value = emptySet()
            return
        }
        viewModelScope.launch {
            try {
                val res = repository.getUserFavoriteIds(userId)
                if (res.isSuccessful && res.body()?.success == true) {
                    favoriteIds.value = res.body()?.data?.toSet() ?: emptySet()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun loadFavorites() {
        val userId = tokenManager.getUserId()
        if (userId <= 0) {
            errorMessage.value = "Vui lòng đăng nhập để xem sản phẩm yêu thích"
            return
        }
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                val res = repository.getUserFavorites(userId)
                if (res.isSuccessful && res.body()?.success == true) {
                    val list = res.body()?.data ?: emptyList()
                    favoriteProducts.value = list
                    favoriteIds.value = list.map { it.id }.toSet()
                } else {
                    errorMessage.value = res.body()?.message ?: "Không thể tải danh sách yêu thích"
                }
            } catch (e: Exception) {
                errorMessage.value = e.localizedMessage ?: "Lỗi kết nối mạng"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun toggleFavorite(productId: Long, onResult: ((Boolean) -> Unit)? = null) {
        val userId = tokenManager.getUserId()
        if (userId <= 0) return

        val wasFav = favoriteIds.value.contains(productId)
        favoriteIds.value = if (wasFav) favoriteIds.value - productId else favoriteIds.value + productId
        if (wasFav) {
            favoriteProducts.value = favoriteProducts.value.filter { it.id != productId }
        }

        viewModelScope.launch {
            try {
                val res = repository.toggleFavorite(userId, productId)
                if (res.isSuccessful && res.body()?.success == true) {
                    val isNowFav = res.body()?.data ?: !wasFav
                    favoriteIds.value = if (isNowFav) favoriteIds.value + productId else favoriteIds.value - productId
                    onResult?.invoke(isNowFav)
                } else {
                    favoriteIds.value = if (wasFav) favoriteIds.value + productId else favoriteIds.value - productId
                }
            } catch (_: Exception) {
                favoriteIds.value = if (wasFav) favoriteIds.value + productId else favoriteIds.value - productId
            }
        }
    }
}

class FavoriteViewModelFactory(
    private val application: Application,
    private val repository: FavoriteRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FavoriteViewModel::class.java)) {
            return FavoriteViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
