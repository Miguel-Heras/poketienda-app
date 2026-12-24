package com.poketienda.app.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.poketienda.app.modelo.Producto
import com.poketienda.app.ui.EstadoUi
import com.poketienda.app.ui.componentes.BotonCarga
import com.poketienda.app.ui.componentes.Cargando
import com.poketienda.app.ui.componentes.Dato
import com.poketienda.app.ui.componentes.DialogoConfirmar
import com.poketienda.app.ui.componentes.EstadoError
import com.poketienda.app.ui.componentes.EstadoVacio
import com.poketienda.app.ui.componentes.PantallaBase
import com.poketienda.app.ui.componentes.SpritePokemon
import com.poketienda.app.ui.tema.TemaPokeTienda
import com.poketienda.app.util.enPesos
import com.poketienda.app.util.tipoEnEspanol

/** [alEliminar] recibe el mensaje de la API cuando el producto ya se borró. */
@Composable
fun DetallePantalla(
    viewModel: DetalleViewModel,
    esAdmin: Boolean,
    avisos: SnackbarHostState,
    alAvisar: (String) -> Unit,
    alVolver: () -> Unit,
    alEditar: () -> Unit,
    alEliminar: (String) -> Unit,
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
    LaunchedEffect(ui.eliminado) { ui.eliminado?.let(alEliminar) }
    ContenidoDetalle(
        estado = ui.producto,
        avisos = avisos,
        alVolver = alVolver,
        alReintentar = viewModel::cargar,
        alEditar = alEditar,
        alEliminar = if (esAdmin) viewModel::pedirEliminar else null, // RF-42: un vendedor no lo ve
    )
    val producto = (ui.producto as? EstadoUi.Exito)?.datos
    if (ui.confirmando && producto != null) {
        DialogoConfirmar(
            titulo = "Eliminar producto",
            mensaje = "Se eliminará \"${producto.nombre}\". Esta acción no se puede deshacer.",
            textoConfirmar = "Eliminar",
            alConfirmar = viewModel::eliminar,
            alCancelar = viewModel::cancelarEliminar,
            cargando = ui.eliminando,
        )
    }
}

@Composable
private fun ContenidoDetalle(
    estado: EstadoUi<Producto>,
    avisos: SnackbarHostState,
    alVolver: () -> Unit,
    alReintentar: () -> Unit,
    alEditar: () -> Unit,
    alEliminar: (() -> Unit)?,
) {
    PantallaBase(
        titulo = "Detalle",
        avisos = avisos,
        alVolver = alVolver,
        barraInferior = { if (estado is EstadoUi.Exito) Acciones(alEditar, alEliminar) },
    ) { margenes ->
        val modifier = Modifier.padding(margenes)
        when (estado) {
            EstadoUi.Cargando -> Cargando(modifier)
            is EstadoUi.Error -> EstadoError(estado.mensaje, alReintentar, modifier)
            EstadoUi.Vacio -> EstadoVacio(
                ilustracion = R.drawable.il_sin_resultados,
                mensaje = "Producto no encontrado",
                textoBoton = "Volver al catálogo",
                alTocar = alVolver,
                modifier = modifier,
                iconoBoton = R.drawable.ic_productos,
            )
            is EstadoUi.Exito -> DatosProducto(estado.datos, modifier)
        }
    }
}

@Composable
private fun DatosProducto(producto: Producto, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SpritePokemon(producto.sprite, producto.especie, Modifier.size(200.dp).align(Alignment.CenterHorizontally))
        Text(producto.nombre, style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_precio),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = enPesos(producto.precio),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleLarge,
            )
        }
        if (producto.descripcion.isNotBlank()) {
            Text(producto.descripcion, style = MaterialTheme.typography.bodyLarge)
        }
        Seccion("Inventario") {
            Dato("Stock", "${producto.stock}", R.drawable.ic_stock)
            Dato(
                etiqueta = "Categoría",
                valor = producto.nombreCategoria,
                icono = R.drawable.ic_categorias,
                detalle = producto.categoria?.codigoPasillo?.ifBlank { null }?.let { "Pasillo $it" },
            )
            Dato("Ubicación", producto.ubicacion, R.drawable.ic_ubicacion)
        }
        Seccion("Datos de PokéAPI") {
            Dato("Especie", producto.especie)
            producto.pokedexId?.let { Dato("Número de Pokédex", "N.º $it") }
            producto.tipo?.let { Dato("Tipo", tipoEnEspanol(it)) }
        }
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Text(
            text = titulo,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        contenido()
    }
}

/** Quedan fijas abajo: se ven sin desplazar el detalle (RF-25). */
@Composable
private fun Acciones(alEditar: () -> Unit, alEliminar: (() -> Unit)?) {
    Surface(color = NavigationBarDefaults.containerColor) {
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BotonCarga("Editar", alEditar, Modifier.weight(1f), icono = R.drawable.ic_editar)
            if (alEliminar != null) {
                OutlinedButton(
                    onClick = alEliminar,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Icon(painterResource(R.drawable.ic_eliminar), contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Eliminar")
                }
            }
        }
    }
}

@Composable
private fun VistaPrevia(estado: EstadoUi<Producto>, esAdmin: Boolean = false) = TemaPokeTienda {
    ContenidoDetalle(estado, remember { SnackbarHostState() }, {}, {}, {}, alEliminar = if (esAdmin) ({}) else null)
}

private val DE_MUESTRA = Producto(
    id = "1",
    nombre = "Peluche de Pikachu",
    especie = "pikachu",
    ubicacion = "Estante 3",
    precio = 299.9,
    stock = 15,
    descripcion = "Peluche oficial de 30 cm",
    categoria = Categoria("c1", "Peluches", "", "A1"),
    pokedexId = 25,
    tipo = "electric",
)

@PreviewLightDark
@Composable
private fun DetalleAdminVista() = VistaPrevia(EstadoUi.Exito(DE_MUESTRA), esAdmin = true)

@PreviewLightDark
@Composable
private fun DetalleVendedorSinDescripcionVista() =
    VistaPrevia(EstadoUi.Exito(DE_MUESTRA.copy(descripcion = "", categoria = null)))

@PreviewLightDark
@Composable
private fun DetalleNoEncontradoVista() = VistaPrevia(EstadoUi.Vacio)
