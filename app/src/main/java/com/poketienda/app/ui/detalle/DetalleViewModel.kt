package com.poketienda.app.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.repositorio.ProductoRepositorio
import com.poketienda.app.modelo.Producto
import com.poketienda.app.ui.EstadoUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetalleUi(
    /** Vacío significa que el producto ya no existe (RF-27). */
    val producto: EstadoUi<Producto> = EstadoUi.Cargando,
    /** Se pide confirmar antes de borrarlo (RF-26). */
    val confirmando: Boolean = false,
    val eliminando: Boolean = false,
    /** Mensaje de la API al eliminarlo: la pantalla lo muestra y se cierra. */
    val eliminado: String? = null,
    /** Para el Snackbar, hasta que la pantalla lo muestra (RF-48). */
    val aviso: String? = null,
)

class DetalleViewModel(private val productos: ProductoRepositorio, private val id: String) : ViewModel() {
    private val _ui = MutableStateFlow(DetalleUi())
    val ui: StateFlow<DetalleUi> = _ui.asStateFlow()
    private var carga: Job? = null

    /** Se llama cada vez que se muestra la pantalla: al volver de editar, trae los datos nuevos. */
    fun cargar() {
        if (_ui.value.eliminando) return
        carga?.cancel()
        _ui.update { if (it.producto is EstadoUi.Error) it.copy(producto = EstadoUi.Cargando) else it }
        carga = viewModelScope.launch {
            val resultado = productos.obtener(id)
            _ui.update {
                when (resultado) {
                    is Resultado.Exito -> it.copy(producto = EstadoUi.Exito(resultado.datos))
                    is Resultado.Error -> when {
                        resultado.codigo == NO_EXISTE -> it.copy(producto = EstadoUi.Vacio)
                        it.producto is EstadoUi.Exito -> it.copy(aviso = resultado.mensaje) // se queda lo que ya se veía
                        else -> it.copy(producto = EstadoUi.Error(resultado.mensaje))
                    }
                }
            }
        }
    }

    fun pedirEliminar() = _ui.update { it.copy(confirmando = true) }

    /** Mientras elimina no se puede cancelar: no se sabría si se borró. */
    fun cancelarEliminar() = _ui.update { if (it.eliminando) it else it.copy(confirmando = false) }

    fun eliminar() {
        if (_ui.value.eliminando) return
        carga?.cancel() // si llegara después de borrarlo, diría que no existe
        _ui.update { it.copy(eliminando = true) }
        viewModelScope.launch {
            val resultado = productos.eliminar(id)
            _ui.update {
                when (resultado) {
                    is Resultado.Exito -> it.copy(eliminado = resultado.datos) // sigue deshabilitado mientras se cierra
                    is Resultado.Error -> {
                        val ui = it.copy(confirmando = false, eliminando = false)
                        if (resultado.codigo == NO_EXISTE) ui.copy(producto = EstadoUi.Vacio) // otra persona ya lo borró
                        else ui.copy(aviso = resultado.mensaje)
                    }
                }
            }
        }
    }

    fun avisoMostrado() = _ui.update { it.copy(aviso = null) }

    private companion object {
        const val NO_EXISTE = 404
    }
}
