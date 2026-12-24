package com.poketienda.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.poketienda.app.data.sesion.AjustesStore
import com.poketienda.app.modelo.Tema
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tema elegido en Perfil: RF-53. */
class AjustesStoreTest {

    private class DiscoDanado : DataStore<Preferences> {
        override val data: Flow<Preferences> = flow { throw IOException() }
        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            throw IOException()
    }

    private val disco = DiscoFalso()

    private fun abrirApp(almacen: DataStore<Preferences> = disco) =
        AjustesStore(almacen, CoroutineScope(Dispatchers.Unconfined))

    @Test
    fun `sin elegir nada sigue al sistema`() = assertEquals(Tema.SISTEMA, abrirApp().tema.value)

    @Test
    fun `el tema elegido sigue ahi al reabrir la app`() {
        for (tema in listOf(Tema.OSCURO, Tema.CLARO, Tema.SISTEMA)) {
            val ajustes = abrirApp()
            ajustes.elegir(tema)
            assertEquals(tema, ajustes.tema.value)
            assertEquals(tema, abrirApp().tema.value)
        }
    }

    @Test
    fun `un valor desconocido o un disco danado no cierran la app`() {
        disco.data.value = preferencesOf(stringPreferencesKey("tema") to "MORADO")
        assertEquals(Tema.SISTEMA, abrirApp().tema.value)

        val ajustes = abrirApp(DiscoDanado())
        assertEquals(Tema.SISTEMA, ajustes.tema.value)
        ajustes.elegir(Tema.OSCURO)
        assertEquals(Tema.OSCURO, ajustes.tema.value)
    }
}
