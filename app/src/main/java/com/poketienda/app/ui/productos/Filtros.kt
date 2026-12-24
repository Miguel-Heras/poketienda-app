package com.poketienda.app.ui.productos

import com.poketienda.app.modelo.Producto
import com.poketienda.app.util.simplificado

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
