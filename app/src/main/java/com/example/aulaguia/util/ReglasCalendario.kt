package com.example.aulaguia.util

import com.example.aulaguia.data.entity.Grupo
import com.example.aulaguia.data.entity.Salon
import com.example.aulaguia.data.entity.diasDeClase
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

data class ClaseCalendario(
    val grupoId: Int,
    val titulo: String,
    val lugar: String,
    val descripcion: String,
    val inicio: LocalDateTime,
    val duracionMinutos: Int,
    val regla: String
)

object ReglasCalendario {
    const val MARCA = "Agregado desde Aulateca"

    private val CODIGOS = mapOf(
        DayOfWeek.MONDAY to "MO", DayOfWeek.TUESDAY to "TU", DayOfWeek.WEDNESDAY to "WE",
        DayOfWeek.THURSDAY to "TH", DayOfWeek.FRIDAY to "FR", DayOfWeek.SATURDAY to "SA", DayOfWeek.SUNDAY to "SU"
    )
    private val FORMATO_UNTIL = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")

    fun finDeSemestreSugerido(hoy: LocalDate): LocalDate = when {
        hoy.monthValue <= 6 -> LocalDate.of(hoy.year, 6, 30)
        hoy <= LocalDate.of(hoy.year, 12, 15) -> LocalDate.of(hoy.year, 12, 15)
        else -> LocalDate.of(hoy.year + 1, 6, 30)
    }

    fun regla(dias: Int, hasta: LocalDate, zona: ZoneId): String {
        val byDay = DayOfWeek.entries.filter { Horario.contiene(dias, it) }.joinToString(",") { CODIGOS.getValue(it) }
        val until = hasta.atTime(23, 59, 59).atZone(zona).withZoneSameInstant(ZoneOffset.UTC).format(FORMATO_UNTIL)
        return "FREQ=WEEKLY;BYDAY=$byDay;UNTIL=$until"
    }

    fun primerDia(dias: Int, hoy: LocalDate): LocalDate? =
        (0L..6L).map { hoy.plusDays(it) }.firstOrNull { Horario.contiene(dias, it.dayOfWeek) }

    fun clase(grupo: Grupo, salon: Salon?, hoy: LocalDate, hasta: LocalDate, zona: ZoneId): ClaseCalendario? {
        val dias = grupo.diasDeClase()
        if (dias == 0 || grupo.horaInicio < 0) return null
        val dia = primerDia(dias, hoy) ?: return null
        if (dia > hasta) return null

        val duracion = if (grupo.horaFin > grupo.horaInicio) grupo.horaFin - grupo.horaInicio else 60
        val lugar = salon?.let { "${it.nombre}, ${it.edificio}, ${it.piso}" }
            ?: grupo.salonNombre.takeIf { grupo.salonId != 0 }.orEmpty()
        val descripcion = buildString {
            append("Grupo ${grupo.nombre}")
            if (grupo.numAlumnos > 0) append(" · ${grupo.numAlumnos} alumnos")
            salon?.referencia?.takeIf { it.isNotBlank() }?.let { append("\nCómo llegar: ").append(it) }
            append("\n\n").append(MARCA)
        }
        return ClaseCalendario(
            grupoId = grupo.id,
            titulo = "${grupo.materia} · ${grupo.nombre}",
            lugar = lugar,
            descripcion = descripcion,
            inicio = dia.atStartOfDay().plusMinutes(grupo.horaInicio.toLong()),
            duracionMinutos = duracion,
            regla = regla(dias, hasta, zona)
        )
    }
}
