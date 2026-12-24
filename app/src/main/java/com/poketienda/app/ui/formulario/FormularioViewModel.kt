package com.poketienda.app.ui.formulario

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.repositorio.CategoriaRepositorio
import com.poketienda.app.data.repositorio.ProductoRepositorio
import com.poketienda.app.modelo.Categoria
import com.poketienda.app.modelo.Producto
import com.poketienda.app.ui.EstadoUi
import com.poketienda.app.util.Validaciones
import com.poketienda.app.util.precioEditable
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** En el orden en que aparecen. [CATEGORIA] guarda el id de la elegida. */
enum class Campo { NOMBRE, DESCRIPCION, ESPECIE, CATEGORIA, UBICACION, PRECIO, STOCK }

data class FormularioUi(
    val esEdicion: Boolean = false,
    /** El producto como lo dio la API. Es `null` en un alta y mientras se carga (RF-28). */
    val original: Producto? = null,
    /** El producto que se iba a editar ya no existe. */
    val noExiste: Boolean = false,
    /** Para el selector. Vacío significa que primero hay que crear una (RF-35). */
    val categorias: EstadoUi<List<Categoria>> = EstadoUi.Cargando,
    /** Lo escrito, sin convertir. */
    val campos: Map<Campo, String> = emptyMap(),
    val errores: Map<Campo, String> = emptyMap(),
    /** Lo que respondió la API: Pokémon que no existe, PokéAPI caída, sin conexión… (RF-34) */
    val errorEnvio: String? = null,
    /** Cuenta los intentos fallidos, para llevar a la vista el error en cada uno. */
    val fallos: Int = 0,
    val enviando: Boolean = false,
    /** Mensaje de la API al guardar el producto: la pantalla lo muestra y se cierra (RF-32). */
    val terminado: String? = null,
) {
    fun valor(campo: Campo): String = campos[campo].orEmpty()

    val primerError: Campo? get() = Campo.entries.firstOrNull { it in errores }

    /** Una edición sin cambios no tiene nada que enviar (RF-33). Un valor no válido cuenta como cambio. */
    val sePuedeGuardar: Boolean
        get() = if (original == null) !esEdicion else valor(Campo.NOMBRE).trim() != original.nombre ||
            valor(Campo.DESCRIPCION).trim() != original.descripcion ||
            Validaciones.aEspecie(valor(Campo.ESPECIE)) != original.especie ||
            valor(Campo.CATEGORIA) != original.categoria?.id.orEmpty() ||
            valor(Campo.UBICACION).trim() != original.ubicacion ||
            Validaciones.aPrecio(valor(Campo.PRECIO)) != original.precio ||
            Validaciones.aStock(valor(Campo.STOCK)) != original.stock
}

/**
 * Con [id] es una edición; sin él, un alta. Lo que escribe el usuario también se guarda en [guardado], por si
 * Android cierra la app en segundo plano (plan.md, sección 7).
 */
