package com.poketienda.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poketienda.app.ui.navegacion.NavegacionApp
import com.poketienda.app.ui.tema.TemaPokeTienda

class MainActivity : ComponentActivity() {
    private val contenedor by lazy { (application as PokeTiendaApp).contenedor }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val sesion by contenedor.sesion.estado.collectAsStateWithLifecycle()
            TemaPokeTienda { NavegacionApp(sesion, contenedor) }
        }
    }

    /** También se ejecuta al volver desde segundo plano: el token pudo vencer mientras tanto (RF-18). */
    override fun onStart() {
        super.onStart()
        contenedor.sesion.revisarVigencia()
    }
}
