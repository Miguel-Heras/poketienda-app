package com.poketienda.app.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.poketienda.app.R
import com.poketienda.app.ui.tema.TemaPokeTienda

/** Botón principal. Con [cargando] se deshabilita y muestra progreso, para no enviar dos veces (RF-47). */
@Composable
fun BotonCarga(
    texto: String,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier,
    cargando: Boolean = false,
    habilitado: Boolean = true,
    @DrawableRes icono: Int? = null,
) {
    Button(
        onClick = alTocar,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = habilitado && !cargando,
    ) {
        if (cargando) {
            PokebolaGirando(tamano = 20.dp)
            Spacer(Modifier.width(8.dp))
        } else if (icono != null) {
            Icon(painterResource(icono), contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(texto)
    }
}

@PreviewLightDark
@Composable
private fun BotonCargaVista() = TemaPokeTienda {
    Surface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonCarga("Guardar", alTocar = {})
            BotonCarga("Agregar producto", alTocar = {}, icono = R.drawable.ic_agregar)
            BotonCarga("Guardando", alTocar = {}, cargando = true)
            BotonCarga("Sin cambios", alTocar = {}, habilitado = false)
        }
    }
}
