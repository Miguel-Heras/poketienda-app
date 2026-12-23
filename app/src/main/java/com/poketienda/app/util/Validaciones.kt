package com.poketienda.app.util

/** Reglas de *Validaciones de los formularios* de la spec. Devuelven el mensaje de error, o `null` si el valor sirve. */
object Validaciones {
    private val FORMATO_CORREO = Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""") // el mismo del backend

    fun correo(valor: String): String? =
        if (FORMATO_CORREO.matches(valor.trim())) null else "Escribe un correo válido"

    fun contrasenaLogin(valor: String): String? =
        if (valor.isEmpty()) "Escribe tu contraseña" else null

    fun contrasenaRegistro(valor: String): String? =
        if (valor.length < 8) "Usa al menos 8 caracteres" else null

    /** Nombre, ubicación, pasillo y descripción de la categoría. */
    fun obligatorio(valor: String): String? =
        if (valor.isBlank()) "Este campo es obligatorio" else null
}
