package com.example.catatankuliah.catatankuliah.ui

import com.example.catatankuliah.catatankuliah.data.Tugas

sealed interface TugasEvent {
    data class NamaMatkulBerubah(val nilai: String) : TugasEvent
    data class DosenBerubah(val nilai: String) : TugasEvent
    data object SimpanMatkul : TugasEvent
    data class HapusMatkul(val id: Long) : TugasEvent

    data class NamaTugasBerubah(val nilai: String) : TugasEvent
    data class PilihMatkul(val matkulId: Long) : TugasEvent
    data class PilihStatus(val status: String) : TugasEvent
    data object SimpanTugas : TugasEvent
    data class MulaiUbahTugas(val tugas: Tugas) : TugasEvent
    data object BatalUbahTugas : TugasEvent
    data class HapusTugas(val id: Long) : TugasEvent
    data class ToggleStatusTugas(val tugas: Tugas) : TugasEvent

    data class NamaMahasiswaBerubah(val nilai: String) : TugasEvent
    data object SimpanNamaMahasiswa : TugasEvent
    data class FilterDitugaskanBerubah(val aktif: Boolean) : TugasEvent
}
