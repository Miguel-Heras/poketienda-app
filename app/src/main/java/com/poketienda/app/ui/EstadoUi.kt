package com.poketienda.app.ui

/** Los cuatro estados de una pantalla que consulta la API (RF-46). */
sealed interface EstadoUi<out T> {
    data object Cargando : EstadoUi<Nothing>
    data object Vacio : EstadoUi<Nothing>
    data class Exito<T>(val datos: T) : EstadoUi<T>
    data class Error(val mensaje: String) : EstadoUi<Nothing>
}
