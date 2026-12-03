package com.example.aulaguia.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notas",
    indices = [
        Index(value = ["salonId"]),
        Index(value = ["fecha"])
    ]
)
data class Nota(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val salonId: Int,
    val contenido: String,
    val fecha: Long = System.currentTimeMillis()
)
