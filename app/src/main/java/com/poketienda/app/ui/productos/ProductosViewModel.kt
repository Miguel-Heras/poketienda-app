package com.poketienda.app.ui.productos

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

data class ProductosUi(
    val lista: EstadoUi<List<Producto>> = EstadoUi.Cargando,
    /** El usuario deslizó para recargar. La recarga automática no se nota. */
    val recargando: Boolean = false,
    /** Para el Snackbar, hasta que la pantalla lo muestra (RF-48). */
    val aviso: String? = null,
)

class ProductosViewModel(private val productos: ProductoRepositorio) : ViewModel() {
    private val _ui = MutableStateFlow(ProductosUi())
    val ui: StateFlow<ProductosUi> = _ui.asStateFlow()
    private var carga: Job? = null

    /** Se llama cada vez que se muestra la pantalla y no borra lo que ya se ve (plan.md, sección 3). */
    fun cargar() = cargar(recargando = false)

    fun recargar() = cargar(recargando = true)

    private fun cargar(recargando: Boolean) {
        carga?.cancel()
        _ui.update {
            it.copy(lista = if (it.lista is EstadoUi.Error) EstadoUi.Cargando else it.lista, recargando = recargando)
        }
        carga = viewModelScope.launch {
            val resultado = productos.listar()
            _ui.update {
                val ui = it.copy(recargando = false)
                when (resultado) {
                    is Resultado.Exito ->
                        ui.copy(lista = if (resultado.datos.isEmpty()) EstadoUi.Vacio else EstadoUi.Exito(resultado.datos))
                    is Resultado.Error ->
                        if (ui.lista is EstadoUi.Cargando) ui.copy(lista = EstadoUi.Error(resultado.mensaje))
                        else ui.copy(aviso = resultado.mensaje) // la lista anterior sigue a la vista (RF-21)
                }
            }
        }
    }

    fun avisoMostrado() = _ui.update { it.copy(aviso = null) }
}
