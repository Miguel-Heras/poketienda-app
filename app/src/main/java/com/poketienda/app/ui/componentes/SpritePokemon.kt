package com.poketienda.app.ui.componentes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.poketienda.app.R
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Imagen de PokéAPI. Muestra el vector de reemplazo mientras carga, si falla o si no hay [url] (RF-51). */
@Composable
fun SpritePokemon(url: String?, especie: String, modifier: Modifier = Modifier) {
    var cargado by remember(url) { mutableStateOf(false) }
    Box(modifier) {
        if (!cargado) {
            Icon(
                painter = painterResource(R.drawable.il_sin_imagen),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        AsyncImage(
            model = url,
            contentDescription = "Imagen de $especie",
            modifier = Modifier.fillMaxSize(),
            onState = { cargado = it is AsyncImagePainter.State.Success },
        )
    }
}

@PreviewLightDark
@Composable
private fun SpritePokemonVista() = TemaPokeTienda {
    Surface { SpritePokemon(url = null, especie = "pikachu", modifier = Modifier.padding(16.dp).size(96.dp)) }
}
