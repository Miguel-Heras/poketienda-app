package com.poketienda.app.ui.navegacion

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.poketienda.app.R
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Las tres pantallas principales (RF-50). */
enum class Pestana(val ruta: String, val titulo: String, @DrawableRes val icono: Int) {
    PRODUCTOS(Rutas.PRODUCTOS, "Productos", R.drawable.ic_productos),
    CATEGORIAS(Rutas.CATEGORIAS, "Categorías", R.drawable.ic_categorias),
    PERFIL(Rutas.PERFIL, "Perfil", R.drawable.ic_perfil),
}

@Composable
fun BarraInferior(actual: Pestana, alElegir: (Pestana) -> Unit) {
    val colores = MaterialTheme.colorScheme
    NavigationBar {
        Pestana.entries.forEach { pestana ->
            NavigationBarItem(
                selected = pestana == actual,
                onClick = { alElegir(pestana) },
                icon = { Icon(painterResource(pestana.icono), contentDescription = null) },
                label = { Text(pestana.titulo) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colores.onPrimaryContainer,
                    selectedTextColor = colores.primary,
                    indicatorColor = colores.primaryContainer,
                ),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun BarraInferiorVista() = TemaPokeTienda { BarraInferior(Pestana.PRODUCTOS, alElegir = {}) }
