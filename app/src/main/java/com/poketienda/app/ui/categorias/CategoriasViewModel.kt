package com.poketienda.app.ui.categorias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.repositorio.CategoriaRepositorio
import com.poketienda.app.modelo.Categoria
import com.poketienda.app.ui.EstadoUi
import com.poketienda.app.util.Validaciones
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoriasUi(
    val lista: EstadoUi<List<Categoria>> = EstadoUi.Cargando,
    /** El usuario deslizó para recargar. La recarga automática no se nota. */
    val recargando: Boolean = false,
    /** `null` cuando la hoja está cerrada. */
    val hoja: HojaUi? = null,
    /** Para el Snackbar, hasta que la pantalla lo muestra (RF-48). */
    val aviso: String? = null,
)

data class HojaUi(
    val nombre: String = "",
    val descripcion: String = "",
    val pasillo: String = "",
    val errorNombre: String? = null,
    val errorDescripcion: String? = null,
    val errorPasillo: String? = null,
    /** Lo que respondió la API: nombre repetido, sin conexión… (RF-41) */
    val errorEnvio: String? = null,
    val guardando: Boolean = false,
)

class CategoriasViewModel(private val categorias: CategoriaRepositorio) : ViewModel() {
    private val _ui = MutableStateFlow(CategoriasUi())
    val ui: StateFlow<CategoriasUi> = _ui.asStateFlow()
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
            val resultado = categorias.listar()
            _ui.update {
                val ui = it.copy(recargando = false)
                when (resultado) {
                    is Resultado.Exito ->
                        ui.copy(lista = if (resultado.datos.isEmpty()) EstadoUi.Vacio else EstadoUi.Exito(resultado.datos))
                    is Resultado.Error ->
                        if (ui.lista is EstadoUi.Cargando) ui.copy(lista = EstadoUi.Error(resultado.mensaje))
                        else ui.copy(aviso = resultado.mensaje) // la lista anterior sigue a la vista
                }
            }
        }
    }

    fun avisoMostrado() = _ui.update { it.copy(aviso = null) }

    fun abrirHoja() = _ui.update { it.copy(hoja = HojaUi()) }

    /** Mientras guarda no se puede cerrar: no se sabría si se guardó. */
    fun cerrarHoja() = _ui.update { if (it.hoja?.guardando == true) it else it.copy(hoja = null) }

    fun cambiarNombre(valor: String) = cambiarHoja { it.copy(nombre = valor, errorNombre = null, errorEnvio = null) }

    fun cambiarDescripcion(valor: String) =
        cambiarHoja { it.copy(descripcion = valor, errorDescripcion = null, errorEnvio = null) }

    fun cambiarPasillo(valor: String) = cambiarHoja { it.copy(pasillo = valor, errorPasillo = null, errorEnvio = null) }

    fun guardar() {
        val datos = _ui.value.hoja ?: return
        if (datos.guardando) return
        val errorNombre = Validaciones.obligatorio(datos.nombre)
        val errorDescripcion = Validaciones.obligatorio(datos.descripcion)
        val errorPasillo = Validaciones.obligatorio(datos.pasillo)
        val valido = errorNombre == null && errorDescripcion == null && errorPasillo == null
        cambiarHoja {
            it.copy(
                errorNombre = errorNombre,
                errorDescripcion = errorDescripcion,
                errorPasillo = errorPasillo,
                errorEnvio = null,
                guardando = valido,
            )
        }
        if (!valido) return

        viewModelScope.launch {
            when (val resultado = categorias.crear(datos.nombre, datos.descripcion, datos.pasillo)) {
                is Resultado.Error -> cambiarHoja { it.copy(errorEnvio = resultado.mensaje, guardando = false) }
                is Resultado.Exito -> {
                    _ui.update { it.copy(hoja = null, aviso = resultado.datos) }
                    cargar()
                }
            }
        }
    }

    private fun cambiarHoja(cambio: (HojaUi) -> HojaUi) = _ui.update { it.copy(hoja = it.hoja?.let(cambio)) }
}
