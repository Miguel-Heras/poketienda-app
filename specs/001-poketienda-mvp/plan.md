# Plan 001 — PokéTienda: app Android de inventario

Plan técnico de `specs/001-poketienda-mvp/spec.md`. Explica **cómo** se construye la app. Respeta `docs/constitution.md`; si algo aquí contradice la spec, gana la spec y este plan se corrige.

| Sección | Contenido |
|---|---|
| 1 a 4 | Arquitectura, carpetas, navegación y sesión |
| 5 a 7 | Modelos, endpoints y comportamiento de cada pantalla |
| 8 y 9 | Decisiones técnicas y riesgos |
| 10 | Contrato de red: URL, interceptor, errores y estados |
| 11 y 12 | Dependencias y estrategia de pruebas |

---

## 1. Arquitectura general

```
┌───────────────────────────┐   HTTPS + JSON         ┌──────────────────────────┐      ┌───────────────┐
│  App Android (este repo)  │  Authorization: Bearer │  poketienda-api-sdd      │ ───► │ MongoDB       │
│  Compose + ViewModel      │ ─────────────────────► │  Node.js + Express + JWT │      └───────────────┘
│  Retrofit + OkHttp        │ ◄───────────────────── │  en Railway              │      ┌───────────────┐
│  DataStore (sesión)       │   { exito, … }         │  (guía en docs/)         │ ───► │ PokéAPI       │
└───────────────────────────┘                        └──────────────────────────┘      └───────────────┘
            │
            └──► raw.githubusercontent.com (sprites, con Coil)
```

Dentro de la app, cada capa solo habla con la siguiente:

```
Pantalla (Composable) ──► ViewModel (StateFlow<EstadoUi>) ──► Repositorio ──► Api (Retrofit) / SesionStore (DataStore)
```

- Las pantallas no llaman a Retrofit ni leen DataStore. Reciben un estado y avisan de los toques.
- Los repositorios convierten los DTO (todo opcional) en modelos sin nulos sorpresa.
- La inyección es manual: `ContenedorApp` crea una sola instancia de cada pieza en la clase `Application`.

## 2. Estructura de carpetas

```
frontend/
├── AGENTS.md · CLAUDE.md · README.md
├── local.properties.example      Plantilla con API_BASE_URL (sí se sube)
├── local.properties              Ruta del SDK y API_BASE_URL (no se sube)
├── docs/                         constitution.md · despliegue-railway.md · recursos-graficos.md · guion-demo…
├── specs/001-poketienda-mvp/     spec.md · plan.md · tasks.md · pruebas.md
├── gradle/libs.versions.toml     Versiones de las dependencias (sección 11)
├── build.gradle.kts · settings.gradle.kts · gradle.properties
└── app/
    ├── build.gradle.kts          Lee API_BASE_URL y la pone en BuildConfig
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── res/drawable/     Vector Drawables (docs/recursos-graficos.md)
        │   └── java/com/poketienda/app/
        │       ├── PokeTiendaApp.kt       Application con ContenedorApp
        │       ├── MainActivity.kt        Tema, sesión y navegación
        │       ├── data/
        │       │   ├── red/               Api.kt (interfaces y DTO) · ClienteApi.kt · AuthInterceptor.kt · Resultado.kt
        │       │   ├── sesion/            SesionStore.kt · AjustesStore.kt · Jwt.kt
        │       │   └── repositorio/       AuthRepositorio · ProductoRepositorio · CategoriaRepositorio
        │       ├── modelo/                Usuario · Producto · Categoria · Tema
        │       ├── ui/
        │       │   ├── EstadoUi.kt
        │       │   ├── navegacion/        Rutas.kt · NavegacionApp.kt · BarraInferior.kt
        │       │   ├── tema/              Color.kt · Tema.kt · Tipografia.kt
        │       │   ├── componentes/       PantallaBase · Cargando · EstadoVacio · EstadoError · DialogoConfirmar
        │       │   │                      CampoTexto · BotonCarga · Dato · SpritePokemon · MensajesFormulario
        │       │   ├── login/             LoginPantalla · LoginViewModel · IndicadorServidor
        │       │   ├── registro/          RegistroPantalla · RegistroViewModel
        │       │   ├── productos/         ProductosPantalla · ProductosViewModel · TarjetaProducto
        │       │   │                      BarraFiltros · Filtros
        │       │   ├── detalle/           DetallePantalla · DetalleViewModel
        │       │   ├── formulario/        FormularioPantalla · FormularioViewModel · SelectorCategoria
        │       │   ├── categorias/        CategoriasPantalla · CategoriasViewModel · HojaCategoria
        │       │   └── perfil/            PerfilPantalla · PerfilViewModel
        │       ├── util/                  Validaciones.kt · Formato.kt · TiposPokemon.kt · IconosCategoria.kt
        │       └── widget/                Opcional (RF-54)
        └── test/java/com/poketienda/app/  Pruebas unitarias
```

