// [MVVM-VIEW] Main Livestock catalog screen (LazyColumn, pull-to-refresh, filters, delete dialog, logout).
// KEYWORDS: mvvm, view, compose, hewan, list, lazycolumn, pull-to-refresh, crud
package com.example.ternakku.ui.hewan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.domain.model.Hewan
import com.example.ternakku.ui.common.ConfirmActionDialog
import com.example.ternakku.ui.common.EmptyStateView
import com.example.ternakku.ui.common.ErrorStateView
import com.example.ternakku.ui.common.Formatters
import com.example.ternakku.ui.common.LoadingStateView
import com.example.ternakku.ui.common.MessageBanner
import com.example.ternakku.ui.common.StatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    viewModel: HewanListViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToCreate: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.actionMessage) {
        val msg = uiState.actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeActionMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "TernakKU",
                            fontWeight = FontWeight.Bold
                        )
                        if (uiState.username.isNotBlank()) {
                            Text(
                                text = "Halo, ${uiState.username}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { viewModel.loadHewan(isRefresh = true) }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat ulang"
                        )
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Keluar"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreate,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah Hewan Ternak"
                )
            }
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.loadHewan(isRefresh = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    LoadingStateView(message = "Memuat katalog hewan ternak...")
                }

                uiState.errorMessage != null && uiState.allItems.isEmpty() -> {
                    ErrorStateView(
                        message = uiState.errorMessage.orEmpty(),
                        isNetworkError = uiState.isNetworkError,
                        onRetry = { viewModel.loadHewan() }
                    )
                }

                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (!uiState.errorMessage.isNullOrBlank()) {
                            MessageBanner(
                                message = uiState.errorMessage.orEmpty(),
                                isError = true,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        DashboardSummaryRow(
                            total = uiState.totalCount,
                            available = uiState.availableCount,
                            sold = uiState.soldCount,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )

                        HewanFilterBar(
                            searchQuery = uiState.searchQuery,
                            selectedStatus = uiState.selectedStatus,
                            selectedJenis = uiState.selectedJenis,
                            availableJenisOptions = uiState.availableJenisOptions,
                            filteredCount = uiState.filteredItems.size,
                            totalCount = uiState.totalCount,
                            hasActiveFilters = uiState.hasActiveFilters,
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onStatusSelected = viewModel::onStatusFilterChange,
                            onJenisSelected = viewModel::onJenisFilterChange,
                            onClearFilters = viewModel::clearFilters,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        if (uiState.filteredItems.isEmpty()) {
                            EmptyStateView(
                                title = if (uiState.hasActiveFilters) {
                                    "Tidak Ada Hewan yang Cocok"
                                } else {
                                    "Belum Ada Data Hewan Ternak"
                                },
                                subtitle = if (uiState.hasActiveFilters) {
                                    "Coba ubah kata kunci pencarian atau reset filter yang aktif."
                                } else {
                                    "Tekan tombol + di pojok kanan bawah untuk menambahkan hewan ternak pertama."
                                },
                                icon = Icons.Default.Pets,
                                actionLabel = if (uiState.hasActiveFilters) "Reset Filter" else "Tambah Hewan",
                                onAction = if (uiState.hasActiveFilters) viewModel::clearFilters else onNavigateToCreate
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 4.dp,
                                    bottom = 88.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = uiState.filteredItems,
                                    key = { it.id }
                                ) { hewan ->
                                    HewanCatalogCard(
                                        hewan = hewan,
                                        onClick = { onNavigateToDetail(hewan.id) },
                                        onEditClick = { onNavigateToEdit(hewan.id) },
                                        onDeleteClick = { viewModel.requestDelete(hewan) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.pendingDeleteItem?.let { item ->
        ConfirmActionDialog(
            title = "Hapus Hewan Ternak",
            message = "Apakah Anda yakin ingin menghapus \"${item.nama}\" (${item.jenis})? Tindakan ini tidak dapat dibatalkan.",
            confirmText = if (uiState.isDeleting) "Menghapus..." else "Hapus",
            isDestructive = true,
            onConfirm = viewModel::confirmDelete,
            onDismiss = { if (!uiState.isDeleting) viewModel.dismissDeleteDialog() }
        )
    }

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = "Keluar dari Akun",
            message = "Anda akan keluar dari sesi TernakKU dan perlu login kembali untuk mengakses katalog.",
            confirmText = "Keluar",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun DashboardSummaryRow(
    total: Int,
    available: Int,
    sold: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SummaryStatCard(
            label = "Total",
            value = total.toString(),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        SummaryStatCard(
            label = "Tersedia",
            value = available.toString(),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.weight(1f)
        )
        SummaryStatCard(
            label = "Terjual",
            value = sold.toString(),
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun HewanCatalogCard(
    hewan: Hewan,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = hewan.jenis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusBadge(status = hewan.status)
            }

            Text(
                text = Formatters.formatRupiah(hewan.harga),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Lahir: ${Formatters.formatBirthDateDisplay(hewan.tanggalLahir)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row {
                    IconButton(onClick = onEditClick, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit ${hewan.nama}",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Hapus ${hewan.nama}",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
