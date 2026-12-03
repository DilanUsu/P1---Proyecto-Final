package com.example.aulaguia.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usuarios",
    indices = [
        Index(value = ["email"], unique = false),
        Index(value = ["estaActivo"])
    ]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val email: String,
    val contrasena: String,
    val fotoAvatar: String = "maestro_1",
    val fotoUri: String? = null,
    val estaActivo: Boolean = false
)