## 3. Rutas y navegación

Se usa Navigation Compose con rutas de texto, definidas una sola vez en `Rutas.kt`.

| Ruta | Pantalla | Barra superior | Barra inferior | Historia |
|---|---|---|---|---|
| `login` | Login | — | — | H1, H10 |
| `registro` | Registro | Atrás | — | H2 |
| `productos` | Catálogo | Título | ✅ | H4 |
| `producto/{id}` | Detalle | Atrás y acciones | — | H5, H7 |
| `formulario?id={id}` | Alta (sin `id`) o edición | Atrás | — | H6 |
| `categorias` | Categorías | Título | ✅ | H8 |
| `perfil` | Perfil | Título | ✅ | H9 |

- **Quién decide entre Login y la app:** `MainActivity` observa `SesionStore.estado`. *Cargando* muestra la pantalla de carga, *SinSesion* el grupo `login`/`registro` y *Activa* el resto. Al cambiar de grupo se vacía el historial, así que Atrás nunca regresa a una pantalla privada (RF-45).
- **Barra inferior:** al cambiar de pestaña se usa `popUpTo(productos) { saveState = true }`, `launchSingleTop` y `restoreState`, para conservar la posición y los filtros.
- **`PantallaBase`** envuelve cada pantalla en un `Scaffold` con su `TopAppBar`, botón flotante y Snackbar. El `SnackbarHostState` es uno solo para toda la app: así "Producto creado" se ve aunque el formulario ya se haya cerrado.
- **Listas al día:** Productos y Categorías se recargan al volver a mostrarse, sin borrar lo que ya se ve.

## 4. Flujo de sesión (JWT)

```
Login ──► POST /api/auth/login ──► 200 ──► guardar token y usuario en DataStore ──► Productos
                                    └─► 401 / 429 ──► mensaje en el Login (RF-10, RF-11)

Registro ──► POST /api/auth/register ──► 201 ──► login automático (RF-13)

Abrir la app o volver a primer plano ──► ¿exp > ahora? ── sí ──► seguir
                                                        └─ no ──► borrar sesión ──► Login con aviso (RF-18)

Cada petición ──► AuthInterceptor agrega Bearer <token> (excepto /api/auth/*)
Respuesta 401 fuera de /api/auth/* ──► borrar sesión ──► Login con aviso (RF-5)
```

- **Dos archivos de DataStore:** `sesion` (`token`, `usuario_id`, `usuario_nombre`, `usuario_email`, `usuario_rol`) y `ajustes` (`tema`). Cerrar sesión vacía solo el primero, para conservar el tema (RF-53).
- **Token para el interceptor:** OkHttp no puede suspenderse, así que lee el último valor del `StateFlow` en memoria, sin usar `runBlocking`.
- **401 atrasados:** `cerrarSiEs(token)` solo borra la sesión si el token rechazado es el que sigue guardado.
- **Vigencia:** `Jwt.kt` lee `exp` del token sin verificar la firma, que es trabajo del backend. Se revisa al leer DataStore y en cada `ON_START`.

## 5. Modelos

```
Categoria 1 ──────── N Producto
_id · nombre           _id · nombre · pokemonEspecie · ubicacion · precio · stock
descripcion            descripcion? · categoriaId ──► { _id, nombre, codigoPasillo }
codigoPasillo          datosExternos { pokedexId, tipoPrincipal, spriteOficial }
```

