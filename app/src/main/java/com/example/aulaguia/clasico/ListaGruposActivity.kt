package com.example.aulaguia.clasico

import android.os.Bundle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentContainerView

class ListaGruposActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val contenedor = FragmentContainerView(this).apply { id = ID_CONTENEDOR }
        setContentView(contenedor)

        ViewCompat.setOnApplyWindowInsetsListener(contenedor) { vista, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(ID_CONTENEDOR, ListaGruposFragment())
                .commit()
        }
    }

    private companion object {
        const val ID_CONTENEDOR = 0x0A01
    }
}
