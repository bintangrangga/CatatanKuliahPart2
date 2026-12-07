package com.example.catatankuliah.catatankuliah.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatankuliah.catatankuliah.data.PengaturanDataStore
import com.example.catatankuliah.catatankuliah.data.TugasDatabase
import com.example.catatankuliah.catatankuliah.data.TugasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TugasViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TugasDatabase.getInstance(application)
    private val repository = TugasRepository(
        matkulDao = db.mataKuliahDao(),
        tugasDao = db.tugasDao(),
        pengaturan = PengaturanDataStore(application)
    )

    private val _uiState = MutableStateFlow(TugasUiState())
    val uiState: StateFlow<TugasUiState> = _uiState.asStateFlow()

    private var namaInputSudahDisiapkan = false

    init {
        viewModelScope.launch {
            combine(
                repository.daftarMatkul,
                repository.daftarTugas,
                repository.namaMahasiswa,
                repository.hanyaDitugaskan
            ) { matkul, tugas, nama, filter ->
                Quad(matkul, tugas, nama, filter)
            }.collect { (matkul, tugas, nama, filter) ->
                _uiState.update { state ->
                    val namaInput = if (namaInputSudahDisiapkan) state.namaMahasiswaInput else nama
                    namaInputSudahDisiapkan = true
                    val defaultMatkulId = state.matkulTerpilihId?.takeIf { id ->
                        matkul.any { it.id == id }
                    } ?: matkul.firstOrNull()?.id

                    state.copy(
                        daftarMatkul = matkul,
                        daftarTugas = tugas,
                        namaMahasiswaTersimpan = nama,
                        namaMahasiswaInput = namaInput,
                        hanyaDitugaskan = filter,
                        matkulTerpilihId = defaultMatkulId,
                        sedangMemuat = false
                    )
                }
            }
        }
    }

    fun onEvent(event: TugasEvent) {
        when (event) {
            is TugasEvent.NamaMatkulBerubah ->
                _uiState.update { it.copy(namaMatkulInput = event.nilai, pesan = null) }
            is TugasEvent.DosenBerubah ->
                _uiState.update { it.copy(dosenInput = event.nilai, pesan = null) }
            TugasEvent.SimpanMatkul -> simpanMatkul()
            is TugasEvent.HapusMatkul -> viewModelScope.launch {
                repository.hapusMatkul(event.id)
                _uiState.update { it.copy(pesan = "Mata kuliah dihapus") }
            }

            is TugasEvent.NamaTugasBerubah ->
                _uiState.update { it.copy(namaTugasInput = event.nilai, pesan = null) }
            is TugasEvent.PilihMatkul ->
                _uiState.update { it.copy(matkulTerpilihId = event.matkulId, pesan = null) }
            is TugasEvent.PilihStatus ->
                _uiState.update { it.copy(statusTerpilih = event.status, pesan = null) }
            TugasEvent.SimpanTugas -> simpanTugas()
            is TugasEvent.MulaiUbahTugas -> _uiState.update {
                it.copy(
                    tugasYangDiedit = event.tugas,
                    namaTugasInput = event.tugas.namaTugas,
                    matkulTerpilihId = event.tugas.matkulId,
                    statusTerpilih = event.tugas.status,
                    pesan = null
                )
            }
            TugasEvent.BatalUbahTugas -> _uiState.update {
                it.copy(
                    tugasYangDiedit = null,
                    namaTugasInput = "",
                    statusTerpilih = "Ditugaskan",
                    pesan = null
                )
            }
            is TugasEvent.HapusTugas -> viewModelScope.launch {
                repository.hapusTugas(event.id)
                _uiState.update { state ->
                    val sedangDiedit = state.tugasYangDiedit?.id == event.id
                    state.copy(
                        tugasYangDiedit = if (sedangDiedit) null else state.tugasYangDiedit,
                        namaTugasInput = if (sedangDiedit) "" else state.namaTugasInput,
                        pesan = "Tugas dihapus"
                    )
                }
            }
            is TugasEvent.ToggleStatusTugas -> viewModelScope.launch {
                val statusBaru = if (event.tugas.status == "Ditugaskan") "Selesai" else "Ditugaskan"
                repository.ubahTugas(event.tugas.copy(status = statusBaru))
            }

            is TugasEvent.NamaMahasiswaBerubah ->
                _uiState.update { it.copy(namaMahasiswaInput = event.nilai) }
            TugasEvent.SimpanNamaMahasiswa -> viewModelScope.launch {
                repository.simpanNama(_uiState.value.namaMahasiswaInput)
                _uiState.update { it.copy(pesan = "Nama mahasiswa tersimpan") }
            }
            is TugasEvent.FilterDitugaskanBerubah -> viewModelScope.launch {
                repository.simpanFilterDitugaskan(event.aktif)
            }
        }
    }

    private fun simpanMatkul() {
        val state = _uiState.value
        if (state.namaMatkulInput.isBlank() || state.dosenInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Nama mata kuliah dan dosen tidak boleh kosong") }
            return
        }
        viewModelScope.launch {
            repository.tambahMatkul(state.namaMatkulInput.trim(), state.dosenInput.trim())
            _uiState.update {
                it.copy(
                    namaMatkulInput = "",
                    dosenInput = "",
                    pesan = "Mata kuliah ditambahkan"
                )
            }
        }
    }

    private fun simpanTugas() {
        val state = _uiState.value
        val matkulId = state.matkulTerpilihId
        if (matkulId == null) {
            _uiState.update { it.copy(pesan = "Tambahkan dan pilih mata kuliah terlebih dahulu") }
            return
        }
        if (state.namaTugasInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Nama tugas tidak boleh kosong") }
            return
        }

        val namaTugas = state.namaTugasInput.trim()
        val status = state.statusTerpilih
        val yangDiedit = state.tugasYangDiedit

        viewModelScope.launch {
            if (yangDiedit == null) {
                repository.tambahTugas(namaTugas, matkulId, status)
                _uiState.update {
                    it.copy(
                        namaTugasInput = "",
                        statusTerpilih = "Ditugaskan",
                        pesan = "Tugas berhasil disimpan"
                    )
                }
            } else {
                repository.ubahTugas(
                    yangDiedit.copy(
                        namaTugas = namaTugas,
                        matkulId = matkulId,
                        status = status
                    )
                )
                _uiState.update {
                    it.copy(
                        namaTugasInput = "",
                        statusTerpilih = "Ditugaskan",
                        tugasYangDiedit = null,
                        pesan = "Tugas berhasil diperbarui"
                    )
                }
            }
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
