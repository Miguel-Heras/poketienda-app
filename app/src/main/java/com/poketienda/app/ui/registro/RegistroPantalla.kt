package com.poketienda.app.ui.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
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

/**
 * [alConfirmar] recibe el mensaje de la API al crear la cuenta, y [alFaltarEntrar] el correo
 * cuando la cuenta se creó pero no se pudo iniciar sesión con ella.
 */
@Composable
fun RegistroPantalla(
    viewModel: RegistroViewModel,
    avisos: SnackbarHostState,
    alVolver: () -> Unit,
    alConfirmar: (String) -> Unit,
    alFaltarEntrar: (String) -> Unit,
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    LaunchedEffect(ui.confirmacion) {
        ui.confirmacion?.let {
            alConfirmar(it)
            viewModel.confirmacionMostrada()
        }
    }
    LaunchedEffect(ui.faltaEntrar) {
        if (ui.faltaEntrar) alFaltarEntrar(ui.email.trim())
    }
    ContenidoRegistro(
        ui = ui,
        avisos = avisos,
        alVolver = alVolver,
        alCambiarNombre = viewModel::cambiarNombre,
        alCambiarEmail = viewModel::cambiarEmail,
        alCambiarContrasena = viewModel::cambiarContrasena,
        alRegistrar = viewModel::registrar,
    )
}

@Composable
private fun ContenidoRegistro(
    ui: RegistroUi,
    avisos: SnackbarHostState,
    alVolver: () -> Unit,
    alCambiarNombre: (String) -> Unit,
    alCambiarEmail: (String) -> Unit,
    alCambiarContrasena: (String) -> Unit,
    alRegistrar: () -> Unit,
) {
    val foco = LocalFocusManager.current
    val registrar = {
        foco.clearFocus() // cierra el teclado, para que se vea la respuesta
        alRegistrar()
    }

    PantallaBase(titulo = "Crear cuenta", avisos = avisos, alVolver = alVolver) { margenes ->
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
            CampoTexto(
                valor = ui.nombre,
                alCambiar = alCambiarNombre,
                etiqueta = "Nombre",
                error = ui.errorNombre,
                icono = R.drawable.ic_perfil,
                habilitado = !ui.enviando,
                opcionesTeclado = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                ),
            )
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
                ayuda = "Mínimo 8 caracteres",
                icono = R.drawable.ic_contrasena,
                esContrasena = true,
                habilitado = !ui.enviando,
                opcionesTeclado = KeyboardOptions(imeAction = ImeAction.Done),
                accionesTeclado = KeyboardActions(onDone = { registrar() }),
            )
            AvisoDespertando(ui.enviando)
            MensajeError(ui.errorEnvio)
            BotonCarga("Crear cuenta", registrar, Modifier.fillMaxWidth(), cargando = ui.enviando)
        }
    }
}

@Composable
private fun VistaPrevia(ui: RegistroUi) = TemaPokeTienda {
    ContenidoRegistro(ui, remember { SnackbarHostState() }, {}, {}, {}, {}, {})
}

@PreviewLightDark
@Composable
private fun RegistroVista() = VistaPrevia(RegistroUi())

@PreviewLightDark
@Composable
private fun RegistroConErroresVista() = VistaPrevia(
    RegistroUi(
        email = "abc",
        contrasena = "1234567",
        errorNombre = "Este campo es obligatorio",
        errorEmail = "Escribe un correo válido",
        errorContrasena = "Usa al menos 8 caracteres",
    ),
)

@PreviewLightDark
@Composable
private fun RegistroRepetidoVista() = VistaPrevia(
    RegistroUi("Ana", "ana@correo.com", "secreta123", errorEnvio = "El email ya está registrado"),
)
