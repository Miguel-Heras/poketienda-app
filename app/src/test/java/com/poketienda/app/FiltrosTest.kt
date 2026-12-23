package com.poketienda.app

import com.poketienda.app.modelo.Categoria
import com.poketienda.app.modelo.Producto
import com.poketienda.app.ui.productos.Filtros
import org.junit.Assert.assertEquals
import org.junit.Test

/** Búsqueda y chips del catálogo: RF-20. */
class FiltrosTest {

    private val peluches = Categoria("c1", "Peluches", "", "A1")
    private val tazas = Categoria("c2", "Tazas", "", "B2")
    private val productos = listOf(
        producto("1", "Peluche de Pikachu", "pikachu", peluches),
        producto("2", "Taza eléctrica", "pikachu", tazas),
        producto("3", "Edición Especial", "mr-mime", tazas),
        producto("4", "Álbum", "eevee", null),
    )

    private fun producto(id: String, nombre: String, especie: String, categoria: Categoria?) =
        Producto(id, nombre, especie, "Estante 1", 10.0, 1, categoria = categoria)

    private fun encontrados(busqueda: String = "", categoriaId: String? = null) =
        Filtros(busqueda, categoriaId).aplicar(productos).joinToString("") { it.id }

    @Test
    fun `sin filtros salen todos en el mismo orden`() = assertEquals("1234", encontrados())

    @Test
    fun `busca en el nombre y en la especie sin distinguir mayusculas ni acentos`() {
        val casos = mapOf(
            "PIKA" to "12", "electrica" to "2", "EDICION" to "3", "edición" to "3", "Álbum" to "4", "peluché" to "1",
            "Mr-Mime" to "3", "  eevee " to "4", "   " to "1234", "zzzz" to "",
        )
        for ((busqueda, ids) in casos) assertEquals(busqueda, ids, encontrados(busqueda))
    }

    @Test
    fun `la busqueda se combina con la categoria`() {
        assertEquals("23", encontrados(categoriaId = "c2"))
        assertEquals("2", encontrados("PIKA", "c2"))
        assertEquals("", encontrados("eevee", "c1"))
        assertEquals("12", encontrados("PIKA"))
    }
}
