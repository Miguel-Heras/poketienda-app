package com.poketienda.app.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.poketienda.app.R
import com.poketienda.app.ui.tema.TemaPokeTienda

/**
 * Campo de los formularios. El [error] va debajo y reemplaza a la [ayuda].
 * Con [esContrasena] oculta lo escrito y agrega el botón para mostrarlo (RF-12).
 */
@Composable
fun CampoTexto(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    ayuda: String? = null,
    @DrawableRes icono: Int? = null,
    esContrasena: Boolean = false,
    habilitado: Boolean = true,
    lineasMaximas: Int = 1,
    opcionesTeclado: KeyboardOptions = KeyboardOptions.Default,
    accionesTeclado: KeyboardActions = KeyboardActions.Default,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    val textoInferior = error ?: ayuda

    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        modifier = modifier.fillMaxWidth(),
        enabled = habilitado,
        label = { Text(etiqueta) },
        leadingIcon = icono?.let { { Icon(painterResource(it), contentDescription = null) } },
        trailingIcon = if (!esContrasena) null else {
            {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        painter = painterResource(if (visible) R.drawable.ic_ocultar else R.drawable.ic_ver),
                        contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña",
                    )
                }
            }
        },
        supportingText = textoInferior?.let { { Text(it) } },
        isError = error != null,
        visualTransformation =
            if (esContrasena && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions =
            if (esContrasena) opcionesTeclado.copy(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)
            else opcionesTeclado,
        keyboardActions = accionesTeclado,
        singleLine = lineasMaximas == 1,
        maxLines = lineasMaximas,
    )
}

@PreviewLightDark
@Composable
private fun CampoTextoVista() = TemaPokeTienda {
    Surface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CampoTexto("ana@correo.com", {}, "Correo", icono = R.drawable.ic_correo)
            CampoTexto("abc", {}, "Correo", icono = R.drawable.ic_correo, error = "Escribe un correo válido")
            CampoTexto(
                "secreta123", {}, "Contraseña",
                icono = R.drawable.ic_contrasena, ayuda = "Mínimo 8 caracteres", esContrasena = true,
            )
            CampoTexto("", {}, "Descripción (opcional)", lineasMaximas = 4)
        }
    }
}
