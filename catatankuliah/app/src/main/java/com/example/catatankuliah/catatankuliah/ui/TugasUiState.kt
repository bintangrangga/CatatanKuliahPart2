package com.example.catatankuliah.catatankuliah.ui

import com.example.catatankuliah.catatankuliah.data.MataKuliah
import com.example.catatankuliah.catatankuliah.data.Tugas
import com.example.catatankuliah.catatankuliah.data.TugasDenganMatkul

data class TugasUiState(
    val daftarMatkul: List<MataKuliah> = emptyList(),
    val daftarTugas: List<TugasDenganMatkul> = emptyList(),
    val namaMatkulInput: String = "",
    val dosenInput: String = "",
    val namaTugasInput: String = "",
    val matkulTerpilihId: Long? = null,
    val statusTerpilih: String = "Ditugaskan",
    val tugasYangDiedit: Tugas? = null,
    val namaMahasiswaInput: String = "",
    val namaMahasiswaTersimpan: String = "",
    val hanyaDitugaskan: Boolean = false,
    val sedangMemuat: Boolean = true,
    val pesan: String? = null
) {
    val sedangMengedit: Boolean get() = tugasYangDiedit != null
}
