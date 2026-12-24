package com.poketienda.app

import com.poketienda.app.data.red.AuthInterceptor
import com.poketienda.app.data.red.CONEXION_CORTADA
import com.poketienda.app.data.red.ProductoApi
import com.poketienda.app.data.red.RESPUESTA_INESPERADA
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.red.SIN_CONEXION
import com.poketienda.app.data.red.TIEMPO_AGOTADO
import com.poketienda.app.data.red.crearRetrofit
import com.poketienda.app.data.repositorio.ProductoRepositorio
import com.poketienda.app.modelo.Categoria
import com.poketienda.app.modelo.Producto
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.SocketEffect
import okhttp3.Interceptor
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Productos: RF-19, RF-22, RF-24, RF-26, RF-27, RF-29, RF-32 a RF-36 y RF-43. */
class ProductoRepositorioTest {

    private val servidor = MockWebServer()
    private lateinit var productos: ProductoRepositorio

    @Before
    fun preparar() {
        servidor.start()
        val retrofit = crearRetrofit(servidor.url("/").toString(), AuthInterceptor({ "token-1" }, {}), depurar = false)
        productos = ProductoRepositorio(retrofit.create(ProductoApi::class.java))
    }

    @After
    fun cerrar() = servidor.close()

    private fun responder(cuerpo: String, codigo: Int = 200) =
        servidor.enqueue(MockResponse.Builder().code(codigo).body(cuerpo).build())

    @Test
    fun `convierte todos los campos y respeta el orden de la API`() = runBlocking {
        responder(
            """{"exito":true,"productos":[
               {"_id":"p2","nombre":"Peluche de Pikachu","descripcion":"Oficial","pokemonEspecie":"pikachu",
                "categoriaId":{"_id":"c1","nombre":"Peluches","codigoPasillo":"A1"},"ubicacion":"Estante 3",
                "precio":299.9,"stock":15,"datosExternos":{"pokedexId":25,"tipoPrincipal":"electric","spriteOficial":"https://x/25.png"}},
               {"_id":"p1","nombre":"Álbum"}]}""",
        )

        val lista = (productos.listar() as Resultado.Exito).datos

        assertEquals(listOf("p2", "p1"), lista.map { it.id })
        assertEquals(
            Producto(
                id = "p2", nombre = "Peluche de Pikachu", especie = "pikachu", ubicacion = "Estante 3",
                precio = 299.9, stock = 15, descripcion = "Oficial", categoria = Categoria("c1", "Peluches", "", "A1"),
                pokedexId = 25, tipo = "electric", sprite = "https://x/25.png",
            ),
            lista.first(),
        )
    }

    @Test
    fun `sin categoria no falla y lo dice`() = runBlocking {
        responder(
            """{"exito":true,"productos":[{"_id":"1","categoriaId":null},{"_id":"2","categoriaId":{"_id":"c1"}},
               {"_id":"3","categoriaId":{"_id":"c2","nombre":"Tazas"}}]}""",
        )

        val nombres = (productos.listar() as Resultado.Exito).datos.map { it.nombreCategoria }

        assertEquals(listOf("Sin categoría", "Sin categoría", "Tazas"), nombres)
    }

    @Test
    fun `los datos incompletos no rompen la lista`() = runBlocking {
        responder("""{"exito":true,"productos":[null,{"nombre":"Sin id"},{"_id":"1"}]}""")
        assertEquals(Resultado.Exito(listOf(Producto("1", "", "", "", 0.0, 0))), productos.listar())

        responder("""{"exito":true,"productos":[]}""")
        assertEquals(Resultado.Exito(emptyList<Producto>()), productos.listar())

        responder("""{"exito":true}""")
        assertEquals(RESPUESTA_INESPERADA, productos.listar())
    }

    @Test
    fun `el detalle pide un solo producto y acepta que falten datos`() = runBlocking {
        responder("""{"exito":true,"producto":{"_id":"p1","nombre":"Taza","precio":10,"stock":2,"categoriaId":null}}""")

        assertEquals(Resultado.Exito(Producto("p1", "Taza", "", "", 10.0, 2)), productos.obtener("p1"))
        val peticion = servidor.takeRequest()
        assertEquals("GET /api/productos/obtenerUno/p1", "${peticion.method} ${peticion.url.encodedPath}")
    }

    private suspend fun crear(repositorio: ProductoRepositorio = productos, descripcion: String = "  ") =
        repositorio.crear(" Taza ", descripcion, " Pikachu ", "c1", " Estante 1 ", 299.9, 0)