- **DTO:** todos los campos son opcionales, porque Gson no respeta los tipos no nulos de Kotlin y dejaría un `null` escondido que cierra la app más adelante.
- **Peticiones:** `ProductoPeticion` y `CategoriaPeticion` tienen todos sus campos en `null` por defecto. Gson omite los nulos, así que una edición con solo `stock` envía `{"stock":3}` (RF-33, RF-39). Para borrar la descripción se envía `""`, no `null`: un nulo se omitiría y no cambiaría nada.
- **Sin cascada:** borrar una categoría con productos da 409 (RF-40).

**Tipos en español (`TiposPokemon.kt`):**

| API | App | API | App | API | App |
|---|---|---|---|---|---|
| `normal` | Normal | `grass` | Planta | `flying` | Volador |
| `fire` | Fuego | `electric` | Eléctrico | `psychic` | Psíquico |
| `water` | Agua | `ice` | Hielo | `bug` | Bicho |
| `fighting` | Lucha | `poison` | Veneno | `rock` | Roca |
| `ground` | Tierra | `ghost` | Fantasma | `dragon` | Dragón |
| `dark` | Siniestro | `steel` | Acero | `fairy` | Hada |

Cualquier otro valor se muestra tal como llega.

## 6. Endpoints por pantalla

| Pantalla | Endpoints | RF |
|---|---|---|
| Login | `GET health`, `POST auth/login` | RF-6 a RF-11 |
| Registro | `POST auth/register`, `POST auth/login` | RF-12 a RF-15 |
| Productos | `GET productos/obtenerVarios`, `GET categorias/obtenerVarios` (chips) | RF-19 a RF-23 |
| Detalle | `GET productos/obtenerUno/{id}`, `DELETE productos/eliminar/{id}` | RF-24 a RF-27 |
| Formulario | `GET categorias/obtenerVarios`, `GET productos/obtenerUno/{id}`, `POST productos/alta`, `PUT productos/actualizar/{id}` | RF-28 a RF-36 |
| Categorías | Los 5 de `categorias` | RF-37 a RF-41 |
| Perfil | Ninguno | RF-44, RF-45 |

Todas las rutas empiezan por `api/`, **sin barra inicial**, porque la URL base termina en `/`.

## 7. Comportamiento de cada pantalla

**Login:** `Column` con desplazamiento, para que el teclado no tape el botón. Correo con teclado de correo y botón *Siguiente*; contraseña con ojo para mostrarla y botón *Listo* que envía. Arriba, el indicador del servidor: un punto con color **y texto**, para que no dependa solo del color. La consulta a `/api/health` también despierta al servidor mientras el usuario escribe.

**Registro:** mismos componentes. La contraseña muestra desde el inicio "Mínimo 8 caracteres".

**Productos:** `PullToRefreshBox` con una `LazyColumn` (`key = producto.id`). Arriba, la búsqueda y una `LazyRow` de `FilterChip`: "Todas" y una por categoría. Los chips fallan en silencio: si no cargan las categorías, la lista funciona igual. La tarjeta es una `Row` con el sprite a la izquierda y una `Column` con nombre, categoría, precio y stock.

**Detalle:** `Column` con desplazamiento: sprite grande, nombre, precio y descripción (si tiene); una tarjeta "Inventario" (stock, categoría, pasillo y ubicación) y otra "Datos de PokéAPI" (especie, número y tipo). Editar y Eliminar van abajo como botones con ícono y texto.

**Formulario:** una columna con siete campos; la descripción es opcional y crece hasta 4 líneas. El selector de categoría es un `ExposedDropdownMenuBox`. El `ViewModel` guarda lo escrito en `SavedStateHandle` para no perderlo si Android cierra la app en segundo plano. El precio acepta coma y se convierte a punto antes de enviarse. Al terminar, un alta regresa al catálogo y una edición, al detalle, que se vuelve a cargar.

**Categorías:** tarjetas con ícono según el nombre (RF-55), nombre, descripción y pasillo. El `ADMIN` ve en cada una los botones Editar y Eliminar. Alta y edición comparten `HojaCategoria` (`ModalBottomSheet`), que no se puede cerrar mientras guarda.

**Perfil:** inicial del nombre en un círculo, datos, explicación del rol, tema (del sistema, claro u oscuro) y Cerrar sesión. El tema se aplica al tocarlo y lo guarda `AjustesStore`; `MainActivity` espera a leerlo antes de dibujar, para que la app no parpadee con otro tema.

