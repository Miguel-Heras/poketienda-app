package com.poketienda.app.ui.componentes

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Confirma una acción que no se puede deshacer (RF-26, RF-40). Con [cargando] no se puede cerrar (RF-47). */
@Composable
fun DialogoConfirmar(
    titulo: String,
    mensaje: String,
    textoConfirmar: String,
    alConfirmar: () -> Unit,
    alCancelar: () -> Unit,
    cargando: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = { if (!cargando) alCancelar() },
        title = { Text(titulo) },
        text = { Text(mensaje) },
        confirmButton = {
            TextButton(
                onClick = alConfirmar,
                enabled = !cargando,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                if (cargando) {
                    PokebolaGirando(tamano = 20.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(textoConfirmar)
            }
        },
        dismissButton = {
            TextButton(onClick = alCancelar, enabled = !cargando) { Text("Cancelar") }
        },
    )
}

@PreviewLightDark
@Composable
private fun DialogoConfirmarVista() = TemaPokeTienda {
    DialogoConfirmar(
        titulo = "Eliminar producto",
        mensaje = "Se eliminará \"Peluche de Pikachu\". Esta acción no se puede deshacer.",
        textoConfirmar = "Eliminar",
        alConfirmar = {},
        alCancelar = {},
    )
}

@PreviewLightDark
@Composable
private fun DialogoConfirmarCargandoVista() = TemaPokeTienda {
    DialogoConfirmar(
        titulo = "Eliminar producto",
        mensaje = "Se eliminará \"Peluche de Pikachu\". Esta acción no se puede deshacer.",
        textoConfirmar = "Eliminar",
        alConfirmar = {},
        alCancelar = {},
        cargando = true,
    )
}
