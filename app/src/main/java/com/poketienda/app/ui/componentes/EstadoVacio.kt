package com.poketienda.app.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.poketienda.app.R
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Ilustración, mensaje y botón (RF-46). Se puede desplazar, por si la letra del sistema es muy grande. */
@Composable
fun EstadoVacio(
    @DrawableRes ilustracion: Int,
    mensaje: String,
    textoBoton: String,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes iconoBoton: Int? = null,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(ilustracion),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(mensaje, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        BotonCarga(textoBoton, alTocar, icono = iconoBoton)
    }
}

@PreviewLightDark
@Composable
private fun EstadoVacioVista() = TemaPokeTienda {
    Surface {
        EstadoVacio(
            ilustracion = R.drawable.il_sin_productos,
            mensaje = "Aún no hay productos",
            textoBoton = "Agregar producto",
            alTocar = {},
            iconoBoton = R.drawable.ic_agregar,
        )
    }
}
