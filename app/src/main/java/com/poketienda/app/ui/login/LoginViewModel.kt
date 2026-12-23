package com.poketienda.app.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.repositorio.AuthRepositorio
import com.poketienda.app.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class EstadoServidor { COMPROBANDO, CONECTADO, SIN_CONEXION }

data class LoginUi(
    val servidor: EstadoServidor = EstadoServidor.COMPROBANDO,
    val email: String = "",
    val contrasena: String = "",
    val errorEmail: String? = null,
    val errorContrasena: String? = null,
    /** Lo que respondió la API: credenciales incorrectas, demasiados intentos, sin conexión… */
    val errorEnvio: String? = null,
    val enviando: Boolean = false,
    /** Avisa por qué se volvió al Login (RF-5, RF-18). Se quita al intentar entrar. */
    val sesionVencida: Boolean = false,
)

class LoginViewModel(private val auth: AuthRepositorio, sesionVencida: Boolean) : ViewModel() {
    private val _ui = MutableStateFlow(LoginUi(sesionVencida = sesionVencida))
    val ui: StateFlow<LoginUi> = _ui.asStateFlow()

    init {
        consultarServidor()
    }

    /** Al tocar el indicador. Si ya se está comprobando, no manda otra petición. */
    fun comprobarServidor() {
        if (_ui.value.servidor == EstadoServidor.COMPROBANDO) return
        _ui.update { it.copy(servidor = EstadoServidor.COMPROBANDO) }
        consultarServidor()
    }

    private fun consultarServidor() {
        viewModelScope.launch {
            val estado = if (auth.hayServidor()) EstadoServidor.CONECTADO else EstadoServidor.SIN_CONEXION
            _ui.update { it.copy(servidor = estado) }
        }
    }

    fun cambiarEmail(valor: String) = _ui.update { it.copy(email = valor, errorEmail = null, errorEnvio = null) }

    fun cambiarContrasena(valor: String) =
        _ui.update { it.copy(contrasena = valor, errorContrasena = null, errorEnvio = null) }

    /** Deja listo el correo de una cuenta recién creada (RF-13). */
    fun prepararCon(email: String) = _ui.update { LoginUi(servidor = it.servidor, email = email) }

    fun iniciarSesion() {
        val datos = _ui.value
        if (datos.enviando) return
        val errorEmail = Validaciones.correo(datos.email)
        val errorContrasena = Validaciones.contrasenaLogin(datos.contrasena)
        val valido = errorEmail == null && errorContrasena == null
        _ui.update {
            it.copy(
                errorEmail = errorEmail,
                errorContrasena = errorContrasena,
                errorEnvio = null,
                enviando = valido,
                sesionVencida = it.sesionVencida && !valido,
            )
        }
        if (!valido) return // RF-9: no se envía nada

        viewModelScope.launch {
            val resultado = auth.iniciarSesion(datos.email, datos.contrasena)
            // Si salió bien no hay nada que mostrar: la sesión guardada cambia de pantalla
            if (resultado is Resultado.Error) {
                _ui.update { it.copy(errorEnvio = resultado.mensaje, enviando = false) }
            }
        }
    }
}
