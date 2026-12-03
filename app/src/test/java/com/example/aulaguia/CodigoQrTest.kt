package com.example.aulaguia

import com.example.aulaguia.data.entity.Salon
import com.example.aulaguia.util.CodigoQr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader

class CodigoQrTest {

    private val salon = Salon(
        id = 7, nombre = "Lab Cómputo 2", edificio = "Edificio B", piso = "2do Piso",
        referencia = "Frente a las escaleras, junto al baño", capacidad = 25,
        equipamiento = "25 computadoras, proyector", usuarioId = 3
    )

    @Test
    fun ida_y_vuelta_conserva_los_datos_y_los_acentos() {
        val leido = CodigoQr.leer(CodigoQr.texto(salon))!!.aSalon(usuarioId = 9)
        assertEquals(salon.copy(id = 0, usuarioId = 9), leido)
    }

    @Test
    fun textos_ajenos_no_se_aceptan() {
        assertNull(CodigoQr.leer("https://ejemplo.com"))
        assertNull(CodigoQr.leer("AULATECA-SALON:{no es json"))
        assertNull(CodigoQr.leer("""AULATECA-SALON:{"n":"","e":"A","p":"1","r":"x"}"""))
    }

    @Test
    fun la_matriz_es_cuadrada_y_tiene_cuadros_negros() {
        val m = CodigoQr.matriz(CodigoQr.texto(salon), 300)
        assertEquals(300, m.size)
        assertTrue(m.all { it.size == 300 })
        assertTrue(m.any { fila -> fila.any { it } })
    }

    @Test
    fun el_lector_zxing_de_la_app_lo_decodifica_con_acentos() {
        val texto = CodigoQr.texto(salon)
        val m = CodigoQr.matriz(texto, 400)
        val pixeles = IntArray(400 * 400) { i -> if (m[i / 400][i % 400]) 0xFF000000.toInt() else -1 }
        val imagen = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(400, 400, pixeles)))
        val leido = QRCodeReader().decode(imagen).text
        assertEquals(texto, leido)
        assertEquals("Lab Cómputo 2", CodigoQr.leer(leido)?.nombre)
    }
}
