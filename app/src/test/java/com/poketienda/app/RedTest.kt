package com.poketienda.app

import com.poketienda.app.data.red.AuthApi
import com.poketienda.app.data.red.AuthInterceptor
import com.poketienda.app.data.red.CONEXION_CORTADA
import com.poketienda.app.data.red.CategoriaApi
import com.poketienda.app.data.red.CategoriaPeticion
import com.poketienda.app.data.red.LoginPeticion
import com.poketienda.app.data.red.ProductoApi
import com.poketienda.app.data.red.ProductoPeticion
import com.poketienda.app.data.red.RegistroPeticion
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.red.SIN_CONEXION
import com.poketienda.app.data.red.SaludApi
import com.poketienda.app.data.red.TIEMPO_AGOTADO
import com.poketienda.app.data.red.crearRetrofit
import com.poketienda.app.data.red.llamarApi
import java.net.SocketTimeoutException
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.SocketEffect
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit

/** Capa de red contra un servidor simulado: RF-4, RF-5 y RF-49. */
class RedTest {

    private val servidor = MockWebServer()
    private val tokensRechazados = mutableListOf<String?>()
    private lateinit var retrofit: Retrofit
    private lateinit var auth: AuthApi
    private lateinit var categorias: CategoriaApi
    private lateinit var productos: ProductoApi

    @Before
    fun preparar() {
        servidor.start()
        retrofit = crearRetrofit(
            baseUrl = servidor.url("/").toString(),
            auth = AuthInterceptor(tokenActual = { "token-1" }, alRechazarToken = { tokensRechazados += it }),
            depurar = false,
        )
        auth = retrofit.create(AuthApi::class.java)
        categorias = retrofit.create(CategoriaApi::class.java)
        productos = retrofit.create(ProductoApi::class.java)
    }

    @After
    fun cerrar() = servidor.close()

    private fun responder(codigo: Int, cuerpo: String) =
        servidor.enqueue(MockResponse.Builder().code(codigo).body(cuerpo).build())

    private fun cuerpoEnviado() = servidor.takeRequest().body?.utf8()

    @Test
    fun `los 13 endpoints usan el metodo y la ruta de la spec`() = runBlocking {
        repeat(13) { responder(200, "{}") }

        retrofit.create(SaludApi::class.java).consultar()
        auth.registrar(RegistroPeticion("Ana", "ana@correo.com", "secreta123"))
        auth.iniciarSesion(LoginPeticion("ana@correo.com", "secreta123"))
        categorias.listar()
        categorias.obtener("c1")
        categorias.crear(CategoriaPeticion())
        categorias.actualizar("c1", CategoriaPeticion())
        categorias.eliminar("c1")
        productos.listar()
        productos.obtener("p1")
        productos.crear(ProductoPeticion())
        productos.actualizar("p1", ProductoPeticion())
        productos.eliminar("p1")

        val recibidas = List(13) { servidor.takeRequest().run { "$method $target" } }
        assertEquals(
            listOf(
                "GET /api/health",
                "POST /api/auth/register",
                "POST /api/auth/login",
                "GET /api/categorias/obtenerVarios",
                "GET /api/categorias/obtenerUno/c1",
                "POST /api/categorias/alta",
                "PUT /api/categorias/actualizar/c1",
                "DELETE /api/categorias/eliminar/c1",
                "GET /api/productos/obtenerVarios",
                "GET /api/productos/obtenerUno/p1",
                "POST /api/productos/alta",
                "PUT /api/productos/actualizar/p1",
                "DELETE /api/productos/eliminar/p1",
            ),
            recibidas,
        )
    }

    @Test
    fun `el token viaja en las rutas protegidas y no en las de auth`() = runBlocking {
        repeat(3) { responder(200, "{}") }

        productos.crear(ProductoPeticion(nombre = "Peluche"))
        auth.iniciarSesion(LoginPeticion("ana@correo.com", "secreta123"))
        auth.registrar(RegistroPeticion("Ana", "ana@correo.com", "secreta123"))

        assertEquals("Bearer token-1", servidor.takeRequest().headers["Authorization"])
        val login = servidor.takeRequest()
        assertNull(login.headers["Authorization"])
        assertEquals("""{"email":"ana@correo.com","password":"secreta123"}""", login.body?.utf8())
        assertNull(servidor.takeRequest().headers["Authorization"])
    }

    @Test
    fun `el 401 del login muestra el mensaje y no cierra la sesion`() = runBlocking {
        responder(401, """{"exito":false,"mensaje":"Credenciales inválidas"}""")

        val resultado = llamarApi { auth.iniciarSesion(LoginPeticion("ana@correo.com", "incorrecta")) }

        assertEquals(Resultado.Error(401, "Credenciales inválidas"), resultado)
        assertEquals(emptyList<String?>(), tokensRechazados)
    }

