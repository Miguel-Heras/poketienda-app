package com.poketienda.app.data.red

import okhttp3.Interceptor
import okhttp3.Response

/** Agrega el token a las rutas protegidas (RF-4) y avisa cuando la API lo rechaza (RF-5). */
class AuthInterceptor(
    private val tokenActual: () -> String?,
    private val alRechazarToken: (String?) -> Unit,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val peticion = chain.request()
        // login y register no llevan token, y su 401 significa "credenciales inválidas"
        val esAuth = "/api/auth/" in peticion.url.encodedPath
        val token = if (esAuth) null else tokenActual()

        val respuesta = chain.proceed(
            if (token == null) peticion
            else peticion.newBuilder().header("Authorization", "Bearer $token").build()
        )

        if (respuesta.code == 401 && !esAuth) alRechazarToken(token)
        return respuesta
    }
}
