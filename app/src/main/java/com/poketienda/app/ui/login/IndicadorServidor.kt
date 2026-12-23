package com.poketienda.app.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Dice si la API responde, con color y con texto. Al tocarlo vuelve a comprobar (RF-6). */
@Composable
fun IndicadorServidor(estado: EstadoServidor, alTocar: () -> Unit, modifier: Modifier = Modifier) {
    val colores = MaterialTheme.colorScheme
    val (texto, color) = when (estado) {
        EstadoServidor.COMPROBANDO -> "Comprobando" to colores.outline
        EstadoServidor.CONECTADO -> "Conectado" to colores.secondary
        EstadoServidor.SIN_CONEXION -> "Sin conexión" to colores.error
    }
    Row(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClickLabel = "Volver a comprobar", role = Role.Button, onClick = alTocar)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).background(color, CircleShape))
        Text(texto, color = colores.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
    }
}

@PreviewLightDark
@Composable
private fun IndicadorServidorVista() = TemaPokeTienda {
    Surface { Column { EstadoServidor.entries.forEach { IndicadorServidor(it, alTocar = {}) } } }
}
