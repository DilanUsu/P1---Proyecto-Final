package com.example.aulaguia.avisos

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.aulaguia.MainActivity
import com.example.aulaguia.R
import com.example.aulaguia.data.AppDatabase
import com.example.aulaguia.data.entity.Grupo
import com.example.aulaguia.data.entity.tieneSalon
import com.example.aulaguia.util.Agenda
import com.example.aulaguia.util.Horario
import com.example.aulaguia.util.Ocurrencia
import java.time.LocalDateTime
import java.time.ZoneId

object Recordatorios {
    private const val CANAL = "clases"
    const val ACCION_AVISO = "com.example.aulaguia.AVISO_CLASE"
    const val EXTRA_INICIO = "inicio"
    const val EXTRA_SALON = "salonId"
    private const val ID_PRUEBA = -1

    fun crearCanal(context: Context) {
        val canal = NotificationChannel(CANAL, "Avisos de clase", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Te recuerda a qué salón ir antes de cada clase"
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    fun puedeNotificar(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED)

    fun alarmasExactas(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    private fun intentAlarma(context: Context, inicio: LocalDateTime?): PendingIntent {
        val intent = Intent(context, RecordatorioReceiver::class.java).setAction(ACCION_AVISO)
        if (inicio != null) intent.putExtra(EXTRA_INICIO, inicio.toString())
        return PendingIntent.getBroadcast(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private suspend fun gruposDeLaSesion(context: Context): Pair<Int, List<Grupo>>? {
        val db = AppDatabase.obtenerDatabase(context)
        val usuario = db.usuarioDao().usuarioActivo() ?: return null
        return usuario.id to db.grupoDao().listaDeUsuario(usuario.id)
    }

    suspend fun programar(context: Context) {
        val alarmas = context.getSystemService(AlarmManager::class.java)
        alarmas.cancel(intentAlarma(context, null))
        if (!Ajustes.avisosActivos(context)) return

        val (_, grupos) = gruposDeLaSesion(context) ?: return
        val minutos = Ajustes.minutosAntes(context)
        val siguiente = Agenda.siguientesAvisos(grupos, LocalDateTime.now(), minutos).firstOrNull() ?: return

        val disparo = Agenda.momentoDeAviso(siguiente, minutos)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val pendiente = intentAlarma(context, siguiente.inicio)
        if (alarmasExactas(context)) {
            alarmas.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, disparo, pendiente)
        } else {
            alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, disparo, pendiente)
        }
    }

    suspend fun notificar(context: Context, inicio: LocalDateTime) {
        val (usuarioId, grupos) = gruposDeLaSesion(context) ?: return
        val ahora = LocalDateTime.now()
        Agenda.ocurrencias(grupos, inicio.toLocalDate(), dias = 1)
            .filter { it.inicio == inicio && it.fin > ahora }
            .forEach { mostrar(context, usuarioId, it, ahora) }
    }

    suspend fun probar(context: Context): Boolean {
        val (usuarioId, grupos) = gruposDeLaSesion(context) ?: return false
        val proxima = Agenda.actualOSiguiente(grupos, LocalDateTime.now()) ?: return false
        mostrar(context, usuarioId, proxima, LocalDateTime.now(), idNotificacion = ID_PRUEBA)
        return true
    }

    private suspend fun mostrar(
        context: Context,
        usuarioId: Int,
        o: Ocurrencia,
        ahora: LocalDateTime,
        idNotificacion: Int = o.grupo.id
    ) {
        if (!puedeNotificar(context)) return
        crearCanal(context)
        val g = o.grupo
        val salon = if (g.tieneSalon) {
            AppDatabase.obtenerDatabase(context).salonDao().obtenerPorId(g.salonId, usuarioId)
        } else null

        val hora = Horario.formatoHora(g.horaInicio)
        val cuando = when {
            o.inicio <= ahora -> "Ya empezó (${hora})"
            o.inicio.toLocalDate() == ahora.toLocalDate() -> {
                val faltan = java.time.Duration.between(ahora, o.inicio).toMinutes().coerceAtLeast(1)
                "Empieza a las $hora (en $faltan min)"
            }
            else -> "${Agenda.etiquetaDia(o.inicio.toLocalDate(), ahora.toLocalDate())} a las $hora"
        }
        val lugar = salon?.let { "${it.nombre} · ${it.edificio}, ${it.piso}" } ?: "Sin salón asignado"
        val detalle = buildString {
            appendLine(cuando)
            append(lugar)
            salon?.referencia?.takeIf { it.isNotBlank() }?.let { append("\n").append(it) }
        }

        val abrir = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (salon != null) abrir.putExtra(EXTRA_SALON, salon.id)
        val alTocar = PendingIntent.getActivity(
            context, idNotificacion, abrir, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(0xFF6D4C2E.toInt())
            .setContentTitle("${g.materia} · ${g.nombre}")
            .setContentText("$cuando · $lugar")
            .setStyle(NotificationCompat.BigTextStyle().bigText(detalle))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(alTocar)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(idNotificacion, notificacion)
        } catch (_: SecurityException) {
        }
    }
}
