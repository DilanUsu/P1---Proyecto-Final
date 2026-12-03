package com.example.aulaguia.util

import com.example.aulaguia.data.entity.Grupo
import com.example.aulaguia.data.entity.diasDeClase
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class Ocurrencia(val grupo: Grupo, val inicio: LocalDateTime, val fin: LocalDateTime)

object Agenda {
    private const val DIAS_A_REVISAR = 8L

    private const val DURACION_POR_DEFECTO = 60L

    fun ocurrencias(grupos: List<Grupo>, desde: LocalDate, dias: Long = DIAS_A_REVISAR): List<Ocurrencia> {
        val conHorario = grupos.filter { it.horaInicio >= 0 && it.diasDeClase() != 0 }
        return (0 until dias).flatMap { i ->
            val fecha = desde.plusDays(i)
            conHorario
                .filter { Horario.contiene(it.diasDeClase(), fecha.dayOfWeek) }
                .map { g ->
                    val inicio = fecha.atStartOfDay().plusMinutes(g.horaInicio.toLong())
                    val fin = if (g.horaFin > g.horaInicio) {
                        fecha.atStartOfDay().plusMinutes(g.horaFin.toLong())
                    } else {
                        inicio.plusMinutes(DURACION_POR_DEFECTO)
                    }
                    Ocurrencia(g, inicio, fin)
                }
        }.sortedWith(compareBy({ it.inicio }, { it.grupo.nombre }))
    }

    fun actualOSiguiente(grupos: List<Grupo>, ahora: LocalDateTime): Ocurrencia? =
        ocurrencias(grupos, ahora.toLocalDate()).firstOrNull { it.fin > ahora }

    fun siguientesAvisos(grupos: List<Grupo>, ahora: LocalDateTime, minutosAntes: Int): List<Ocurrencia> {
        val pendientes = ocurrencias(grupos, ahora.toLocalDate())
            .filter { momentoDeAviso(it, minutosAntes) > ahora }
        val primero = pendientes.firstOrNull() ?: return emptyList()
        return pendientes.filter { it.inicio == primero.inicio }
    }

    private val FORMATO_DIA = DateTimeFormatter.ofPattern("EEEE d", Locale.forLanguageTag("es-MX"))

    fun etiquetaDia(fecha: LocalDate, hoy: LocalDate): String = when (fecha) {
        hoy -> "Hoy"
        hoy.plusDays(1) -> "Mañana"
        else -> fecha.format(FORMATO_DIA)
    }

    fun momentoDeAviso(o: Ocurrencia, minutosAntes: Int): LocalDateTime =
        o.inicio.minusMinutes(minutosAntes.toLong())
}
