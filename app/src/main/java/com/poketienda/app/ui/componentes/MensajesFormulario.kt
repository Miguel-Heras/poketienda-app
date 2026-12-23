package com.poketienda.app.ui.componentes

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign

/** Avisa que el servidor está despertando cuando [esperando] lleva más de 5 segundos (RF-7). */
@Composable
fun AvisoDespertando(esperando: Boolean) {
    if (!tardaMucho(esperando)) return
    Text(
        text = TEXTO_DESPERTANDO,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** Lo que respondió la API al enviar un formulario. Si [mensaje] es `null` no ocupa espacio. */
@Composable
fun MensajeError(mensaje: String?) {
    if (mensaje == null) return
    Text(
        text = mensaje,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }, // TalkBack lo lee al aparecer
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center,
    )
}
