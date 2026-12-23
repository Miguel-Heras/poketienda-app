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
    /** Para el Snackbar, hasta que la pantalla lo muestra (RF-48). */
    val aviso: String? = null,
)

class DetalleViewModel(private val productos: ProductoRepositorio, private val id: String) : ViewModel() {
    private val _ui = MutableStateFlow(DetalleUi())
    val ui: StateFlow<DetalleUi> = _ui.asStateFlow()
    private var carga: Job? = null

    /** Se llama cada vez que se muestra la pantalla: al volver de editar, trae los datos nuevos. */
    fun cargar() {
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

    fun avisoMostrado() = _ui.update { it.copy(aviso = null) }

    private companion object {
        const val NO_EXISTE = 404
    }
}
