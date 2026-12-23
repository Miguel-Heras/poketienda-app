package com.poketienda.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.poketienda.app.data.sesion.EstadoSesion
import com.poketienda.app.data.sesion.SesionStore
import com.poketienda.app.modelo.Usuario
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Sesión guardada, vencida y cerrada: RF-5 y RF-16 a RF-18. */
class SesionStoreTest {

    /** Guarda en memoria: abrir otro SesionStore con el mismo disco equivale a reabrir la app. */
    private class DiscoFalso : DataStore<Preferences> {
        override val data = MutableStateFlow(emptyPreferences())
        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            transform(data.value).also { data.value = it }
    }

    private class DiscoDanado : DataStore<Preferences> {
        override val data: Flow<Preferences> = flow { throw IOException() }
        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            throw IOException()
    }

    private val disco = DiscoFalso()
    private var ahora = 1_800_000_000L
    private val ana = Usuario("u1", "Ana", "ana@correo.com", "ADMIN")
    private val token = tokenDePrueba("""{"sub":"u1","exp":${ahora + 3600}}""")
    private val otroToken = tokenDePrueba("""{"sub":"u1","exp":${ahora + 7200}}""")

    // Unconfined ejecuta todo en el momento, sin esperas en las pruebas
    private fun abrirApp(almacen: DataStore<Preferences> = disco) =
        SesionStore(almacen, CoroutineScope(Dispatchers.Unconfined), ahora = { ahora })

    @Test
    fun `sin nada guardado no hay sesion ni aviso`() {
        val sesion = abrirApp()

        assertEquals(EstadoSesion.SinSesion(vencida = false), sesion.estado.value)
        assertNull(sesion.token)
    }

    @Test
    fun `la sesion sigue ahi al reabrir la app`() = runBlocking {
        abrirApp().guardar(token, ana)

        val reabierta = abrirApp()

        assertEquals(token, reabierta.token)
        assertEquals(ana, (reabierta.estado.value as EstadoSesion.Activa).usuario)
    }

    @Test
    fun `al abrir con el token vencido se borra la sesion y se avisa`() = runBlocking {
        abrirApp().guardar(token, ana)
        ahora += 3600

        assertEquals(EstadoSesion.SinSesion(vencida = true), abrirApp().estado.value)
        assertEquals(emptyPreferences(), disco.data.value)
    }

    @Test
    fun `al volver a la app solo se cierra la sesion vencida`() = runBlocking {
        val sesion = abrirApp()
        sesion.guardar(token, ana)

        sesion.revisarVigencia()
        assertEquals(token, sesion.token)

        ahora += 3600
        sesion.revisarVigencia()
        assertEquals(EstadoSesion.SinSesion(vencida = true), sesion.estado.value)
        assertEquals(emptyPreferences(), disco.data.value)
    }

    @Test
    fun `un 401 atrasado no cierra la sesion nueva`() = runBlocking {
        val sesion = abrirApp()
        sesion.guardar(token, ana)
        sesion.guardar(otroToken, ana)

        sesion.cerrarSiEs(token)
        sesion.cerrarSiEs(null)
        assertEquals(otroToken, sesion.token)

        sesion.cerrarSiEs(otroToken)
        assertEquals(EstadoSesion.SinSesion(vencida = true), sesion.estado.value)
        assertEquals(emptyPreferences(), disco.data.value)
    }

    @Test
    fun `cerrar sesion la borra sin aviso`() = runBlocking {
        val sesion = abrirApp()
        sesion.guardar(token, ana)

        sesion.cerrar()

        assertEquals(EstadoSesion.SinSesion(vencida = false), sesion.estado.value)
        assertEquals(EstadoSesion.SinSesion(vencida = false), abrirApp().estado.value)
    }

    @Test
    fun `si el disco falla la app sigue funcionando`() = runBlocking {
        val sesion = abrirApp(DiscoDanado())
        assertEquals(EstadoSesion.SinSesion(vencida = false), sesion.estado.value)

        sesion.guardar(token, ana)
        assertEquals(token, sesion.token)
    }
}
