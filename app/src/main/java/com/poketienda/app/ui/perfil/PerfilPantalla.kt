package com.poketienda.app.ui.perfil

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.poketienda.app.R
import com.poketienda.app.modelo.Usuario
import com.poketienda.app.ui.componentes.BotonCarga
import com.poketienda.app.ui.componentes.PantallaBase
import com.poketienda.app.ui.tema.TemaPokeTienda
import com.poketienda.app.util.inicial

@Composable
fun PerfilPantalla(viewModel: PerfilViewModel, avisos: SnackbarHostState, barraInferior: @Composable () -> Unit) {
    val usuario = viewModel.usuario ?: return // la sesión se cerró justo al abrir: la navegación va al Login
    ContenidoPerfil(usuario, avisos, barraInferior, alCerrarSesion = viewModel::cerrarSesion)
}

@Composable
private fun ContenidoPerfil(
    usuario: Usuario,
    avisos: SnackbarHostState,
    barraInferior: @Composable () -> Unit,
    alCerrarSesion: () -> Unit,
) {
    // Los permisos son los de la tabla de roles de la spec
    val (rol, permisos) = when (usuario.rol) {
        "ADMIN" -> "Administrador" to "Puedes hacer todo, también eliminar productos y editar o eliminar categorías."
        else -> "Vendedor" to "Puedes consultar todo, crear categorías y crear o editar productos."
    }

    PantallaBase(titulo = "Perfil", avisos = avisos, barraInferior = barraInferior) { margenes ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(margenes)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Inicial(usuario.nombre)
            Text(usuario.nombre, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineSmall)
            Card(Modifier.fillMaxWidth()) {
                Dato("Correo", usuario.email, R.drawable.ic_correo)
                Dato("Rol", rol, R.drawable.ic_perfil, detalle = permisos)
            }
            BotonCarga("Cerrar sesión", alCerrarSesion, Modifier.fillMaxWidth(), icono = R.drawable.ic_cerrar_sesion)
        }
    }
}

@Composable
private fun Inicial(nombre: String) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
            .clearAndSetSemantics {}, // es un adorno: TalkBack ya lee el nombre
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = inicial(nombre),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.displaySmall,
        )
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String, @DrawableRes icono: Int, detalle: String? = null) {
    ListItem(
        headlineContent = { Text(valor) },
        overlineContent = { Text(etiqueta) },
        supportingContent = detalle?.let { { Text(it) } },
        leadingContent = { Icon(painterResource(icono), contentDescription = null) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent), // se ve el fondo de la tarjeta
    )
}

@Composable
private fun VistaPrevia(usuario: Usuario) = TemaPokeTienda {
    ContenidoPerfil(usuario, remember { SnackbarHostState() }, barraInferior = {}, alCerrarSesion = {})
}

@PreviewLightDark
@Composable
private fun PerfilVendedorVista() = VistaPrevia(Usuario("1", "Ana López", "ana@correo.com", "VENDEDOR"))

@PreviewLightDark
@Composable
private fun PerfilAdminVista() = VistaPrevia(
    Usuario("2", "María Fernanda de los Ángeles Hernández", "maria.fernanda.hernandez@unacorreolargo.com", "ADMIN"),
)
