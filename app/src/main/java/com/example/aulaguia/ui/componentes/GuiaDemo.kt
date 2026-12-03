package com.example.aulaguia.ui.componentes

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import com.example.aulaguia.ui.theme.CafeAcento
import com.example.aulaguia.ui.theme.CafePrimario
import kotlinx.coroutines.delay

data class PasoGuia(val objetivo: String, val titulo: String, val texto: String)

class EstadoGuia {
    val objetivos = mutableStateMapOf<String, Rect>()
}

val LocalGuia = staticCompositionLocalOf<EstadoGuia?> { null }

fun Modifier.guia(clave: String): Modifier = composed {
    val estado = LocalGuia.current
    if (estado == null) {
        Modifier
    } else {
        DisposableEffect(estado, clave) {
            onDispose { estado.objetivos.remove(clave) }
        }
        Modifier.onGloballyPositioned { estado.objetivos[clave] = it.boundsInRoot() }
    }
}

object GuiaDemo {
    private const val ARCHIVO = "guia_demo"

    private fun prefs(context: Context) = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    fun vista(context: Context, pantalla: String): Boolean = prefs(context).getBoolean(pantalla, false)

    fun marcarVista(context: Context, pantalla: String) = prefs(context).edit { putBoolean(pantalla, true) }

    fun reiniciar(context: Context) = prefs(context).edit { clear() }
}

@Composable
fun RecorridoGuia(pantalla: String, pasos: List<PasoGuia>, activa: Boolean = true) {
    val estado = LocalGuia.current ?: return
    val context = LocalContext.current
    var indice by rememberSaveable(pantalla) {
        mutableIntStateOf(if (GuiaDemo.vista(context, pantalla)) -1 else 0)
    }
    var listo by remember { mutableStateOf(false) }

    LaunchedEffect(activa) {
        listo = false
        if (activa) {
            delay(500)
            listo = true
        }
    }

    val terminar = {
        indice = -1
        GuiaDemo.marcarVista(context, pantalla)
    }
    val visible = activa && listo && indice in pasos.indices

    BackHandler(enabled = visible) { terminar() }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(250)),
        exit = fadeOut(tween(200))
    ) {
        val posicion = indice.coerceIn(pasos.indices)
        val paso = pasos[posicion]
        CapaGuia(
            paso = paso,
            numero = posicion + 1,
            total = pasos.size,
            objetivo = estado.objetivos[paso.objetivo],
            onSiguiente = { if (indice < pasos.lastIndex) indice++ else terminar() },
            onSaltar = terminar
        )
    }
}

@Composable
private fun CapaGuia(
    paso: PasoGuia,
    numero: Int,
    total: Int,
    objetivo: Rect?,
    onSiguiente: () -> Unit,
    onSaltar: () -> Unit
) {
    var origen by remember { mutableStateOf(Offset.Zero) }
    var tamano by remember { mutableStateOf(IntSize.Zero) }
    val densidad = LocalDensity.current
    val margenSeguro = WindowInsets.safeDrawing

    val hueco = objetivo
        ?.translate(-origen)
        ?.inflate(with(densidad) { 6.dp.toPx() })
        ?.takeIf {
            tamano != IntSize.Zero && it.width > 1f && it.height > 1f &&
                it.top >= 0f && it.bottom <= tamano.height &&
                it.height < tamano.height * 0.6f
        }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned {
                origen = it.positionInRoot()
                tamano = it.size
            }
            .pointerInput(Unit) { detectTapGestures { } }
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawBehind {
                drawRect(Color.Black.copy(alpha = 0.7f))
                hueco?.let {
                    val radio = CornerRadius(16.dp.toPx())
                    drawRoundRect(Color.Transparent, it.topLeft, it.size, radio, blendMode = BlendMode.Clear)
                    drawRoundRect(CafeAcento, it.topLeft, it.size, radio, style = Stroke(3.dp.toPx()))
                }
            }
    ) {
        Layout(
            content = {
                BurbujaGuia(paso, numero, total, onSiguiente, onSaltar)
            },
            modifier = Modifier.fillMaxSize()
        ) { medibles, restricciones ->
            val lado = 20.dp.roundToPx()
            val espacio = 14.dp.roundToPx()
            val arriba = margenSeguro.getTop(this) + lado
            val abajo = margenSeguro.getBottom(this) + lado
            val ancho = (restricciones.maxWidth - lado * 2).coerceAtMost(420.dp.roundToPx())
            val burbuja = medibles.first().measure(Constraints(minWidth = ancho, maxWidth = ancho))
            val alto = restricciones.maxHeight
            val deseada = when {
                hueco == null -> (alto - burbuja.height) / 2
                hueco.center.y < alto / 2f -> hueco.bottom.toInt() + espacio
                else -> hueco.top.toInt() - espacio - burbuja.height
            }
            val y = deseada.coerceIn(arriba, (alto - abajo - burbuja.height).coerceAtLeast(arriba))
            val x = (restricciones.maxWidth - ancho) / 2
            layout(restricciones.maxWidth, alto) { burbuja.place(x, y) }
        }
    }
}

@Composable
private fun BurbujaGuia(
    paso: PasoGuia,
    numero: Int,
    total: Int,
    onSiguiente: () -> Unit,
    onSaltar: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = CafeAcento,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Guía · $numero de $total",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.size(6.dp))
            Text(
                text = paso.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.size(4.dp))
            Text(
                text = paso.texto,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.size(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (numero < total) {
                    TextButton(onClick = onSaltar) { Text("Saltar") }
                } else {
                    Spacer(Modifier.size(1.dp))
                }
                Button(
                    onClick = onSiguiente,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CafePrimario, contentColor = Color.White)
                ) {
                    Text(if (numero < total) "Siguiente" else "Entendido")
                }
            }
        }
    }
}
