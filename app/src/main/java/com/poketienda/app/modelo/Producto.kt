package com.poketienda.app.modelo

data class Producto(
    val id: String,
    val nombre: String,
    /** Nombre del Pokémon en PokéAPI. */
    val especie: String,
    val ubicacion: String,
    val precio: Double,
    val stock: Int,
    /** Vacía si no tiene. */
    val descripcion: String = "",
    /** Sin descripción propia. Es `null` si la borraron directo en la base. */
    val categoria: Categoria? = null,
    val pokedexId: Int? = null,
    /** En inglés, como lo da PokéAPI. */
    val tipo: String? = null,
    val sprite: String? = null,
) {
    val nombreCategoria: String get() = categoria?.nombre?.ifBlank { null } ?: "Sin categoría"
}
