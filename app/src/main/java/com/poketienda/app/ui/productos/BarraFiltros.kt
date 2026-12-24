package com.poketienda.app.ui.productos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.poketienda.app.R
import com.poketienda.app.modelo.Categoria
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Búsqueda y chips de categoría (RF-20). Sin [categorias] no hay chips y la búsqueda funciona igual. */
@Composable
fun BarraFiltros(
    filtros: Filtros,
    categorias: List<Categoria>,
    alBuscar: (String) -> Unit,
    alElegirCategoria: (id: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val foco = LocalFocusManager.current
    Column(modifier.padding(top = 8.dp)) {
        OutlinedTextField(
            value = filtros.busqueda,
            onValueChange = alBuscar,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            label = { Text("Buscar por nombre o especie", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_buscar), contentDescription = null) },
            trailingIcon = if (filtros.busqueda.isEmpty()) null else {
                {
                    IconButton(onClick = { alBuscar("") }) {
                        Icon(painterResource(R.drawable.ic_limpiar), contentDescription = "Limpiar búsqueda")
                    }
                }
            },
            // El corrector cambiaría los nombres de los Pokémon
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { foco.clearFocus() }),
            singleLine = true,
        )
        if (categorias.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item { ChipCategoria("Todas", filtros.categoriaId == null) { alElegirCategoria(null) } }
                items(categorias, key = { it.id }) {
                    ChipCategoria(it.nombre, filtros.categoriaId == it.id) { alElegirCategoria(it.id) }
                }
            }
        }
    }
}

@Composable
private fun ChipCategoria(texto: String, elegido: Boolean, alTocar: () -> Unit) =
    FilterChip(selected = elegido, onClick = alTocar, label = { Text(texto, maxLines = 1) })

@PreviewLightDark
@Composable
private fun BarraFiltrosVista() = TemaPokeTienda {
    Surface {
        BarraFiltros(
            filtros = Filtros("pika", "c1"),
            categorias = listOf(Categoria("c1", "Peluches", "", "A1"), Categoria("c2", "Tazas", "", "B2")),
            alBuscar = {},
            alElegirCategoria = {},
        )
    }
}
