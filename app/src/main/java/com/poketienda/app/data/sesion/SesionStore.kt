package com.poketienda.app.data.sesion

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.poketienda.app.modelo.Usuario
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Archivo `sesion`. Los ajustes van en otro, para que cerrar sesión no los borre. */
val Context.almacenSesion: DataStore<Preferences> by preferencesDataStore(
    name = "sesion",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

sealed interface EstadoSesion {
    /** Todavía se lee DataStore: se muestra la pantalla de carga, no el Login (RF-17). */
    data object Cargando : EstadoSesion

    /** Con [vencida], el Login avisa que la sesión expiró (RF-5, RF-18). */
    data class SinSesion(val vencida: Boolean = false) : EstadoSesion

    // No es data class: su toString() mostraría el token
    class Activa(val token: String, val usuario: Usuario) : EstadoSesion
}

/** Guarda la sesión en DataStore y la mantiene en memoria. Hay una sola instancia; [ahora] va en segundos. */
class SesionStore(
    private val almacen: DataStore<Preferences>,
    private val alcance: CoroutineScope,
    private val ahora: () -> Long = { System.currentTimeMillis() / 1000 },
) {
    private val _estado = MutableStateFlow<EstadoSesion>(EstadoSesion.Cargando)
    val estado: StateFlow<EstadoSesion> = _estado.asStateFlow()

    /** Para el interceptor: OkHttp no puede suspenderse, así que lee el valor en memoria. */
    val token: String? get() = (_estado.value as? EstadoSesion.Activa)?.token

    // Leer, guardar y cerrar van de uno en uno. El disco se escribe antes de avisar del cambio:
    // al avisar se cambia de pantalla y se cancelaría lo que falte
    private val turno = Mutex()

    init {
        alcance.launch { turno.withLock { leer() } }
    }

    private suspend fun leer() {
        val guardado = almacen.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .first()
        val token = guardado[TOKEN]
        _estado.value = when {
            token == null -> EstadoSesion.SinSesion()
            estaVigente(token, ahora()) -> EstadoSesion.Activa(
                token,
                Usuario(
                    id = guardado[USUARIO_ID].orEmpty(),
                    nombre = guardado[USUARIO_NOMBRE].orEmpty(),
                    email = guardado[USUARIO_EMAIL].orEmpty(),
                    rol = guardado[USUARIO_ROL].orEmpty(),
                ),
            )
            else -> {
                escribir { it.clear() }
                EstadoSesion.SinSesion(vencida = true)
            }
        }
    }

    /** RF-16. */
    suspend fun guardar(token: String, usuario: Usuario) = turno.withLock {
        escribir {
            it[TOKEN] = token
            it[USUARIO_ID] = usuario.id
            it[USUARIO_NOMBRE] = usuario.nombre
            it[USUARIO_EMAIL] = usuario.email
            it[USUARIO_ROL] = usuario.rol
        }
        _estado.value = EstadoSesion.Activa(token, usuario)
    }

    /** El usuario tocó Cerrar sesión (RF-45). */
    fun cerrar() = cerrarSi(vencida = false) { true }

    /** La API rechazó [token] (RF-5). Si ya hay otra sesión, el rechazo llegó tarde y se ignora. */
    fun cerrarSiEs(token: String?) = cerrarSi(vencida = true) { it.token == token }

    /** Se llama al volver a la app (RF-18). Al abrirla no hace falta: ya se revisa al leer. */
    fun revisarVigencia() = cerrarSi(vencida = true) { !estaVigente(it.token, ahora()) }

    private fun cerrarSi(vencida: Boolean, condicion: (EstadoSesion.Activa) -> Boolean) {
        alcance.launch {
            turno.withLock {
                val actual = _estado.value
                if (actual is EstadoSesion.Activa && condicion(actual)) {
                    escribir { it.clear() }
                    _estado.value = EstadoSesion.SinSesion(vencida)
                }
            }
        }
    }

    // Si el disco falla (por ejemplo, está lleno), la app no se cierra: sigue con la sesión en memoria
    private suspend fun escribir(cambio: (MutablePreferences) -> Unit) {
        try {
            almacen.edit { cambio(it) }
        } catch (_: IOException) {
        }
    }

    private companion object {
        val TOKEN = stringPreferencesKey("token")
        val USUARIO_ID = stringPreferencesKey("usuario_id")
        val USUARIO_NOMBRE = stringPreferencesKey("usuario_nombre")
        val USUARIO_EMAIL = stringPreferencesKey("usuario_email")
        val USUARIO_ROL = stringPreferencesKey("usuario_rol")
    }
}
