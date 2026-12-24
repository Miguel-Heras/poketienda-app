# AGENTS.md — PokéTienda (app Android)

Instrucciones para cualquier agente de IA (Claude Code, Codex, Cursor, Copilot, Gemini en Android Studio) que trabaje en este repositorio. Léelas completas antes de empezar una tarea.

## Qué es el proyecto
PokéTienda es el sistema de inventario de una tienda de productos Pokémon. Este repositorio contiene la **app Android** que consume la API REST de PokéTienda (repositorio `poketienda-api-sdd`), publicada en Railway. Proyecto escolar de Aplicaciones Móviles, desarrollado con Spec-Driven Development (SDD).

Pantallas: Login, Registro, Productos, Detalle, Formulario de producto, Categorías y Perfil.

## Documentos que mandan (léelos antes de programar)
| Documento | Para qué |
|---|---|
| `docs/constitution.md` | Principios no negociables |
| `specs/001-poketienda-mvp/spec.md` | Requisitos RF-1 a RF-55 (EARS), contrato de datos y errores |
| `specs/001-poketienda-mvp/plan.md` | Arquitectura, carpetas, código base de red y versiones |
| `specs/001-poketienda-mvp/tasks.md` | Tareas T-xx con su condición "Hecho cuando" |
| `specs/001-poketienda-mvp/pruebas.md` | Casos de prueba por RF |
| `docs/despliegue-railway.md` | Cómo se publica la API |
| `docs/recursos-graficos.md` | Íconos e ilustraciones vectoriales |

Si lo que te piden no está en la spec, detente y avisa; no inventes requisitos. Lo ya decidido está en *Decisiones sobre el backend* de la spec.

## Stack
- **App:** Kotlin, Jetpack Compose, Material 3, Navigation, Retrofit, Gson, OkHttp, corrutinas, DataStore y Coil.
- **Backend (solo consumo):** Node.js, Express, MongoDB y JWT, en la URL de `API_BASE_URL`.
- **Entorno:** Windows y Android Studio. Paquete `com.poketienda.app`.

## Comandos
En PowerShell, desde la raíz:
```powershell
.\gradlew.bat :app:assembleDebug        # compilar el APK de depuración
.\gradlew.bat :app:installDebug         # instalar en el celular conectado
.\gradlew.bat :app:testDebugUnitTest    # pruebas unitarias, sin celular
.\gradlew.bat :app:lintDebug            # revisar el código
```
Si `JAVA_HOME` no está definida:
```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```
`local.properties` (nunca se sube) debe tener:
```properties
API_BASE_URL=https://TU-SERVICIO.up.railway.app/
```

## Estructura
La completa está en `plan.md`, sección 2:
```
app/src/main/java/com/poketienda/app/
├── data/red/           Retrofit, DTO, interceptor del token y traducción de errores
├── data/sesion/        DataStore y vigencia del JWT
├── data/repositorio/   Convierte DTO en modelos
├── modelo/             Usuario, Producto, Categoria
├── ui/componentes/     PantallaBase, Cargando, EstadoVacio, EstadoError, DialogoConfirmar…
├── ui/<pantalla>/      Una carpeta por pantalla: Pantalla + ViewModel
└── util/               Validaciones, formato y tipos en español
```

## Reglas de código
- Todo en español: textos, mensajes y nombres de dominio (`producto`, `categoria`, `sesion`).
- Pantalla → ViewModel → Repositorio → Api. Un Composable nunca llama a Retrofit ni a DataStore.
- Usa el único cliente de `data/red/ClienteApi.kt` y envuelve cada llamada con `llamarApi { }`.
- Los DTO llevan **todos** los campos opcionales; los nulos se resuelven en el repositorio.
- Cada pantalla con datos maneja `EstadoUi`: Cargando, Éxito, Vacío y Error con Reintentar.
- Los botones que envían datos se deshabilitan mientras esperan respuesta.
- Muestra el `mensaje` del backend; no escribas otro para el mismo error.
- Una edición envía solo los campos que cambiaron.
- Íconos con `painterResource(R.drawable.ic_…)`; Coil solo para sprites.
- Usa los colores y la tipografía de `MaterialTheme`, no valores sueltos.

## Trampas conocidas
- **401 en el login no es sesión vencida:** significa contraseña incorrecta. El interceptor lo distingue por la ruta.
- **Los `GET` son públicos:** un token vencido solo falla al guardar. Revisa `exp` al volver a la app.
- **`categoriaId` cambia de forma:** se envía como texto y se recibe como objeto, o `null`.
- **El backend ignora los campos que no conoce** y responde éxito. Si agregas uno, confirma que se guardó.
- **El registro no devuelve token:** hay que iniciar sesión después.
- **La primera petición puede tardar varios segundos o responder 502** si la API estaba dormida en Railway. No bajes `readTimeout` de 40 segundos: es el margen para que despierte y consulte PokéAPI.
- **Para borrar la descripción se envía `""`:** Gson omite los `null` y el backend no cambiaría nada.
- **Un alta sin respuesta no se reintenta sola:** crearía un producto repetido.

## Lo que NO debes hacer
- No modifiques el backend ni la duración del token (D2). Si hace falta un cambio, propónlo primero en la spec.
- No escribas la URL de la API en el código ni uses `localhost` o `127.0.0.1`.
- No subas `targetSdk` a 37 ni cambies versiones de la sección 11 del plan.
- No agregues dependencias que no estén en el plan.
- No registres contraseñas ni tokens en Logcat (`HttpLoggingInterceptor` se queda en `BASIC`).
- No subas `local.properties`, contraseñas, tokens ni archivos `.jks`.
- No pongas archivos `.md` dentro de `res/`: rompen la compilación.
- No trabajes ni hagas commits en `main` ni en `develop`.

## Git
- Ramas: `develop-miguel` → Pull Request → `develop` → Pull Request → `main`, igual que en el backend.
- Commits: `tipo(alcance): T-xx descripción`, en minúsculas y en presente.
  - Ej. `feat(login): T-12 agrega indicador del servidor`
  - Ej. `docs(spec): T-02 registra la decisión sobre D3`
- Tipos: `feat`, `fix`, `style`, `refactor`, `docs`, `test`, `chore`.
- Un commit = un cambio lógico.

## Verificación obligatoria al terminar una tarea
Antes de darla por terminada, confirma y reporta:
1. Cumple los RF que indica la tarea (cítalos).
2. La app compila y las pruebas unitarias pasan.
3. Funciona contra la API real. Si no pudiste probarla en un celular, dilo.
4. Probaste los casos de error de esos RF (400, 401, 403, 404, 409 y sin internet, según aplique).
5. Logcat no muestra errores de la app.
6. Actualizaste el estado en `tasks.md` y `pruebas.md`. No marques como aprobado un caso que no ejecutaste.
