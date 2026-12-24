package com.poketienda.app.ui.formulario

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.poketienda.app.R
import com.poketienda.app.modelo.Categoria
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Lista desplegable con las categorías de la API (RF-29). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorCategoria(
    categorias: List<Categoria>,
    elegidaId: String,
    alElegir: (id: String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    habilitado: Boolean = true,
) {
    var abierto by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = abierto,
        onExpandedChange = { abierto = it && habilitado },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = categorias.firstOrNull { it.id == elegidaId }?.nombre.orEmpty(),
            onValueChange = {},
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, habilitado)
                .fillMaxWidth(),
            enabled = habilitado,
            readOnly = true,
            label = { Text("Categoría") },
            leadingIcon = { Icon(painterResource(R.drawable.ic_categorias), contentDescription = null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto) },
            supportingText = error?.let { { Text(it) } },
            isError = error != null,
            singleLine = true,
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            categorias.forEach { categoria ->
                DropdownMenuItem(
                    text = { Text(categoria.nombre) },
                    onClick = {
                        alElegir(categoria.id)
                        abierto = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SelectorCategoriaVista() = TemaPokeTienda {
    Surface {
        Column(Modifier.padding(16.dp)) {
            SelectorCategoria(listOf(Categoria("c1", "Peluches", "", "A1")), "c1", {})
            SelectorCategoria(emptyList(), "", {}, error = "Elige una categoría")
        }
    }
}
