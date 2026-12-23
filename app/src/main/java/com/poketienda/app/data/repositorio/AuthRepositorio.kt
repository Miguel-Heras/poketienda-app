package com.poketienda.app.data.repositorio

import com.poketienda.app.data.red.AuthApi
import com.poketienda.app.data.red.LoginPeticion
import com.poketienda.app.data.red.RESPUESTA_INESPERADA
import com.poketienda.app.data.red.RegistroPeticion
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.red.SaludApi
import com.poketienda.app.data.red.UsuarioDto
import com.poketienda.app.data.red.llamarApi
import com.poketienda.app.data.sesion.SesionStore
import com.poketienda.app.modelo.Usuario

class AuthRepositorio(
    private val saludApi: SaludApi,
    private val authApi: AuthApi,
    private val sesion: SesionStore,
) {
    /** Solo cuenta como conectado un 200 con `status: "OK"` (RF-6). */
    suspend fun hayServidor(): Boolean {
        val resultado = llamarApi { saludApi.consultar() }
        return resultado is Resultado.Exito && resultado.datos.status == "OK"
    }

    /** Crea la cuenta y devuelve el mensaje de la API. No abre la sesión: el registro no trae token (RF-13). */
    suspend fun registrar(nombre: String, email: String, contrasena: String): Resultado<String> =
        when (val r = llamarApi { authApi.registrar(RegistroPeticion(nombre.trim(), email.trim(), contrasena)) }) {
            is Resultado.Error -> r
            is Resultado.Exito -> Resultado.Exito(r.datos.mensaje ?: "Usuario registrado correctamente")
        }

    /** Si las credenciales son correctas, guarda la sesión; con eso la app abre Productos (RF-8, RF-16). */
    suspend fun iniciarSesion(email: String, contrasena: String): Resultado<Unit> {
        val datos = when (val r = llamarApi { authApi.iniciarSesion(LoginPeticion(email.trim(), contrasena)) }) {
            is Resultado.Error -> return r
            is Resultado.Exito -> r.datos
        }
        val token = datos.token
        val usuario = datos.usuario
        if (token.isNullOrBlank() || usuario == null) return RESPUESTA_INESPERADA
        sesion.guardar(token, usuario.aModelo())
        return Resultado.Exito(Unit)
    }

    private fun UsuarioDto.aModelo() = Usuario(id.orEmpty(), nombre.orEmpty(), email.orEmpty(), rol.orEmpty())
}