**Paleta (`Color.kt`)**, con contraste de texto comprobado de 5.5:1 o más en ambos temas:

| Rol de Material 3 | Claro | Texto encima | Oscuro | Texto encima |
|---|---|---|---|---|
| `primary` | `#B3261E` | `#FFFFFF` | `#FFB4AA` | `#690003` |
| `primaryContainer` | `#FFDAD5` | `#410002` | `#8F1410` | `#FFDAD5` |
| `secondary` | `#2B5DA8` | `#FFFFFF` | `#ADC6FF` | `#002E69` |
| `secondaryContainer` | `#D8E2FF` | `#001A41` | `#0D448E` | `#D8E2FF` |
| `tertiary` | `#6F5D00` | `#FFFFFF` | `#E4C532` | `#3A3000` |
| `tertiaryContainer` | `#FFE16B` | `#221B00` | `#544600` | `#FFE16B` |
| `background` y `surface` | `#FFFBFF` | `#201A19` | `#201A19` | `#EDE0DE` |
| `surfaceVariant` | `#F5DDDA` | `#534341` | `#534341` | `#D8C2BF` |
| `error` | `#8C1D18` | `#FFFFFF` | `#F2B8B5` | `#601410` |

- **Barra superior:** roja en los dos temas. En claro usa `primary` con texto blanco; en oscuro, `primaryContainer`.
- **Tonos que la tabla no define** (tarjetas, diálogos, barra inferior y bordes): se mezclan `surface`, `surfaceVariant` y `onSurfaceVariant`, porque los que trae Material son morados.
- **Tarjetas:** esquinas de 16 dp, definidas una sola vez en `Tema.kt`.

Espaciados: 16 dp en los bordes, 12 dp entre tarjetas y 8 dp dentro de ellas.

## 8. Decisiones técnicas

| Decisión | Alternativa descartada | Motivo |
|---|---|---|
| `API_BASE_URL` en `local.properties` | URL escrita en el código | Lo pide la tarea; cambiar de nube a IP local no toca el código |
| `usesCleartextTraffic="true"` en el manifiesto principal | Archivo `network_security_config.xml` | Lo pide la tarea y solo se usa en desarrollo local. Google planea retirar este atributo; si eso pasa, se cambia por el archivo |
| `targetSdk 36` con `compileSdk 37` | `targetSdk 37` | Las librerías exigen compilar con 37, pero apuntar a 37 obliga a pedir permiso para usar una IP local |
| Gson con DTO opcionales | Moshi | Viene con un convertidor oficial de Retrofit y no necesita generar código |
| ViewModel + StateFlow + repositorios | Lógica en los Composables | Los datos sobreviven a los cambios de configuración y se pueden probar |
| Inyección manual (`ContenedorApp`) | Hilt | Son pocas piezas; evita otra librería y otro plugin |
| Filtros en el celular | Filtros en el servidor | El backend no los tiene |
| Ocultar acciones según el rol | Mostrarlas y esperar el 403 | Evita ofrecer algo que siempre va a fallar |
| Vector Drawables en `res/drawable` | `material-icons-extended` | Google ya no la actualiza y agrega miles de íconos sin usar |
| Rutas de texto en la navegación | Rutas con tipos | No requieren el plugin de serialización |
| Color propio | Colores dinámicos del celular | La app se ve igual en todos los equipos |

## 9. Riesgos

