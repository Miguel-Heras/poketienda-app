package com.poketienda.app.ui.categorias

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poketienda.app.R
import com.poketienda.app.modelo.Categoria
import com.poketienda.app.ui.EstadoUi
import com.poketienda.app.ui.componentes.Cargando
import com.poketienda.app.ui.componentes.DialogoConfirmar
import com.poketienda.app.ui.componentes.EstadoError
import com.poketienda.app.ui.componentes.EstadoVacio
import com.poketienda.app.ui.componentes.PantallaBase
import com.poketienda.app.ui.tema.TemaPokeTienda
import com.poketienda.app.util.iconoDeCategoria

@Composable
fun CategoriasPantalla(
    viewModel: CategoriasViewModel,
    esAdmin: Boolean,
    avisos: SnackbarHostState,
    alAvisar: (String) -> Unit,
    barraInferior: @Composable () -> Unit,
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
    ContenidoCategorias(
        ui = ui,
        avisos = avisos,
        barraInferior = barraInferior,
        alReintentar = viewModel::cargar,
        alRecargar = viewModel::recargar,
        alAgregar = viewModel::agregar,
        // RF-42: un vendedor no ve estas dos acciones
        alEditar = if (esAdmin) viewModel::editar else null,
        alEliminar = if (esAdmin) viewModel::pedirEliminar else null,
    )
    ui.hoja?.let {
        HojaCategoria(
            ui = it,
            alCambiarNombre = viewModel::cambiarNombre,
            alCambiarDescripcion = viewModel::cambiarDescripcion,
            alCambiarPasillo = viewModel::cambiarPasillo,
            alGuardar = viewModel::guardar,
            alReintentar = viewModel::reintentarHoja,
            alCerrar = viewModel::cerrarHoja,
        )
    }
    ui.porEliminar?.let {
        DialogoConfirmar(
            titulo = "Eliminar categoría",
            mensaje = "Se eliminará \"${it.nombre}\". Esta acción no se puede deshacer.",
            textoConfirmar = "Eliminar",
            alConfirmar = viewModel::eliminar,
            alCancelar = viewModel::cancelarEliminar,
            cargando = ui.eliminando,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContenidoCategorias(
    ui: CategoriasUi,
    avisos: SnackbarHostState,
    barraInferior: @Composable () -> Unit,
    alReintentar: () -> Unit,
    alRecargar: () -> Unit,
    alAgregar: () -> Unit,
    alEditar: ((Categoria) -> Unit)?,
    alEliminar: ((Categoria) -> Unit)?,
) {
    PantallaBase(
        titulo = "Categorías",
        avisos = avisos,
        barraInferior = barraInferior,
        botonFlotante = {
            FloatingActionButton(onClick = alAgregar) {
                Icon(painterResource(R.drawable.ic_agregar), contentDescription = "Agregar categoría")
            }
        },
    ) { margenes ->
        val modifier = Modifier.padding(margenes)
        when (val lista = ui.lista) {
            EstadoUi.Cargando -> Cargando(modifier)
            is EstadoUi.Error -> EstadoError(lista.mensaje, alReintentar, modifier)
            EstadoUi.Vacio, is EstadoUi.Exito ->
                PullToRefreshBox(ui.recargando, onRefresh = alRecargar, modifier = modifier.fillMaxSize()) {
                    if (lista is EstadoUi.Exito) {
                        ListaCategorias(lista.datos, alEditar, alEliminar)
                    } else {
                        EstadoVacio(
                            ilustracion = R.drawable.il_sin_categorias,
                            mensaje = "Aún no hay categorías",
                            textoBoton = "Crear la primera",
                            alTocar = alAgregar,
                            iconoBoton = R.drawable.ic_agregar,
                        )
                    }
                }
        }
    }
}

@Composable
private fun ListaCategorias(
    categorias: List<Categoria>,
    alEditar: ((Categoria) -> Unit)?,
    alEliminar: ((Categoria) -> Unit)?,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // Abajo queda sitio para que el botón flotante no tape la última tarjeta
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(categorias, key = { it.id }) { TarjetaCategoria(it, alEditar, alEliminar) }
    }
}

@Composable
private fun TarjetaCategoria(
    categoria: Categoria,
    alEditar: ((Categoria) -> Unit)?,
    alEliminar: ((Categoria) -> Unit)?,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(iconoDeCategoria(categoria.nombre)), // RF-55
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(categoria.nombre, style = MaterialTheme.typography.titleMedium)
            }
            Text(categoria.descripcion, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_ubicacion),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Pasillo ${categoria.codigoPasillo}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                )
                if (alEditar != null) {
                    IconButton(onClick = { alEditar(categoria) }) {
                        Icon(painterResource(R.drawable.ic_editar), contentDescription = "Editar ${categoria.nombre}")
                    }
                }
                if (alEliminar != null) {
                    IconButton(onClick = { alEliminar(categoria) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_eliminar),
                            contentDescription = "Eliminar ${categoria.nombre}",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VistaPrevia(lista: EstadoUi<List<Categoria>>, esAdmin: Boolean = false) = TemaPokeTienda {
    val accion: ((Categoria) -> Unit)? = if (esAdmin) ({}) else null
    ContenidoCategorias(CategoriasUi(lista), remember { SnackbarHostState() }, {}, {}, {}, {}, accion, accion)
}

private val DE_MUESTRA = EstadoUi.Exito(
    listOf(
        Categoria("1", "Peluches", "Peluches oficiales de todos los tamaños", "A1"),
        Categoria("3", "Cartas", "Cartas coleccionables", "B3"),
        Categoria("4", "Ropa", "Playeras y gorras", "C1"),
        Categoria("2", "Tazas", "Tazas y vasos de cerámica con diseños de cada región, aptos para microondas", "B2"),
    ),
)

@PreviewLightDark
@Composable
private fun CategoriasVendedorVista() = VistaPrevia(DE_MUESTRA)

@PreviewLightDark
@Composable
private fun CategoriasAdminVista() = VistaPrevia(DE_MUESTRA, esAdmin = true)

@PreviewLightDark
@Composable
private fun CategoriasVaciaVista() = VistaPrevia(EstadoUi.Vacio)

@PreviewLightDark
@Composable
private fun CategoriasErrorVista() = VistaPrevia(EstadoUi.Error("No se pudo conectar al servidor"))