    @Test
    fun `el 401 de otra ruta avisa que token fue rechazado`() = runBlocking {
        responder(401, """{"exito":false,"mensaje":"El token ha expirado"}""")

        val resultado = llamarApi { productos.crear(ProductoPeticion(nombre = "Peluche")) }

        assertEquals(Resultado.Error(401, "El token ha expirado"), resultado)
        assertEquals(listOf<String?>("token-1"), tokensRechazados)
    }

    @Test
    fun `una edicion envia solo los campos que cambiaron`() = runBlocking {
        repeat(3) { responder(200, "{}") }

        productos.actualizar("p1", ProductoPeticion(stock = 3))
        productos.actualizar("p1", ProductoPeticion(descripcion = ""))
        categorias.actualizar("c1", CategoriaPeticion(codigoPasillo = "B2"))

        assertEquals("""{"stock":3}""", cuerpoEnviado())
        assertEquals("""{"descripcion":""}""", cuerpoEnviado())
        assertEquals("""{"codigoPasillo":"B2"}""", cuerpoEnviado())
    }

    @Test
    fun `los errores de la API muestran el mensaje del backend`() = runBlocking {
        val mensajes = mapOf(
            400 to "La categoría especificada no existe",
            403 to "No tienes permiso",
            404 to "Producto no encontrado",
            409 to "No se puede eliminar la categoría porque tiene productos asociados",
            429 to "Demasiados intentos fallidos. Intenta de nuevo en unos minutos",
            500 to "Error interno del servidor",
            503 to "PokéAPI no responde",
        )
        for ((codigo, mensaje) in mensajes) {
            responder(codigo, """{"exito":false,"mensaje":"$mensaje"}""")
            assertEquals(Resultado.Error(codigo, mensaje), llamarApi { productos.listar() })
        }
        assertEquals(emptyList<String?>(), tokensRechazados)
    }

    @Test
    fun `un error de la plataforma sin mensaje da un texto claro`() = runBlocking {
        val esperado = "El servidor no está disponible. Intenta de nuevo en un momento"
        val cuerpos = listOf(
            "<html><body>Bad Gateway</body></html>",
            """{"status":"error","code":502,"message":"Application failed to respond"}""",
            "",
        )
        for (cuerpo in cuerpos) {
            responder(502, cuerpo)
            assertEquals(Resultado.Error(502, esperado), llamarApi { productos.listar() })
        }
    }

    @Test
    fun `sin conexion y tiempo agotado se distinguen`() = runBlocking {
        servidor.close()

        assertEquals(
            Resultado.Error(SIN_CONEXION, "No se pudo conectar al servidor"),
            llamarApi { productos.listar() },
        )
        assertEquals(
            Resultado.Error(TIEMPO_AGOTADO, "El servidor tardó demasiado en responder"),
            llamarApi { throw SocketTimeoutException() },
        )
    }

    @Test
    fun `un alta sin respuesta no se envia dos veces`() = runBlocking {
        responder(200, "{}") // deja una conexión abierta, como al cargar las categorías del formulario
        servidor.enqueue(MockResponse.Builder().onResponseStart(SocketEffect.CloseSocket()).build())
        responder(201, "{}") // solo llegaría aquí si OkHttp repitiera el alta

        categorias.listar()
        val resultado = llamarApi { productos.crear(ProductoPeticion(nombre = "Peluche")) }

        assertEquals(Resultado.Error(CONEXION_CORTADA, "No se pudo conectar al servidor"), resultado)
        assertEquals(2, servidor.requestCount)
    }

    @Test
    fun `lee productos completos y con datos faltantes`() = runBlocking {
        responder(
            200,
            """
            {"exito":true,"productos":[
              {"_id":"p1","nombre":"Peluche de Pikachu","descripcion":"Peluche oficial de 30 cm",
               "pokemonEspecie":"pikachu","categoriaId":{"_id":"c1","nombre":"Peluches","codigoPasillo":"A1"},
               "ubicacion":"Estante 3","precio":299.9,"stock":15,
               "datosExternos":{"pokedexId":25,"tipoPrincipal":"electric","spriteOficial":"https://sprites/25.png"},
               "fechaCreacion":"2026-12-22T18:00:00.000Z","__v":0},
              {"_id":"p2","nombre":"Taza","categoriaId":null}
            ]}
            """,
        )

        val (completo, incompleto) = productos.listar().productos!!.map { it!! }

        assertEquals("p1", completo.id)
        assertEquals("c1", completo.categoria?.id)
        assertEquals("A1", completo.categoria?.codigoPasillo)
        assertEquals(299.9, completo.precio!!, 0.0)
        assertEquals(15, completo.stock)
        assertEquals(25, completo.datosExternos?.pokedexId)
        assertEquals("p2", incompleto.id)
        assertNull(incompleto.descripcion)
        assertNull(incompleto.categoria)
        assertNull(incompleto.datosExternos)
    }
}
