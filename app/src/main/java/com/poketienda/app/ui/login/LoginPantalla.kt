package com.poketienda.app.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poketienda.app.R
import com.poketienda.app.ui.componentes.AvisoDespertando
import com.poketienda.app.ui.componentes.BotonCarga
import com.poketienda.app.ui.componentes.CampoTexto
import com.poketienda.app.ui.componentes.MensajeError
import com.poketienda.app.ui.componentes.PantallaBase
import com.poketienda.app.ui.tema.TemaPokeTienda
import com.poketienda.app.ui.tema.fondoBarra

@Composable
fun LoginPantalla(viewModel: LoginViewModel, avisos: SnackbarHostState, alRegistrarse: () -> Unit) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    ContenidoLogin(
        ui = ui,
        avisos = avisos,
        alComprobar = viewModel::comprobarServidor,
        alCambiarEmail = viewModel::cambiarEmail,
        alCambiarContrasena = viewModel::cambiarContrasena,
        alEntrar = viewModel::iniciarSesion,
        alRegistrarse = alRegistrarse,
    )
}

@Composable
private fun ContenidoLogin(
    ui: LoginUi,
    avisos: SnackbarHostState,
    alComprobar: () -> Unit,
    alCambiarEmail: (String) -> Unit,
    alCambiarContrasena: (String) -> Unit,
    alEntrar: () -> Unit,
    alRegistrarse: () -> Unit,
) {
    val foco = LocalFocusManager.current
    val entrar = {
        foco.clearFocus() // cierra el teclado, para que se vea la respuesta
        alEntrar()
    }

    PantallaBase(titulo = null, avisos = avisos) { margenes ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(margenes)
                .consumeWindowInsets(margenes)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            IndicadorServidor(ui.servidor, alComprobar)
            AvisoDespertando(ui.enviando || ui.servidor == EstadoServidor.COMPROBANDO)
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier
                    .size(112.dp)
                    .background(MaterialTheme.colorScheme.fondoBarra, RoundedCornerShape(28.dp)),
            )
            Text("PokéTienda", style = MaterialTheme.typography.headlineMedium)
            if (ui.sesionVencida) AvisoSesionVencida()
            CampoTexto(
                valor = ui.email,
                alCambiar = alCambiarEmail,
                etiqueta = "Correo",
                error = ui.errorEmail,
                icono = R.drawable.ic_correo,
                habilitado = !ui.enviando,
                opcionesTeclado = KeyboardOptions(
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
            )
            CampoTexto(
                valor = ui.contrasena,
                alCambiar = alCambiarContrasena,
                etiqueta = "Contraseña",
                error = ui.errorContrasena,
                icono = R.drawable.ic_contrasena,
                esContrasena = true,
                habilitado = !ui.enviando,
                opcionesTeclado = KeyboardOptions(imeAction = ImeAction.Done),
                accionesTeclado = KeyboardActions(onDone = { entrar() }),
            )
            MensajeError(ui.errorEnvio)
            BotonCarga("Iniciar sesión", entrar, Modifier.fillMaxWidth(), cargando = ui.enviando)
            TextButton(onClick = alRegistrarse, enabled = !ui.enviando) { Text("Crear una cuenta") }
        }
    }
}

@Composable
private fun AvisoSesionVencida() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }, // TalkBack lo lee al aparecer
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Text("Tu sesión expiró. Inicia sesión de nuevo", Modifier.padding(16.dp), textAlign = TextAlign.Center)
    }
}

@Composable
private fun VistaPrevia(ui: LoginUi) = TemaPokeTienda {
    ContenidoLogin(ui, remember { SnackbarHostState() }, {}, {}, {}, {}, {})
}

@PreviewLightDark
@Composable
private fun LoginVista() = VistaPrevia(LoginUi(servidor = EstadoServidor.CONECTADO))

@PreviewLightDark
@Composable
private fun LoginSesionVencidaVista() =
    VistaPrevia(LoginUi(servidor = EstadoServidor.CONECTADO, sesionVencida = true))

@PreviewLightDark
@Composable
private fun LoginConErroresVista() = VistaPrevia(
    LoginUi(
        servidor = EstadoServidor.SIN_CONEXION,
        email = "abc",
        errorEmail = "Escribe un correo válido",
        errorContrasena = "Escribe tu contraseña",
        errorEnvio = "No se pudo conectar al servidor",
    ),
)

@PreviewLightDark
@Composable
private fun LoginEnviandoVista() = VistaPrevia(
    LoginUi(servidor = EstadoServidor.CONECTADO, email = "ana@correo.com", contrasena = "secreta123", enviando = true),
)
