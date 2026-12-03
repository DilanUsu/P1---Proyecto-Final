package com.example.aulaguia

import com.example.aulaguia.data.entity.Grupo
import com.example.aulaguia.data.entity.Salon
import com.example.aulaguia.util.Horario
import com.example.aulaguia.util.ReglasCalendario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class ReglasCalendarioTest {
    private val guadalajara = ZoneId.of("America/Mexico_City")
    private val miercoles = LocalDate.of(2026, 11, 25)
    private val hasta = LocalDate.of(2026, 12, 15)

    private fun grupo(dias: Set<DayOfWeek>, inicio: Int, fin: Int, salonId: Int = 1) = Grupo(
        id = 4, nombre = "5A", materia = "Desarrollo Móvil", salonId = salonId, salonNombre = "Aula 102 (Edificio A)",
        horario = "", semestre = "2026B", numAlumnos = 32,
        dias = dias.fold(0) { m, d -> m or Horario.bit(d) }, horaInicio = inicio, horaFin = fin
    )

    private val salon = Salon(
        id = 1, nombre = "Aula 102", edificio = "Edificio A", piso = "Planta baja", referencia = "Junto a la biblioteca"
    )

    @Test
    fun reglaSemanalConFinEnUtc() {
        val dias = Horario.bit(DayOfWeek.MONDAY) or Horario.bit(DayOfWeek.WEDNESDAY)
        assertEquals("FREQ=WEEKLY;BYDAY=MO,WE;UNTIL=20261216T055959Z", ReglasCalendario.regla(dias, hasta, guadalajara))
    }

    @Test
    fun elEventoEmpiezaElPrimerDiaDeClaseDesdeHoy() {
        val c = ReglasCalendario.clase(grupo(setOf(DayOfWeek.FRIDAY, DayOfWeek.MONDAY), 8 * 60, 10 * 60), salon, miercoles, hasta, guadalajara)!!
        assertEquals(LocalDateTime.of(2026, 11, 27, 8, 0), c.inicio)
        assertEquals(120, c.duracionMinutos)
        assertEquals("Desarrollo Móvil · 5A", c.titulo)
        assertEquals("Aula 102, Edificio A, Planta baja", c.lugar)
        assertTrue(c.descripcion.contains("Junto a la biblioteca"))
        assertTrue(c.descripcion.endsWith(ReglasCalendario.MARCA))
    }

    @Test
    fun hoyCuentaSiHayClaseHoy() {
        val c = ReglasCalendario.clase(grupo(setOf(DayOfWeek.WEDNESDAY), 18 * 60, 19 * 60), salon, miercoles, hasta, guadalajara)!!
        assertEquals(miercoles, c.inicio.toLocalDate())
    }

    @Test
    fun sinHorarioOFechaPasadaNoSeExporta() {
        assertNull(ReglasCalendario.clase(grupo(emptySet(), 8 * 60, 9 * 60), salon, miercoles, hasta, guadalajara))
        assertNull(ReglasCalendario.clase(grupo(setOf(DayOfWeek.MONDAY), Horario.SIN_HORA, Horario.SIN_HORA), salon, miercoles, hasta, guadalajara))
        assertNull(ReglasCalendario.clase(grupo(setOf(DayOfWeek.MONDAY), 8 * 60, 9 * 60), salon, miercoles, LocalDate.of(2026, 11, 28), guadalajara))
    }

    @Test
    fun sinHoraDeFinDuraUnaHoraYSinSalonNoHayLugar() {
        val c = ReglasCalendario.clase(grupo(setOf(DayOfWeek.THURSDAY), 9 * 60, Horario.SIN_HORA, salonId = 0), null, miercoles, hasta, guadalajara)!!
        assertEquals(60, c.duracionMinutos)
        assertEquals("", c.lugar)
    }

    @Test
    fun finDeSemestreSugerido() {
        assertEquals(LocalDate.of(2026, 6, 30), ReglasCalendario.finDeSemestreSugerido(LocalDate.of(2026, 2, 10)))
        assertEquals(LocalDate.of(2026, 12, 15), ReglasCalendario.finDeSemestreSugerido(miercoles))
        assertEquals(LocalDate.of(2027, 6, 30), ReglasCalendario.finDeSemestreSugerido(LocalDate.of(2026, 12, 20)))
    }
}