| Riesgo | Impacto | Mitigación |
|---|---|---|
| Publicar la API con un `TRUST_PROXY` incorrecto | Alto | Está en la guía de Railway y se comprueba con CP-NUBE-02 |
| Se acaban los 5 USD mensuales del plan gratuito de Railway y se detienen la API y la base | Alto | Revisar el consumo los primeros días y antes de la entrega |
| MongoDB no crea los índices únicos por falta de disco y se aceptan categorías repetidas | Alto | Ajuste del paso 2 de la guía de Railway (D9); se comprueba con CP-NUBE-03 |
| La primera petición de la demo tarda unos segundos o responde 502 | Bajo | Abrir `/api/health` justo antes; RF-7 lo explica en pantalla |
| La demo se hace con un `VENDEDOR` y "faltan" botones | Medio | Preparar una cuenta `ADMIN` y otra `VENDEDOR` (guion de la demo) |
| El token vence durante la demo (1 hora) | Medio | Iniciar sesión justo antes de empezar |
| PokéAPI no responde | Medio | El 503 conserva el formulario; tener productos ya creados |
| La IP local cambia al cambiar de Wi-Fi | Medio | Usar la URL en la nube; el indicador del Login lo delata |
| Mezclar versiones de librerías y de Kotlin | Medio | Usar la tabla de la sección 11 sin actualizar durante el proyecto |
| La computadora se queda sin memoria con el emulador | Medio | Probar en un celular por USB o Wi-Fi |

## 10. Contrato de red, errores y estados

El código de Gradle, interceptor, cliente, interfaces, errores y estados se compiló el 22 de diciembre de 2026 con las versiones de la sección 11, y 6 pruebas unitarias comprobaron la parte de red. Se omiten los `import`.

**URL base (`app/build.gradle.kts`)**, RF-1 y RF-2:

```kotlin
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val propiedadesLocales = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}
val apiBaseUrl = propiedadesLocales.getProperty("API_BASE_URL").orEmpty().trim()

require(Regex("https?://.+/").matches(apiBaseUrl)) {
    "Define API_BASE_URL en local.properties: empieza con http:// o https:// y termina en /"
}
require(!Regex("//(localhost|127\\.0\\.0\\.1)[:/]").containsMatchIn(apiBaseUrl)) {
    "API_BASE_URL no puede usar localhost ni 127.0.0.1: en el celular apuntan al propio celular"
}
```

Dentro de `android { defaultConfig { … } }` va `buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")`, y en `buildFeatures`, `compose = true` y `buildConfig = true`.

**Interceptor (`AuthInterceptor.kt`)**, RF-4 y RF-5:

```kotlin
class AuthInterceptor(
    private val tokenActual: () -> String?,
    private val alRechazarToken: (String?) -> Unit,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val peticion = chain.request()
        // login y register no llevan token, y su 401 significa "credenciales inválidas"
        val esAuth = "/api/auth/" in peticion.url.encodedPath
        val token = if (esAuth) null else tokenActual()

        val respuesta = chain.proceed(
            if (token == null) peticion
            else peticion.newBuilder().header("Authorization", "Bearer $token").build()
        )

        if (respuesta.code == 401 && !esAuth) alRechazarToken(token)
        return respuesta
    }
}
```

**Cliente (`ClienteApi.kt`):** una sola instancia de Retrofit para toda la app.

```kotlin
/** Acompaña a cada petición para saber si llegó a haber conexión (RF-36). */
private class Envio {
    @Volatile var conectado = false
}

fun crearRetrofit(baseUrl: String, auth: Interceptor, depurar: Boolean): Retrofit {
    val cliente = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS) // margen para que Railway despierte la API y esta consulte PokéAPI
        .addInterceptor(auth)
        .addInterceptor { cadena ->
            // Si la conexión se corta, OkHttp repite la petición por su cuenta: un alta quedaría duplicada
            val esAlta = cadena.request().method == "POST"
            (if (esAlta) cadena.withRetryOnConnectionFailure(false) else cadena).proceed(cadena.request())
        }
        .addInterceptor { cadena ->
            val envio = Envio()
            try {
                cadena.proceed(cadena.request().newBuilder().tag(Envio::class.java, envio).build())
            } catch (e: IOException) {
                throw if (envio.conectado) e else NuncaConecto(e)
            }
        }
        .addNetworkInterceptor { cadena ->
            cadena.request().tag(Envio::class.java)?.conectado = true // aquí solo se llega con la conexión abierta
            cadena.proceed(cadena.request())
        }
        .apply {
            if (depurar) addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC // BODY mostraría contraseñas y tokens en Logcat
            })
        }
        .build()

    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(cliente)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}
```

`depurar` recibe `BuildConfig.DEBUG`.

**Interfaces (`Api.kt`)**, ejemplo de productos:

