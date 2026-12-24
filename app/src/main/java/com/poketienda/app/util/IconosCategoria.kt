package com.poketienda.app.util

import androidx.annotation.DrawableRes
import com.poketienda.app.R

/** Lo que debe contener el nombre, sin mayúsculas ni acentos (docs/recursos-graficos.md). */
private val ICONOS = mapOf(
    "peluche" to R.drawable.ic_cat_peluches,
    "carta" to R.drawable.ic_cat_cartas,
    "ropa" to R.drawable.ic_cat_ropa,
)

/** Ícono de una categoría según su nombre, o el general si no corresponde a ninguno (RF-55). */
@DrawableRes
fun iconoDeCategoria(nombre: String): Int {
    val buscado = nombre.simplificado()
    return ICONOS.entries.firstOrNull { it.key in buscado }?.value ?: R.drawable.ic_categorias
}
