package com.example.catatankuliah.catatankuliah.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TugasDao {
    @Transaction
    @Query("SELECT * FROM tugas ORDER BY dibuat_pada DESC")
    fun amatiSemua(): Flow<List<TugasDenganMatkul>>

    @Transaction
    @Query("SELECT * FROM tugas WHERE status = 'Ditugaskan' ORDER BY dibuat_pada DESC")
    fun amatiDitugaskan(): Flow<List<TugasDenganMatkul>>

    @Insert
    fun sisipkan(tugas: Tugas): Long

    @Update
    fun perbarui(tugas: Tugas): Int

    @Query("DELETE FROM tugas WHERE id = :id")
    fun hapusById(id: Long): Int
}