```kotlin
interface ProductoApi {
    @GET("api/productos/obtenerVarios") suspend fun listar(): ProductosRespuesta
    @GET("api/productos/obtenerUno/{id}") suspend fun obtener(@Path("id") id: String): ProductoRespuesta
    @POST("api/productos/alta") suspend fun crear(@Body datos: ProductoPeticion): ProductoRespuesta
    @PUT("api/productos/actualizar/{id}") suspend fun actualizar(@Path("id") id: String, @Body cambios: ProductoPeticion): ProductoRespuesta
    @DELETE("api/productos/eliminar/{id}") suspend fun eliminar(@Path("id") id: String): MensajeRespuesta
}
```

**Errores (`Resultado.kt`)**, RF-49. Los repositorios siempre llaman a la API con `llamarApi { … }`; ningún `ViewModel` usa `try/catch`.

```kotlin
sealed interface Resultado<out T> {
    data class Exito<T>(val datos: T) : Resultado<T>
    data class Error(val codigo: Int, val mensaje: String) : Resultado<Nothing>
}

const val SIN_CONEXION = 0
const val TIEMPO_AGOTADO = -1
const val CONEXION_CORTADA = -2

class NuncaConecto(causa: IOException) : IOException(causa)

suspend fun <T> llamarApi(bloque: suspend () -> T): Resultado<T> = try {
    Resultado.Exito(bloque())
} catch (e: HttpException) {
    Resultado.Error(e.code(), mensajeDelServidor(e) ?: mensajeGenerico(e.code()))
} catch (e: NuncaConecto) {
    Resultado.Error(SIN_CONEXION, "No se pudo conectar al servidor")
} catch (e: SocketTimeoutException) {
    Resultado.Error(TIEMPO_AGOTADO, "El servidor tardó demasiado en responder")
} catch (e: IOException) {
    Resultado.Error(CONEXION_CORTADA, "No se pudo conectar al servidor")
} catch (e: JsonParseException) {
    Resultado.Error(SIN_CONEXION, "El servidor respondió algo inesperado")
}

private data class CuerpoError(val mensaje: String?)

// Un 502 o 503 de la plataforma puede traer HTML o un JSON sin "mensaje"
private fun mensajeDelServidor(e: HttpException): String? = try {
    Gson().fromJson(e.response()?.errorBody()?.string(), CuerpoError::class.java)?.mensaje?.takeIf { it.isNotBlank() }
} catch (_: JsonParseException) {
    null
}

private fun mensajeGenerico(codigo: Int) =
    if (codigo >= 500) "El servidor no está disponible. Intenta de nuevo en un momento" else "No se pudo completar la acción"
```

- El 401 fuera del login no se maneja en las pantallas: el interceptor ya cerró la sesión.
- El 403 agrega la sugerencia de RF-43 en el repositorio.
- `TIEMPO_AGOTADO` y `CONEXION_CORTADA` durante un alta de producto muestran el aviso de RF-36. `SIN_CONEXION` no: la petición nunca salió.
- El tipo de excepción no basta para distinguirlos: OkHttp lanza `SocketTimeoutException` si no logró conectar y también si la API no respondió. Por eso el cliente anota en `Envio` si hubo conexión.

**Estados (`EstadoUi.kt`)**, RF-46:

```kotlin
sealed interface EstadoUi<out T> {
    data object Cargando : EstadoUi<Nothing>
    data object Vacio : EstadoUi<Nothing>
    data class Exito<T>(val datos: T) : EstadoUi<T>
    data class Error(val mensaje: String) : EstadoUi<Nothing>
}
```

```kotlin
when (val e = estado) {
    EstadoUi.Cargando -> Cargando()                                   // después de 5 s agrega el texto de RF-7
    EstadoUi.Vacio    -> EstadoVacio(icono, mensaje, textoBoton, alCrear)
    is EstadoUi.Error -> EstadoError(e.mensaje, alReintentar)
    is EstadoUi.Exito -> Contenido(e.datos)
}
```

**Manifiesto**, RF-3:

```xml
<uses-permission android:name="android.permission.INTERNET" />

<application
    android:name=".PokeTiendaApp"
    android:allowBackup="false"
    android:usesCleartextTraffic="true"
    … >
```

La actividad lleva `android:screenOrientation="portrait"` y `android:windowSoftInputMode="adjustResize"`.

