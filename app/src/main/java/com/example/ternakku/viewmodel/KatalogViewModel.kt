package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.model.Hewan
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.repository.ApiResult
import com.example.ternakku.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class KatalogUiState(
    val isLoading: Boolean = false,
    val listHewan: List<Hewan> = emptyList(),
    val filteredHewan: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val actionSuccessMessage: String? = null,
    val errorMessage: String? = null,
    val isUnauthorized: Boolean = false
)

class KatalogViewModel(private val repository: TernakRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(KatalogUiState())
    val uiState: StateFlow<KatalogUiState> = _uiState.asStateFlow()

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = repository.getAllHewan()) {
                is ApiResult.Success -> {
                    val query = _uiState.value.searchQuery
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        listHewan = result.data,
                        filteredHewan = filterList(result.data, query),
                        isUnauthorized = false
                    )
                }
                is ApiResult.Error -> {
                    val unauthorized = result.code == 401 || result.code == 403
                    if (unauthorized) repository.logout()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        isUnauthorized = unauthorized
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        val currentList = _uiState.value.listHewan
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            filteredHewan = filterList(currentList, query)
        )
    }

    private fun filterList(list: List<Hewan>, query: String): List<Hewan> {
        if (query.isBlank()) return list
        val keyword = query.trim().lowercase()
        return list.filter { hewan ->
            hewan.nama.lowercase().contains(keyword) ||
                    hewan.jenis.lowercase().contains(keyword) ||
                    hewan.status.lowercase().contains(keyword)
        }
    }

    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                selectedHewan = null,
                errorMessage = null
            )
            when (val result = repository.getHewanById(id)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedHewan = result.data
                    )
                }
                is ApiResult.Error -> {
                    val unauthorized = result.code == 401 || result.code == 403
                    if (unauthorized) repository.logout()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        isUnauthorized = unauthorized
                    )
                }
            }
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        harga: Int,
        status: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = tanggalLahir?.takeIf { it.isNotBlank() },
                harga = harga,
                status = status
            )
            when (val result = repository.createHewan(request)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        actionSuccessMessage = result.data
                    )
                }
                is ApiResult.Error -> {
                    val unauthorized = result.code == 401 || result.code == 403
                    if (unauthorized) repository.logout()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        isUnauthorized = unauthorized
                    )
                }
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        harga: Int,
        status: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = tanggalLahir?.takeIf { it.isNotBlank() },
                harga = harga,
                status = status
            )
            when (val result = repository.updateHewan(id, request)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        actionSuccessMessage = result.data
                    )
                }
                is ApiResult.Error -> {
                    val unauthorized = result.code == 401 || result.code == 403
                    if (unauthorized) repository.logout()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        isUnauthorized = unauthorized
                    )
                }
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = repository.deleteHewan(id)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        actionSuccessMessage = result.data
                    )
                }
                is ApiResult.Error -> {
                    val unauthorized = result.code == 401 || result.code == 403
                    if (unauthorized) repository.logout()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        isUnauthorized = unauthorized
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            actionSuccessMessage = null,
            errorMessage = null
        )
    }

    companion object {
        fun provideFactory(repository: TernakRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return KatalogViewModel(repository) as T
                }
            }
    }
}