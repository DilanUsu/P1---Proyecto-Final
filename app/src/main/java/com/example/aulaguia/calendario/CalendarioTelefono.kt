package com.example.aulaguia.calendario

import android.Manifest
import android.content.ContentProviderOperation
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.CalendarContract.Calendars
import android.provider.CalendarContract.Events
import androidx.core.content.ContextCompat
import com.example.aulaguia.util.ClaseCalendario
import com.example.aulaguia.util.ReglasCalendario
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class CalendarioDisponible(val id: Long, val nombre: String, val cuenta: String, val color: Int)

object CalendarioTelefono {
    private const val CUENTA_LOCAL = "Aulateca"

    val PERMISOS = arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR)

    fun tienePermiso(context: Context): Boolean = PERMISOS.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun calendarios(context: Context): List<CalendarioDisponible> = withContext(Dispatchers.IO) {
        val columnas = arrayOf(Calendars._ID, Calendars.CALENDAR_DISPLAY_NAME, Calendars.ACCOUNT_NAME, Calendars.CALENDAR_COLOR)
        val filtro = "${Calendars.VISIBLE} = 1 AND ${Calendars.CALENDAR_ACCESS_LEVEL} >= ${Calendars.CAL_ACCESS_CONTRIBUTOR}" +
            " AND NOT (${Calendars.ACCOUNT_NAME} = ? AND ${Calendars.ACCOUNT_TYPE} = ?)"
        val args = arrayOf(CUENTA_LOCAL, android.provider.CalendarContract.ACCOUNT_TYPE_LOCAL)
        context.contentResolver.query(Calendars.CONTENT_URI, columnas, filtro, args, "${Calendars.IS_PRIMARY} DESC")
            ?.use { c ->
                buildList {
                    while (c.moveToNext()) {
                        add(CalendarioDisponible(c.getLong(0), c.getString(1).orEmpty(), c.getString(2).orEmpty(), c.getInt(3)))
                    }
                }
            }.orEmpty()
    }

    suspend fun calendarioLocal(context: Context): Long = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        resolver.query(
            Calendars.CONTENT_URI, arrayOf(Calendars._ID),
            "${Calendars.ACCOUNT_NAME} = ? AND ${Calendars.ACCOUNT_TYPE} = ?",
            arrayOf(CUENTA_LOCAL, android.provider.CalendarContract.ACCOUNT_TYPE_LOCAL), null
        )?.use { if (it.moveToFirst()) return@withContext it.getLong(0) }

        val valores = ContentValues().apply {
            put(Calendars.ACCOUNT_NAME, CUENTA_LOCAL)
            put(Calendars.ACCOUNT_TYPE, android.provider.CalendarContract.ACCOUNT_TYPE_LOCAL)
            put(Calendars.NAME, CUENTA_LOCAL)
            put(Calendars.CALENDAR_DISPLAY_NAME, "Clases (Aulateca)")
            put(Calendars.CALENDAR_COLOR, 0xFF6D4C2E.toInt())
            put(Calendars.CALENDAR_ACCESS_LEVEL, Calendars.CAL_ACCESS_OWNER)
            put(Calendars.OWNER_ACCOUNT, CUENTA_LOCAL)
            put(Calendars.VISIBLE, 1)
            put(Calendars.SYNC_EVENTS, 1)
            put(Calendars.CALENDAR_TIME_ZONE, ZoneId.systemDefault().id)
        }
        val uri = Calendars.CONTENT_URI.buildUpon()
            .appendQueryParameter(android.provider.CalendarContract.CALLER_IS_SYNCADAPTER, "true")
            .appendQueryParameter(Calendars.ACCOUNT_NAME, CUENTA_LOCAL)
            .appendQueryParameter(Calendars.ACCOUNT_TYPE, android.provider.CalendarContract.ACCOUNT_TYPE_LOCAL)
            .build()
        val nuevo = resolver.insert(uri, valores) ?: error("No se pudo crear el calendario")
        nuevo.lastPathSegment!!.toLong()
    }

    private fun filtroPropios(context: Context): Pair<String, Array<String>> =
        "${Events.DELETED} = 0 AND (${Events.CUSTOM_APP_PACKAGE} = ? OR ${Events.DESCRIPTION} LIKE ?)" to
            arrayOf(context.packageName, "%${ReglasCalendario.MARCA}%")

    suspend fun contarPropios(context: Context): Int = withContext(Dispatchers.IO) {
        val (filtro, args) = filtroPropios(context)
        context.contentResolver.query(Events.CONTENT_URI, arrayOf(Events._ID), filtro, args, null)?.use { it.count } ?: 0
    }

    suspend fun quitar(context: Context): Int = withContext(Dispatchers.IO) {
        val (filtro, args) = filtroPropios(context)
        context.contentResolver.delete(Events.CONTENT_URI, filtro, args)
    }

    suspend fun exportar(context: Context, calendarioId: Long, clases: List<ClaseCalendario>): Int =
        withContext(Dispatchers.IO) {
            quitar(context)
            val zona = ZoneId.systemDefault()
            val operaciones = ArrayList(clases.map { c ->
                ContentProviderOperation.newInsert(Events.CONTENT_URI)
                    .withValue(Events.CALENDAR_ID, calendarioId)
                    .withValue(Events.TITLE, c.titulo)
                    .withValue(Events.EVENT_LOCATION, c.lugar)
                    .withValue(Events.DESCRIPTION, c.descripcion)
                    .withValue(Events.DTSTART, c.inicio.atZone(zona).toInstant().toEpochMilli())
                    .withValue(Events.DURATION, "PT${c.duracionMinutos}M")
                    .withValue(Events.RRULE, c.regla)
                    .withValue(Events.EVENT_TIMEZONE, zona.id)
                    .withValue(Events.AVAILABILITY, Events.AVAILABILITY_BUSY)
                    .withValue(Events.CUSTOM_APP_PACKAGE, context.packageName)
                    .withValue(Events.CUSTOM_APP_URI, Uri.parse("aulateca://grupo/${c.grupoId}").toString())
                    .build()
            })
            context.contentResolver.applyBatch(android.provider.CalendarContract.AUTHORITY, operaciones).size
        }
}
