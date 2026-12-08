package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.HewanStatus
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.state.StatusFilter
import com.example.ternakku.ui.state.UiState
import com.example.ternakku.util.Validators
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Ringkasan statistik katalog ternak pada layar daftar.
 */
data class HewanSummary(
    val total: Int = 0,
    val tersedia: Int = 0,
    val terjual: Int = 0
)

/**
 * State form Tambah/Edit data hewan ternak.
 */
data class HewanFormState(
    val editingId: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val hargaText: String = "",
    val status: String = HewanStatus.TERSEDIA,
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalLahirError: String? = null,
    val hargaError: String? = null,
    val statusError: String? = null,
    val isLoadingInitial: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitError: String? = null
) {
    val isEditMode: Boolean get() = editingId != null
}

/**
 * Event satu kali untuk navigasi atau snackbar hasil operasi CRUDS.
 */
sealed interface HewanEvent {
    data class ActionSuccess(val message: String) : HewanEvent
    data class Deleted(val message: String) : HewanEvent
    data class ActionError(val message: String) : HewanEvent
}

/**
 * ViewModel pengelola daftar katalog ternak, pencarian/filter client-side, detail, dan CRUDS.
 */
class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _listUiState = MutableStateFlow<UiState<List<HewanDto>>>(UiState.Idle)
    val listUiState: StateFlow<UiState<List<HewanDto>>> = _listUiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow(StatusFilter.SEMUA)
    val statusFilter: StateFlow<StatusFilter> = _statusFilter.asStateFlow()

    val filteredHewanList: StateFlow<List<HewanDto>> = combine(
        _listUiState,
        _searchQuery,
        _statusFilter
    ) { state, query, filter ->
        val items = (state as? UiState.Success)?.data.orEmpty()
        val normalizedQuery = query.trim().lowercase()
        items.filter { hewan ->
            val matchesStatus = filter.apiValue == null ||
                hewan.status.equals(filter.apiValue, ignoreCase = true)
            val matchesQuery = normalizedQuery.isEmpty() ||
                hewan.nama.lowercase().contains(normalizedQuery) ||
                hewan.jenis.lowercase().contains(normalizedQuery)
            matchesStatus && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val summaryStats: StateFlow<HewanSummary> = _listUiState
        .map { state ->
            val items = (state as? UiState.Success)?.data.orEmpty()
            HewanSummary(
                total = items.size,
                tersedia = items.count { it.status.equals(HewanStatus.TERSEDIA, ignoreCase = true) },
                terjual = items.count { it.status.equals(HewanStatus.TERJUAL, ignoreCase = true) }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HewanSummary()
        )

    private val _detailUiState = MutableStateFlow<UiState<HewanDto>>(UiState.Idle)
    val detailUiState: StateFlow<UiState<HewanDto>> = _detailUiState.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    private val _formState = MutableStateFlow(HewanFormState())
    val formState: StateFlow<HewanFormState> = _formState.asStateFlow()

    private val _events = MutableSharedFlow<HewanEvent>(extraBufferCapacity = 2)
    val events: SharedFlow<HewanEvent> = _events.asSharedFlow()

    fun loadHewanList(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _isRefreshing.value = true
            } else if (_listUiState.value !is UiState.Success) {
                _listUiState.value = UiState.Loading
            }

            hewanRepository.getAllHewan()
                .onSuccess { items ->
                    _listUiState.value = UiState.Success(items)
                }
                .onFailure { error ->
                    val message = error.message ?: "Gagal memuat data ternak."
                    if (_listUiState.value is UiState.Success) {
                        _events.tryEmit(HewanEvent.ActionError(message))
                    } else {
                        _listUiState.value = UiState.Error(message)
                    }
                }

            _isRefreshing.value = false
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStatusFilterChange(filter: StatusFilter) {
        _statusFilter.value = filter
    }

    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            _detailUiState.value = UiState.Loading
            hewanRepository.getHewanById(id)
                .onSuccess { hewan ->
                    _detailUiState.value = UiState.Success(hewan)
                }
                .onFailure { error ->
                    _detailUiState.value = UiState.Error(
                        error.message ?: "Gagal memuat detail hewan."
                    )
                }
        }
    }

    fun prepareCreateForm() {
        _formState.value = HewanFormState()
    }

    fun prepareEditForm(id: Int) {
        val cached = findCachedHewan(id)
        if (cached != null) {
            applyHewanToForm(cached)
            return
        }

        viewModelScope.launch {
            _formState.value = HewanFormState(editingId = id, isLoadingInitial = true)
            hewanRepository.getHewanById(id)
                .onSuccess { hewan -> applyHewanToForm(hewan) }
                .onFailure { error ->
                    _formState.update {
                        it.copy(
                            isLoadingInitial = false,
                            submitError = error.message ?: "Gagal memuat data hewan untuk diedit."
                        )
                    }
                }
        }
    }

    private fun findCachedHewan(id: Int): HewanDto? {
        val detailMatch = (_detailUiState.value as? UiState.Success)?.data?.takeIf { it.id == id }
        if (detailMatch != null) return detailMatch
        return (_listUiState.value as? UiState.Success)?.data?.firstOrNull { it.id == id }
    }

    private fun applyHewanToForm(hewan: HewanDto) {
        _formState.value = HewanFormState(
            editingId = hewan.id,
            nama = hewan.nama,
            jenis = hewan.jenis,
            tanggalLahir = hewan.tanggalLahir.orEmpty(),
            hargaText = hewan.harga.toString(),
            status = hewan.status
        )
    }

    fun onFormNamaChange(value: String) {
        _formState.update { it.copy(nama = value, namaError = null, submitError = null) }
    }

    fun onFormJenisChange(value: String) {
        _formState.update { it.copy(jenis = value, jenisError = null, submitError = null) }
    }

    fun onFormTanggalLahirChange(value: String) {
        _formState.update {
            it.copy(tanggalLahir = value, tanggalLahirError = null, submitError = null)
        }
    }

    fun onFormHargaChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _formState.update {
            it.copy(hargaText = digitsOnly, hargaError = null, submitError = null)
        }
    }

    fun onFormStatusChange(value: String) {
        _formState.update { it.copy(status = value, statusError = null, submitError = null) }
    }

    fun submitForm() {
        val current = _formState.value
        if (current.isSubmitting || current.isLoadingInitial) return

        val namaError = Validators.validateHewanNama(current.nama)
        val jenisError = Validators.validateHewanJenis(current.jenis)
        val tanggalError = Validators.validateTanggalLahir(current.tanggalLahir)
        val (parsedHarga, hargaError) = Validators.validateHarga(current.hargaText)
        val statusError = Validators.validateStatus(current.status)

        if (namaError != null || jenisError != null || tanggalError != null ||
            hargaError != null || statusError != null || parsedHarga == null
        ) {
            _formState.update {
                it.copy(
                    namaError = namaError,
                    jenisError = jenisError,
                    tanggalLahirError = tanggalError,
                    hargaError = hargaError,
                    statusError = statusError
                )
            }
            return
        }

        val request = HewanRequest(
            nama = current.nama.trim(),
            jenis = current.jenis.trim(),
            tanggalLahir = current.tanggalLahir.trim().ifEmpty { null },
            harga = parsedHarga,
            status = current.status
        )

        viewModelScope.launch {
            _formState.update { it.copy(isSubmitting = true, submitError = null) }
            val editingId = current.editingId
            val result = if (editingId == null) {
                hewanRepository.createHewan(request)
            } else {
                hewanRepository.updateHewan(editingId, request)
            }

            result
                .onSuccess { savedHewan ->
                    _formState.update { it.copy(isSubmitting = false) }
                    _detailUiState.value = UiState.Success(savedHewan)
                    loadHewanList(isRefresh = true)
                    val successMsg = if (editingId == null) {
                        "Data hewan berhasil ditambahkan."
                    } else {
                        "Data hewan berhasil diperbarui."
                    }
                    _events.tryEmit(HewanEvent.ActionSuccess(successMsg))
                }
                .onFailure { error ->
                    _formState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = error.message ?: "Gagal menyimpan data hewan."
                        )
                    }
                }
        }
    }

    fun deleteHewan(id: Int) {
        if (_isDeleting.value) return
        viewModelScope.launch {
            _isDeleting.value = true
            hewanRepository.deleteHewan(id)
                .onSuccess { message ->
                    _isDeleting.value = false
                    loadHewanList(isRefresh = true)
                    _events.tryEmit(
                        HewanEvent.Deleted(
                            message.ifBlank { "Data hewan berhasil dihapus." }
                        )
                    )
                }
                .onFailure { error ->
                    _isDeleting.value = false
                    _events.tryEmit(
                        HewanEvent.ActionError(
                            error.message ?: "Gagal menghapus data hewan."
                        )
                    )
                }
        }
    }

    fun resetState() {
        _listUiState.value = UiState.Idle
        _detailUiState.value = UiState.Idle
        _searchQuery.value = ""
        _statusFilter.value = StatusFilter.SEMUA
        _isRefreshing.value = false
        _isDeleting.value = false
        _formState.value = HewanFormState()
    }

    companion object {
        fun provideFactory(hewanRepository: HewanRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HewanViewModel(hewanRepository) as T
                }
            }
    }
}
