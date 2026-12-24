package com.poketienda.app

import com.poketienda.app.util.iconoDeCategoria
import org.junit.Assert.assertEquals
import org.junit.Test

/** Ícono de cada categoría: RF-55. */
class IconosCategoriaTest {

    @Test
    fun `el icono sale del nombre, sin importar mayusculas ni acentos`() {
        val casos = mapOf(
            "Peluches" to R.drawable.ic_cat_peluches,
            "Peluche gigante" to R.drawable.ic_cat_peluches,
            "CARTAS" to R.drawable.ic_cat_cartas,
            "Álbumes y cártas" to R.drawable.ic_cat_cartas,
            " ropa " to R.drawable.ic_cat_ropa,
        )
        for ((nombre, icono) in casos) assertEquals(nombre, icono, iconoDeCategoria(nombre))
    }

    @Test
    fun `las demas llevan el icono general`() {
        for (nombre in listOf("Varios", "Tazas", "")) assertEquals(nombre, R.drawable.ic_categorias, iconoDeCategoria(nombre))
    }
}
