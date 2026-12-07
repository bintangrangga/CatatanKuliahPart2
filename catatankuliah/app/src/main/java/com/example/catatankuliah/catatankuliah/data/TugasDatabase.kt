package com.example.catatankuliah.catatankuliah.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MataKuliah::class, Tugas::class],
    version = 1,
    exportSchema = false
)
abstract class TugasDatabase : RoomDatabase() {
    abstract fun mataKuliahDao(): MataKuliahDao
    abstract fun tugasDao(): TugasDao

    companion object {
        @Volatile
        private var INSTANCE: TugasDatabase? = null

        fun getInstance(context: Context): TugasDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TugasDatabase::class.java,
                    "tugas_kuliah.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
