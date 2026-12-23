package com.poketienda.app.ui.productos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poketienda.app.R
import com.poketienda.app.modelo.Categoria
import com.poketienda.app.modelo.Producto
import com.poketienda.app.ui.EstadoUi
import com.poketienda.app.ui.componentes.Cargando
import com.poketienda.app.ui.componentes.EstadoError
import com.poketienda.app.ui.componentes.EstadoVacio
import com.poketienda.app.ui.componentes.PantallaBase
import com.poketienda.app.ui.tema.TemaPokeTienda

@Composable
fun ProductosPantalla(
    viewModel: ProductosViewModel,
    avisos: SnackbarHostState,
    alAvisar: (String) -> Unit,
    barraInferior: @Composable () -> Unit,
    alAbrir: (id: String) -> Unit,
    alAgregar: () -> Unit,
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    LifecycleStartEffect(viewModel) {
        viewModel.cargar()
        onStopOrDispose {}
    }
    LaunchedEffect(ui.aviso) {
        ui.aviso?.let {
            alAvisar(it)
            viewModel.avisoMostrado()
        }
    }
    ContenidoProductos(
        ui = ui,
        avisos = avisos,
        barraInferior = barraInferior,
        alReintentar = viewModel::cargar,
        alRecargar = viewModel::recargar,
        alBuscar = viewModel::buscar,
        alElegirCategoria = viewModel::elegirCategoria,
        alLimpiarFiltros = viewModel::limpiarFiltros,
        alAbrir = alAbrir,
        alAgregar = alAgregar,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContenidoProductos(
    ui: ProductosUi,
    avisos: SnackbarHostState,
    barraInferior: @Composable () -> Unit,
    alReintentar: () -> Unit,
    alRecargar: () -> Unit,
    alBuscar: (String) -> Unit,
    alElegirCategoria: (id: String?) -> Unit,
    alLimpiarFiltros: () -> Unit,
    alAbrir: (id: String) -> Unit,
    alAgregar: () -> Unit,
) {
    PantallaBase(
        titulo = "Productos",
        avisos = avisos,
        barraInferior = barraInferior,
        botonFlotante = {
            FloatingActionButton(onClick = alAgregar) {
                Icon(painterResource(R.drawable.ic_agregar), contentDescription = "Agregar producto")
            }
        },
    ) { margenes ->
        val modifier = Modifier.padding(margenes)
        when (val lista = ui.lista) {
            EstadoUi.Cargando -> Cargando(modifier)
            is EstadoUi.Error -> EstadoError(lista.mensaje, alReintentar, modifier)
            EstadoUi.Vacio ->
                PullToRefreshBox(ui.recargando, onRefresh = alRecargar, modifier = modifier.fillMaxSize()) {
                    EstadoVacio(
                        ilustracion = R.drawable.il_sin_productos,
                        mensaje = "Aún no hay productos",
                        textoBoton = "Crear el primero",
                        alTocar = alAgregar,
                        iconoBoton = R.drawable.ic_agregar,
                    )
                }
            is EstadoUi.Exito ->
                Column(modifier.consumeWindowInsets(margenes).imePadding()) {
                    BarraFiltros(ui.filtros, ui.categorias, alBuscar, alElegirCategoria)
                    PullToRefreshBox(ui.recargando, onRefresh = alRecargar, modifier = Modifier.fillMaxSize()) {
                        val visibles = remember(lista.datos, ui.filtros) { ui.filtros.aplicar(lista.datos) }
                        if (visibles.isEmpty()) SinResultados(alLimpiarFiltros)
                        else ListaProductos(visibles, ui.filtros, alAbrir)
                    }
                }
        }
    }
}

@Composable
private fun SinResultados(alLimpiarFiltros: () -> Unit) {
    val foco = LocalFocusManager.current
    EstadoVacio(
        ilustracion = R.drawable.il_sin_resultados,
        mensaje = "Sin resultados",
        textoBoton = "Limpiar filtros",
        alTocar = {
            foco.clearFocus() // cierra el teclado para que se vea la lista
            alLimpiarFiltros()
        },
        iconoBoton = R.drawable.ic_limpiar,
    )
}

@Composable
private fun ListaProductos(productos: List<Producto>, filtros: Filtros, alAbrir: (id: String) -> Unit) {
    val posicion = rememberLazyListState()
    var filtrosAnteriores by remember { mutableStateOf(filtros) }
    // La lista se queda en la tarjeta que ya se veía: al recargar, un producto nuevo saldría escondido arriba,
    // y al cambiar los filtros no se verían los primeros resultados
    SideEffect {
        val alInicio = posicion.firstVisibleItemIndex == 0 && posicion.firstVisibleItemScrollOffset == 0
        if (alInicio || filtros != filtrosAnteriores) posicion.requestScrollToItem(0)
        filtrosAnteriores = filtros
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = posicion,
        // Abajo queda sitio para que el botón flotante no tape la última tarjeta
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(productos, key = { it.id }) { TarjetaProducto(it, alAbrir = { alAbrir(it.id) }) }
    }
}

@Composable
private fun VistaPrevia(lista: EstadoUi<List<Producto>>, filtros: Filtros = Filtros()) = TemaPokeTienda {
    ContenidoProductos(
        ui = ProductosUi(lista, listOf(PELUCHES), filtros),
        avisos = remember { SnackbarHostState() },
        barraInferior = {},
        alReintentar = {},
        alRecargar = {},
        alBuscar = {},
        alElegirCategoria = {},
        alLimpiarFiltros = {},
        alAbrir = {},
        alAgregar = {},
    )
}

private val PELUCHES = Categoria("c1", "Peluches", "", "A1")

private val DE_MUESTRA = EstadoUi.Exito(
    listOf(
        Producto("1", "Peluche de Pikachu", "pikachu", "Estante 3", 299.9, 15, categoria = PELUCHES),
        Producto("2", "Taza de cerámica de Eevee con todas sus evoluciones, edición de aniversario", "eevee", "Vitrina", 1149.0, 0),
    ),
)

@PreviewLightDark
@Composable
private fun ProductosVista() = VistaPrevia(DE_MUESTRA)

@PreviewLightDark
@Composable
private fun ProductosSinResultadosVista() = VistaPrevia(DE_MUESTRA, Filtros("zzzz", PELUCHES.id))

@PreviewLightDark
@Composable
private fun ProductosVaciaVista() = VistaPrevia(EstadoUi.Vacio)

@PreviewLightDark
@Composable
private fun ProductosErrorVista() = VistaPrevia(EstadoUi.Error("No se pudo conectar al servidor"))
