package com.poketienda.app.ui.navegacion

/** Rutas de la app (plan.md, sección 3). */
object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val PRODUCTOS = "productos"
    const val DETALLE = "producto/{id}"
    const val FORMULARIO = "formulario?id={id}"
    const val CATEGORIAS = "categorias"
    const val PERFIL = "perfil"

    fun detalle(id: String) = "producto/$id"

    /** Sin [id] es un alta. */
    fun formulario(id: String? = null) = if (id == null) "formulario" else "formulario?id=$id"
}
