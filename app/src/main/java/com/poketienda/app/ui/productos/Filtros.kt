package com.poketienda.app.ui.productos

import com.poketienda.app.modelo.Producto
import java.text.Normalizer

/** Lo que se busca en el catálogo ya cargado (RF-20). La búsqueda y la categoría se combinan. */
data class Filtros(
    val busqueda: String = "",
    /** `null` es "Todas". */
    val categoriaId: String? = null,
) {
    fun aplicar(productos: List<Producto>): List<Producto> {
        val buscado = busqueda.simplificado()
        return productos.filter {
            (categoriaId == null || it.categoria?.id == categoriaId) &&
                (buscado in it.nombre.simplificado() || buscado in it.especie.simplificado())
        }
    }
}

private val ACENTOS = Regex("""\p{Mn}+""")

/** Sin mayúsculas, acentos ni espacios en los extremos. */
private fun String.simplificado(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD).replace(ACENTOS, "")
