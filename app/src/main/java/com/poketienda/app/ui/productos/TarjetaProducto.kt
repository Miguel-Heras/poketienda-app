package com.poketienda.app.ui.productos

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.poketienda.app.R
import com.poketienda.app.modelo.Producto
import com.poketienda.app.ui.componentes.SpritePokemon
import com.poketienda.app.util.enPesos

/** Imagen, nombre, categoría, precio y stock (RF-19). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TarjetaProducto(producto: Producto, alAbrir: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = alAbrir, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpritePokemon(producto.sprite, producto.especie, Modifier.size(80.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = producto.nombre,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                )
                DatoConIcono(R.drawable.ic_categorias, producto.nombreCategoria, MaterialTheme.typography.bodyMedium)
                // Con letra grande no caben juntos: el stock pasa a otro renglón
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DatoConIcono(R.drawable.ic_precio, enPesos(producto.precio), MaterialTheme.typography.labelLarge)
                    DatoConIcono(R.drawable.ic_stock, "Stock: ${producto.stock}", MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun DatoConIcono(@DrawableRes icono: Int, texto: String, estilo: TextStyle) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(icono),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(texto, maxLines = 1, overflow = TextOverflow.Ellipsis, style = estilo)
    }
}
