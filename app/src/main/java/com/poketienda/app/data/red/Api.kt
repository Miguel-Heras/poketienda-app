package com.poketienda.app.data.red

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Las rutas van sin "/" inicial porque API_BASE_URL ya termina en "/"

interface SaludApi {
    @GET("api/health") suspend fun consultar(): SaludRespuesta
}

interface AuthApi {
    @POST("api/auth/register") suspend fun registrar(@Body datos: RegistroPeticion): AuthRespuesta
    @POST("api/auth/login") suspend fun iniciarSesion(@Body datos: LoginPeticion): AuthRespuesta
}

interface CategoriaApi {
    @GET("api/categorias/obtenerVarios") suspend fun listar(): CategoriasRespuesta
    @GET("api/categorias/obtenerUno/{id}") suspend fun obtener(@Path("id") id: String): CategoriaRespuesta
    @POST("api/categorias/alta") suspend fun crear(@Body datos: CategoriaPeticion): CategoriaRespuesta
    @PUT("api/categorias/actualizar/{id}") suspend fun actualizar(@Path("id") id: String, @Body cambios: CategoriaPeticion): CategoriaRespuesta
    @DELETE("api/categorias/eliminar/{id}") suspend fun eliminar(@Path("id") id: String): MensajeRespuesta
}

interface ProductoApi {
    @GET("api/productos/obtenerVarios") suspend fun listar(): ProductosRespuesta
    @GET("api/productos/obtenerUno/{id}") suspend fun obtener(@Path("id") id: String): ProductoRespuesta
    @POST("api/productos/alta") suspend fun crear(@Body datos: ProductoPeticion): ProductoRespuesta
    @PUT("api/productos/actualizar/{id}") suspend fun actualizar(@Path("id") id: String, @Body cambios: ProductoPeticion): ProductoRespuesta
    @DELETE("api/productos/eliminar/{id}") suspend fun eliminar(@Path("id") id: String): MensajeRespuesta
}

// --- Lo que se envía ---

// Estas dos no son data class: su toString() mostraría la contraseña
class RegistroPeticion(val nombre: String, val email: String, val password: String)

class LoginPeticion(val email: String, val password: String)

// Gson omite los nulos: una edición lleva solo los campos que cambiaron (RF-33, RF-39)
data class CategoriaPeticion(
    val nombre: String? = null,
    val descripcion: String? = null,
    val codigoPasillo: String? = null,
)

data class ProductoPeticion(
    val nombre: String? = null,
    val descripcion: String? = null, // "" la borra; null no la cambia
    val pokemonEspecie: String? = null,
    val categoriaId: String? = null,
    val ubicacion: String? = null,
    val precio: Double? = null,
    val stock: Int? = null,
)

// --- Lo que se recibe: todo opcional, porque Gson no respeta los tipos no nulos de Kotlin ---

data class SaludRespuesta(val status: String? = null)

data class MensajeRespuesta(val exito: Boolean? = null, val mensaje: String? = null)

// Tampoco es data class: su toString() mostraría el token. El registro responde sin él
class AuthRespuesta(
    val exito: Boolean? = null,
    val mensaje: String? = null,
    val usuario: UsuarioDto? = null,
    val token: String? = null,
)

data class CategoriasRespuesta(val exito: Boolean? = null, val categorias: List<CategoriaDto?>? = null)

data class CategoriaRespuesta(
    val exito: Boolean? = null,
    val mensaje: String? = null,
    val categoria: CategoriaDto? = null,
)

data class ProductosRespuesta(val exito: Boolean? = null, val productos: List<ProductoDto?>? = null)

data class ProductoRespuesta(
    val exito: Boolean? = null,
    val mensaje: String? = null,
    val producto: ProductoDto? = null,
)

data class UsuarioDto(
    val id: String? = null, // único recurso que usa "id" y no "_id"
    val nombre: String? = null,
    val email: String? = null,
    val rol: String? = null,
)

data class CategoriaDto(
    @SerializedName("_id") val id: String? = null,
    val nombre: String? = null,
    val descripcion: String? = null, // no llega cuando la categoría viene dentro de un producto
    val codigoPasillo: String? = null,
)

data class ProductoDto(
    @SerializedName("_id") val id: String? = null,
    val nombre: String? = null,
    val descripcion: String? = null,
    val pokemonEspecie: String? = null,
    @SerializedName("categoriaId") val categoria: CategoriaDto? = null, // se envía como texto y se recibe como objeto
    val ubicacion: String? = null,
    val precio: Double? = null,
    val stock: Int? = null,
    val datosExternos: DatosExternosDto? = null,
)

data class DatosExternosDto(
    val pokedexId: Int? = null,
    val tipoPrincipal: String? = null,
    val spriteOficial: String? = null,
)
