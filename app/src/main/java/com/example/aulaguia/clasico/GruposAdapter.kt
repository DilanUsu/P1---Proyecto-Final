package com.example.aulaguia.clasico

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aulaguia.data.entity.Grupo
import com.example.aulaguia.data.entity.diasDeClase
import com.example.aulaguia.util.Horario

class GruposAdapter(
    private val alTocar: (Grupo) -> Unit
) : RecyclerView.Adapter<GruposAdapter.Tarjeta>() {

    private var grupos: List<Grupo> = emptyList()

    fun mostrar(nuevos: List<Grupo>) {
        grupos = nuevos
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = grupos.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Tarjeta {
        val contexto = parent.context
        fun dp(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), contexto.resources.displayMetrics).toInt()

        val tarjeta = LinearLayout(contexto).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.parseColor("#FFF8F0"))
            }
            layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { bottomMargin = dp(10) }
            isClickable = true
            isFocusable = true
        }
        val titulo = TextView(contexto).apply {
            textSize = 16f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#2C1810"))
        }
        val materia = TextView(contexto).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#6D4C2E"))
        }
        val detalle = TextView(contexto).apply {
            textSize = 13f
            setTextColor(Color.parseColor("#7A6555"))
        }
        tarjeta.addView(titulo)
        tarjeta.addView(materia)
        tarjeta.addView(detalle)
        return Tarjeta(tarjeta, titulo, materia, detalle)
    }

    override fun onBindViewHolder(holder: Tarjeta, position: Int) {
        val grupo = grupos[position]
        holder.titulo.text = grupo.nombre
        holder.materia.text = grupo.materia
        val horario = Horario.texto(grupo.diasDeClase(), grupo.horaInicio, grupo.horaFin).ifBlank { grupo.horario }
        val salon = grupo.salonNombre.ifBlank { "Sin salón" }
        holder.detalle.text = listOf(horario, salon, "${grupo.numAlumnos} alumnos")
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        holder.itemView.setOnClickListener { alTocar(grupo) }
    }

    class Tarjeta(
        vista: LinearLayout,
        val titulo: TextView,
        val materia: TextView,
        val detalle: TextView
    ) : RecyclerView.ViewHolder(vista)
}
