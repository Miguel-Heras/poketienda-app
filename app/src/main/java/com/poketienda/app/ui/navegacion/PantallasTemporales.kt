package com.poketienda.app.ui.navegacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.poketienda.app.ui.componentes.PantallaBase

// TEMPORAL: ocupa el lugar de la edición (T-11). T-22 la reemplaza y borra este archivo.
// Nada de aquí consulta la API.

@Composable
fun FormularioTemporal(id: String, avisos: SnackbarHostState, alVolver: () -> Unit) {
    PantallaBase(titulo = "Editar producto", avisos = avisos, alVolver = alVolver) { margenes ->
        Centrado(margenes) { Text("Edición de $id (T-22)") }
    }
}

@Composable
private fun Centrado(margenes: PaddingValues, contenido: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(margenes).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { contenido() }
}
