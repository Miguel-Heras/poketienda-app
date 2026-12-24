package com.poketienda.app.data.red

import com.google.gson.Gson
import com.google.gson.JsonParseException
import java.io.IOException
import java.net.SocketTimeoutException
import retrofit2.HttpException

sealed interface Resultado<out T> {
    data class Exito<T>(val datos: T) : Resultado<T>

    /** [codigo] es el código HTTP, [SIN_CONEXION], [TIEMPO_AGOTADO] o [CONEXION_CORTADA]. */
    data class Error(val codigo: Int, val mensaje: String) : Resultado<Nothing>
}

const val SIN_CONEXION = 0
const val TIEMPO_AGOTADO = -1
const val CONEXION_CORTADA = -2

/** La petición no salió del celular: es seguro que la API no hizo nada. */
class NuncaConecto(causa: IOException) : IOException(causa)

/** Un 200 al que le falta lo indispensable, o que no se puede leer. */
val RESPUESTA_INESPERADA = Resultado.Error(SIN_CONEXION, "El servidor respondió algo inesperado")

/** Envuelve cada llamada a la API y traduce sus fallos según *Códigos de error* de la spec (RF-49). */
suspend fun <T> llamarApi(bloque: suspend () -> T): Resultado<T> = try {
    Resultado.Exito(bloque())
} catch (e: HttpException) {
    Resultado.Error(e.code(), mensajeDelServidor(e) ?: mensajeGenerico(e.code()))
} catch (e: NuncaConecto) {
    Resultado.Error(SIN_CONEXION, "No se pudo conectar al servidor")
} catch (e: SocketTimeoutException) {
    Resultado.Error(TIEMPO_AGOTADO, "El servidor tardó demasiado en responder")
} catch (e: IOException) {
    Resultado.Error(CONEXION_CORTADA, "No se pudo conectar al servidor")
} catch (e: JsonParseException) {
    RESPUESTA_INESPERADA
}

private data class CuerpoError(val mensaje: String?)

// Un 502 o 503 de la plataforma puede traer HTML o un JSON sin "mensaje"
private fun mensajeDelServidor(e: HttpException): String? = try {
    Gson().fromJson(e.response()?.errorBody()?.string(), CuerpoError::class.java)?.mensaje?.takeIf { it.isNotBlank() }
} catch (_: JsonParseException) {
    null
}

private fun mensajeGenerico(codigo: Int) =
    if (codigo >= 500) "El servidor no está disponible. Intenta de nuevo en un momento" else "No se pudo completar la acción"
