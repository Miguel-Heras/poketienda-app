package com.poketienda.app.ui.componentes

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.poketienda.app.R
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Mensaje del error y botón Reintentar (RF-46). */
@Composable
fun EstadoError(mensaje: String, alReintentar: () -> Unit, modifier: Modifier = Modifier) = EstadoVacio(
    ilustracion = R.drawable.il_sin_conexion,
    mensaje = mensaje,
    textoBoton = "Reintentar",
    alTocar = alReintentar,
    modifier = modifier,
    iconoBoton = R.drawable.ic_reintentar,
)

@PreviewLightDark
@Composable
private fun EstadoErrorVista() = TemaPokeTienda {
    Surface { EstadoError("No se pudo conectar al servidor", alReintentar = {}) }
}