    @Test
    fun `el alta limpia los textos y no envia una descripcion en blanco`() = runBlocking {
        repeat(2) { responder("""{"exito":true,"mensaje":"Producto creado correctamente"}""", codigo = 201) }

        assertEquals(Resultado.Exito("Producto creado correctamente"), crear())
        val peticion = servidor.takeRequest()
        assertEquals("POST /api/productos/alta", "${peticion.method} ${peticion.url.encodedPath}")
        assertEquals(
            """{"nombre":"Taza","pokemonEspecie":"pikachu","categoriaId":"c1","ubicacion":"Estante 1","precio":299.9,"stock":0}""",
            peticion.body?.utf8(),
        )

        crear(descripcion = " Azul ")
        assertEquals(true, servidor.takeRequest().body?.utf8()?.contains(""""descripcion":"Azul""""))
    }

    @Test
    fun `un alta rechazada da el mensaje de la API`() = runBlocking {
        for ((codigo, mensaje) in listOf(400 to "El Pokémon especificado no existe", 503 to "PokéAPI no está disponible")) {
            responder("""{"exito":false,"mensaje":"$mensaje"}""", codigo)
            assertEquals(Resultado.Error(codigo, mensaje), crear())
        }
    }

    @Test
    fun `si se agota el tiempo del alta avisa que quiza se guardo y no la repite`() = runBlocking {
        var envios = 0
        val sinRespuesta = Interceptor { envios++; throw SocketTimeoutException() }
        val api = crearRetrofit("http://simulado.invalid/", sinRespuesta, depurar = false).create(ProductoApi::class.java)

        assertEquals(
            Resultado.Error(TIEMPO_AGOTADO, "No sabemos si se guardó. Revisa la lista antes de intentarlo de nuevo"),
            crear(ProductoRepositorio(api)),
        )
        assertEquals(1, envios)
    }

    @Test
    fun `si la conexion se corta con el alta enviada avisa que quiza se guardo`() = runBlocking {
        val dudoso = "No sabemos si se guardó. Revisa la lista antes de intentarlo de nuevo"
        val respuesta = """{"exito":true,"mensaje":"Producto creado correctamente"}"""

        // Antes de responder y a la mitad de la respuesta
        servidor.enqueue(MockResponse.Builder().onResponseStart(SocketEffect.CloseSocket()).build())
        servidor.enqueue(MockResponse.Builder().code(201).body(respuesta).onResponseBody(SocketEffect.CloseSocket()).build())
        repeat(2) { assertEquals(Resultado.Error(CONEXION_CORTADA, dudoso), crear()) }

        assertEquals(2, servidor.requestCount) // ninguna se repitió
    }

    @Test
    fun `si nunca se conecto lo dice, porque es seguro que no se guardo`() = runBlocking {
        val sinConexion = Resultado.Error(SIN_CONEXION, "No se pudo conectar al servidor")

        servidor.close()
        assertEquals(sinConexion, crear())

        // Agotar el tiempo al conectar no es lo mismo que esperar la respuesta. 192.0.2.1 no existe (RFC 5737)
        val pocoTiempo = Interceptor { it.withConnectTimeout(200, TimeUnit.MILLISECONDS).proceed(it.request()) }
        val api = crearRetrofit("http://192.0.2.1/", pocoTiempo, depurar = false).create(ProductoApi::class.java)
        assertEquals(sinConexion, crear(ProductoRepositorio(api)))
    }

    private val original = Producto(
        id = "p1", nombre = "Taza", especie = "pikachu", ubicacion = "Estante 1", precio = 299.9, stock = 3,
        descripcion = "Azul", categoria = Categoria("c1", "Tazas", "", "A1"),
    )

    /** Guarda [editado] como edición de [original] y devuelve lo que se envió. */
    private suspend fun enviado(editado: Producto): String? {
        responder("""{"exito":true,"mensaje":"Producto actualizado correctamente"}""")
        val resultado = productos.actualizar(
            original, editado.nombre, editado.descripcion, editado.especie, editado.categoria?.id.orEmpty(),
            editado.ubicacion, editado.precio, editado.stock,
        )
        assertEquals(Resultado.Exito("Producto actualizado correctamente"), resultado)
        val peticion = servidor.takeRequest()
        assertEquals("PUT /api/productos/actualizar/p1", "${peticion.method} ${peticion.url.encodedPath}")
        return peticion.body?.utf8()
    }

    @Test
    fun `una edicion envia solo los campos que cambiaron`() = runBlocking {
        // Sin categoriaId: así se conserva una inactiva, que la API rechazaría (RF-29)
        assertEquals("""{"stock":0}""", enviado(original.copy(nombre = " Taza ", especie = " Pikachu ", stock = 0)))
        assertEquals("""{"descripcion":""}""", enviado(original.copy(descripcion = "  ")))
        assertEquals(
            """{"nombre":"Vaso","descripcion":"Rojo","pokemonEspecie":"eevee","categoriaId":"c2","ubicacion":"Estante 2","precio":10.0,"stock":5}""",
            enviado(Producto("p1", "Vaso", "eevee", "Estante 2", 10.0, 5, "Rojo", Categoria("c2", "Vasos", "", ""))),
        )
    }

    @Test
    fun `una edicion rechazada da el mensaje de la API`() = runBlocking {
        for ((codigo, mensaje) in listOf(400 to "La categoría especificada no existe", 404 to "Producto no encontrado")) {
            responder("""{"exito":false,"mensaje":"$mensaje"}""", codigo)
            assertEquals(
                Resultado.Error(codigo, mensaje),
                productos.actualizar(original, "Taza", "Azul", "pikachu", "c2", "Estante 1", 299.9, 3),
            )
        }
    }

    @Test
    fun `eliminar da el mensaje de la API y un 403 sugiere volver a entrar`() = runBlocking {
        responder("""{"exito":true,"mensaje":"Producto eliminado correctamente"}""")
        assertEquals(Resultado.Exito("Producto eliminado correctamente"), productos.eliminar("p1"))
        val peticion = servidor.takeRequest()
        assertEquals("DELETE /api/productos/eliminar/p1", "${peticion.method} ${peticion.url.encodedPath}")

        responder("""{"exito":false,"mensaje":"No tienes permisos"}""", codigo = 403)
        assertEquals(
            Resultado.Error(403, "No tienes permisos. Si cambiaron tu rol, vuelve a iniciar sesión"),
            productos.eliminar("p1"),
        )
    }

    @Test
    fun `un producto borrado da el 404 de la API`() = runBlocking {
        responder("""{"exito":false,"mensaje":"Producto no encontrado"}""", codigo = 404)
        assertEquals(Resultado.Error(404, "Producto no encontrado"), productos.obtener("p1"))

        responder("""{"exito":true}""")
        assertEquals(RESPUESTA_INESPERADA, productos.obtener("p1"))
    }
}
