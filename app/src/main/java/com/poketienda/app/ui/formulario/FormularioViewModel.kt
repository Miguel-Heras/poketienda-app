package com.poketienda.app.ui.formulario

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poketienda.app.data.red.Resultado
import com.poketienda.app.data.repositorio.CategoriaRepositorio
import com.poketienda.app.data.repositorio.ProductoRepositorio
import com.poketienda.app.modelo.Categoria
import com.poketienda.app.ui.EstadoUi
import com.poketienda.app.util.Validaciones
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** En el orden en que aparecen. [CATEGORIA] guarda el id de la elegida. */
enum class Campo { NOMBRE, DESCRIPCION, ESPECIE, CATEGORIA, UBICACION, PRECIO, STOCK }

data class FormularioUi(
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
    /** Mensaje de la API al crear el producto: la pantalla lo muestra y se cierra (RF-32). */
    val creado: String? = null,
) {
    fun valor(campo: Campo): String = campos[campo].orEmpty()

    val primerError: Campo? get() = Campo.entries.firstOrNull { it in errores }
}

/** Lo escrito también se guarda en [guardado], por si Android cierra la app en segundo plano (plan.md, sección 7). */
class FormularioViewModel(
    private val productos: ProductoRepositorio,
    private val categorias: CategoriaRepositorio,
    private val guardado: SavedStateHandle,
) : ViewModel() {
    private val _ui = MutableStateFlow(
        FormularioUi(campos = Campo.entries.associateWith { guardado.get<String>(it.name).orEmpty() }),
    )
    val ui: StateFlow<FormularioUi> = _ui.asStateFlow()
    private var carga: Job? = null

    /** Se llama cada vez que se muestra la pantalla. Si ya hay categorías, un fallo no quita el formulario. */
    fun cargar() {
        carga?.cancel()
        _ui.update { if (it.categorias is EstadoUi.Error) it.copy(categorias = EstadoUi.Cargando) else it }
        carga = viewModelScope.launch {
            when (val resultado = categorias.listar()) {
                is Resultado.Exito -> {
                    // Si borraron la elegida, hay que elegir otra
                    val elegida = _ui.value.valor(Campo.CATEGORIA)
                    if (elegida.isNotEmpty() && resultado.datos.none { it.id == elegida }) cambiar(Campo.CATEGORIA, "")
                    _ui.update {
                        it.copy(categorias = if (resultado.datos.isEmpty()) EstadoUi.Vacio else EstadoUi.Exito(resultado.datos))
                    }
                }
                is Resultado.Error -> _ui.update {
                    if (it.categorias is EstadoUi.Exito) it else it.copy(categorias = EstadoUi.Error(resultado.mensaje))
                }
            }
        }
    }

    fun cambiar(campo: Campo, valor: String) {
        guardado[campo.name] = valor
        _ui.update { it.copy(campos = it.campos + (campo to valor), errores = it.errores - campo, errorEnvio = null) }
    }

    fun guardar() {
        val datos = _ui.value
        if (datos.enviando) return
        val errores = validarProducto(datos.campos)
        if (errores.isNotEmpty()) { // RF-31: no se envía nada
            _ui.update { it.copy(errores = errores, errorEnvio = null, fallos = it.fallos + 1) }
            return
        }
        _ui.update { it.copy(errorEnvio = null, enviando = true) }
        viewModelScope.launch {
            val resultado = productos.crear(
                nombre = datos.valor(Campo.NOMBRE),
                descripcion = datos.valor(Campo.DESCRIPCION),
                especie = datos.valor(Campo.ESPECIE),
                categoriaId = datos.valor(Campo.CATEGORIA),
                ubicacion = datos.valor(Campo.UBICACION),
                precio = Validaciones.aPrecio(datos.valor(Campo.PRECIO)) ?: return@launch,
                stock = Validaciones.aStock(datos.valor(Campo.STOCK)) ?: return@launch,
            )
            _ui.update {
                when (resultado) {
                    is Resultado.Exito -> it.copy(creado = resultado.datos) // sigue deshabilitado mientras se cierra
                    is Resultado.Error ->
                        it.copy(errorEnvio = resultado.mensaje, fallos = it.fallos + 1, enviando = false)
                }
            }
        }
    }
}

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
