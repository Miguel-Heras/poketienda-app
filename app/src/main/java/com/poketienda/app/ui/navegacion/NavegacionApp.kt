package com.poketienda.app.ui.navegacion

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.poketienda.app.ContenedorApp
import com.poketienda.app.data.sesion.EstadoSesion
import com.poketienda.app.ui.categorias.CategoriasPantalla
import com.poketienda.app.ui.categorias.CategoriasViewModel
import com.poketienda.app.ui.componentes.Cargando
import com.poketienda.app.ui.detalle.DetallePantalla
import com.poketienda.app.ui.detalle.DetalleViewModel
import com.poketienda.app.ui.formulario.FormularioPantalla
import com.poketienda.app.ui.formulario.FormularioViewModel
import com.poketienda.app.ui.login.LoginPantalla
import com.poketienda.app.ui.login.LoginViewModel
import com.poketienda.app.ui.perfil.PerfilPantalla
import com.poketienda.app.ui.perfil.PerfilViewModel
import com.poketienda.app.ui.productos.ProductosPantalla
import com.poketienda.app.ui.productos.ProductosViewModel
import com.poketienda.app.ui.registro.RegistroPantalla
import com.poketienda.app.ui.registro.RegistroViewModel
import kotlinx.coroutines.launch

/** Elige el grupo de pantallas según la sesión. Mientras se lee, no aparece el Login (RF-17). */
@Composable
fun NavegacionApp(sesion: EstadoSesion, contenedor: ContenedorApp) {
    val avisos = remember { SnackbarHostState() }
    // Vive más que cada grupo: un aviso del Registro se sigue viendo al abrir Productos
    val alcance = rememberCoroutineScope()
    val avisar: (String) -> Unit = { mensaje ->
        avisos.currentSnackbarData?.dismiss() // el aviso nuevo no espera a que termine el anterior
        // Un mensaje largo, como el de RF-43, no se alcanza a leer en 4 segundos
        val duracion = if (mensaje.length > 50) SnackbarDuration.Long else SnackbarDuration.Short
        alcance.launch { avisos.showSnackbar(mensaje, duration = duracion) }
    }
    // Sin este fondo, al cambiar de pantalla se vería el de la ventana, que siempre es claro
    Surface(Modifier.fillMaxSize()) {
        when (sesion) {
            EstadoSesion.Cargando -> Cargando()
            is EstadoSesion.SinSesion -> Grupo { PantallasPublicas(contenedor, sesion.vencida, avisos, avisar) }
            is EstadoSesion.Activa -> Grupo { PantallasPrivadas(contenedor, sesion.usuario.esAdmin, avisos, avisar) }
        }
    }
}

/**
 * Cada grupo tiene su historial y sus ViewModel, y se descartan al cambiar de grupo: Atrás no
 * regresa a una pantalla privada (RF-45) y no quedan datos de la sesión anterior.
 */
@Composable
private fun Grupo(contenido: @Composable () -> Unit) {
    CompositionLocalProvider(LocalViewModelStoreOwner provides rememberViewModelStoreOwner(), content = contenido)
}

@Composable
private fun PantallasPublicas(
    contenedor: ContenedorApp,
    sesionVencida: Boolean,
    avisos: SnackbarHostState,
    alConfirmar: (String) -> Unit,
) {
    val navegador = rememberNavController()
    val crearLogin: CreationExtras.() -> LoginViewModel = { LoginViewModel(contenedor.auth, sesionVencida) }
    NavHost(
        navController = navegador,
        startDestination = Rutas.LOGIN,
        enterTransition = { fadeIn(tween(DURACION_MS)) },
        exitTransition = { fadeOut(tween(DURACION_MS)) },
    ) {
        composable(Rutas.LOGIN) {
            LoginPantalla(
                viewModel = viewModel(initializer = crearLogin),
                avisos = avisos,
                alRegistrarse = { navegador.abrir(Rutas.REGISTRO) },
            )
        }
        composable(Rutas.REGISTRO) { entrada ->
            val entradaLogin = remember(entrada) { navegador.getBackStackEntry(Rutas.LOGIN) }
            val login = viewModel(entradaLogin, initializer = crearLogin) // el que ya usa el Login
            RegistroPantalla(
                viewModel = viewModel { RegistroViewModel(contenedor.auth) },
                avisos = avisos,
                alVolver = dropUnlessResumed { navegador.popBackStack() },
                alConfirmar = alConfirmar,
                alFaltarEntrar = { correo ->
                    login.prepararCon(correo)
                    navegador.popBackStack(Rutas.LOGIN, inclusive = false)
                },
            )
        }
    }
}

