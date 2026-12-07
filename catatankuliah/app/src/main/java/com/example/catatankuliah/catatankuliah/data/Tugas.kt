package com.example.catatankuliah.catatankuliah.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "tugas",
    foreignKeys = [
        ForeignKey(
            entity = MataKuliah::class,
            parentColumns = ["id"],
            childColumns = ["matkul_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["matkul_id"])]
)
data class Tugas(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "nama_tugas")
    val namaTugas: String,
    @ColumnInfo(name = "matkul_id")
    val matkulId: Long,
    val status: String = "Ditugaskan",
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: Long = 0L
)

data class TugasDenganMatkul(
    @Embedded val tugas: Tugas,
    @Relation(
        parentColumn = "matkul_id",
        entityColumn = "id"
    )
    val mataKuliah: MataKuliah
)
