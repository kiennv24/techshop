package com.example.untils

import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.Response

object ApiErrorParser {
    private val gson = Gson()

    fun parseError(response: Response<*>, fallback: String): String {
        val raw = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        return extractMessage(raw) ?: fallback
    }

    fun extractMessage(rawBody: String?): String? {
        if (rawBody.isNullOrBlank()) return null
        val msg = try {
            val json = gson.fromJson(rawBody, JsonObject::class.java)
            if (json != null && json.has("message") && !json.get("message").isJsonNull) {
                json.get("message").asString.takeIf { it.isNotBlank() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } ?: return null

        val lower = msg.lowercase()
        return when {
            lower.contains("duplicate entry") || lower.contains("uk_") ->
                "Email hoặc số điện thoại này đã được đăng ký"
            lower.contains("could not execute") || lower.contains("sql") || lower.contains("jdbc") || lower.contains("hibernate") ->
                "Không thể xử lý dữ liệu, vui lòng kiểm tra lại thông tin"
            else -> msg
        }
    }
}
