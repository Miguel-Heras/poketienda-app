package com.poketienda.app.ui.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Las tarjetas usan "medium"
private val Formas = Shapes(medium = RoundedCornerShape(16.dp))

@Composable
fun TemaPokeTienda(oscuro: Boolean = isSystemInDarkTheme(), contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (oscuro) ColoresOscuros else ColoresClaros,
        shapes = Formas,
        typography = Tipografia,
        content = contenido,
    )
}
