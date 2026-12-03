package com.example.aulaguia.ui.componentes

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as ColorAndroid
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.example.aulaguia.data.entity.Salon
import com.example.aulaguia.util.CodigoQr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val LADO_FOTO_SALON = 1280

private val cacheFotosSalon = LruCache<String, ImageBitmap>(6)

suspend fun guardarFotoSalon(context: Context, origen: Uri): String? =
    guardarFoto(context, origen, CARPETA_FOTOS_SALONES, "salon", LADO_FOTO_SALON)

fun uriParaCamara(context: Context): Uri {
    val archivo = File(File(context.cacheDir, "camara").apply { mkdirs() }, "foto.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.archivos", archivo)
}

@Composable
fun FotoSalon(uri: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap by produceState(initialValue = cacheFotosSalon.get(uri), uri) {
        if (value != null) return@produceState
        value = withContext(Dispatchers.IO) {
            runCatching { decodificarBitmap(context, uri.toUri(), LADO_FOTO_SALON)?.asImageBitmap() }.getOrNull()
        }?.also { cacheFotosSalon.put(uri, it) }
    }
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        bitmap?.let {
            Image(it, contentDescription = "Foto del salón", contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        }
    }
}

suspend fun imagenQrSalon(salon: Salon): Bitmap = withContext(Dispatchers.Default) {
    val lado = 900
    val alto = lado + 220
    val matriz = CodigoQr.matriz(CodigoQr.texto(salon), lado)
    val pixeles = IntArray(lado * lado) { i ->
        if (matriz[i / lado][i % lado]) ColorAndroid.BLACK else ColorAndroid.WHITE
    }
    val bitmap = Bitmap.createBitmap(lado, alto, Bitmap.Config.ARGB_8888)
    bitmap.eraseColor(ColorAndroid.WHITE)
    bitmap.setPixels(pixeles, 0, lado, 0, 0, lado, lado)

    val canvas = Canvas(bitmap)
    val titulo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ColorAndroid.BLACK
        textSize = 64f
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    val subtitulo = Paint(titulo).apply { textSize = 40f; typeface = Typeface.DEFAULT }
    canvas.drawText(salon.nombre.take(28), lado / 2f, lado + 80f, titulo)
    canvas.drawText("${salon.edificio} · ${salon.piso}".take(42), lado / 2f, lado + 140f, subtitulo)
    canvas.drawText("Escanéalo con Aulateca", lado / 2f, lado + 195f, Paint(subtitulo).apply {
        textSize = 30f
        color = ColorAndroid.DKGRAY
    })
    bitmap
}

suspend fun compartirQrSalon(context: Context, salon: Salon) {
    val imagen = imagenQrSalon(salon)
    val uri = withContext(Dispatchers.IO) {
        val archivo = File(File(context.cacheDir, "qr").apply { mkdirs() }, "qr_salon.png")
        archivo.outputStream().use { imagen.compress(Bitmap.CompressFormat.PNG, 100, it) }
        FileProvider.getUriForFile(context, "${context.packageName}.archivos", archivo)
    }
    val enviar = Intent(Intent.ACTION_SEND)
        .setType("image/png")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .putExtra(Intent.EXTRA_TEXT, "Código QR de ${salon.nombre} (${salon.edificio}). Escanéalo con Aulateca.")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(enviar, "Compartir QR del salón"))
}
