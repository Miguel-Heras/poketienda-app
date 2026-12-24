package com.poketienda.app

import android.app.Application
import android.content.Context
import com.poketienda.app.data.red.AuthApi
import com.poketienda.app.data.red.AuthInterceptor
import com.poketienda.app.data.red.CategoriaApi
import com.poketienda.app.data.red.ProductoApi
import com.poketienda.app.data.red.SaludApi
import com.poketienda.app.data.red.crearRetrofit
import com.poketienda.app.data.repositorio.AuthRepositorio
import com.poketienda.app.data.repositorio.CategoriaRepositorio
import com.poketienda.app.data.repositorio.ProductoRepositorio
import com.poketienda.app.data.sesion.AjustesStore
import com.poketienda.app.data.sesion.SesionStore
import com.poketienda.app.data.sesion.almacenAjustes
import com.poketienda.app.data.sesion.almacenSesion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import retrofit2.Retrofit

class PokeTiendaApp : Application() {
    val contenedor by lazy { ContenedorApp(this) }
}

/** Crea una sola instancia de cada pieza para toda la app (plan.md, sección 1). */
class ContenedorApp(contexto: Context) {
    val sesion = SesionStore(contexto.almacenSesion, CoroutineScope(SupervisorJob() + Dispatchers.Default))

    val ajustes = AjustesStore(contexto.almacenAjustes, CoroutineScope(SupervisorJob() + Dispatchers.Default))

    private val retrofit: Retrofit = crearRetrofit(
        baseUrl = BuildConfig.API_BASE_URL,
        auth = AuthInterceptor(tokenActual = { sesion.token }, alRechazarToken = sesion::cerrarSiEs),
        depurar = BuildConfig.DEBUG,
    )

    val auth = AuthRepositorio(
        saludApi = retrofit.create(SaludApi::class.java),
        authApi = retrofit.create(AuthApi::class.java),
        sesion = sesion,
    )

    val categorias = CategoriaRepositorio(retrofit.create(CategoriaApi::class.java))

    val productos = ProductoRepositorio(retrofit.create(ProductoApi::class.java))
}
