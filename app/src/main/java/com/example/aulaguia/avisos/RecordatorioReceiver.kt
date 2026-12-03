package com.example.aulaguia.avisos

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.aulaguia.widget.WidgetProximaClase
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RecordatorioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Recordatorios.ACCION_AVISO) return
        val inicio = intent.getStringExtra(Recordatorios.EXTRA_INICIO)
            ?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() }
        trabajarEnSegundoPlano {
            if (inicio != null) Recordatorios.notificar(context, inicio)
            Recordatorios.programar(context)
            WidgetProximaClase.actualizar(context)
        }
    }
}

class ReprogramarReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        trabajarEnSegundoPlano {
            Recordatorios.programar(context)
            WidgetProximaClase.actualizar(context)
        }
    }
}

private fun BroadcastReceiver.trabajarEnSegundoPlano(bloque: suspend () -> Unit) {
    val pendiente = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
        try {
            bloque()
        } finally {
            pendiente.finish()
        }
    }
}
