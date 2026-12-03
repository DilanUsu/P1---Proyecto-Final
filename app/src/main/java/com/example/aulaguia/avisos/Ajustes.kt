package com.example.aulaguia.avisos

import android.content.Context
import androidx.core.content.edit

object Ajustes {
    private const val ARCHIVO = "ajustes"
    private const val AVISOS_ACTIVOS = "avisos_activos"
    private const val MINUTOS_ANTES = "minutos_antes"
    private const val PERMISO_PEDIDO = "permiso_notificaciones_pedido"

    val OPCIONES_MINUTOS = listOf(5, 10, 15, 30)

    private fun prefs(context: Context) = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    fun avisosActivos(context: Context): Boolean = prefs(context).getBoolean(AVISOS_ACTIVOS, true)

    fun minutosAntes(context: Context): Int = prefs(context).getInt(MINUTOS_ANTES, 10)

    fun guardar(context: Context, activos: Boolean, minutos: Int) = prefs(context).edit {
        putBoolean(AVISOS_ACTIVOS, activos)
        putInt(MINUTOS_ANTES, minutos)
    }

    fun permisoYaPedido(context: Context): Boolean = prefs(context).getBoolean(PERMISO_PEDIDO, false)

    fun marcarPermisoPedido(context: Context) = prefs(context).edit { putBoolean(PERMISO_PEDIDO, true) }
}