@Composable
private fun PantallasPrivadas(
    contenedor: ContenedorApp,
    esAdmin: Boolean,
    avisos: SnackbarHostState,
    alAvisar: (String) -> Unit,
) {
    val navegador = rememberNavController()
    NavHost(
        navController = navegador,
        startDestination = Rutas.PRODUCTOS,
        // Entre pestañas no hay animación, para que la barra inferior no parpadee
        enterTransition = { if (entrePestanas()) EnterTransition.None else fadeIn(tween(DURACION_MS)) },
        exitTransition = { if (entrePestanas()) ExitTransition.None else fadeOut(tween(DURACION_MS)) },
    ) {
        composable(Rutas.PRODUCTOS) {
            ProductosPantalla(
                viewModel = viewModel { ProductosViewModel(contenedor.productos, contenedor.categorias) },
                avisos = avisos,
                alAvisar = alAvisar,
                barraInferior = { BarraInferior(Pestana.PRODUCTOS, navegador::irA) },
                alAbrir = { id -> navegador.abrir(Rutas.detalle(id)) },
                alAgregar = { navegador.abrir(Rutas.formulario()) },
            )
        }
        composable(Rutas.DETALLE) { entrada ->
            val id = entrada.arguments?.getString("id").orEmpty()
            DetallePantalla(
                viewModel = viewModel { DetalleViewModel(contenedor.productos, id) },
                esAdmin = esAdmin,
                avisos = avisos,
                alAvisar = alAvisar,
                alVolver = dropUnlessResumed { navegador.popBackStack() },
                alEditar = { navegador.abrir(Rutas.formulario(id)) },
                alEliminar = { mensaje ->
                    alAvisar(mensaje)
                    navegador.popBackStack(Rutas.PRODUCTOS, inclusive = false)
                },
            )
        }
        composable(Rutas.FORMULARIO, arguments = listOf(navArgument("id") { nullable = true })) { entrada ->
            val id = entrada.arguments?.getString("id")
            FormularioPantalla(
                viewModel = viewModel {
                    FormularioViewModel(contenedor.productos, contenedor.categorias, createSavedStateHandle(), id)
                },
                avisos = avisos,
                alVolver = dropUnlessResumed { navegador.popBackStack() },
                alTerminar = { mensaje ->
                    alAvisar(mensaje)
                    navegador.popBackStack(Rutas.FORMULARIO, inclusive = true) // al catálogo, o al detalle si editaba
                },
                alIrACatalogo = dropUnlessResumed { navegador.popBackStack(Rutas.PRODUCTOS, inclusive = false) },
                alIrACategorias = dropUnlessResumed {
                    // Si quedara en el historial, la pestaña Productos abriría el formulario y no el catálogo
                    navegador.popBackStack(Rutas.PRODUCTOS, inclusive = false)
                    navegador.irA(Pestana.CATEGORIAS)
                },
            )
        }
        composable(Rutas.CATEGORIAS) {
            CategoriasPantalla(
                viewModel = viewModel { CategoriasViewModel(contenedor.categorias) },
                esAdmin = esAdmin,
                avisos = avisos,
                alAvisar = alAvisar,
                barraInferior = { BarraInferior(Pestana.CATEGORIAS, navegador::irA) },
            )
        }
        composable(Rutas.PERFIL) {
            PerfilPantalla(
                viewModel = viewModel { PerfilViewModel(contenedor.sesion, contenedor.ajustes) },
                avisos = avisos,
                barraInferior = { BarraInferior(Pestana.PERFIL, navegador::irA) },
            )
        }
    }
}

private const val DURACION_MS = 200

private fun AnimatedContentTransitionScope<NavBackStackEntry>.entrePestanas(): Boolean {
    val rutas = Pestana.entries.map { it.ruta }
    return initialState.destination.route in rutas && targetState.destination.route in rutas
}

/** Un doble toque no abre dos veces la misma pantalla. */
private fun NavController.abrir(ruta: String) = navigate(ruta) { launchSingleTop = true }

/** Cambia de pestaña y conserva la posición y los filtros de la anterior. */
private fun NavController.irA(pestana: Pestana) = navigate(pestana.ruta) {
    popUpTo(Rutas.PRODUCTOS) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
