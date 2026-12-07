package com.example.catatankuliah.catatankuliah.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatankuliah.catatankuliah.data.TugasDenganMatkul
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TugasScreen(viewModel: TugasViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TugasContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun TugasContent(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val sapaan = state.namaMahasiswaTersimpan.ifBlank { "Mahasiswa" }
            Text(
                text = "Halo, $sapaan!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Catat dan pantau progres tugas kuliahmu dengan santai.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            KartuPengaturan(state = state, onEvent = onEvent)
            KartuFormMatkul(state = state, onEvent = onEvent)
            KartuFormTugas(state = state, onEvent = onEvent)

            state.pesan?.let { pesan ->
                val gagal = pesan.contains("kosong", ignoreCase = true) ||
                        pesan.contains("terlebih dahulu", ignoreCase = true)
                Text(
                    text = pesan,
                    color = if (gagal) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.sedangMemuat) "Memuat..." else "Daftar Tugas (${state.daftarTugas.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (state.hanyaDitugaskan) {
                    Text(
                        text = "Filter: Ditugaskan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            DaftarTugas(state = state, onEvent = onEvent)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun KartuPengaturan(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Profil & Filter",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.namaMahasiswaInput,
                    onValueChange = { onEvent(TugasEvent.NamaMahasiswaBerubah(it)) },
                    label = { Text("Nama kamu") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = { onEvent(TugasEvent.SimpanNamaMahasiswa) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Simpan")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hanya tampilkan tugas Ditugaskan",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Switch(
                    checked = state.hanyaDitugaskan,
                    onCheckedChange = { onEvent(TugasEvent.FilterDitugaskanBerubah(it)) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KartuFormMatkul(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "1. Data Mata Kuliah (Tabel Master)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            OutlinedTextField(
                value = state.namaMatkulInput,
                onValueChange = { onEvent(TugasEvent.NamaMatkulBerubah(it)) },
                label = { Text("Nama Mata Kuliah") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = state.dosenInput,
                onValueChange = { onEvent(TugasEvent.DosenBerubah(it)) },
                label = { Text("Dosen Pengampu") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = { onEvent(TugasEvent.SimpanMatkul) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Tambah Mata Kuliah")
            }

            if (state.daftarMatkul.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    state.daftarMatkul.forEach { matkul ->
                        AssistChip(
                            onClick = { onEvent(TugasEvent.HapusMatkul(matkul.id)) },
                            label = { Text("${matkul.namaMatkul} ×") },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KartuFormTugas(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    var dropdownTerbuka by remember { mutableStateOf(false) }
    val matkulTerpilih = state.daftarMatkul.find { it.id == state.matkulTerpilihId }
    val opsiStatus = listOf("Ditugaskan", "Selesai")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (state.sedangMengedit) "2. Ubah Data Tugas" else "2. Input Tugas Baru",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )

            ExposedDropdownMenuBox(
                expanded = dropdownTerbuka,
                onExpandedChange = { dropdownTerbuka = !dropdownTerbuka }
            ) {
                OutlinedTextField(
                    value = matkulTerpilih?.namaMatkul ?: "Belum ada mata kuliah",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Mata Kuliah") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownTerbuka) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = dropdownTerbuka,
                    onDismissRequest = { dropdownTerbuka = false }
                ) {
                    state.daftarMatkul.forEach { matkul ->
                        DropdownMenuItem(
                            text = { Text("${matkul.namaMatkul} (${matkul.dosen})") },
                            onClick = {
                                onEvent(TugasEvent.PilihMatkul(matkul.id))
                                dropdownTerbuka = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.namaTugasInput,
                onValueChange = { onEvent(TugasEvent.NamaTugasBerubah(it)) },
                label = { Text("Nama / Deskripsi Tugas") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(12.dp)
            )

            Text(
                text = "Status Tugas:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                opsiStatus.forEach { status ->
                    val terpilih = state.statusTerpilih == status
                    FilterChip(
                        selected = terpilih,
                        onClick = { onEvent(TugasEvent.PilihStatus(status)) },
                        label = { Text(status) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onEvent(TugasEvent.SimpanTugas) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (state.sedangMengedit) "Perbarui Tugas" else "Simpan Tugas")
                }
                if (state.sedangMengedit) {
                    OutlinedButton(
                        onClick = { onEvent(TugasEvent.BatalUbahTugas) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Batal")
                    }
                }
            }
        }
    }
}

@Composable
private fun DaftarTugas(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    when {
        state.sedangMemuat -> CircularProgressIndicator()
        state.daftarTugas.isEmpty() -> Text(
            text = "Belum ada tugas tercatat. Tambahkan mata kuliah lalu buat tugas pertamamu!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.daftarTugas.forEach { item ->
                KartuItemTugas(item = item, onEvent = onEvent)
            }
        }
    }
}

@Composable
private fun KartuItemTugas(
    item: TugasDenganMatkul,
    onEvent: (TugasEvent) -> Unit
) {
    val isSelesai = item.tugas.status == "Selesai"
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelesai) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelesai) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.mataKuliah.namaMatkul,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                FilterChip(
                    selected = !isSelesai,
                    onClick = { onEvent(TugasEvent.ToggleStatusTugas(item.tugas)) },
                    label = { Text(item.tugas.status) },
                    shape = RoundedCornerShape(8.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            Text(
                text = item.tugas.namaTugas,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Dosen: ${item.mataKuliah.dosen} • ${formatWaktu(item.tugas.dibuatPada)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { onEvent(TugasEvent.MulaiUbahTugas(item.tugas)) }) {
                    Text("Ubah", color = MaterialTheme.colorScheme.secondary)
                }
                TextButton(onClick = { onEvent(TugasEvent.HapusTugas(item.tugas.id)) }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

private fun formatWaktu(epochMillis: Long): String {
    val pemformat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return pemformat.format(Date(epochMillis))
}
