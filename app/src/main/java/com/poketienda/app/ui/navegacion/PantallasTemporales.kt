package com.poketienda.app.ui.navegacion

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.poketienda.app.BuildConfig
import com.poketienda.app.R
import com.poketienda.app.data.sesion.SesionStore
import com.poketienda.app.modelo.Usuario
import com.poketienda.app.ui.componentes.BotonCarga
import com.poketienda.app.ui.componentes.PantallaBase
import java.util.Base64

// TEMPORAL: pantallas vacías para probar la navegación (T-11). Cada tarea de T-12 a T-21 reemplaza
// la suya, y este archivo se borra con la última. Nada de aquí consulta la API.

/**
 * Entra sin Login. Se quita en T-12 y solo aparece en la versión de depuración.
 * El token es inventado: la API lo rechaza con un 401. Vence en 1 hora, como los reales.
 */
suspend fun entrarDePrueba(sesion: SesionStore) {
    val exp = System.currentTimeMillis() / 1000 + 3600
    val contenido = Base64.getUrlEncoder().withoutPadding().encodeToString("""{"exp":$exp}""".toByteArray())
    sesion.guardar("prueba.$contenido.prueba", Usuario("prueba", "Usuario de prueba", "prueba@correo.com", "VENDEDOR"))
}

@Composable
fun LoginTemporal(avisos: SnackbarHostState, alRegistrarse: () -> Unit, alEntrarDePrueba: () -> Unit) {
    PantallaBase(titulo = null, avisos = avisos) { margenes ->
        Centrado(margenes) {
            Text("Login (T-12)")
            TextButton(onClick = alRegistrarse) { Text("Crear una cuenta") }
            if (BuildConfig.DEBUG) BotonCarga("Entrar de prueba", alEntrarDePrueba)
        }
    }
}

@Composable
fun RegistroTemporal(avisos: SnackbarHostState, alVolver: () -> Unit) {
    PantallaBase(titulo = "Crear cuenta", avisos = avisos, alVolver = alVolver) { margenes ->
        Centrado(margenes) { Text("Registro (T-13)") }
    }
}

@Composable
fun ProductosTemporal(
    avisos: SnackbarHostState,
    barraInferior: @Composable () -> Unit,
    alAbrir: (String) -> Unit,
    alAgregar: () -> Unit,
) {
    PantallaBase(
        titulo = "Productos",
        avisos = avisos,
        barraInferior = barraInferior,
        botonFlotante = {
            FloatingActionButton(onClick = alAgregar) {
                Icon(painterResource(R.drawable.ic_agregar), contentDescription = "Agregar producto")
            }
        },
    ) { margenes ->
        LazyColumn(contentPadding = margenes) {
            items(30) { i ->
                ListItem(
                    headlineContent = { Text("Elemento de prueba ${i + 1}") },
                    modifier = Modifier.clickable { alAbrir("${i + 1}") },
                )
            }
        }
    }
}

@Composable
fun DetalleTemporal(id: String, avisos: SnackbarHostState, alVolver: () -> Unit, alEditar: () -> Unit) {
    PantallaBase(
        titulo = "Detalle",
        avisos = avisos,
        alVolver = alVolver,
        acciones = {
            IconButton(onClick = alEditar) {
                Icon(painterResource(R.drawable.ic_editar), contentDescription = "Editar producto")
            }
        },
    ) { margenes -> Centrado(margenes) { Text("Detalle de $id (T-20)") } }
}

@Composable
fun FormularioTemporal(id: String?, avisos: SnackbarHostState, alVolver: () -> Unit) {
    val titulo = if (id == null) "Nuevo producto" else "Editar producto"
    PantallaBase(titulo = titulo, avisos = avisos, alVolver = alVolver) { margenes ->
        Centrado(margenes) { Text(if (id == null) "Alta (T-21)" else "Edición de $id (T-22)") }
    }
}

@Composable
fun CategoriasTemporal(avisos: SnackbarHostState, barraInferior: @Composable () -> Unit) {
    PantallaBase(titulo = "Categorías", avisos = avisos, barraInferior = barraInferior) { margenes ->
        Centrado(margenes) { Text("Categorías (T-16)") }
    }
}

@Composable
fun PerfilTemporal(avisos: SnackbarHostState, barraInferior: @Composable () -> Unit, alCerrarSesion: () -> Unit) {
    PantallaBase(titulo = "Perfil", avisos = avisos, barraInferior = barraInferior) { margenes ->
        Centrado(margenes) {
            Text("Perfil (T-14)")
            BotonCarga("Cerrar sesión", alCerrarSesion, icono = R.drawable.ic_cerrar_sesion)
        }
    }
}

@Composable
private fun Centrado(margenes: PaddingValues, contenido: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(margenes).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { contenido() }
}
