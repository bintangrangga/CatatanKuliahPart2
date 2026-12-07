package com.example.catatankuliah.catatankuliah.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MataKuliahDao {
    @Query("SELECT * FROM mata_kuliah ORDER BY nama_matkul ASC")
    fun amatiSemua(): Flow<List<MataKuliah>>

    @Insert
    fun sisipkan(mataKuliah: MataKuliah): Long

    @Query("DELETE FROM mata_kuliah WHERE id = :id")
    fun hapusById(id: Long): Int
}
