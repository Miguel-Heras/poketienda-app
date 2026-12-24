package com.poketienda.app.data.repositorio

import com.poketienda.app.data.red.CONEXION_CORTADA
import com.poketienda.app.data.red.ProductoApi
import com.poketienda.app.data.red.ProductoDto
import com.poketienda.app.data.red.ProductoPeticion
import com.poketienda.app.data.red.RESPUESTA_INESPERADA
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.red.TIEMPO_AGOTADO
import com.poketienda.app.data.red.llamarApi
import com.poketienda.app.modelo.Producto
import com.poketienda.app.util.Validaciones

class ProductoRepositorio(private val api: ProductoApi) {

    /** En el orden de la API: el más nuevo va primero. */
    suspend fun listar(): Resultado<List<Producto>> = when (val r = llamarApi { api.listar() }) {
        is Resultado.Error -> r
        is Resultado.Exito ->
            r.datos.productos?.let { lista -> Resultado.Exito(lista.mapNotNull { it?.aModelo() }) } ?: RESPUESTA_INESPERADA
    }

    suspend fun obtener(id: String): Resultado<Producto> = when (val r = llamarApi { api.obtener(id) }) {
        is Resultado.Error -> r
        is Resultado.Exito -> r.datos.producto?.aModelo()?.let { Resultado.Exito(it) } ?: RESPUESTA_INESPERADA
    }

    /** Devuelve el mensaje de la API. Una descripción en blanco no se envía. */
    suspend fun crear(
        nombre: String,
        descripcion: String,
        especie: String,
        categoriaId: String,
        ubicacion: String,
        precio: Double,
        stock: Int,
    ): Resultado<String> {
        val datos = ProductoPeticion(
            nombre = nombre.trim(),
            descripcion = descripcion.trim().ifEmpty { null },
            pokemonEspecie = Validaciones.aEspecie(especie),
            categoriaId = categoriaId,
            ubicacion = ubicacion.trim(),
            precio = precio,
            stock = stock,
        )
        return when (val r = llamarApi { api.crear(datos) }) {
            is Resultado.Exito -> Resultado.Exito(r.datos.mensaje ?: "Producto creado correctamente")
            // El backend acepta productos repetidos: reintentar a ciegas podría duplicarlo (RF-36)
            is Resultado.Error ->
                if (r.codigo == TIEMPO_AGOTADO || r.codigo == CONEXION_CORTADA)
                    r.copy(mensaje = "No sabemos si se guardó. Revisa la lista antes de intentarlo de nuevo")
                else r
        }
    }

    /** Envía solo los campos distintos de los de [original] (RF-33). Devuelve el mensaje de la API. */
    suspend fun actualizar(
        original: Producto,
        nombre: String,
        descripcion: String,
        especie: String,
        categoriaId: String,
        ubicacion: String,
        precio: Double,
        stock: Int,
    ): Resultado<String> {
        val cambios = ProductoPeticion(
            nombre = nombre.trim().takeIf { it != original.nombre },
            descripcion = descripcion.trim().takeIf { it != original.descripcion }, // "" la borra
            pokemonEspecie = Validaciones.aEspecie(especie).takeIf { it != original.especie },
            categoriaId = categoriaId.takeIf { it != original.categoria?.id },
            ubicacion = ubicacion.trim().takeIf { it != original.ubicacion },
            precio = precio.takeIf { it != original.precio },
            stock = stock.takeIf { it != original.stock },
        )
        return when (val r = llamarApi { api.actualizar(original.id, cambios) }) {
            is Resultado.Error -> r
            is Resultado.Exito -> Resultado.Exito(r.datos.mensaje ?: "Producto actualizado correctamente")
        }
    }

    /** Devuelve el mensaje de la API. */
    suspend fun eliminar(id: String): Resultado<String> = when (val r = llamarApi { api.eliminar(id) }) {
        is Resultado.Error -> r.conSugerenciaDeRol()
        is Resultado.Exito -> Resultado.Exito(r.datos.mensaje ?: "Producto eliminado correctamente")
    }

    // Sin id no se podría abrir su detalle
    private fun ProductoDto.aModelo(): Producto? = id?.let {
        Producto(
            id = it,
            nombre = nombre.orEmpty(),
            especie = pokemonEspecie.orEmpty(),
            ubicacion = ubicacion.orEmpty(),
            precio = precio ?: 0.0,
            stock = stock ?: 0,
            descripcion = descripcion.orEmpty(),
            categoria = categoria?.aModelo(),
            pokedexId = datosExternos?.pokedexId,
            tipo = datosExternos?.tipoPrincipal,
            sprite = datosExternos?.spriteOficial,
        )
    }
}
