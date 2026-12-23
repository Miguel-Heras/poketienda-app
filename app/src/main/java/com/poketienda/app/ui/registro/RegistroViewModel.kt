package com.poketienda.app.ui.registro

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

data class RegistroUi(
    val nombre: String = "",
    val email: String = "",
    val contrasena: String = "",
    val errorNombre: String? = null,
    val errorEmail: String? = null,
    val errorContrasena: String? = null,
    /** Lo que respondió la API: correo ya registrado, sin conexión… */
    val errorEnvio: String? = null,
    val enviando: Boolean = false,
    /** Mensaje de la API al crear la cuenta, hasta que la pantalla lo muestra (RF-48). */
    val confirmacion: String? = null,
    /** La cuenta se creó, pero no se pudo iniciar sesión con ella: sigue en el Login (RF-13). */
    val faltaEntrar: Boolean = false,
)

class RegistroViewModel(private val auth: AuthRepositorio) : ViewModel() {
    private val _ui = MutableStateFlow(RegistroUi())
    val ui: StateFlow<RegistroUi> = _ui.asStateFlow()

    fun cambiarNombre(valor: String) = _ui.update { it.copy(nombre = valor, errorNombre = null, errorEnvio = null) }

    fun cambiarEmail(valor: String) = _ui.update { it.copy(email = valor, errorEmail = null, errorEnvio = null) }

    fun cambiarContrasena(valor: String) =
        _ui.update { it.copy(contrasena = valor, errorContrasena = null, errorEnvio = null) }

    fun confirmacionMostrada() = _ui.update { it.copy(confirmacion = null) }

    fun registrar() {
        val datos = _ui.value
        if (datos.enviando) return
        val errorNombre = Validaciones.obligatorio(datos.nombre)
        val errorEmail = Validaciones.correo(datos.email)
        val errorContrasena = Validaciones.contrasenaRegistro(datos.contrasena)
        val valido = errorNombre == null && errorEmail == null && errorContrasena == null
        _ui.update {
            it.copy(
                errorNombre = errorNombre,
                errorEmail = errorEmail,
                errorContrasena = errorContrasena,
                errorEnvio = null,
                enviando = valido,
            )
        }
        if (!valido) return // RF-14: no se envía nada

        viewModelScope.launch {
            when (val registro = auth.registrar(datos.nombre, datos.email, datos.contrasena)) {
                is Resultado.Error -> _ui.update { it.copy(errorEnvio = registro.mensaje, enviando = false) }
                is Resultado.Exito -> {
                    _ui.update { it.copy(confirmacion = registro.datos) }
                    // El registro no devuelve token. Si el login sale bien, la sesión guardada abre Productos
                    if (auth.iniciarSesion(datos.email, datos.contrasena) is Resultado.Error) {
                        _ui.update { it.copy(faltaEntrar = true) }
                    }
                }
            }
        }
    }
}
