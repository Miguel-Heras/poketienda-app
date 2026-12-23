package com.poketienda.app

import com.poketienda.app.data.red.AuthApi
import com.poketienda.app.data.red.AuthInterceptor
import com.poketienda.app.data.red.RESPUESTA_INESPERADA
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.red.SaludApi
import com.poketienda.app.data.red.crearRetrofit
import com.poketienda.app.data.repositorio.AuthRepositorio
import com.poketienda.app.data.sesion.EstadoSesion
import com.poketienda.app.data.sesion.SesionStore
import com.poketienda.app.modelo.Usuario
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Registro, inicio de sesión e indicador del servidor: RF-6, RF-8, RF-10, RF-11, RF-13 y RF-15. */
class AuthRepositorioTest {

    private val servidor = MockWebServer()
    private val sesion = SesionStore(DiscoFalso(), CoroutineScope(Dispatchers.Unconfined))
    private lateinit var auth: AuthRepositorio

    @Before
    fun preparar() {
        servidor.start()
        val retrofit = crearRetrofit(
            baseUrl = servidor.url("/").toString(),
            auth = AuthInterceptor({ sesion.token }, sesion::cerrarSiEs),
            depurar = false,
        )
        auth = AuthRepositorio(retrofit.create(SaludApi::class.java), retrofit.create(AuthApi::class.java), sesion)
    }

    @After
    fun cerrar() = servidor.close()

    private fun responder(codigo: Int, cuerpo: String) =
        servidor.enqueue(MockResponse.Builder().code(codigo).body(cuerpo).build())

    @Test
    fun `con credenciales correctas guarda la sesion`() = runBlocking {
        responder(
            200,
            """{"exito":true,"mensaje":"Inicio de sesión exitoso","token":"token-1",
               "usuario":{"id":"u1","nombre":"Ana","email":"ana@correo.com","rol":"ADMIN"}}""",
        )

        val resultado = auth.iniciarSesion(" ana@correo.com ", " con espacios ")

        assertEquals(Resultado.Exito(Unit), resultado)
        assertEquals("token-1", sesion.token)
        assertEquals(
            Usuario("u1", "Ana", "ana@correo.com", "ADMIN"),
            (sesion.estado.value as EstadoSesion.Activa).usuario,
        )
        // Al correo se le quitan los espacios; la contraseña se envía tal cual
        assertEquals("""{"email":"ana@correo.com","password":" con espacios "}""", servidor.takeRequest().body?.utf8())
    }

    @Test
    fun `si la API lo rechaza da su mensaje y no hay sesion`() = runBlocking {
        val mensajes = mapOf(
            401 to "Credenciales inválidas",
            429 to "Demasiados intentos fallidos. Intenta de nuevo en unos minutos",
        )
        for ((codigo, mensaje) in mensajes) {
            responder(codigo, """{"exito":false,"mensaje":"$mensaje"}""")
            assertEquals(Resultado.Error(codigo, mensaje), auth.iniciarSesion("ana@correo.com", "mala"))
        }
        // vencida = false: un 401 del login no es una sesión vencida
        assertEquals(EstadoSesion.SinSesion(vencida = false), sesion.estado.value)
    }

    @Test
    fun `una respuesta sin token o sin usuario no abre la app`() = runBlocking {
        responder(200, """{"exito":true,"usuario":{"id":"u1"}}""")
        responder(200, """{"exito":true,"token":"token-1"}""")

        repeat(2) { assertEquals(RESPUESTA_INESPERADA, auth.iniciarSesion("ana@correo.com", "secreta123")) }
        assertEquals(EstadoSesion.SinSesion(), sesion.estado.value)
    }

    @Test
    fun `registrar crea la cuenta sin abrir la sesion`() = runBlocking {
        responder(
            201,
            """{"exito":true,"mensaje":"Usuario registrado correctamente",
               "usuario":{"id":"u1","nombre":"Ana","email":"ana@correo.com","rol":"VENDEDOR"}}""",
        )

        val resultado = auth.registrar(" Ana ", " ana@correo.com ", " con espacios ")

        assertEquals(Resultado.Exito("Usuario registrado correctamente"), resultado)
        assertEquals(EstadoSesion.SinSesion(), sesion.estado.value)
        val peticion = servidor.takeRequest()
        assertEquals("/api/auth/register", peticion.url.encodedPath)
        assertEquals(
            """{"nombre":"Ana","email":"ana@correo.com","password":" con espacios "}""",
            peticion.body?.utf8(),
        )
    }

    @Test
    fun `un correo repetido da el mensaje de la API`() = runBlocking {
        responder(400, """{"exito":false,"mensaje":"El email ya está registrado"}""")

        assertEquals(
            Resultado.Error(400, "El email ya está registrado"),
            auth.registrar("Ana", "ana@correo.com", "secreta123"),
        )
    }

    @Test
    fun `solo hay servidor con un 200 y status OK`() = runBlocking {
        responder(200, """{"status":"OK","dbEstado":"desconectado"}""")
        assertTrue(auth.hayServidor())

        responder(200, """{"status":"ERROR"}""")
        assertFalse(auth.hayServidor())

        responder(502, "<html>Bad Gateway</html>")
        assertFalse(auth.hayServidor())

        servidor.close()
        assertFalse(auth.hayServidor())
    }
}
