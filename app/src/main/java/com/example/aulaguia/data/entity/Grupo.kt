package com.example.aulaguia.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.aulaguia.util.Horario

@Entity(
    tableName = "grupos",
    indices = [
        Index(value = ["salonId"]),
        Index(value = ["semestre"]),
        Index(value = ["usuarioId"])
    ]
)
data class Grupo(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val materia: String,
    val salonId: Int,
    val salonNombre: String,
    val horario: String,
    val semestre: String,
    val numAlumnos: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val dias: Int = 0,
    @ColumnInfo(defaultValue = "-1")
    val horaInicio: Int = Horario.SIN_HORA,
    @ColumnInfo(defaultValue = "-1")
    val horaFin: Int = Horario.SIN_HORA,
    @ColumnInfo(defaultValue = "0")
    val usuarioId: Int = 0
)

fun Grupo.diasDeClase(): Int = if (dias != 0) dias else Horario.diasDesdeTexto(horario)

val Grupo.tieneSalon: Boolean get() = salonId != 0
