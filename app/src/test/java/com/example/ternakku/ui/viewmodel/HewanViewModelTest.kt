package com.example.ternakku.ui.viewmodel

import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.HewanStatus
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.state.StatusFilter
import com.example.ternakku.ui.state.UiState
import com.example.ternakku.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HewanViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loadHewanList populates summaryStats and filters client-side by query and status`() = runTest {
        val fakeRepo = FakeHewanRepository(
            initialItems = mutableListOf(
                HewanDto(1, "Sapi Limousin", "Sapi", "2023-05-20", 25_000_000, HewanStatus.TERSEDIA),
                HewanDto(2, "Kambing Etawa", "Kambing", "2024-02-10", 4_500_000, HewanStatus.TERJUAL),
                HewanDto(3, "Domba Garut", "Domba", "2024-08-01", 3_800_000, HewanStatus.TERSEDIA)
            )
        )
        val viewModel = HewanViewModel(fakeRepo)

        val listJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.filteredHewanList.collect {}
        }
        val statsJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.summaryStats.collect {}
        }

        viewModel.loadHewanList()

        assertTrue(viewModel.listUiState.value is UiState.Success)
        assertEquals(HewanSummary(total = 3, tersedia = 2, terjual = 1), viewModel.summaryStats.value)
        assertEquals(3, viewModel.filteredHewanList.value.size)

        viewModel.onSearchQueryChange("kambing")
        assertEquals(listOf(2), viewModel.filteredHewanList.value.map { it.id })

        viewModel.onSearchQueryChange("")
        viewModel.onStatusFilterChange(StatusFilter.TERSEDIA)
        assertEquals(listOf(1, 3), viewModel.filteredHewanList.value.map { it.id })

        listJob.cancel()
        statsJob.cancel()
    }

    @Test
    fun `submitForm validates required fields before calling repository`() {
        val fakeRepo = FakeHewanRepository()
        val viewModel = HewanViewModel(fakeRepo)

        viewModel.prepareCreateForm()
        viewModel.onFormNamaChange("")
        viewModel.onFormJenisChange("")
        viewModel.onFormHargaChange("0")
        viewModel.submitForm()

        assertNotNull(viewModel.formState.value.namaError)
        assertNotNull(viewModel.formState.value.jenisError)
        assertNotNull(viewModel.formState.value.hargaError)
        assertEquals(0, fakeRepo.createCalls)
    }

    @Test
    fun `create and delete refresh list from repository`() = runTest {
        val fakeRepo = FakeHewanRepository()
        val viewModel = HewanViewModel(fakeRepo)
        val events = mutableListOf<HewanEvent>()
        val eventJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.events.collect { events.add(it) }
        }

        viewModel.prepareCreateForm()
        viewModel.onFormNamaChange("Sapi Brahman")
        viewModel.onFormJenisChange("Sapi")
        viewModel.onFormTanggalLahirChange("2024-01-15")
        viewModel.onFormHargaChange("22000000")
        viewModel.onFormStatusChange(HewanStatus.TERSEDIA)
        viewModel.submitForm()

        val afterCreate = (viewModel.listUiState.value as UiState.Success).data
        assertEquals(1, afterCreate.size)
        assertEquals("Sapi Brahman", afterCreate.first().nama)

        viewModel.deleteHewan(afterCreate.first().id)
        val afterDelete = (viewModel.listUiState.value as UiState.Success).data
        assertTrue(afterDelete.isEmpty())
        assertTrue(events.any { it is HewanEvent.ActionSuccess })
        assertTrue(events.any { it is HewanEvent.Deleted })

        eventJob.cancel()
    }

    private class FakeHewanRepository(
        initialItems: MutableList<HewanDto> = mutableListOf()
    ) : HewanRepository {
        private val items = initialItems
        private var nextId = (initialItems.maxOfOrNull { it.id } ?: 0) + 1
        var createCalls = 0

        override suspend fun getAllHewan(): Result<List<HewanDto>> = Result.success(items.toList())

        override suspend fun getHewanById(id: Int): Result<HewanDto> {
            val found = items.firstOrNull { it.id == id }
            return if (found != null) {
                Result.success(found)
            } else {
                Result.failure(IllegalStateException("Hewan tidak ditemukan"))
            }
        }

        override suspend fun createHewan(request: HewanRequest): Result<HewanDto> {
            createCalls++
            val created = HewanDto(
                id = nextId++,
                nama = request.nama,
                jenis = request.jenis,
                tanggalLahir = request.tanggalLahir,
                harga = request.harga,
                status = request.status
            )
            items.add(0, created)
            return Result.success(created)
        }

        override suspend fun updateHewan(id: Int, request: HewanRequest): Result<HewanDto> {
            val idx = items.indexOfFirst { it.id == id }
            if (idx == -1) return Result.failure(IllegalStateException("Hewan tidak ditemukan"))
            val updated = items[idx].copy(
                nama = request.nama,
                jenis = request.jenis,
                tanggalLahir = request.tanggalLahir,
                harga = request.harga,
                status = request.status
            )
            items[idx] = updated
            return Result.success(updated)
        }

        override suspend fun deleteHewan(id: Int): Result<String> {
            val removed = items.removeIf { it.id == id }
            return if (removed) {
                Result.success("Data hewan berhasil dihapus")
            } else {
                Result.failure(IllegalStateException("Hewan tidak ditemukan"))
            }
        }
    }
}
