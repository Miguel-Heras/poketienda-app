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
    /** La que se pide confirmar antes de borrarla (RF-40). */
    val porEliminar: Categoria? = null,
    val eliminando: Boolean = false,
    /** Para el Snackbar, hasta que la pantalla lo muestra (RF-48). */
    val aviso: String? = null,
)

/** Con [editando] es una edición; sin él, un alta. */
data class HojaUi(
    val editando: Categoria? = null,
    /** Se piden a la API los datos actuales de [editando] (RF-39). */
    val cargando: Boolean = false,
    val errorCarga: String? = null,
    val nombre: String = "",
    val descripcion: String = "",
    val pasillo: String = "",
    val errorNombre: String? = null,
    val errorDescripcion: String? = null,
    val errorPasillo: String? = null,
    /** Lo que respondió la API: nombre repetido, sin conexión… (RF-41) */
    val errorEnvio: String? = null,
    val guardando: Boolean = false,
) {
    /** Sin cambios no hay nada que enviar. */
    val sePuedeGuardar: Boolean
        get() = editando == null || nombre.trim() != editando.nombre ||
            descripcion.trim() != editando.descripcion || pasillo.trim() != editando.codigoPasillo
}

class CategoriasViewModel(private val categorias: CategoriaRepositorio) : ViewModel() {
    private val _ui = MutableStateFlow(CategoriasUi())
    val ui: StateFlow<CategoriasUi> = _ui.asStateFlow()
    private var carga: Job? = null
    private var cargaHoja: Job? = null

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

    fun agregar() = abrirHoja(HojaUi())

    fun editar(categoria: Categoria) {
        abrirHoja(HojaUi(editando = categoria, cargando = true))
        cargaHoja = viewModelScope.launch {
            when (val resultado = categorias.obtener(categoria.id)) {
                is Resultado.Exito -> cambiarHoja {
                    val actual = resultado.datos
                    HojaUi(actual, nombre = actual.nombre, descripcion = actual.descripcion, pasillo = actual.codigoPasillo)
                }
                is Resultado.Error ->
                    if (resultado.codigo == NO_EXISTE) terminar(resultado.mensaje)
                    else cambiarHoja { it.copy(cargando = false, errorCarga = resultado.mensaje) }
            }
        }
    }

    fun reintentarHoja() {
        _ui.value.hoja?.editando?.let(::editar)
    }

    private fun abrirHoja(hoja: HojaUi) {
        cargaHoja?.cancel() // si llega tarde, no debe llenar otra hoja
        _ui.update { it.copy(hoja = hoja) }
    }

    /** Mientras guarda no se puede cerrar: no se sabría si se guardó. */
    fun cerrarHoja() {
        if (_ui.value.hoja?.guardando == true) return
        cargaHoja?.cancel()
        _ui.update { it.copy(hoja = null) }
    }

    fun cambiarNombre(valor: String) = cambiarHoja { it.copy(nombre = valor, errorNombre = null, errorEnvio = null) }

    fun cambiarDescripcion(valor: String) =
        cambiarHoja { it.copy(descripcion = valor, errorDescripcion = null, errorEnvio = null) }

    fun cambiarPasillo(valor: String) = cambiarHoja { it.copy(pasillo = valor, errorPasillo = null, errorEnvio = null) }

    fun guardar() {
        val datos = _ui.value.hoja ?: return
        if (datos.guardando || datos.cargando || !datos.sePuedeGuardar) return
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
            val resultado =
                if (datos.editando == null) categorias.crear(datos.nombre, datos.descripcion, datos.pasillo)
                else categorias.actualizar(datos.editando, datos.nombre, datos.descripcion, datos.pasillo)
            when (resultado) {
                is Resultado.Exito -> terminar(resultado.datos)
                is Resultado.Error ->
                    if (resultado.codigo == NO_EXISTE) terminar(resultado.mensaje)
                    else cambiarHoja { it.copy(errorEnvio = resultado.mensaje, guardando = false) }
            }
        }
    }

    fun pedirEliminar(categoria: Categoria) = _ui.update { it.copy(porEliminar = categoria) }

    fun cancelarEliminar() = _ui.update { if (it.eliminando) it else it.copy(porEliminar = null) }

    fun eliminar() {
        val categoria = _ui.value.porEliminar ?: return
        if (_ui.value.eliminando) return
        _ui.update { it.copy(eliminando = true) }
        viewModelScope.launch {
            when (val resultado = categorias.eliminar(categoria.id)) {
                is Resultado.Exito -> terminar(resultado.datos)
                is Resultado.Error ->
                    if (resultado.codigo == NO_EXISTE) terminar(resultado.mensaje)
                    // Por ejemplo, un 409 porque tiene productos: la categoría sigue en la lista
                    else _ui.update { it.copy(porEliminar = null, eliminando = false, aviso = resultado.mensaje) }
            }
        }
    }

    /** Cierra la hoja o el diálogo, avisa y recarga. También si otra persona ya borró la categoría. */
    private fun terminar(aviso: String) {
        _ui.update { it.copy(hoja = null, porEliminar = null, eliminando = false, aviso = aviso) }
        cargar()
    }

    private fun cambiarHoja(cambio: (HojaUi) -> HojaUi) = _ui.update { it.copy(hoja = it.hoja?.let(cambio)) }

    private companion object {
        const val NO_EXISTE = 404
    }
}
