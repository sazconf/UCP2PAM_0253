// [MVVM-VIEWMODEL] Shared ViewModel for Create (hewanId == null) and Edit (hewanId != null) livestock forms.
// KEYWORDS: mvvm, viewmodel, stateflow, form, create, edit, validation, coroutine
package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AppResult
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.domain.model.HewanInput
import com.example.ternakku.domain.model.HewanStatus
import com.example.ternakku.domain.validation.InputValidators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanFormUiState(
    val isEditMode: Boolean = false,
    val isInitialLoading: Boolean = false,
    val initialLoadError: String? = null,
    val isNetworkError: Boolean = false,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: HewanStatus = HewanStatus.TERSEDIA,
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalLahirError: String? = null,
    val hargaError: String? = null,
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val isSaved: Boolean = false,
    val savedMessage: String? = null
)

class HewanFormViewModel(
    private val hewanId: Int?,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HewanFormUiState(
            isEditMode = hewanId != null,
            isInitialLoading = hewanId != null
        )
    )
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    // In Edit mode, prefill the form fields from the backend first.
    init {
        if (hewanId != null) {
            loadExistingHewan(hewanId)
        }
    }

    fun retryInitialLoad() {
        val id = hewanId ?: return
        loadExistingHewan(id)
    }

    private fun loadExistingHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isInitialLoading = true,
                    initialLoadError = null,
                    isNetworkError = false
                )
            }
            when (val result = hewanRepository.getHewanById(id)) {
                is AppResult.Success -> {
                    val hewan = result.data
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            initialLoadError = null,
                            nama = hewan.nama,
                            jenis = hewan.jenis,
                            tanggalLahir = hewan.tanggalLahir.orEmpty(),
                            harga = hewan.harga.toString(),
                            status = hewan.status
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            initialLoadError = result.message,
                            isNetworkError = result.isNetworkError
                        )
                    }
                }
            }
        }
    }

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, namaError = null, submitError = null) }
    }

    fun onJenisChange(value: String) {
        _uiState.update { it.copy(jenis = value, jenisError = null, submitError = null) }
    }

    fun onTanggalLahirChange(value: String) {
        _uiState.update {
            it.copy(tanggalLahir = value, tanggalLahirError = null, submitError = null)
        }
    }

    fun onHargaChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.update { it.copy(harga = digitsOnly, hargaError = null, submitError = null) }
    }

    fun onStatusChange(status: HewanStatus) {
        _uiState.update { it.copy(status = status, submitError = null) }
    }

    fun submit() {
        val current = _uiState.value
        if (current.isSubmitting || current.isInitialLoading) return

        val namaErr = InputValidators.validateHewanName(current.nama)
        val jenisErr = InputValidators.validateHewanJenis(current.jenis)
        val tanggalErr = InputValidators.validateOptionalBirthDate(current.tanggalLahir)
        val hargaErr = InputValidators.validateHewanHarga(current.harga)

        if (namaErr != null || jenisErr != null || tanggalErr != null || hargaErr != null) {
            _uiState.update {
                it.copy(
                    namaError = namaErr,
                    jenisError = jenisErr,
                    tanggalLahirError = tanggalErr,
                    hargaError = hargaErr,
                    submitError = null
                )
            }
            return
        }

        val input = HewanInput(
            nama = current.nama.trim(),
            jenis = current.jenis.trim(),
            tanggalLahir = current.tanggalLahir.trim().takeIf { it.isNotEmpty() },
            harga = current.harga.trim().toInt(),
            status = current.status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            val result = if (hewanId == null) {
                hewanRepository.createHewan(input)
            } else {
                hewanRepository.updateHewan(hewanId, input)
            }

            when (result) {
                is AppResult.Success -> {
                    val message = if (hewanId == null) {
                        "Hewan \"${result.data.nama}\" berhasil ditambahkan"
                    } else {
                        "Data \"${result.data.nama}\" berhasil diperbarui"
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isSaved = true,
                            savedMessage = message
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = result.message
                        )
                    }
                }
            }
        }
    }

    fun consumeSavedEvent() {
        _uiState.update { it.copy(isSaved = false) }
    }

    companion object {
        val SUGGESTED_JENIS = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam", "Bebek")

        fun provideFactory(
            hewanId: Int?,
            hewanRepository: HewanRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HewanFormViewModel(hewanId, hewanRepository) as T
            }
        }
    }
}
