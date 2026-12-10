// [MVVM-VIEW] Create/Edit livestock form screen with DatePicker, jenis suggestion chips, and inline error display.
// KEYWORDS: mvvm, view, compose, form, create, edit, datepicker, hewan
package com.example.ternakku.ui.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.domain.model.HewanStatus
import com.example.ternakku.domain.validation.InputValidators
import com.example.ternakku.ui.common.ErrorStateView
import com.example.ternakku.ui.common.Formatters
import com.example.ternakku.ui.common.LoadingStateView
import com.example.ternakku.ui.common.MessageBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    viewModel: HewanFormViewModel,
    onNavigateBack: () -> Unit,
    onSaved: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            val msg = uiState.savedMessage ?: "Data berhasil disimpan"
            viewModel.consumeSavedEvent()
            onSaved(msg)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (uiState.isEditMode) "Edit Hewan Ternak" else "Tambah Hewan Ternak")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !uiState.isSubmitting) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isInitialLoading -> {
                LoadingStateView(
                    message = "Memuat data hewan...",
                    modifier = Modifier.padding(innerPadding)
                )
            }

            uiState.initialLoadError != null -> {
                ErrorStateView(
                    message = uiState.initialLoadError.orEmpty(),
                    isNetworkError = uiState.isNetworkError,
                    onRetry = viewModel::retryInitialLoad,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (!uiState.submitError.isNullOrBlank()) {
                        MessageBanner(
                            message = uiState.submitError.orEmpty(),
                            isError = true
                        )
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.nama,
                                onValueChange = viewModel::onNamaChange,
                                label = { Text("Nama Hewan *") },
                                placeholder = { Text("Contoh: Sapi Limosin A1") },
                                leadingIcon = { Icon(Icons.Default.Pets, contentDescription = null) },
                                isError = uiState.namaError != null,
                                supportingText = uiState.namaError?.let { err -> { Text(err) } },
                                singleLine = true,
                                enabled = !uiState.isSubmitting,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = uiState.jenis,
                                onValueChange = viewModel::onJenisChange,
                                label = { Text("Jenis Hewan *") },
                                placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                                leadingIcon = {
                                    Icon(Icons.Default.Category, contentDescription = null)
                                },
                                isError = uiState.jenisError != null,
                                supportingText = uiState.jenisError?.let { err -> { Text(err) } },
                                singleLine = true,
                                enabled = !uiState.isSubmitting,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            LazyRow(
                                contentPadding = PaddingValues(vertical = 0.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(HewanFormViewModel.SUGGESTED_JENIS) { suggestion ->
                                    SuggestionChip(
                                        onClick = { viewModel.onJenisChange(suggestion) },
                                        enabled = !uiState.isSubmitting,
                                        label = { Text(suggestion) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = uiState.harga,
                                onValueChange = viewModel::onHargaChange,
                                label = { Text("Harga (Rp) *") },
                                placeholder = { Text("Contoh: 18500000") },
                                leadingIcon = {
                                    Icon(Icons.Default.Payments, contentDescription = null)
                                },
                                isError = uiState.hargaError != null,
                                supportingText = {
                                    val err = uiState.hargaError
                                    val parsedHarga = uiState.harga.toIntOrNull()
                                    when {
                                        err != null -> Text(err)
                                        parsedHarga != null && parsedHarga > 0 -> {
                                            Text("Preview: ${Formatters.formatRupiah(parsedHarga)}")
                                        }
                                        else -> Text("Masukkan angka tanpa titik atau koma")
                                    }
                                },
                                singleLine = true,
                                enabled = !uiState.isSubmitting,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = uiState.tanggalLahir,
                                onValueChange = viewModel::onTanggalLahirChange,
                                label = { Text("Tanggal Lahir (Opsional)") },
                                placeholder = { Text("YYYY-MM-DD") },
                                leadingIcon = {
                                    IconButton(
                                        onClick = { showDatePicker = true },
                                        enabled = !uiState.isSubmitting
                                    ) {
                                        Icon(
                                            Icons.Default.CalendarMonth,
                                            contentDescription = "Pilih tanggal lahir"
                                        )
                                    }
                                },
                                trailingIcon = {
                                    if (uiState.tanggalLahir.isNotEmpty()) {
                                        IconButton(
                                            onClick = { viewModel.onTanggalLahirChange("") },
                                            enabled = !uiState.isSubmitting
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Hapus tanggal"
                                            )
                                        }
                                    }
                                },
                                isError = uiState.tanggalLahirError != null,
                                supportingText = {
                                    Text(
                                        uiState.tanggalLahirError
                                            ?: "Ketuk ikon kalender atau ketik YYYY-MM-DD"
                                    )
                                },
                                singleLine = true,
                                enabled = !uiState.isSubmitting,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = { focusManager.clearFocus() }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Status Hewan",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    HewanStatus.entries.forEach { statusOption ->
                                        val isSelected = uiState.status == statusOption
                                        FilterChip(
                                            selected = isSelected,
                                            enabled = !uiState.isSubmitting,
                                            onClick = { viewModel.onStatusChange(statusOption) },
                                            label = { Text(statusOption.displayLabel) },
                                            leadingIcon = if (isSelected) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            } else null
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.submit()
                        },
                        enabled = !uiState.isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = if (uiState.isEditMode) "Simpan Perubahan" else "Tambah Hewan",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val todayIso = remember {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        }
        val currentYear = remember {
            Calendar.getInstance().get(Calendar.YEAR)
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.isoDateToEpochMillis(uiState.tanggalLahir),
            yearRange = InputValidators.MIN_BIRTH_YEAR..currentYear,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val iso = Formatters.epochMillisToIsoDate(utcTimeMillis)
                    return iso >= InputValidators.MIN_BIRTH_DATE_ISO && iso <= todayIso
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year in InputValidators.MIN_BIRTH_YEAR..currentYear
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            viewModel.onTanggalLahirChange(Formatters.epochMillisToIsoDate(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
