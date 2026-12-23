package com.poketienda.app.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.poketienda.app.R
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Un dato con su etiqueta, para ponerlo dentro de una tarjeta. El [detalle] va debajo del [valor]. */
@Composable
fun Dato(etiqueta: String, valor: String, @DrawableRes icono: Int? = null, detalle: String? = null) {
    ListItem(
        headlineContent = { Text(valor) },
        overlineContent = { Text(etiqueta) },
        supportingContent = detalle?.let { { Text(it) } },
        leadingContent = icono?.let { { Icon(painterResource(it), contentDescription = null) } },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent), // se ve el fondo de la tarjeta
    )
}

@PreviewLightDark
@Composable
private fun DatoVista() = TemaPokeTienda {
    Card {
        Dato("Categoría", "Peluches", R.drawable.ic_categorias, detalle = "Pasillo A1")
        Dato("Especie", "pikachu")
    }
}
