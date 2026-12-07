package com.example.catatankuliah.catatankuliah.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.withContext

class TugasRepository(
    private val matkulDao: MataKuliahDao,
    private val tugasDao: TugasDao,
    private val pengaturan: PengaturanDataStore
) {
    val daftarMatkul: Flow<List<MataKuliah>> = matkulDao.amatiSemua()
    val namaMahasiswa: Flow<String> = pengaturan.namaMahasiswa
    val hanyaDitugaskan: Flow<Boolean> = pengaturan.hanyaDitugaskan

    @OptIn(ExperimentalCoroutinesApi::class)
    val daftarTugas: Flow<List<TugasDenganMatkul>> = pengaturan.hanyaDitugaskan.flatMapLatest { filter ->
        if (filter) {
            tugasDao.amatiDitugaskan()
        } else {
            tugasDao.amatiSemua()
        }
    }

    suspend fun tambahMatkul(namaMatkul: String, dosen: String) = withContext(Dispatchers.IO) {
        matkulDao.sisipkan(MataKuliah(namaMatkul = namaMatkul, dosen = dosen))
    }

    suspend fun hapusMatkul(id: Long) = withContext(Dispatchers.IO) {
        matkulDao.hapusById(id)
    }

    suspend fun tambahTugas(namaTugas: String, matkulId: Long, status: String) = withContext(Dispatchers.IO) {
        tugasDao.sisipkan(
            Tugas(
                namaTugas = namaTugas,
                matkulId = matkulId,
                status = status,
                dibuatPada = System.currentTimeMillis()
            )
        )
    }

    suspend fun ubahTugas(tugas: Tugas) = withContext(Dispatchers.IO) {
        tugasDao.perbarui(tugas)
    }

    suspend fun hapusTugas(id: Long) = withContext(Dispatchers.IO) {
        tugasDao.hapusById(id)
    }

    suspend fun simpanNama(nama: String) {
        pengaturan.simpanNama(nama)
    }

    suspend fun simpanFilterDitugaskan(aktif: Boolean) {
        pengaturan.simpanFilterDitugaskan(aktif)
    }
}
