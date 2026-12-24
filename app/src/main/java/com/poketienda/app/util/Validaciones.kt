package com.poketienda.app.util

/** Reglas de *Validaciones de los formularios* de la spec. Devuelven el mensaje de error, o `null` si el valor sirve. */
object Validaciones {
    private val FORMATO_CORREO = Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""") // el mismo del backend
    private val FORMATO_ESPECIE = Regex("[a-z0-9-]+") // el mismo del backend

    // En Android, \d también acepta dígitos de otros alfabetos
    private val FORMATO_PRECIO = Regex("[0-9]+([.,][0-9]{1,2})?")
    private val FORMATO_STOCK = Regex("[0-9]+")

    fun correo(valor: String): String? =
        if (FORMATO_CORREO.matches(valor.trim())) null else "Escribe un correo válido"

    fun contrasenaLogin(valor: String): String? =
        if (valor.isEmpty()) "Escribe tu contraseña" else null

    fun contrasenaRegistro(valor: String): String? =
        if (valor.length < 8) "Usa al menos 8 caracteres" else null

    /** Nombre, ubicación, pasillo y descripción de la categoría. */
    fun obligatorio(valor: String): String? =
        if (valor.isBlank()) "Este campo es obligatorio" else null

    /** Como la guarda el backend: en minúsculas y sin espacios en los extremos. */
    fun aEspecie(valor: String): String = valor.trim().lowercase()

    fun especie(valor: String): String? =
        if (FORMATO_ESPECIE.matches(aEspecie(valor))) null
        else "Usa letras sin acento, números o guiones. Ejemplo: mr-mime"

    fun categoria(id: String): String? = if (id.isEmpty()) "Elige una categoría" else null

    /** Acepta punto o coma decimal. Es `null` si no es un precio válido. */
    fun aPrecio(valor: String): Double? =
        valor.trim().takeIf(FORMATO_PRECIO::matches)?.replace(',', '.')?.toDouble()?.takeIf { it >= 0.01 }

    fun precio(valor: String): String? = if (aPrecio(valor) == null) "Escribe un precio mayor a 0" else null

    /** Es `null` si no es un entero de 0 o más. */
    fun aStock(valor: String): Int? = valor.trim().takeIf(FORMATO_STOCK::matches)?.toIntOrNull()

    fun stock(valor: String): String? = if (aStock(valor) == null) "Escribe un número entero, 0 o más" else null
}
