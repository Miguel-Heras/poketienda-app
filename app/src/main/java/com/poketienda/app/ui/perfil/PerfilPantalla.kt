package com.poketienda.app.ui.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poketienda.app.R
import com.poketienda.app.modelo.Tema
import com.poketienda.app.modelo.Usuario
import com.poketienda.app.ui.componentes.BotonCarga
import com.poketienda.app.ui.componentes.Dato
import com.poketienda.app.ui.componentes.PantallaBase
import com.poketienda.app.ui.tema.TemaPokeTienda
import com.poketienda.app.util.inicial

@Composable
fun PerfilPantalla(viewModel: PerfilViewModel, avisos: SnackbarHostState, barraInferior: @Composable () -> Unit) {
    val usuario = viewModel.usuario ?: return // la sesión se cerró justo al abrir: la navegación va al Login
    val tema by viewModel.tema.collectAsStateWithLifecycle()
    ContenidoPerfil(usuario, tema, avisos, barraInferior, viewModel::elegirTema, viewModel::cerrarSesion)
}

@Composable
private fun ContenidoPerfil(
    usuario: Usuario,
    tema: Tema?,
    avisos: SnackbarHostState,
    barraInferior: @Composable () -> Unit,
    alElegirTema: (Tema) -> Unit,
    alCerrarSesion: () -> Unit,
) {
    // Los permisos son los de la tabla de roles de la spec
    val (rol, permisos) = if (usuario.esAdmin) {
        "Administrador" to "Puedes hacer todo, también eliminar productos y editar o eliminar categorías."
    } else {
        "Vendedor" to "Puedes consultar todo, crear categorías y crear o editar productos."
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
            SelectorTema(tema, alElegirTema)
            BotonCarga("Cerrar sesión", alCerrarSesion, Modifier.fillMaxWidth(), icono = R.drawable.ic_cerrar_sesion)
        }
    }
}

/** Una opción por renglón, para que no se corten con la letra grande (RF-52). */
@Composable
private fun SelectorTema(elegido: Tema?, alElegir: (Tema) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.ic_tema), contentDescription = null)
            Text("Tema", style = MaterialTheme.typography.titleMedium)
        }
        Column(Modifier.selectableGroup().padding(bottom = 8.dp)) {
            for (tema in Tema.entries) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(tema == elegido, role = Role.RadioButton, onClick = { alElegir(tema) })
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = tema == elegido, onClick = null) // responde todo el renglón
                    Text(tema.etiqueta, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

private val Tema.etiqueta: String
    get() = when (this) {
        Tema.SISTEMA -> "Del sistema"
        Tema.CLARO -> "Claro"
        Tema.OSCURO -> "Oscuro"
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
private fun VistaPrevia(usuario: Usuario) = TemaPokeTienda {
    ContenidoPerfil(usuario, Tema.SISTEMA, remember { SnackbarHostState() }, {}, {}, {})
}

@PreviewLightDark
@Composable
private fun PerfilVendedorVista() = VistaPrevia(Usuario("1", "Ana López", "ana@correo.com", "VENDEDOR"))

@PreviewLightDark
@Composable
private fun PerfilAdminVista() = VistaPrevia(
    Usuario("2", "María Fernanda de los Ángeles Hernández", "maria.fernanda.hernandez@unacorreolargo.com", "ADMIN"),
)
