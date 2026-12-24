package com.poketienda.app.data.sesion

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.poketienda.app.modelo.Tema
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Archivo `ajustes`, aparte de `sesion`: cerrar sesión no lo borra (RF-53). */
val Context.almacenAjustes: DataStore<Preferences> by preferencesDataStore(
    name = "ajustes",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/** Guarda los ajustes del celular y los mantiene en memoria. Hay una sola instancia. */
class AjustesStore(private val almacen: DataStore<Preferences>, private val alcance: CoroutineScope) {
    private val _tema = MutableStateFlow<Tema?>(null)

    /** Es `null` mientras se lee DataStore. */
    val tema: StateFlow<Tema?> = _tema.asStateFlow()

    init {
        alcance.launch {
            val guardado = almacen.data
                .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
                .first()[TEMA]
            _tema.compareAndSet(null, Tema.entries.firstOrNull { it.name == guardado } ?: Tema.SISTEMA)
        }
    }

    /** Se aplica en el momento. Si el disco falla, dura hasta cerrar la app. */
    fun elegir(tema: Tema) {
        _tema.value = tema
        alcance.launch {
            try {
                // Con dos toques seguidos, el último en escribirse también guarda el tema actual
                almacen.edit { it[TEMA] = (_tema.value ?: tema).name }
            } catch (_: IOException) {
            }
        }
    }

    private companion object {
        val TEMA = stringPreferencesKey("tema")
    }
}
