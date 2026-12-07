package com.example.catatankuliah.catatankuliah.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pengaturanDataStore by preferencesDataStore(name = "pengaturan_tugas")

private object KunciPengaturan {
    val NAMA_MAHASISWA = stringPreferencesKey("nama_mahasiswa")
    val FILTER_DITUGASKAN = booleanPreferencesKey("filter_ditugaskan")
}

class PengaturanDataStore(private val context: Context) {
    val namaMahasiswa: Flow<String> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.NAMA_MAHASISWA] ?: ""
    }

    val hanyaDitugaskan: Flow<Boolean> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.FILTER_DITUGASKAN] ?: false
    }

    suspend fun simpanNama(nama: String) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.NAMA_MAHASISWA] = nama.trim()
        }
    }

    suspend fun simpanFilterDitugaskan(aktif: Boolean) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.FILTER_DITUGASKAN] = aktif
        }
    }
}
