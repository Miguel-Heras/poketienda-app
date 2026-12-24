package com.poketienda.app.util

import java.math.BigDecimal
import java.text.Normalizer
import java.util.Locale

/** Precio como se escribe en México: `$1,299.90`, sin importar el idioma del celular. */
fun enPesos(precio: Double): String = "$" + String.format(Locale.US, "%,.2f", precio)

/** Precio para editarlo: `299.90`, sin signo ni comas. No redondea, para no cambiarlo sin querer. */
fun precioEditable(precio: Double): String {
    val exacto = BigDecimal.valueOf(precio)
    return (if (exacto.scale() < 2) exacto.setScale(2) else exacto).toPlainString()
}

private val ACENTOS = Regex("""\p{Mn}+""")

/** Para comparar textos: sin mayúsculas, acentos ni espacios en los extremos. */
fun String.simplificado(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD).replace(ACENTOS, "")

/** Primera letra del nombre en mayúscula, para el círculo de Perfil. */
fun inicial(nombre: String): String {
    val limpio = nombre.trim()
    if (limpio.isEmpty()) return "?"
    // Un emoji ocupa dos `Char`: cortar por uno solo lo rompería
    return limpio.substring(0, limpio.offsetByCodePoints(0, 1)).uppercase()
}
