package com.poketienda.app.ui.categorias

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.poketienda.app.R
import com.poketienda.app.ui.componentes.AvisoDespertando
import com.poketienda.app.ui.componentes.BotonCarga
import com.poketienda.app.ui.componentes.CampoTexto
import com.poketienda.app.ui.componentes.Cargando
import com.poketienda.app.ui.componentes.EstadoError
import com.poketienda.app.ui.componentes.MensajeError
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Formulario de alta y edición (RF-38, RF-39). Mientras guarda no se puede cerrar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HojaCategoria(
    ui: HojaUi,
    alCambiarNombre: (String) -> Unit,
    alCambiarDescripcion: (String) -> Unit,
    alCambiarPasillo: (String) -> Unit,
    alGuardar: () -> Unit,
    alReintentar: () -> Unit,
    alCerrar: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = alCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetGesturesEnabled = !ui.guardando,
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = !ui.guardando,
            shouldDismissOnClickOutside = !ui.guardando,
        ),
    ) {
        when {
            ui.cargando -> Cargando(Modifier.height(ALTO_SIN_CAMPOS))
            ui.errorCarga != null -> EstadoError(ui.errorCarga, alReintentar, Modifier.height(ALTO_SIN_CAMPOS))
            else -> ContenidoHoja(ui, alCambiarNombre, alCambiarDescripcion, alCambiarPasillo, alGuardar)
        }
    }
}

private val ALTO_SIN_CAMPOS = 280.dp

@Composable
private fun ContenidoHoja(
    ui: HojaUi,
    alCambiarNombre: (String) -> Unit,
    alCambiarDescripcion: (String) -> Unit,
    alCambiarPasillo: (String) -> Unit,
    alGuardar: () -> Unit,
) {
    val foco = LocalFocusManager.current
    val guardar = {
        foco.clearFocus() // cierra el teclado, para que se vea la respuesta
        alGuardar()
    }

    Column(
        modifier = Modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val titulo = if (ui.editando == null) "Nueva categoría" else "Editar categoría"
        Text(titulo, style = MaterialTheme.typography.titleLarge)
        CampoTexto(
            valor = ui.nombre,
            alCambiar = alCambiarNombre,
            etiqueta = "Nombre",
            error = ui.errorNombre,
            icono = R.drawable.ic_categorias,
            habilitado = !ui.guardando,
            opcionesTeclado = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
        )
        CampoTexto(
            valor = ui.descripcion,
            alCambiar = alCambiarDescripcion,
            etiqueta = "Descripción",
            error = ui.errorDescripcion,
            habilitado = !ui.guardando,
            lineasMaximas = 4,
            opcionesTeclado = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
        )
        CampoTexto(
            valor = ui.pasillo,
            alCambiar = alCambiarPasillo,
            etiqueta = "Código de pasillo",
            error = ui.errorPasillo,
            ayuda = "Ejemplo: A1",
            icono = R.drawable.ic_ubicacion,
            habilitado = !ui.guardando,
            opcionesTeclado = KeyboardOptions(KeyboardCapitalization.Characters, imeAction = ImeAction.Done),
            accionesTeclado = KeyboardActions(onDone = { guardar() }),
        )
        AvisoDespertando(ui.guardando)
        MensajeError(ui.errorEnvio)
        BotonCarga(
            texto = "Guardar",
            alTocar = guardar,
            modifier = Modifier.fillMaxWidth(),
            cargando = ui.guardando,
            habilitado = ui.sePuedeGuardar,
        )
    }
}

@Composable
private fun VistaPrevia(ui: HojaUi) = TemaPokeTienda { Surface { ContenidoHoja(ui, {}, {}, {}, {}) } }

@PreviewLightDark
@Composable
private fun HojaVista() = VistaPrevia(HojaUi())

@PreviewLightDark
@Composable
private fun HojaConErroresVista() = VistaPrevia(
    HojaUi(
        nombre = "Peluches",
        errorDescripcion = "Este campo es obligatorio",
        errorPasillo = "Este campo es obligatorio",
        errorEnvio = "Ya existe un registro con el mismo valor en el campo 'nombre'",
    ),
)
