package com.example.data.repository

import com.example.data.dto.response.ApiResponse
import com.example.data.dto.response.ProductResponse
import com.example.data.remote.ApiService
import retrofit2.Response

class FavoriteRepository(private val apiService: ApiService) {
    suspend fun getUserFavorites(userId: Long): Response<ApiResponse<List<ProductResponse>>> {
        return apiService.getUserFavorites(userId)
    }

    suspend fun getUserFavoriteIds(userId: Long): Response<ApiResponse<List<Long>>> {
        return apiService.getUserFavoriteIds(userId)
    }

    suspend fun toggleFavorite(userId: Long, productId: Long): Response<ApiResponse<Boolean>> {
        return apiService.toggleFavorite(userId, productId)
    }
}
