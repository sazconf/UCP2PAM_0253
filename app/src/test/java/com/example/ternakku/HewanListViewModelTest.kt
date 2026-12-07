package com.example.ternakku

import com.example.ternakku.data.repository.AppResult
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.domain.model.AuthSession
import com.example.ternakku.domain.model.Hewan
import com.example.ternakku.domain.model.HewanInput
import com.example.ternakku.domain.model.HewanStatus
import com.example.ternakku.domain.model.User
import com.example.ternakku.ui.hewan.HewanListViewModel
import com.example.ternakku.ui.hewan.StatusFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HewanListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val sampleItems = listOf(
        Hewan(1, "Limosin A1", "Sapi", "2023-01-10", 25_000_000, HewanStatus.TERSEDIA),
        Hewan(2, "Etawa Super", "Kambing", "2024-03-15", 4_500_000, HewanStatus.TERJUAL),
        Hewan(3, "Brahman B2", "Sapi", "2023-08-20", 22_000_000, HewanStatus.TERSEDIA)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadSearchFilterAndDelete_workCorrectly() = runTest {
        val fakeHewanRepo = FakeHewanRepository(sampleItems.toMutableList())
        val fakeAuthRepo = FakeAuthRepository()
        val viewModel = HewanListViewModel(fakeHewanRepo, fakeAuthRepo)

        advanceUntilIdle()

        val initial = viewModel.uiState.value
        assertFalse(initial.isLoading)
        assertEquals(3, initial.totalCount)
        assertEquals(2, initial.availableCount)
        assertEquals(1, initial.soldCount)
        assertEquals(listOf("Kambing", "Sapi"), initial.availableJenisOptions)

        // Search by name
        viewModel.onSearchQueryChange("etawa")
        assertEquals(1, viewModel.uiState.value.filteredItems.size)
        assertEquals("Etawa Super", viewModel.uiState.value.filteredItems.first().nama)

        // Clear and filter by status + jenis
        viewModel.clearFilters()
        viewModel.onStatusFilterChange(StatusFilter.TERSEDIA)
        viewModel.onJenisFilterChange("Sapi")
        assertEquals(2, viewModel.uiState.value.filteredItems.size)

        // Delete item with confirmation flow
        viewModel.requestDelete(sampleItems.first())
        assertEquals(1, viewModel.uiState.value.pendingDeleteItem?.id)
        viewModel.confirmDelete()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.pendingDeleteItem)
        assertEquals(2, viewModel.uiState.value.totalCount)

        // Logout clears session
        viewModel.logout()
        assertTrue(fakeAuthRepo.loggedOut)
    }

    private class FakeHewanRepository(
        private val items: MutableList<Hewan>
    ) : HewanRepository {
        override suspend fun getAllHewan(): AppResult<List<Hewan>> = AppResult.Success(items.toList())
        override suspend fun getHewanById(id: Int): AppResult<Hewan> =
            items.firstOrNull { it.id == id }?.let { AppResult.Success(it) }
                ?: AppResult.Error("Not found")

        override suspend fun createHewan(input: HewanInput): AppResult<Hewan> =
            AppResult.Error("Unused")

        override suspend fun updateHewan(id: Int, input: HewanInput): AppResult<Hewan> =
            AppResult.Error("Unused")

        override suspend fun deleteHewan(id: Int): AppResult<String> {
            items.removeAll { it.id == id }
            return AppResult.Success("Data hewan berhasil dihapus")
        }
    }

    private class FakeAuthRepository : AuthRepository {
        var loggedOut = false
        private val _session = MutableStateFlow<AuthSession?>(
            AuthSession("jwt", User("u1", "peternak", "peternak@test.com"))
        )
        override val sessionFlow: StateFlow<AuthSession?> = _session
        override val sessionExpiredMessageFlow: StateFlow<String?> = MutableStateFlow(null)

        override suspend fun login(email: String, password: String): AppResult<AuthSession> =
            AppResult.Error("Unused")

        override suspend fun register(
            username: String,
            email: String,
            password: String
        ): AppResult<User> = AppResult.Error("Unused")

        override fun logout() {
            loggedOut = true
            _session.value = null
        }

        override fun consumeSessionExpiredMessage() = Unit
    }
}
