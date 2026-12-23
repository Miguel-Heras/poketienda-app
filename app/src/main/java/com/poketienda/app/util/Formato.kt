package com.poketienda.app.util

/** Primera letra del nombre en mayúscula, para el círculo de Perfil. */
fun inicial(nombre: String): String {
    val limpio = nombre.trim()
    if (limpio.isEmpty()) return "?"
    // Un emoji ocupa dos `Char`: cortar por uno solo lo rompería
    return limpio.substring(0, limpio.offsetByCodePoints(0, 1)).uppercase()
}
