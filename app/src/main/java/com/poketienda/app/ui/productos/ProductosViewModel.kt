package com.poketienda.app.ui.productos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.repositorio.CategoriaRepositorio
import com.poketienda.app.data.repositorio.ProductoRepositorio
import com.poketienda.app.modelo.Categoria
import com.poketienda.app.modelo.Producto
import com.poketienda.app.ui.EstadoUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductosUi(
    /** Todos los productos, sin filtrar. */
    val lista: EstadoUi<List<Producto>> = EstadoUi.Cargando,
    /** Para los chips. */
    val categorias: List<Categoria> = emptyList(),
    val filtros: Filtros = Filtros(),
    /** El usuario deslizó para recargar. La recarga automática no se nota. */
    val recargando: Boolean = false,
    /** Para el Snackbar, hasta que la pantalla lo muestra (RF-48). */
    val aviso: String? = null,
)

class ProductosViewModel(
    private val productos: ProductoRepositorio,
    private val categorias: CategoriaRepositorio,
) : ViewModel() {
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
            launch { cargarCategorias() }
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

    /** Si falla no avisa: la lista funciona igual sin chips (plan.md, sección 7). */
    private suspend fun cargarCategorias() {
        val resultado = categorias.listar()
        if (resultado !is Resultado.Exito) return
        _ui.update { ui ->
            // Si borraron la elegida, ya no habría un chip para quitar ese filtro
            val sigue = resultado.datos.any { it.id == ui.filtros.categoriaId }
            ui.copy(
                categorias = resultado.datos,
                filtros = if (sigue) ui.filtros else ui.filtros.copy(categoriaId = null),
            )
        }
    }

    fun buscar(texto: String) = _ui.update { it.copy(filtros = it.filtros.copy(busqueda = texto)) }

    /** Con `null` muestra todas. */
    fun elegirCategoria(id: String?) = _ui.update { it.copy(filtros = it.filtros.copy(categoriaId = id)) }

    fun limpiarFiltros() = _ui.update { it.copy(filtros = Filtros()) }

    fun avisoMostrado() = _ui.update { it.copy(aviso = null) }
}
