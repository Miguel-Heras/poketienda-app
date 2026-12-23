package com.poketienda.app

import com.poketienda.app.data.red.AuthInterceptor
import com.poketienda.app.data.red.ProductoApi
import com.poketienda.app.data.red.RESPUESTA_INESPERADA
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.red.crearRetrofit
import com.poketienda.app.data.repositorio.ProductoRepositorio
import com.poketienda.app.modelo.Categoria
import com.poketienda.app.modelo.Producto
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Productos: RF-19, RF-22, RF-24 y RF-27. */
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

    @Test
    fun `un producto borrado da el 404 de la API`() = runBlocking {
        responder("""{"exito":false,"mensaje":"Producto no encontrado"}""", codigo = 404)
        assertEquals(Resultado.Error(404, "Producto no encontrado"), productos.obtener("p1"))

        responder("""{"exito":true}""")
        assertEquals(RESPUESTA_INESPERADA, productos.obtener("p1"))
    }
}
