package com.example.aulaguia.util

import com.example.aulaguia.data.entity.Salon
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class SalonQr(
    @SerialName("n") val nombre: String,
    @SerialName("e") val edificio: String,
    @SerialName("p") val piso: String,
    @SerialName("r") val referencia: String,
    @SerialName("c") val capacidad: Int = 0,
    @SerialName("q") val equipamiento: String = ""
) {
    fun aSalon(usuarioId: Int) = Salon(
        nombre = nombre.trim(), edificio = edificio.trim(), piso = piso.trim(), referencia = referencia.trim(),
        capacidad = capacidad, equipamiento = equipamiento.trim(), usuarioId = usuarioId
    )
}

object CodigoQr {
    private const val PREFIJO = "AULATECA-SALON:"
    private val json = Json { ignoreUnknownKeys = true }

    fun texto(salon: Salon): String = PREFIJO + json.encodeToString(
        SalonQr.serializer(),
        SalonQr(salon.nombre, salon.edificio, salon.piso, salon.referencia, salon.capacidad, salon.equipamiento)
    )

    fun leer(texto: String): SalonQr? {
        if (!texto.startsWith(PREFIJO)) return null
        return runCatching { json.decodeFromString(SalonQr.serializer(), texto.removePrefix(PREFIJO)) }
            .getOrNull()
            ?.takeIf { it.nombre.isNotBlank() && it.edificio.isNotBlank() }
    }

    fun matriz(texto: String, lado: Int): Array<BooleanArray> {
        val bits = QRCodeWriter().encode(
            texto, BarcodeFormat.QR_CODE, lado, lado,
            mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.MARGIN to 1,
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M
            )
        )
        return Array(bits.height) { y -> BooleanArray(bits.width) { x -> bits[x, y] } }
    }
}
