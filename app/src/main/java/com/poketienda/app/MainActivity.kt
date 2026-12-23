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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val contenedor = (application as PokeTiendaApp).contenedor
        setContent {
            val sesion by contenedor.sesion.estado.collectAsStateWithLifecycle()
            TemaPokeTienda { NavegacionApp(sesion, contenedor) }
        }
    }
}
