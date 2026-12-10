// [MVVM-VIEWMODEL] Manages Livestock catalog list, real-time search/status/jenis filtering, delete, and logout.
// KEYWORDS: mvvm, viewmodel, stateflow, hewan, list, filter, search, delete, logout, coroutine
package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AppResult
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.domain.model.Hewan
import com.example.ternakku.domain.model.HewanStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StatusFilter(val label: String) {
    ALL("Semua"),
    TERSEDIA("Tersedia"),
    TERJUAL("Terjual")
}

// Holds raw list from API plus derived counts and client-side filteredItems.
data class HewanListUiState(
    val username: String = "",
    val allItems: List<Hewan> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val isNetworkError: Boolean = false,
    val actionMessage: String? = null,
    val pendingDeleteItem: Hewan? = null,
    val isDeleting: Boolean = false,
    val searchQuery: String = "",
    val selectedStatus: StatusFilter = StatusFilter.ALL,
    val selectedJenis: String? = null
) {
    val totalCount: Int get() = allItems.size
    val availableCount: Int get() = allItems.count { it.status == HewanStatus.TERSEDIA }
    val soldCount: Int get() = allItems.count { it.status == HewanStatus.TERJUAL }

    val availableJenisOptions: List<String>
        get() = allItems
            .map { it.jenis.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedStatus != StatusFilter.ALL ||
            !selectedJenis.isNullOrBlank()

    // Computes filtered list in memory whenever search query, status chip, or jenis chip changes.
    val filteredItems: List<Hewan>
        get() {
            val query = searchQuery.trim().lowercase()
            return allItems.filter { item ->
                val matchesQuery = query.isEmpty() ||
                    item.nama.lowercase().contains(query) ||
                    item.jenis.lowercase().contains(query)
                val matchesStatus = when (selectedStatus) {
                    StatusFilter.ALL -> true
                    StatusFilter.TERSEDIA -> item.status == HewanStatus.TERSEDIA
                    StatusFilter.TERJUAL -> item.status == HewanStatus.TERJUAL
                }
                val matchesJenis = selectedJenis.isNullOrBlank() ||
                    item.jenis.equals(selectedJenis, ignoreCase = true)
                matchesQuery && matchesStatus && matchesJenis
            }
        }
}

class HewanListViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HewanListUiState(username = authRepository.sessionFlow.value?.user?.username.orEmpty())
    )
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    init {
        loadHewan()
    }

    fun loadHewan(isRefresh: Boolean = false) {
        viewModelScope.launch {
            val username = authRepository.sessionFlow.value?.user?.username.orEmpty()
            _uiState.update { state ->
                state.copy(
                    username = username,
                    isLoading = !isRefresh && state.allItems.isEmpty(),
                    isRefreshing = isRefresh,
                    errorMessage = if (isRefresh) state.errorMessage else null
                )
            }

            when (val result = hewanRepository.getAllHewan()) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        val items = result.data
                        val validJenis = state.selectedJenis?.takeIf { selected ->
                            items.any { it.jenis.equals(selected, ignoreCase = true) }
                        }
                        state.copy(
                            allItems = items,
                            selectedJenis = validJenis,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null,
                            isNetworkError = false
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = result.message,
                            isNetworkError = result.isNetworkError
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onStatusFilterChange(status: StatusFilter) {
        _uiState.update { it.copy(selectedStatus = status) }
    }

    fun onJenisFilterChange(jenis: String?) {
        _uiState.update { current ->
            val next = if (current.selectedJenis.equals(jenis, ignoreCase = true)) null else jenis
            current.copy(selectedJenis = next)
        }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedStatus = StatusFilter.ALL,
                selectedJenis = null
            )
        }
    }

    fun requestDelete(hewan: Hewan) {
        _uiState.update { it.copy(pendingDeleteItem = hewan) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(pendingDeleteItem = null) }
    }

    fun confirmDelete() {
        val target = _uiState.value.pendingDeleteItem ?: return
        if (_uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            when (val result = hewanRepository.deleteHewan(target.id)) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            allItems = state.allItems.filterNot { it.id == target.id },
                            pendingDeleteItem = null,
                            isDeleting = false,
                            actionMessage = result.data
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            pendingDeleteItem = null,
                            isDeleting = false,
                            actionMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun showActionMessage(message: String) {
        _uiState.update { it.copy(actionMessage = message) }
    }

    fun consumeActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    fun logout() {
        authRepository.logout()
    }

    companion object {
        fun provideFactory(
            hewanRepository: HewanRepository,
            authRepository: AuthRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HewanListViewModel(hewanRepository, authRepository) as T
            }
        }
    }
}