## 11. Dependencias

Combinación comprobada el 22 de diciembre de 2026 con el Android Studio y el SDK 37.0 de esta computadora: un proyecto mínimo compiló y sus pruebas unitarias pasaron. No se generó el APK ni se ejecutó en un celular. El 23 de diciembre se cambió a Java 17 y Retrofit 2.12.0 por exigencia del docente: el APK compila, `RedTest` pasa y la app consulta la API desde un celular con Android 14. Retrofit 2.12.0 pide OkHttp 3.14.9 y Gradle usa el 5.5.1 de esta tabla.

| Pieza | Versión | Uso |
|---|---|---|
| Gradle | 9.6.0 | Compilación (la que instala tu Android Studio) |
| Android Gradle Plugin | 9.5.3 | Ya incluye Kotlin: **no se agrega** el plugin `org.jetbrains.kotlin.android` |
| Plugin `org.jetbrains.kotlin.plugin.compose` | 2.2.10 | Compilador de Compose |
| `compileSdk` / `targetSdk` / `minSdk` | 37 / 36 / 26 | Android Studio puede proponer otro `targetSdk`: cámbialo a 36 |
| `sourceCompatibility` / `targetCompatibility` | 17 | Exigido por el docente. Kotlin usa la misma versión |
| `androidx.compose:compose-bom` | 2026.06.00 | Compose y Material 3 (1.4.0). **No uses 2026.12.00**: exige el SDK 37.1 |
| `androidx.activity:activity-compose` | 1.13.1 | Actividad con Compose |
| `androidx.lifecycle:lifecycle-runtime-compose` y `lifecycle-viewmodel-compose` | 2.11.1 | ViewModel y estados |
| `androidx.navigation:navigation-compose` | 2.10.2 | Navegación |
| `androidx.datastore:datastore-preferences` | 1.3.0 | Sesión y ajustes |
| `com.squareup.retrofit2:retrofit` y `converter-gson` | 2.12.0 | Cliente de la API. **No subas a 3.x**: el docente exige Retrofit 2 |
| `com.squareup.okhttp3:okhttp` y `logging-interceptor` | 5.5.1 | Interceptor y registro en Logcat |
| `io.coil-kt.coil3:coil-compose` y `coil-network-okhttp` | 3.3.0 | Sprites. **No subas a 3.5 o más**: están compilados con Kotlin 2.4 o posterior |
| `androidx.glance:glance-appwidget` y `glance-material3` | 1.2.0 | Solo para el widget opcional |
| `junit:junit` | 4.13.2 | Pruebas unitarias |
| `com.squareup.okhttp3:mockwebserver3` | 5.5.1 | Servidor simulado para las pruebas |

No se agregan otras dependencias sin anotarlas aquí con su motivo.

## 12. Estrategia de pruebas

- **Pruebas unitarias** (`.\gradlew.bat :app:testDebugUnitTest`), sin emulador, para lo que es fácil romper sin darse cuenta:

| Archivo | Qué comprueba |
|---|---|
| `RedTest` | El token viaja en las rutas protegidas; el 401 del login no cierra la sesión y los demás sí; una edición envía solo los cambios; un alta sin respuesta no se envía dos veces; se distingue no haber conectado de una conexión cortada; el HTML de la plataforma y la falta de conexión dan un mensaje claro |
| `JwtTest` | Token vigente, vencido y dañado |
| `SesionStoreTest` | La sesión sigue ahí al reabrir la app; una vencida se borra y avisa; un 401 atrasado no cierra la sesión nueva; un fallo del disco no cierra la app |
| `AjustesStoreTest` | El tema elegido sigue ahí al reabrir la app; sin elegir nada, o si el disco falla, sigue al sistema |
| `ValidacionesTest` | Cada regla de la tabla de validaciones de la spec |
| `FiltrosTest` | Búsqueda sin acentos ni mayúsculas, combinada con la categoría |

- **Casos manuales por RF** en `pruebas.md`, en un celular real y contra la API en la nube.
- **Pruebas del backend:** `npm test` en el repositorio del backend, antes de publicar cada versión.
- **Flujo principal** completo antes de cada entrega, con el guion de `docs/guion-demo-flujo-principal.md`.
