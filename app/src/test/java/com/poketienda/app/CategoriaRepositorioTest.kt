package com.poketienda.app

import com.poketienda.app.data.red.AuthInterceptor
import com.poketienda.app.data.red.CategoriaApi
import com.poketienda.app.data.red.RESPUESTA_INESPERADA
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.red.crearRetrofit
import com.poketienda.app.data.repositorio.CategoriaRepositorio
import com.poketienda.app.modelo.Categoria
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Lista y alta de categorías: RF-37, RF-38 y RF-41. */
class CategoriaRepositorioTest {

    private val servidor = MockWebServer()
    private lateinit var categorias: CategoriaRepositorio

    @Before
    fun preparar() {
        servidor.start()
        val retrofit = crearRetrofit(servidor.url("/").toString(), AuthInterceptor({ "token-1" }, {}), depurar = false)
        categorias = CategoriaRepositorio(retrofit.create(CategoriaApi::class.java))
    }

    @After
    fun cerrar() = servidor.close()

    private fun responder(codigo: Int, cuerpo: String) =
        servidor.enqueue(MockResponse.Builder().code(codigo).body(cuerpo).build())

    @Test
    fun `la lista sale en orden alfabetico en español`() = runBlocking {
        responder(
            200,
            """{"exito":true,"categorias":[{"_id":"1","nombre":"Tazas"},{"_id":"2","nombre":"Zapatos"},
               {"_id":"3","nombre":"peluches"},{"_id":"4","nombre":"Álbumes"}]}""",
        )

        val nombres = (categorias.listar() as Resultado.Exito).datos.map { it.nombre }

        assertEquals(listOf("Álbumes", "peluches", "Tazas", "Zapatos"), nombres)
    }

    @Test
    fun `los datos incompletos no rompen la lista`() = runBlocking {
        responder(200, """{"exito":true,"categorias":[null,{"nombre":"Sin id"},{"_id":"1","nombre":"Tazas"}]}""")
        assertEquals(Resultado.Exito(listOf(Categoria("1", "Tazas", "", ""))), categorias.listar())

        responder(200, """{"exito":true,"categorias":[]}""")
        assertEquals(Resultado.Exito(emptyList<Categoria>()), categorias.listar())

        responder(200, """{"exito":true}""")
        assertEquals(RESPUESTA_INESPERADA, categorias.listar())
    }

    @Test
    fun `crear envia los tres campos sin espacios y da el mensaje de la API`() = runBlocking {
        responder(201, """{"exito":true,"mensaje":"Categoría creada correctamente","categoria":{"_id":"1"}}""")

        assertEquals(
            Resultado.Exito("Categoría creada correctamente"),
            categorias.crear(" Peluches ", " Oficiales ", " A1 "),
        )
        assertEquals(
            """{"nombre":"Peluches","descripcion":"Oficiales","codigoPasillo":"A1"}""",
            servidor.takeRequest().body?.utf8(),
        )
    }

    @Test
    fun `un nombre repetido da el mensaje de la API`() = runBlocking {
        val mensaje = "Ya existe un registro con el mismo valor en el campo 'nombre'"
        responder(400, """{"exito":false,"mensaje":"$mensaje"}""")

        assertEquals(Resultado.Error(400, mensaje), categorias.crear("peluches", "Otros", "A2"))
    }
}
