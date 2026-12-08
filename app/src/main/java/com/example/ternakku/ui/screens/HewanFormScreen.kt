package com.example.ternakku.ui.screens

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.HewanStatus
import com.example.ternakku.ui.components.ErrorBanner
import com.example.ternakku.ui.components.LoadingContent
import com.example.ternakku.ui.viewmodel.HewanFormState
import com.example.ternakku.util.Formatters
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val JENIS_SUGGESTIONS = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam")

/**
 * Layar form Tambah (`hewanId == null`) dan Edit (`hewanId != null`) data hewan ternak.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HewanFormScreen(
    hewanId: Int?,
    state: HewanFormState,
    onInitForm: () -> Unit,
    onNamaChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onTanggalLahirChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        onInitForm()
    }

    if (showDatePicker) {
        val initialMillis = remember(state.tanggalLahir) {
            runCatching {
                LocalDate.parse(state.tanggalLahir, DateTimeFormatter.ISO_LOCAL_DATE)
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli()
            }.getOrNull()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val selectedDate = Instant.ofEpochMilli(selectedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onTanggalLahirChange(selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE))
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
            DatePicker(
                state = datePickerState,
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(if (hewanId == null) "Tambah Ternak" else "Edit Ternak")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !state.isSubmitting) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        if (state.isLoadingInitial) {
            LoadingContent(
                message = "Menyiapkan data ternak...",
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        val parsedHargaPreview = state.hargaText.toIntOrNull()?.takeIf { it > 0 }
        val dateFieldInteractionSource = remember { MutableInteractionSource() }
        LaunchedEffect(dateFieldInteractionSource) {
            dateFieldInteractionSource.interactions.collect { interaction ->
                if (interaction is PressInteraction.Release && !state.isSubmitting) {
                    showDatePicker = true
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!state.submitError.isNullOrBlank()) {
                        ErrorBanner(message = state.submitError)
                    }

                    OutlinedTextField(
                        value = state.nama,
                        onValueChange = onNamaChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nama Hewan *") },
                        placeholder = { Text("contoh: Sapi Limousin") },
                        isError = state.namaError != null,
                        supportingText = state.namaError?.let { error -> { Text(error) } },
                        singleLine = true,
                        enabled = !state.isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.jenis,
                            onValueChange = onJenisChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Jenis Hewan *") },
                            placeholder = { Text("contoh: Sapi, Kambing, Domba") },
                            isError = state.jenisError != null,
                            supportingText = state.jenisError?.let { error -> { Text(error) } },
                            singleLine = true,
                            enabled = !state.isSubmitting,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            JENIS_SUGGESTIONS.forEach { jenisOption ->
                                FilterChip(
                                    selected = state.jenis.equals(jenisOption, ignoreCase = true),
                                    onClick = { onJenisChange(jenisOption) },
                                    enabled = !state.isSubmitting,
                                    label = { Text(jenisOption) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = if (state.tanggalLahir.isBlank()) {
                            ""
                        } else {
                            "${state.tanggalLahir} (${Formatters.formatTanggalIndonesia(state.tanggalLahir)})"
                        },
                        onValueChange = {},
                        readOnly = true,
                        interactionSource = dateFieldInteractionSource,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Tanggal Lahir (Opsional)") },
                        placeholder = { Text("Ketuk untuk pilih tanggal") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = "Pilih tanggal lahir"
                            )
                        },
                        trailingIcon = {
                            if (state.tanggalLahir.isNotBlank()) {
                                IconButton(
                                    onClick = { onTanggalLahirChange("") },
                                    enabled = !state.isSubmitting
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus tanggal"
                                    )
                                }
                            }
                        },
                        isError = state.tanggalLahirError != null,
                        supportingText = state.tanggalLahirError?.let { error -> { Text(error) } },
                        singleLine = true,
                        enabled = !state.isSubmitting,
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = state.hargaText,
                        onValueChange = onHargaChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Harga (Rupiah) *") },
                        placeholder = { Text("contoh: 25000000") },
                        prefix = { Text("Rp ") },
                        isError = state.hargaError != null,
                        supportingText = {
                            val hint = state.hargaError ?: parsedHargaPreview?.let {
                                "Pratinjau: ${Formatters.formatRupiah(it)}"
                            } ?: "Masukkan nominal angka bulat positif"
                            Text(hint)
                        },
                        singleLine = true,
                        enabled = !state.isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Status Ketersediaan *",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            HewanStatus.ALL.forEach { statusOption ->
                                FilterChip(
                                    selected = state.status == statusOption,
                                    onClick = { onStatusChange(statusOption) },
                                    enabled = !state.isSubmitting,
                                    label = { Text(HewanStatus.displayLabel(statusOption)) }
                                )
                            }
                        }
                        state.statusError?.let { error ->
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            onSubmitClick()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = !state.isSubmitting,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = if (state.isEditMode) "Perbarui Data" else "Simpan Data",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
