package com.example.aulaguia.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.aulaguia.MainActivity
import com.example.aulaguia.data.AppDatabase
import com.example.aulaguia.data.entity.Salon
import com.example.aulaguia.data.entity.tieneSalon
import com.example.aulaguia.util.Agenda
import com.example.aulaguia.util.Horario
import com.example.aulaguia.util.Ocurrencia
import java.time.LocalDateTime

private data class DatosWidget(val sesion: Boolean, val clase: Ocurrencia?, val salon: Salon?, val ahora: LocalDateTime)

class WidgetProximaClase : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val datos = cargar(context)
        provideContent { Contenido(datos) }
    }

    private suspend fun cargar(context: Context): DatosWidget {
        val ahora = LocalDateTime.now()
        val db = AppDatabase.obtenerDatabase(context)
        val usuario = db.usuarioDao().usuarioActivo() ?: return DatosWidget(false, null, null, ahora)
        val clase = Agenda.actualOSiguiente(db.grupoDao().listaDeUsuario(usuario.id), ahora)
        val salon = clase?.grupo?.takeIf { it.tieneSalon }?.let { db.salonDao().obtenerPorId(it.salonId, usuario.id) }
        return DatosWidget(true, clase, salon, ahora)
    }

    companion object {
        suspend fun actualizar(context: Context) {
            runCatching { WidgetProximaClase().updateAll(context) }
        }
    }
}

class WidgetProximaClaseReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = WidgetProximaClase()
}

private val CAFE = Color(0xFF6D4C2E)
private val ACENTO = Color(0xFFD4A574)
private val CREMA = Color(0xFFF5E6D3)

@Composable
private fun Contenido(datos: DatosWidget) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(CAFE)
            .cornerRadius(20.dp)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        val clase = datos.clase
        val enCurso = clase != null && clase.inicio <= datos.ahora
        Texto(if (enCurso) "CLASE EN CURSO" else "PRÓXIMA CLASE", ACENTO, 11, negrita = true)
        Spacer(GlanceModifier.height(4.dp))

        when {
            !datos.sesion -> Texto("Inicia sesión en Aulateca", Color.White, 15, negrita = true)
            clase == null -> {
                Texto("Sin clases programadas", Color.White, 15, negrita = true)
                Texto("Agrega días y horas a tus grupos", CREMA, 12)
            }
            else -> {
                val g = clase.grupo
                Texto(g.materia, Color.White, 16, negrita = true)
                Texto(g.nombre, CREMA, 12)
                Spacer(GlanceModifier.height(6.dp))
                val horas = "${Horario.formatoHora(g.horaInicio)} - ${clase.fin.toLocalTime()}"
                val cuando = if (enCurso) "Ahora · hasta ${clase.fin.toLocalTime()}"
                else "${Agenda.etiquetaDia(clase.inicio.toLocalDate(), datos.ahora.toLocalDate())} · $horas"
                Texto(cuando, ACENTO, 13, negrita = true)
                val salon = datos.salon
                if (salon != null) {
                    Texto("${salon.nombre} · ${salon.edificio}, ${salon.piso}", Color.White, 13)
                    if (salon.referencia.isNotBlank()) Texto(salon.referencia, CREMA, 11)
                } else {
                    Texto("Sin salón asignado", CREMA, 13)
                }
            }
        }
    }
}

@Composable
private fun Texto(texto: String, color: Color, tamano: Int, negrita: Boolean = false) {
    Text(
        text = texto,
        maxLines = 1,
        style = TextStyle(
            color = ColorProvider(color),
            fontSize = tamano.sp,
            fontWeight = if (negrita) FontWeight.Bold else FontWeight.Normal
        )
    )
}
