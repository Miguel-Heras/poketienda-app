package com.poketienda.app.ui.componentes

import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.poketienda.app.R
import com.poketienda.app.ui.tema.TemaPokeTienda
import com.poketienda.app.ui.tema.esOscuro
import com.poketienda.app.ui.tema.fondoBarra

/**
 * Estructura de todas las pantallas (RF-50). Sin [titulo] no hay barra superior, como en el Login;
 * con [alVolver] aparece la flecha atrás. [avisos] es uno solo para toda la app: así un mensaje
 * se sigue viendo aunque la pantalla que lo mandó ya se haya cerrado (RF-48).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaBase(
    titulo: String?,
    avisos: SnackbarHostState,
    modifier: Modifier = Modifier,
    alVolver: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {},
    barraInferior: @Composable () -> Unit = {},
    botonFlotante: @Composable () -> Unit = {},
    contenido: @Composable (PaddingValues) -> Unit,
) {
    val colores = MaterialTheme.colorScheme
    val textoBarra = if (colores.esOscuro) colores.onPrimaryContainer else colores.onPrimary

    IconosDelSistema(blancosArriba = titulo != null || colores.esOscuro, blancosAbajo = colores.esOscuro)
    Scaffold(
        modifier = modifier,
        topBar = {
            if (titulo != null) {
                TopAppBar(
                    title = { Text(titulo, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    navigationIcon = {
                        if (alVolver != null) {
                            IconButton(onClick = alVolver) {
                                Icon(painterResource(R.drawable.ic_atras), contentDescription = "Volver")
                            }
                        }
                    },
                    actions = acciones,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colores.fondoBarra,
                        scrolledContainerColor = colores.fondoBarra,
                        navigationIconContentColor = textoBarra,
                        titleContentColor = textoBarra,
                        actionIconContentColor = textoBarra,
                    ),
                )
            }
        },
        bottomBar = barraInferior,
        snackbarHost = { SnackbarHost(avisos) },
        floatingActionButton = botonFlotante,
        content = contenido,
    )
}

/**
 * La hora y la batería se ven sobre la barra roja: en tema claro, Android las pondría oscuras.
 * Lo mismo pasa con los botones de abajo si el tema elegido en Perfil no es el del celular (RF-53).
 * Lo decide la pantalla que queda al frente, también si se cancela el gesto de Atrás.
 */
@Composable
private fun IconosDelSistema(blancosArriba: Boolean, blancosAbajo: Boolean) {
    val ventana = LocalActivity.current?.window ?: return // en la vista previa no hay actividad
    val vista = LocalView.current
    LifecycleResumeEffect(blancosArriba, blancosAbajo) {
        val barras = WindowCompat.getInsetsController(ventana, vista)
        barras.isAppearanceLightStatusBars = !blancosArriba
        // Antes de Android 10, la barra de abajo lleva un fondo que no cambia con el tema de la app
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) barras.isAppearanceLightNavigationBars = !blancosAbajo
        onPauseOrDispose { }
    }
}

@PreviewLightDark
@Composable
private fun PantallaPrincipalVista() = TemaPokeTienda {
    PantallaBase(
        titulo = "Productos",
        avisos = remember { SnackbarHostState() },
        botonFlotante = {
            FloatingActionButton(onClick = {}) {
                Icon(painterResource(R.drawable.ic_agregar), contentDescription = "Agregar producto")
            }
        },
    ) { margenes -> TarjetasDeMuestra(Modifier.padding(margenes)) }
}

@PreviewLightDark
@Composable
private fun PantallaSecundariaVista() = TemaPokeTienda {
    PantallaBase(
        titulo = "Peluche de Pikachu con un nombre muy largo",
        avisos = remember { SnackbarHostState() },
        alVolver = {},
        acciones = {
            IconButton(onClick = {}) {
                Icon(painterResource(R.drawable.ic_editar), contentDescription = "Editar producto")
            }
        },
    ) { margenes -> TarjetasDeMuestra(Modifier.padding(margenes)) }
}

/** Solo para las vistas previas: enseña el fondo y las esquinas de las tarjetas. */
@Composable
private fun TarjetasDeMuestra(modifier: Modifier = Modifier) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf("Peluche de Pikachu" to "$299.90", "Taza de Eevee" to "$149.00").forEach { (nombre, precio) ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    SpritePokemon(url = null, especie = nombre, modifier = Modifier.size(72.dp))
                    Column(Modifier.padding(start = 8.dp)) {
                        Text(nombre, style = MaterialTheme.typography.titleMedium)
                        Text(precio, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
