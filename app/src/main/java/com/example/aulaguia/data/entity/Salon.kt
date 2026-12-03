package com.example.aulaguia.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "salones", indices = [Index(value = ["usuarioId"])])
data class Salon(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val edificio: String,
    val piso: String,
    val referencia: String,
    val capacidad: Int = 0,
    val equipamiento: String = "",
    @ColumnInfo(defaultValue = "0")
    val usuarioId: Int = 0,
    val fotoUri: String? = null
)

fun Salon.etiqueta(): String = "$nombre ($edificio)"
