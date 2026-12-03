package com.example.aulaguia.clasico

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aulaguia.data.AppDatabase
import com.example.aulaguia.data.entity.Grupo
import kotlinx.coroutines.launch

class ListaGruposFragment : Fragment() {

    private val adaptador = GruposAdapter { grupo ->
        val salon = grupo.salonNombre.ifBlank { "sin salón" }
        Toast.makeText(requireContext(), "${grupo.nombre}: ${grupo.materia} en $salon", Toast.LENGTH_SHORT).show()
    }
    private lateinit var vacio: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val contexto = requireContext()
        val raiz = LinearLayout(contexto).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F5EDE3"))
        }

        val barra = LinearLayout(contexto).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(12), dp(16), dp(12))
        }
        val volver = TextView(contexto).apply {
            text = "‹"
            textSize = 30f
            setTextColor(Color.parseColor("#6D4C2E"))
            setPadding(dp(12), 0, dp(12), dp(4))
            contentDescription = "Volver"
            setOnClickListener { requireActivity().finish() }
        }
        val titulo = TextView(contexto).apply {
            text = "Lista de grupos"
            textSize = 20f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#2C1810"))
        }
        barra.addView(volver)
        barra.addView(titulo)
        raiz.addView(barra)

        vacio = TextView(contexto).apply {
            text = "No hay grupos registrados"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#7A6555"))
            setPadding(dp(24), dp(48), dp(24), dp(24))
            visibility = View.GONE
        }
        raiz.addView(vacio)

        val lista = RecyclerView(contexto).apply {
            layoutManager = LinearLayoutManager(contexto)
            adapter = adaptador
            clipToPadding = false
            setPadding(dp(16), 0, dp(16), dp(16))
        }
        raiz.addView(lista, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        return raiz
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val base = AppDatabase.obtenerDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            val usuario = base.usuarioDao().usuarioActivo()
            val grupos = if (usuario == null) emptyList() else
                base.grupoDao().listaDeUsuario(usuario.id).sortedWith(compareBy<Grupo>({ it.horaInicio }, { it.nombre }))
            adaptador.mostrar(grupos)
            vacio.visibility = if (grupos.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun dp(valor: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, valor.toFloat(), resources.displayMetrics).toInt()
}
