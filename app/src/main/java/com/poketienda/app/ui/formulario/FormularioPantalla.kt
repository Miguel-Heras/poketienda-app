package com.poketienda.app.ui.formulario

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poketienda.app.R
import com.poketienda.app.modelo.Categoria
import com.poketienda.app.modelo.Producto
import com.poketienda.app.ui.EstadoUi
import com.poketienda.app.ui.componentes.AvisoDespertando
import com.poketienda.app.ui.componentes.BotonCarga
import com.poketienda.app.ui.componentes.CampoTexto
import com.poketienda.app.ui.componentes.Cargando
import com.poketienda.app.ui.componentes.EstadoError
import com.poketienda.app.ui.componentes.EstadoVacio
import com.poketienda.app.ui.componentes.MensajeError
import com.poketienda.app.ui.componentes.PantallaBase
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Alta y edición (RF-28). [alTerminar] recibe el mensaje de la API cuando el producto ya se guardó. */
@Composable
fun FormularioPantalla(
    viewModel: FormularioViewModel,
    avisos: SnackbarHostState,
    alVolver: () -> Unit,
    alTerminar: (String) -> Unit,
    alIrACatalogo: () -> Unit,
    alIrACategorias: () -> Unit,
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    LifecycleStartEffect(viewModel) {
        viewModel.cargar()
        onStopOrDispose {}
    }
    LaunchedEffect(ui.terminado) { ui.terminado?.let(alTerminar) }
    BackHandler(enabled = ui.enviando) {} // si saliera mientras guarda, no sabría si se guardó
    ContenidoFormulario(
        ui = ui,
        avisos = avisos,
        alVolver = { if (!ui.enviando) alVolver() },
        alCambiar = viewModel::cambiar,
        alGuardar = viewModel::guardar,
        alReintentar = viewModel::cargar,
        alIrACatalogo = alIrACatalogo,
        alIrACategorias = alIrACategorias,
    )
}

@Composable
private fun ContenidoFormulario(
    ui: FormularioUi,
    avisos: SnackbarHostState,
    alVolver: () -> Unit,
    alCambiar: (Campo, String) -> Unit,
    alGuardar: () -> Unit,
    alReintentar: () -> Unit,
    alIrACatalogo: () -> Unit,
    alIrACategorias: () -> Unit,
) {
    val titulo = if (ui.esEdicion) "Editar producto" else "Nuevo producto"
    PantallaBase(titulo = titulo, avisos = avisos, alVolver = alVolver) { margenes ->
        val modifier = Modifier.padding(margenes)
        if (ui.noExiste) {
            EstadoVacio(
                ilustracion = R.drawable.il_sin_resultados,
                mensaje = "Producto no encontrado",
                textoBoton = "Volver al catálogo",
                alTocar = alIrACatalogo,
                modifier = modifier,
                iconoBoton = R.drawable.ic_productos,
            )
            return@PantallaBase
        }
        when (val categorias = ui.categorias) {
            EstadoUi.Cargando -> Cargando(modifier)
            is EstadoUi.Error -> EstadoError(categorias.mensaje, alReintentar, modifier)
            EstadoUi.Vacio -> EstadoVacio(
                ilustracion = R.drawable.il_sin_categorias,
                mensaje = "Primero crea una categoría",
                textoBoton = "Ir a Categorías",
                alTocar = alIrACategorias,
                modifier = modifier,
                iconoBoton = R.drawable.ic_categorias,
            )
            is EstadoUi.Exito -> Campos(
                ui = ui,
                categorias = categorias.datos,
                alCambiar = alCambiar,
                alGuardar = alGuardar,
                modifier = modifier.consumeWindowInsets(margenes).imePadding(),
            )
        }
    }
}

