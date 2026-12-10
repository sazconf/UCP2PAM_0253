// [MVVM-VIEW] Livestock detail screen; displays full info, quick status toggle, edit button, and delete confirmation.
// KEYWORDS: mvvm, view, compose, detail, hewan, delete, update
package com.example.ternakku.ui.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.domain.model.HewanStatus
import com.example.ternakku.ui.common.ConfirmActionDialog
import com.example.ternakku.ui.common.ErrorStateView
import com.example.ternakku.ui.common.Formatters
import com.example.ternakku.ui.common.LoadingStateView
import com.example.ternakku.ui.common.MessageBanner
import com.example.ternakku.ui.common.StatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    viewModel: HewanDetailViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onDeleted: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            val msg = uiState.deletedMessage ?: "Data hewan berhasil dihapus"
            viewModel.consumeDeletedEvent()
            onDeleted(msg)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan Ternak") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !uiState.isMutating) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    uiState.hewan?.let { hewan ->
                        IconButton(
                            onClick = { onNavigateToEdit(hewan.id) },
                            enabled = !uiState.isMutating
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            enabled = !uiState.isMutating
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                LoadingStateView(
                    message = "Memuat detail hewan...",
                    modifier = Modifier.padding(innerPadding)
                )
            }

            uiState.errorMessage != null && uiState.hewan == null -> {
                ErrorStateView(
                    message = uiState.errorMessage.orEmpty(),
                    isNetworkError = uiState.isNetworkError,
                    onRetry = viewModel::loadDetail,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            uiState.hewan != null -> {
                val hewan = uiState.hewan!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (!uiState.actionError.isNullOrBlank()) {
                        MessageBanner(
                            message = uiState.actionError.orEmpty(),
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = hewan.nama,
                                    style = MaterialTheme.typography.headlineMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusBadge(status = hewan.status)
                            }

                            Text(
                                text = Formatters.formatRupiah(hewan.harga),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            HorizontalDivider()

                            DetailInfoRow(
                                icon = Icons.Default.Tag,
                                label = "ID Hewan",
                                value = "#${hewan.id}"
                            )
                            DetailInfoRow(
                                icon = Icons.Default.Category,
                                label = "Jenis Hewan",
                                value = hewan.jenis
                            )
                            DetailInfoRow(
                                icon = Icons.Default.CalendarToday,
                                label = "Tanggal Lahir",
                                value = Formatters.formatBirthDateDisplay(hewan.tanggalLahir)
                            )
                            DetailInfoRow(
                                icon = Icons.Default.Payments,
                                label = "Status Penjualan",
                                value = hewan.status.displayLabel
                            )
                        }
                    }

                    Button(
                        onClick = { onNavigateToEdit(hewan.id) },
                        enabled = !uiState.isMutating,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Edit Data Hewan")
                    }

                    OutlinedButton(
                        onClick = viewModel::toggleStatus,
                        enabled = !uiState.isMutating,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (uiState.isMutating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = if (hewan.status == HewanStatus.TERSEDIA) {
                                    "Tandai Sebagai Terjual"
                                } else {
                                    "Tandai Sebagai Tersedia"
                                }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        enabled = !uiState.isMutating,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Hapus Hewan Ternak")
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        val hewan = uiState.hewan
        ConfirmActionDialog(
            title = "Hapus Hewan Ternak",
            message = "Apakah Anda yakin ingin menghapus \"${hewan?.nama.orEmpty()}\"? Data yang dihapus tidak dapat dikembalikan.",
            confirmText = "Hapus",
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteHewan()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
