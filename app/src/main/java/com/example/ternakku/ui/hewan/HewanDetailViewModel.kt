// [MVVM-VIEWMODEL] Loads a single livestock item by ID and handles quick status toggle (Tersedia/Terjual) & delete.
// KEYWORDS: mvvm, viewmodel, stateflow, detail, update, delete, coroutine
package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AppResult
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.domain.model.Hewan
import com.example.ternakku.domain.model.HewanInput
import com.example.ternakku.domain.model.HewanStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanDetailUiState(
    val hewan: Hewan? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isNetworkError: Boolean = false,
    val isMutating: Boolean = false,
    val actionError: String? = null,
    val isDeleted: Boolean = false,
    val deletedMessage: String? = null
)

class HewanDetailViewModel(
    private val hewanId: Int,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanDetailUiState())
    val uiState: StateFlow<HewanDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.hewan == null,
                    errorMessage = null,
                    actionError = null
                )
            }
            when (val result = hewanRepository.getHewanById(hewanId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            hewan = result.data,
                            isLoading = false,
                            errorMessage = null,
                            isNetworkError = false
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            isNetworkError = result.isNetworkError
                        )
                    }
                }
            }
        }
    }

    fun toggleStatus() {
        val current = _uiState.value.hewan ?: return
        if (_uiState.value.isMutating) return

        val nextStatus = if (current.status == HewanStatus.TERSEDIA) {
            HewanStatus.TERJUAL
        } else {
            HewanStatus.TERSEDIA
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, actionError = null) }
            val input = HewanInput(
                nama = current.nama,
                jenis = current.jenis,
                tanggalLahir = current.tanggalLahir,
                harga = current.harga,
                status = nextStatus
            )
            when (val result = hewanRepository.updateHewan(current.id, input)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            hewan = result.data,
                            isMutating = false,
                            actionError = null
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            actionError = result.message
                        )
                    }
                }
            }
        }
    }

    fun deleteHewan() {
        if (_uiState.value.isMutating) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, actionError = null) }
            when (val result = hewanRepository.deleteHewan(hewanId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            isDeleted = true,
                            deletedMessage = result.data
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            actionError = result.message
                        )
                    }
                }
            }
        }
    }

    fun consumeDeletedEvent() {
        _uiState.update { it.copy(isDeleted = false) }
    }

    companion object {
        fun provideFactory(
            hewanId: Int,
            hewanRepository: HewanRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HewanDetailViewModel(hewanId, hewanRepository) as T
            }
        }
    }
}