class FormularioViewModel(
    private val productos: ProductoRepositorio,
    private val categorias: CategoriaRepositorio,
    private val guardado: SavedStateHandle,
    private val id: String? = null,
) : ViewModel() {
    private val _ui = MutableStateFlow(FormularioUi(esEdicion = id != null, campos = escrito()))
    val ui: StateFlow<FormularioUi> = _ui.asStateFlow()
    private var carga: Job? = null

    /** Se llama cada vez que se muestra la pantalla. Si ya hay categorías, un fallo no quita el formulario. */
    fun cargar() {
        carga?.cancel()
        _ui.update { if (it.categorias is EstadoUi.Error) it.copy(categorias = EstadoUi.Cargando) else it }
        carga = viewModelScope.launch {
            val pedidas = async { categorias.listar() } // junto con el producto, para no sumar las dos esperas
            if (id != null && _ui.value.original == null && !cargarProducto(id)) {
                pedidas.cancel()
                return@launch
            }
            when (val resultado = pedidas.await()) {
                is Resultado.Exito -> {
                    val opciones = conLaActual(resultado.datos, _ui.value.original?.categoria)
                    // Si borraron la elegida, hay que elegir otra
                    val elegida = _ui.value.valor(Campo.CATEGORIA)
                    if (elegida.isNotEmpty() && opciones.none { it.id == elegida }) cambiar(Campo.CATEGORIA, "")
                    _ui.update {
                        it.copy(categorias = if (opciones.isEmpty()) EstadoUi.Vacio else EstadoUi.Exito(opciones))
                    }
                }
                is Resultado.Error -> _ui.update {
                    if (it.categorias is EstadoUi.Exito) it else it.copy(categorias = EstadoUi.Error(resultado.mensaje))
                }
            }
        }
    }

    /** Solo se carga una vez, para no perder lo escrito al volver de otra app. Devuelve si lo consiguió. */
    private suspend fun cargarProducto(id: String): Boolean {
        val resultado = productos.obtener(id)
        _ui.update {
            when (resultado) {
                is Resultado.Exito -> it.copy(original = resultado.datos, campos = camposDe(resultado.datos) + escrito())
                is Resultado.Error ->
                    if (resultado.codigo == NO_EXISTE) it.copy(noExiste = true)
                    else it.copy(categorias = EstadoUi.Error(resultado.mensaje))
            }
        }
        return resultado is Resultado.Exito
    }

    /** Solo los campos que tocó el usuario. */
    private fun escrito(): Map<Campo, String> = buildMap {
        for (campo in Campo.entries) guardado.get<String>(campo.name)?.let { put(campo, it) }
    }

    fun cambiar(campo: Campo, valor: String) {
        guardado[campo.name] = valor
        _ui.update { it.copy(campos = it.campos + (campo to valor), errores = it.errores - campo, errorEnvio = null) }
    }

    fun guardar() {
        val datos = _ui.value
        if (datos.enviando || !datos.sePuedeGuardar) return
        val errores = validarProducto(datos.campos)
        val precio = Validaciones.aPrecio(datos.valor(Campo.PRECIO))
        val stock = Validaciones.aStock(datos.valor(Campo.STOCK))
        if (errores.isNotEmpty() || precio == null || stock == null) { // RF-31: no se envía nada
            _ui.update { it.copy(errores = errores, errorEnvio = null, fallos = it.fallos + 1) }
            return
        }
        _ui.update { it.copy(errorEnvio = null, enviando = true) }
        viewModelScope.launch {
            val resultado = enviar(datos, precio, stock)
            _ui.update {
                when (resultado) {
                    is Resultado.Exito -> it.copy(terminado = resultado.datos) // sigue deshabilitado mientras se cierra
                    is Resultado.Error ->
                        if (it.esEdicion && resultado.codigo == NO_EXISTE) it.copy(noExiste = true, enviando = false)
                        else it.copy(errorEnvio = resultado.mensaje, fallos = it.fallos + 1, enviando = false)
                }
            }
        }
    }

    private suspend fun enviar(datos: FormularioUi, precio: Double, stock: Int): Resultado<String> {
        val nombre = datos.valor(Campo.NOMBRE)
        val descripcion = datos.valor(Campo.DESCRIPCION)
        val especie = datos.valor(Campo.ESPECIE)
        val categoriaId = datos.valor(Campo.CATEGORIA)
        val ubicacion = datos.valor(Campo.UBICACION)
        return if (datos.original == null) {
            productos.crear(nombre, descripcion, especie, categoriaId, ubicacion, precio, stock)
        } else {
            productos.actualizar(datos.original, nombre, descripcion, especie, categoriaId, ubicacion, precio, stock)
        }
    }

    private companion object {
        const val NO_EXISTE = 404
    }
}

/** Los datos de [producto] como se escriben en el formulario (RF-28). */
fun camposDe(producto: Producto): Map<Campo, String> = mapOf(
    Campo.NOMBRE to producto.nombre,
    Campo.DESCRIPCION to producto.descripcion,
    Campo.ESPECIE to producto.especie,
    Campo.CATEGORIA to producto.categoria?.id.orEmpty(),
    Campo.UBICACION to producto.ubicacion,
    Campo.PRECIO to precioEditable(producto.precio),
    Campo.STOCK to producto.stock.toString(),
)

/** La API solo lista las activas: agrega la del producto si falta, para poder conservarla (RF-29). */
fun conLaActual(activas: List<Categoria>, actual: Categoria?): List<Categoria> =
    if (actual == null || activas.any { it.id == actual.id }) activas else activas + actual

/** El mensaje de cada campo que no cumple las reglas de la spec. La descripción es opcional. */
fun validarProducto(campos: Map<Campo, String>): Map<Campo, String> = buildMap {
    fun revisar(campo: Campo, regla: (String) -> String?) = regla(campos[campo].orEmpty())?.let { put(campo, it) }
    revisar(Campo.NOMBRE, Validaciones::obligatorio)
    revisar(Campo.ESPECIE, Validaciones::especie)
    revisar(Campo.CATEGORIA, Validaciones::categoria)
    revisar(Campo.UBICACION, Validaciones::obligatorio)
    revisar(Campo.PRECIO, Validaciones::precio)
    revisar(Campo.STOCK, Validaciones::stock)
}
