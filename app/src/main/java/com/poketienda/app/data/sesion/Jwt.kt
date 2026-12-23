package com.poketienda.app.data.sesion

import com.google.gson.Gson
import com.google.gson.JsonParseException
import java.util.Base64

private data class ContenidoJwt(val exp: Long?)

/** Lee `exp` (en segundos) sin verificar la firma, que es trabajo del backend. Da `null` si el token está dañado. */
fun leerExp(token: String): Long? = try {
    token.split(".").takeIf { it.size == 3 }?.let { partes ->
        val json = String(Base64.getUrlDecoder().decode(partes[1]), Charsets.UTF_8)
        Gson().fromJson(json, ContenidoJwt::class.java)?.exp
    }
} catch (_: IllegalArgumentException) { // no es Base64
    null
} catch (_: JsonParseException) {
    null
}

/** [ahora] va en segundos. Un token dañado cuenta como vencido (RF-18). */
fun estaVigente(token: String, ahora: Long): Boolean = leerExp(token).let { it != null && it > ahora }
