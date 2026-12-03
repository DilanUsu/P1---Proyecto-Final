package com.example.aulaguia

import com.example.aulaguia.data.entity.Grupo
import com.example.aulaguia.util.Agenda
import com.example.aulaguia.util.Horario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDateTime

class AgendaTest {
    private fun grupo(id: Int, dias: Set<DayOfWeek>, inicio: Int, fin: Int) = Grupo(
        id = id, nombre = "G$id", materia = "Materia $id", salonId = 0, salonNombre = "Sin salón",
        horario = "", semestre = "2026B",
        dias = dias.fold(0) { m, d -> m or Horario.bit(d) }, horaInicio = inicio, horaFin = fin
    )

    private val miercoles9am = LocalDateTime.of(2026, 11, 25, 9, 0)

    @Test
    fun avisoDeLaSiguienteClaseDelMismoDia() {
        val g = grupo(1, setOf(DayOfWeek.WEDNESDAY), 10 * 60, 12 * 60)
        val avisos = Agenda.siguientesAvisos(listOf(g), miercoles9am, 10)
        assertEquals(1, avisos.size)
        assertEquals(LocalDateTime.of(2026, 11, 25, 9, 50), Agenda.momentoDeAviso(avisos[0], 10))
    }

    @Test
    fun siYaPasoElAvisoBuscaLaSemanaSiguiente() {
        val g = grupo(1, setOf(DayOfWeek.WEDNESDAY), 9 * 60, 10 * 60)
        val avisos = Agenda.siguientesAvisos(listOf(g), miercoles9am, 10)
        assertEquals(LocalDateTime.of(2026, 12, 2, 9, 0), avisos.single().inicio)
    }

    @Test
    fun dosGruposALaMismaHoraSuenanJuntos() {
        val a = grupo(1, setOf(DayOfWeek.THURSDAY), 8 * 60, 9 * 60)
        val b = grupo(2, setOf(DayOfWeek.THURSDAY), 8 * 60, 10 * 60)
        val c = grupo(3, setOf(DayOfWeek.THURSDAY), 11 * 60, 12 * 60)
        val avisos = Agenda.siguientesAvisos(listOf(c, b, a), miercoles9am, 15)
        assertEquals(listOf(1, 2), avisos.map { it.grupo.id })
    }

    @Test
    fun gruposSinHorarioSeIgnoran() {
        val sinDias = grupo(1, emptySet(), 10 * 60, 11 * 60)
        val sinHora = grupo(2, setOf(DayOfWeek.WEDNESDAY), Horario.SIN_HORA, Horario.SIN_HORA)
        assertTrue(Agenda.siguientesAvisos(listOf(sinDias, sinHora), miercoles9am, 10).isEmpty())
        assertNull(Agenda.actualOSiguiente(listOf(sinDias, sinHora), miercoles9am))
    }

    @Test
    fun elWidgetMuestraLaClaseEnCurso() {
        val enCurso = grupo(1, setOf(DayOfWeek.WEDNESDAY), 8 * 60, 10 * 60)
        val despues = grupo(2, setOf(DayOfWeek.WEDNESDAY), 11 * 60, 12 * 60)
        assertEquals(1, Agenda.actualOSiguiente(listOf(despues, enCurso), miercoles9am)?.grupo?.id)
    }

    @Test
    fun etiquetasDeDia() {
        val hoy = miercoles9am.toLocalDate()
        assertEquals("Hoy", Agenda.etiquetaDia(hoy, hoy))
        assertEquals("Mañana", Agenda.etiquetaDia(hoy.plusDays(1), hoy))
        assertEquals("viernes 27", Agenda.etiquetaDia(hoy.plusDays(2), hoy))
    }

    @Test
    fun sinHoraDeFinSeTomaUnaHora() {
        val g = grupo(1, setOf(DayOfWeek.WEDNESDAY), 8 * 60 + 30, Horario.SIN_HORA)
        assertEquals(LocalDateTime.of(2026, 11, 25, 9, 30), Agenda.actualOSiguiente(listOf(g), miercoles9am)?.fin)
    }
}
