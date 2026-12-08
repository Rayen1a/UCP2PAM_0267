package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repository.ApiResult
import com.example.ternakku.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
)

class AuthViewModel(private val repository: TernakRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = repository.login(email.trim(), password)) {
                is ApiResult.Success -> {
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        isSuccess = true,
                        message = result.data
                    )
                }
                is ApiResult.Error -> {
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Semua kolom wajib diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = repository.register(username.trim(), email.trim(), password)) {
                is ApiResult.Success -> {
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        isSuccess = true,
                        message = result.data
                    )
                }
                is ApiResult.Error -> {
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            resetState()
            onLoggedOut()
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }

    companion object {
        fun provideFactory(repository: TernakRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(repository) as T
                }
            }
    }
}