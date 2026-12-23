package com.poketienda.app.data.repositorio

import com.poketienda.app.data.red.CategoriaApi
import com.poketienda.app.data.red.CategoriaDto
import com.poketienda.app.data.red.CategoriaPeticion
import com.poketienda.app.data.red.RESPUESTA_INESPERADA
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.red.llamarApi
import com.poketienda.app.modelo.Categoria
import java.text.Collator
import java.util.Locale

class CategoriaRepositorio(private val api: CategoriaApi) {

    suspend fun listar(): Resultado<List<Categoria>> = when (val r = llamarApi { api.listar() }) {
        is Resultado.Error -> r
        is Resultado.Exito -> r.datos.categorias?.let { Resultado.Exito(enOrden(it)) } ?: RESPUESTA_INESPERADA
    }

    /** Devuelve el mensaje de la API. */
    suspend fun crear(nombre: String, descripcion: String, codigoPasillo: String): Resultado<String> {
        val datos = CategoriaPeticion(nombre.trim(), descripcion.trim(), codigoPasillo.trim())
        return when (val r = llamarApi { api.crear(datos) }) {
            is Resultado.Error -> r
            is Resultado.Exito -> Resultado.Exito(r.datos.mensaje ?: "Categoría creada correctamente")
        }
    }

    // MongoDB pone las minúsculas y los acentos después de la Z: "Útiles" saldría al final
    private fun enOrden(recibidas: List<CategoriaDto?>): List<Categoria> =
        recibidas.mapNotNull { it?.aModelo() }
            .sortedWith(compareBy(Collator.getInstance(Locale.forLanguageTag("es"))) { it.nombre })

    // Sin id no se podría editar ni elegir en un producto
    private fun CategoriaDto.aModelo(): Categoria? =
        id?.let { Categoria(it, nombre.orEmpty(), descripcion.orEmpty(), codigoPasillo.orEmpty()) }
}