@Composable
private fun Campos(
    ui: FormularioUi,
    categorias: List<Categoria>,
    alCambiar: (Campo, String) -> Unit,
    alGuardar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val foco = LocalFocusManager.current
    val guardar = {
        foco.clearFocus() // cierra el teclado, para que se vea la respuesta
        alGuardar()
    }
    // El primer error puede quedar fuera de la vista: sin esto, parecería que Guardar no hace nada
    val error = remember { BringIntoViewRequester() }
    LaunchedEffect(ui.fallos) {
        if (ui.fallos > 0) {
            withFrameNanos {} // el mensaje ya debe tener su lugar en la pantalla
            error.bringIntoView()
        }
    }
    fun ubicar(campo: Campo?) = if (campo == ui.primerError) Modifier.bringIntoViewRequester(error) else Modifier

    @Composable
    fun Texto(
        campo: Campo,
        etiqueta: String,
        teclado: KeyboardOptions,
        @DrawableRes icono: Int? = null,
        ayuda: String? = null,
        lineasMaximas: Int = 1,
        acciones: KeyboardActions = KeyboardActions.Default,
    ) = CampoTexto(
        valor = ui.valor(campo),
        alCambiar = { alCambiar(campo, it) },
        etiqueta = etiqueta,
        modifier = ubicar(campo),
        error = ui.errores[campo],
        ayuda = ayuda,
        icono = icono,
        habilitado = !ui.enviando,
        lineasMaximas = lineasMaximas,
        opcionesTeclado = teclado,
        accionesTeclado = acciones,
    )

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val frases = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Next)
        Texto(Campo.NOMBRE, "Nombre", frases, R.drawable.ic_productos)
        Texto(Campo.DESCRIPCION, "Descripción (opcional)", frases, lineasMaximas = 4)
        Texto(
            campo = Campo.ESPECIE,
            etiqueta = "Especie de Pokémon",
            teclado = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Next), // RF-30
            ayuda = "Ejemplo: pikachu",
        )
        SelectorCategoria(
            categorias = categorias,
            elegidaId = ui.valor(Campo.CATEGORIA),
            alElegir = { alCambiar(Campo.CATEGORIA, it) },
            modifier = ubicar(Campo.CATEGORIA),
            error = ui.errores[Campo.CATEGORIA],
            habilitado = !ui.enviando,
        )
        Texto(Campo.UBICACION, "Ubicación", frases, R.drawable.ic_ubicacion, ayuda = "Ejemplo: Estante 3")
        Texto(
            campo = Campo.PRECIO,
            etiqueta = "Precio",
            teclado = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
            icono = R.drawable.ic_precio,
            ayuda = "En pesos. Ejemplo: 299.90",
        )
        Texto(
            campo = Campo.STOCK,
            etiqueta = "Stock",
            teclado = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            icono = R.drawable.ic_stock,
            acciones = KeyboardActions(onDone = { guardar() }),
        )
        AvisoDespertando(ui.enviando)
        Box(ubicar(null)) { MensajeError(ui.errorEnvio) }
        BotonCarga(
            texto = "Guardar",
            alTocar = guardar,
            modifier = Modifier.fillMaxWidth(),
            cargando = ui.enviando,
            habilitado = ui.sePuedeGuardar,
        )
    }
}

@Composable
private fun VistaPrevia(ui: FormularioUi) = TemaPokeTienda {
    ContenidoFormulario(ui, remember { SnackbarHostState() }, {}, { _, _ -> }, {}, {}, {}, {})
}

private val CATEGORIAS = EstadoUi.Exito(listOf(Categoria("c1", "Peluches", "", "A1")))

@PreviewLightDark
@Composable
private fun FormularioVista() = VistaPrevia(FormularioUi(categorias = CATEGORIAS))

@PreviewLightDark
@Composable
private fun FormularioConErroresVista() {
    val campos = mapOf(Campo.NOMBRE to "Peluche")
    VistaPrevia(FormularioUi(categorias = CATEGORIAS, campos = campos, errores = validarProducto(campos)))
}

@PreviewLightDark
@Composable
private fun FormularioEdicionSinCambiosVista() {
    val producto = Producto("1", "Peluche de Pikachu", "pikachu", "Estante 3", 299.9, 15, categoria = CATEGORIAS.datos.first())
    VistaPrevia(FormularioUi(esEdicion = true, original = producto, categorias = CATEGORIAS, campos = camposDe(producto)))
}

@PreviewLightDark
@Composable
private fun FormularioSinCategoriasVista() = VistaPrevia(FormularioUi(categorias = EstadoUi.Vacio))
