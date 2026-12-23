package com.poketienda.app.ui.componentes

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.poketienda.app.R
import com.poketienda.app.ui.tema.TemaPokeTienda
import kotlinx.coroutines.delay

/** Estado de carga de una pantalla (RF-46). A los 5 segundos agrega el texto de RF-7. */
@Composable
fun Cargando(modifier: Modifier = Modifier) {
    ContenidoCargando(tarda = tardaMucho(cargando = true), modifier)
}

const val TEXTO_DESPERTANDO = "El servidor está despertando. Espera un momento"

/** Pasa a `true` cuando [cargando] lleva 5 segundos seguidos (RF-7). */
@Composable
fun tardaMucho(cargando: Boolean): Boolean {
    var tarda by remember(cargando) { mutableStateOf(false) }
    LaunchedEffect(cargando) {
        if (cargando) {
            delay(5_000)
            tarda = true
        }
    }
    return tarda
}

@Composable
private fun ContenidoCargando(tarda: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PokebolaGirando(tamano = 64.dp)
        if (tarda) {
            Text(
                text = TEXTO_DESPERTANDO,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

/** El indicador de progreso de toda la app: pantallas, botones y diálogos. */
@Composable
fun PokebolaGirando(tamano: Dp, modifier: Modifier = Modifier) {
    val giro by rememberInfiniteTransition(label = "carga").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1_000, easing = LinearEasing)),
        label = "giro",
    )
    Image(
        painter = painterResource(R.drawable.il_pokebola),
        contentDescription = "Cargando",
        modifier = modifier
            .size(tamano)
            .progressSemantics()
            .graphicsLayer { rotationZ = giro },
    )
}

@PreviewLightDark
@Composable
private fun CargandoVista() = TemaPokeTienda { Surface { ContenidoCargando(tarda = false) } }

@PreviewLightDark
@Composable
private fun CargandoLentoVista() = TemaPokeTienda { Surface { ContenidoCargando(tarda = true) } }
