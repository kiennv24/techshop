package com.example.ui.features.userprofile

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.dto.request.UpdateProfileRequest
import com.example.data.dto.response.UserResponse
import com.example.data.repository.ProfileRepository
import com.example.untils.TokenManager
import kotlinx.coroutines.launch

class UserViewModel(
    application: Application,
    private val profileRepository: ProfileRepository
) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val tokenManager = TokenManager(context)

    var name = mutableStateOf("")
    var email = mutableStateOf("")
    var phone = mutableStateOf("")
    var address = mutableStateOf("")
    var avatar = mutableStateOf("")

    var isLoading = mutableStateOf(false)
    var isSaving = mutableStateOf(false)
    var errorMessage = mutableStateOf<String?>(null)
    var saveSuccessMsg = mutableStateOf<String?>(null)

    var currentUserName = mutableStateOf("Khách")
    var userProfile = mutableStateOf<UserResponse?>(null)
        private set

    fun loadUserProfile() {
        val userId = tokenManager.getUserId()
        if (userId <= 0) {
            currentUserName.value = "Khách"
            userProfile.value = null
            return
        }

        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                val response = profileRepository.getUserProfile(userId)
                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    if (apiResponse.success && apiResponse.data != null) {
                        val user = apiResponse.data
                        name.value = user.name
                        email.value = user.email
                        phone.value = user.phone ?: ""
                        address.value = user.address ?: ""
                        avatar.value = user.avatar ?: ""
                        currentUserName.value = user.name
                        userProfile.value = user
                    } else {
                        errorMessage.value = apiResponse.message ?: "Không thể tải thông tin tài khoản"
                    }
                } else {
                    errorMessage.value = "Không thể kết nối đến máy chủ hệ thống"
                }
            } catch (e: Exception) {
                errorMessage.value = e.localizedMessage ?: "Lỗi kết nối mạng cục bộ"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun updateUserProfile(onSuccess: () -> Unit) {
        val userId = tokenManager.getUserId()
        if (userId <= 0) {
            errorMessage.value = "Vui lòng đăng nhập để thực hiện"
            return
        }
        if (name.value.isBlank()) {
            errorMessage.value = "Họ và tên không được để trống"
            return
        }

        val updateRequest = UpdateProfileRequest(
            name = name.value.trim(),
            phone = phone.value.trim(),
            address = address.value.trim(),
            avatar = avatar.value.trim(),
            currentPassword = null,
            newPassword = null
        )

        viewModelScope.launch {
            isSaving.value = true
            errorMessage.value = null
            saveSuccessMsg.value = null
            try {
                val response = profileRepository.updateProfile(userId, updateRequest)
                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    if (apiResponse.success) {
                        saveSuccessMsg.value = apiResponse.message ?: "Cập nhật thông tin thành công!"
                        currentUserName.value = name.value.trim()
                        userProfile.value = userProfile.value?.copy(
                            name = name.value.trim(),
                            phone = phone.value.trim(),
                            address = address.value.trim(),
                            avatar = avatar.value.trim()
                        )
                        onSuccess()
                    } else {
                        errorMessage.value = apiResponse.message ?: "Cập nhật thất bại"
                    }
                } else {
                    errorMessage.value = "Lỗi phản hồi mạng khi lưu dữ liệu!"
                }
            } catch (e: Exception) {
                errorMessage.value = e.localizedMessage ?: "Lỗi kết nối khi lưu dữ liệu"
            } finally {
                isSaving.value = false
            }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, onSuccess: () -> Unit) {
        val userId = tokenManager.getUserId()
        if (userId <= 0) {
            errorMessage.value = "Vui lòng đăng nhập để thực hiện"
            return
        }
        if (currentPassword.isBlank() || newPassword.length < 6) {
            errorMessage.value = "Mật khẩu mới phải có ít nhất 6 ký tự"
            return
        }

        val updateRequest = UpdateProfileRequest(
            name = name.value.trim().ifBlank { currentUserName.value },
            phone = phone.value.trim(),
            address = address.value.trim(),
            avatar = avatar.value.trim(),
            currentPassword = currentPassword,
            newPassword = newPassword
        )

        viewModelScope.launch {
            isSaving.value = true
            errorMessage.value = null
            try {
                val response = profileRepository.updateProfile(userId, updateRequest)
                if (response.isSuccessful && response.body()?.success == true) {
                    saveSuccessMsg.value = "Đổi mật khẩu thành công!"
                    onSuccess()
                } else {
                    errorMessage.value = response.body()?.message ?: "Mật khẩu hiện tại không đúng"
                }
            } catch (e: Exception) {
                errorMessage.value = e.localizedMessage ?: "Không thể đổi mật khẩu"
            } finally {
                isSaving.value = false
            }
        }
    }
}
