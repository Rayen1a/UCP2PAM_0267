package com.example.ternakku.repository

import com.example.ternakku.local.TokenManager
import com.example.ternakku.model.*
import com.example.ternakku.network.ApiService
import org.json.JSONObject
import retrofit2.Response

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

class TernakRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    private fun <T> parseError(response: Response<T>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            if (!errorBody.isNullOrEmpty()) {
                JSONObject(errorBody).optString("message", "Terjadi kesalahan (${response.code()})")
            } else {
                "Terjadi kesalahan (${response.code()})"
            }
        } catch (e: Exception) {
            "Terjadi kesalahan jaringan (${response.code()})"
        }
    }

    suspend fun register(username: String, email: String, password: String): ApiResult<String> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            if (response.isSuccessful) {
                ApiResult.Success(response.body()?.message ?: "Registrasi berhasil")
            } else {
                ApiResult.Error(parseError(response), response.code())
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun login(email: String, password: String): ApiResult<String> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val body = response.body()
                val token = body?.token
                if (!token.isNullOrBlank()) {
                    tokenManager.saveToken(token)
                    ApiResult.Success(body.message)
                } else {
                    ApiResult.Error("Token autentikasi tidak ditemukan dari server")
                }
            } else {
                ApiResult.Error(parseError(response), response.code())
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun logout() {
        tokenManager.clearToken()
    }

    suspend fun getAllHewan(): ApiResult<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful) {
                ApiResult.Success(response.body()?.data ?: emptyList())
            } else {
                ApiResult.Error(parseError(response), response.code())
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal memuat data: ${e.localizedMessage}")
        }
    }

    suspend fun getHewanById(id: Int): ApiResult<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                ApiResult.Success(data)
            } else {
                ApiResult.Error(parseError(response), response.code())
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal memuat detail: ${e.localizedMessage}")
        }
    }

    suspend fun createHewan(request: HewanRequest): ApiResult<String> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful) {
                ApiResult.Success(response.body()?.message ?: "Data berhasil ditambahkan")
            } else {
                ApiResult.Error(parseError(response), response.code())
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal menambah data: ${e.localizedMessage}")
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<String> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful) {
                ApiResult.Success(response.body()?.message ?: "Update berhasil")
            } else {
                ApiResult.Error(parseError(response), response.code())
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal memperbarui data: ${e.localizedMessage}")
        }
    }

    suspend fun deleteHewan(id: Int): ApiResult<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful) {
                ApiResult.Success(response.body()?.message ?: "Data berhasil dihapus")
            } else {
                ApiResult.Error(parseError(response), response.code())
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal menghapus data: ${e.localizedMessage}")
        }
    }
}