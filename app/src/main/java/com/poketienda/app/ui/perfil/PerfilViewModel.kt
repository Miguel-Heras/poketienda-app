package com.poketienda.app.ui.perfil

import androidx.lifecycle.ViewModel
import com.poketienda.app.data.sesion.AjustesStore
import com.poketienda.app.data.sesion.EstadoSesion
import com.poketienda.app.data.sesion.SesionStore
import com.poketienda.app.modelo.Tema
import com.poketienda.app.modelo.Usuario
import kotlinx.coroutines.flow.StateFlow

class PerfilViewModel(private val sesion: SesionStore, private val ajustes: AjustesStore) : ViewModel() {
    /** No cambia mientras exista la pantalla: con otra sesión se crea otro ViewModel. */
    val usuario: Usuario? = (sesion.estado.value as? EstadoSesion.Activa)?.usuario

    val tema: StateFlow<Tema?> = ajustes.tema

    fun elegirTema(tema: Tema) = ajustes.elegir(tema)

    /** Al quedar sin sesión, la navegación abre el Login (RF-45). */
    fun cerrarSesion() = sesion.cerrar()
}
