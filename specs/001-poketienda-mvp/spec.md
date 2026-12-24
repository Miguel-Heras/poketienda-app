# Spec 001 — PokéTienda: app Android de inventario

**Versión 1.6** — 24 de diciembre de 2026. Cambio: el aviso de un alta dudosa también aparece si la conexión se corta, no solo si se agota el tiempo (RF-36).

**Versión 1.5** — 23 de diciembre de 2026. Cambio: se agrega un ícono por categoría como opcional (RF-55).

**Versión 1.4** — 23 de diciembre de 2026. Cambio: el docente exige Java 17 y Retrofit 2 (*Requisitos no funcionales*).

**Versión 1.3** — 23 de diciembre de 2026. Cambio: el indicador de carga es una Pokébola girando y no un `CircularProgressIndicator` (RF-46).

**Versión 1.2** — 23 de diciembre de 2026. Cambio: la API y su base de datos se publican en Railway, no en AWS (D9).

**Versión 1.1** — 22 de diciembre de 2026. Cambios: el producto tiene descripción (D3), el token se queda en 1 hora (D2) y la API se publica en AWS.

## Contexto y objetivo

### Contexto

Una tienda de productos Pokémon necesita controlar su inventario desde el celular: qué productos tiene, cuánto cuestan, cuántas piezas quedan y en qué pasillo están.

PokéTienda tiene dos partes:

- **Backend (ya existe):** API REST con Node.js, Express y MongoDB, protegida con JWT. Al crear un producto, completa sus datos con PokéAPI. Repositorio [`poketienda-api-sdd`](https://github.com/Miguel-Heras/poketienda-api-sdd).
- **Frontend (este proyecto):** aplicación Android nativa en Kotlin y Jetpack Compose que consume esa API publicada en Railway (`docs/despliegue-railway.md`).

### Objetivo SMART

| Criterio | Definición |
|---|---|
| **Específico** | Desarrollar una app Android para que el personal de la tienda inicie sesión, consulte, registre, edite y elimine productos y categorías. |
| **Medible** | (1) La app consume los 13 endpoints del backend; (2) cada RF obligatorio tiene al menos una prueba aprobada en `pruebas.md`; (3) el flujo principal se completa en un celular real sin cierres inesperados. |
| **Alcanzable** | El backend ya está implementado y sus 62 pruebas automáticas pasan. Faltan la app y publicar la API en Railway. |
| **Relevante** | Permite trabajar junto al estante, con validaciones y permisos por rol. |
| **Temporal** | Fecha de entrega: **por definir** (anótala aquí cuando la confirme el docente). |

## Usuarios / actores

| Actor | Qué puede hacer |
|---|---|
| **`VENDEDOR`** | Consultar todo, crear categorías, crear y editar productos. Toda cuenta nueva tiene este rol. |
| **`ADMIN`** | Todo lo anterior, más eliminar productos y editar o eliminar categorías. |
| **PokéAPI** | Servicio externo. Solo lo consulta el backend; la app nunca lo llama. |

El primer `ADMIN` se asigna en la base de datos (ver el README del backend). La app no tiene pantalla para cambiar roles.

## Historias de usuario

- **H1:** Como usuario quiero iniciar sesión con mi correo y contraseña para entrar de forma segura.
- **H2:** Como persona nueva quiero registrar una cuenta para empezar a usar la app.
- **H3:** Como usuario quiero que mi sesión se conserve al cerrar la app para no iniciar sesión cada vez.
- **H4:** Como usuario quiero ver y filtrar el catálogo de productos para encontrar uno rápido.
- **H5:** Como usuario quiero ver el detalle de un producto para conocer todos sus datos.
- **H6:** Como usuario quiero registrar y editar productos para mantener el inventario al día.
- **H7:** Como administrador quiero eliminar productos que ya no se venden.
- **H8:** Como usuario quiero gestionar las categorías para organizar los productos.
- **H9:** Como usuario quiero ver mis datos y cerrar sesión para proteger mi cuenta.
- **H10:** Como usuario quiero saber si hay conexión con el servidor para entender por qué algo falla.
- **H11 (opcional):** Como usuario quiero elegir el tema, tener un widget y reconocer cada categoría por su ícono para usar la app con más comodidad.

## Requisitos funcionales (criterios de aceptación en EARS)

Entre corchetes va la historia de la que sale cada requisito. EL SISTEMA es la app, salvo que se indique otra cosa.

### Conexión con el servidor

- **RF-1 [H10]:** EL SISTEMA toma la URL de la API de `API_BASE_URL`, definida en `local.properties` y expuesta como `BuildConfig.API_BASE_URL`. Ningún archivo de código contiene una URL de la API escrita a mano.
- **RF-2 [H10]:** SI `API_BASE_URL` falta, no empieza con `http://` o `https://`, no termina en `/`, o usa `localhost` o `127.0.0.1`, ENTONCES la compilación se detiene con un mensaje que explica cómo corregirla.
- **RF-3 [H10]:** EL SISTEMA declara en `AndroidManifest.xml` el permiso `INTERNET` y `android:usesCleartextTraffic="true"` dentro de `<application>`, para aceptar HTTP cuando el backend corre en la red local.
- **RF-4 [H3]:** EL SISTEMA agrega `Authorization: Bearer <token>` a cada petición con un interceptor de OkHttp, excepto en `/api/auth/*`.
- **RF-5 [H3]:** SI la API responde 401 en una ruta que no es `/api/auth/*`, ENTONCES EL SISTEMA borra la sesión y muestra el Login con el aviso "Tu sesión expiró. Inicia sesión de nuevo".
- **RF-6 [H10]:** CUANDO se abre el Login, EL SISTEMA consulta `GET /api/health` y muestra un indicador discreto: *Comprobando*, *Conectado* o *Sin conexión*. Al tocarlo, vuelve a comprobar.
- **RF-7 [H10]:** SI una carga tarda más de 5 segundos, ENTONCES EL SISTEMA agrega al indicador de carga el texto "El servidor está despertando. Espera un momento".

### Login y registro

- **RF-8 [H1]:** CUANDO el usuario envía credenciales correctas, EL SISTEMA guarda la sesión y abre Productos.
- **RF-9 [H1]:** SI el correo está vacío o mal escrito, o la contraseña está vacía, ENTONCES EL SISTEMA muestra el error bajo el campo y no envía la petición.
- **RF-10 [H1]:** SI el login responde 401, ENTONCES EL SISTEMA muestra el mensaje del backend ("Credenciales inválidas") en el Login y conserva el correo escrito. No aplica RF-5.
- **RF-11 [H1]:** SI el login responde 429, ENTONCES EL SISTEMA muestra el mensaje del backend ("Demasiados intentos fallidos. Intenta de nuevo en unos minutos").
- **RF-12 [H2]:** EL SISTEMA ofrece desde el Login una pantalla de registro con nombre, correo y contraseña, y permite mostrar u ocultar la contraseña.
- **RF-13 [H2]:** CUANDO el registro responde 201, EL SISTEMA inicia sesión con los mismos datos y abre Productos, porque el registro no devuelve token. SI ese inicio de sesión falla, muestra el Login con el correo ya escrito.
- **RF-14 [H2]:** SI el nombre está vacío, el correo no es válido o la contraseña tiene menos de 8 caracteres, ENTONCES EL SISTEMA muestra el error bajo el campo y no envía la petición.
- **RF-15 [H2]:** SI el correo ya existe, ENTONCES EL SISTEMA muestra "El email ya está registrado" y conserva los datos escritos.

### Sesión

- **RF-16 [H3]:** CUANDO el login es exitoso, EL SISTEMA guarda en DataStore el token y los datos del usuario (`id`, `nombre`, `email` y `rol`).
- **RF-17 [H3]:** CUANDO se abre la app con un token vigente, EL SISTEMA entra directo a Productos. Mientras lee DataStore muestra una pantalla de carga, no el Login.
- **RF-18 [H3]:** SI el `exp` del token ya pasó al abrir la app o al volver a ella desde segundo plano, ENTONCES EL SISTEMA borra la sesión y muestra el Login con el aviso de RF-5.

### Catálogo de productos

- **RF-19 [H4]:** EL SISTEMA muestra los productos en una `LazyColumn` de tarjetas (`Card`) con imagen, nombre, precio, stock y categoría.
- **RF-20 [H4]:** EL SISTEMA filtra la lista ya cargada con una barra de búsqueda (nombre o especie, sin distinguir mayúsculas ni acentos) y con chips de categoría. Ambos filtros se combinan.
- **RF-21 [H4]:** CUANDO el usuario desliza hacia abajo, EL SISTEMA recarga la lista y conserva los filtros. SI la recarga falla, mantiene la lista visible y avisa con un Snackbar.
- **RF-22 [H4]:** SI no hay productos, ENTONCES EL SISTEMA muestra "Aún no hay productos" con un botón para crear el primero. SI hay productos pero ninguno cumple los filtros, muestra "Sin resultados" con un botón para limpiar los filtros.
- **RF-23 [H6]:** EL SISTEMA muestra en el catálogo un `FloatingActionButton` que abre el formulario de alta.

### Detalle del producto

- **RF-24 [H5]:** CUANDO el usuario toca una tarjeta, EL SISTEMA consulta `GET /api/productos/obtenerUno/:id` y muestra imagen grande, nombre, descripción, precio, stock, categoría con su pasillo, ubicación y los datos de PokéAPI: especie, número de Pokédex y tipo en español. SI el producto no tiene descripción, ENTONCES omite esa parte en lugar de dejar un hueco.
- **RF-25 [H5, H6, H7]:** EL SISTEMA muestra en el detalle las acciones **Editar** y **Eliminar**, según el rol (RF-42).
- **RF-26 [H7]:** CUANDO el usuario toca Eliminar, EL SISTEMA pide confirmación en un `AlertDialog` que incluye el nombre del producto. Al confirmar, lo elimina, regresa al catálogo actualizado y muestra el mensaje del backend.
- **RF-27 [H5]:** SI la API responde 404, ENTONCES EL SISTEMA muestra "Producto no encontrado" con un botón para volver al catálogo.

### Formulario de producto

- **RF-28 [H6]:** EL SISTEMA usa una sola pantalla para crear y editar. Al editar, carga los datos con `GET /api/productos/obtenerUno/:id`.
- **RF-29 [H6]:** EL SISTEMA carga el selector de categoría desde `GET /api/categorias/obtenerVarios`. SI la categoría actual del producto no está en esa lista (está inactiva), ENTONCES la agrega al selector para poder conservarla.
- **RF-30 [H6]:** EL SISTEMA muestra teclado decimal en precio, numérico en stock y sin autocorrección en especie.
- **RF-31 [H6]:** SI un campo no cumple las reglas de *Validaciones de los formularios*, ENTONCES EL SISTEMA muestra el error bajo el campo y no envía la petición.
- **RF-32 [H6]:** CUANDO el alta responde 201, EL SISTEMA regresa al catálogo actualizado y muestra el mensaje del backend.
- **RF-33 [H6]:** CUANDO el usuario guarda una edición, EL SISTEMA envía solo los campos que cambiaron. MIENTRAS no haya cambios, el botón Guardar está deshabilitado. SI el usuario borra la descripción, envía `"descripcion": ""` para vaciarla.
- **RF-34 [H6]:** SI la API responde 400 o 503, ENTONCES EL SISTEMA muestra su mensaje en el formulario y conserva los datos escritos.
- **RF-35 [H6]:** SI no hay categorías, ENTONCES EL SISTEMA muestra "Primero crea una categoría" con un botón que lleva a Categorías.
- **RF-36 [H6]:** SI durante un alta se agota el tiempo de espera o se corta la conexión cuando la petición ya pudo haberse enviado, ENTONCES EL SISTEMA muestra "No sabemos si se guardó. Revisa la lista antes de intentarlo de nuevo" y no reintenta por su cuenta, porque el backend acepta productos repetidos. SI es seguro que nunca se conectó (por ejemplo, sin internet), ENTONCES muestra "No se pudo conectar al servidor".

### Categorías

- **RF-37 [H8]:** EL SISTEMA lista las categorías con nombre, descripción y código de pasillo, con deslizar para recargar y estado vacío con botón para crear la primera.
- **RF-38 [H8]:** CUANDO el usuario toca el botón flotante, EL SISTEMA abre un `ModalBottomSheet` con nombre, descripción y código de pasillo, los tres obligatorios.
- **RF-39 [H8]:** CUANDO un `ADMIN` toca Editar, EL SISTEMA abre la misma hoja con los datos de `GET /api/categorias/obtenerUno/:id` y envía solo los campos que cambiaron.
- **RF-40 [H8]:** CUANDO un `ADMIN` toca Eliminar, EL SISTEMA pide confirmación en un `AlertDialog`. SI la API responde 409, ENTONCES muestra "No se puede eliminar la categoría porque tiene productos asociados" y la categoría sigue en la lista.
- **RF-41 [H8]:** SI el nombre ya existe, ENTONCES EL SISTEMA muestra el mensaje del backend dentro de la hoja y conserva los datos escritos.

### Permisos por rol

- **RF-42 [H7, H8]:** MIENTRAS el rol sea `VENDEDOR`, EL SISTEMA no muestra Eliminar producto, Editar categoría ni Eliminar categoría.
- **RF-43 [Todas]:** SI la API responde 403, ENTONCES EL SISTEMA muestra su mensaje y agrega "Si cambiaron tu rol, vuelve a iniciar sesión". No cierra la sesión.

### Perfil

- **RF-44 [H9]:** EL SISTEMA muestra el nombre, el correo y el rol del usuario, con una línea que explica qué permite ese rol.
- **RF-45 [H9]:** CUANDO el usuario toca **Cerrar sesión**, EL SISTEMA borra la sesión de DataStore y abre el Login. El botón Atrás no regresa a las pantallas privadas.

### Comportamiento transversal

- **RF-46 [Todas]:** EL SISTEMA maneja cuatro estados en cada pantalla que consulta la API: **Cargando** (una Pokébola girando), **Éxito**, **Vacío** (ícono, mensaje y botón) y **Error** (mensaje y botón **Reintentar**). En detalle y formularios, el estado vacío no aplica.
- **RF-47 [Todas]:** MIENTRAS una petición de escritura está en curso, EL SISTEMA deshabilita su botón y muestra progreso, para evitar envíos duplicados.
- **RF-48 [Todas]:** CUANDO se crea, edita o elimina algo, EL SISTEMA lo confirma con un `Snackbar`.
- **RF-49 [Todas]:** EL SISTEMA muestra los errores según la tabla *Códigos de error*.
- **RF-50 [Todas]:** EL SISTEMA usa `Scaffold` con `TopAppBar` en cada pantalla, flecha atrás en las secundarias y `NavigationBar` con Productos, Categorías y Perfil en las tres principales.
- **RF-51 [Todas]:** EL SISTEMA usa Vector Drawables para íconos e ilustraciones, y Coil solo para los sprites. SI el producto no tiene sprite o no se puede descargar, ENTONCES muestra un vector de reemplazo.
- **RF-52 [Todas]:** EL SISTEMA da a los controles un área táctil de al menos 48 dp y una descripción (`contentDescription`) a cada ícono que funciona como botón.

### Opcionales (solo si lo obligatorio está terminado)

- **RF-53 [H11]:** EL SISTEMA ofrece en Perfil tres opciones de tema: del sistema (predeterminada), claro y oscuro. La elección se conserva al cerrar sesión.
- **RF-54 [H11]:** EL SISTEMA ofrece un widget hecho con Jetpack Glance que muestra el último conteo de productos y un acceso para agregar uno.
- **RF-55 [H11]:** EL SISTEMA muestra en cada tarjeta de Categorías un ícono vectorial según el nombre de la categoría (peluches, cartas, ropa…), sin distinguir mayúsculas ni acentos. SI el nombre no corresponde a ninguno de la tabla *Íconos por categoría* de `docs/recursos-graficos.md`, ENTONCES muestra uno general. Lo elige la app; el backend no cambia.

## Trazabilidad

| Historia | Requisitos | Endpoints | Pantalla |
|---|---|---|---|
| H1 Iniciar sesión | RF-8 a RF-11 | `POST /api/auth/login` | Login |
| H2 Registrarse | RF-12 a RF-15 | `POST /api/auth/register`, `POST /api/auth/login` | Registro |
| H3 Sesión persistente | RF-4, RF-5, RF-16 a RF-18 | Todos los protegidos | Todas |
| H4 Catálogo | RF-19 a RF-22 | `GET /api/productos/obtenerVarios`, `GET /api/categorias/obtenerVarios` | Productos |
| H5 Detalle | RF-24, RF-25, RF-27 | `GET /api/productos/obtenerUno/:id` | Detalle |
| H6 Crear y editar | RF-23, RF-25, RF-28 a RF-36 | `POST /api/productos/alta`, `PUT /api/productos/actualizar/:id` | Formulario |
| H7 Eliminar producto | RF-25, RF-26, RF-42 | `DELETE /api/productos/eliminar/:id` | Detalle |
| H8 Categorías | RF-37 a RF-42 | Los 5 de `/api/categorias` | Categorías |
| H9 Perfil | RF-44, RF-45 | Ninguno (datos de la sesión) | Perfil |
| H10 Conexión | RF-1 a RF-3, RF-6, RF-7 | `GET /api/health` | Login |
| H11 Opcional | RF-53 a RF-55 | Ninguno | Perfil, widget y Categorías |
| Todas | RF-43, RF-46 a RF-52 | Todos | Todas |

## Endpoints (13)

| # | Método | Ruta | Acceso | Éxito |
|---|---|---|---|---|
| 1 | GET | `/api/health` | Público | 200 `Salud` |
| 2 | POST | `/api/auth/register` | Público | 201 `{ exito, mensaje, usuario }` |
| 3 | POST | `/api/auth/login` | Público | 200 `{ exito, mensaje, usuario, token }` |
| 4 | GET | `/api/categorias/obtenerVarios` | Público | 200 `{ exito, categorias: Categoria[] }` |
| 5 | GET | `/api/categorias/obtenerUno/:id` | Público | 200 `{ exito, categoria }` |
| 6 | POST | `/api/categorias/alta` | Con sesión | 201 `{ exito, mensaje, categoria }` |
| 7 | PUT | `/api/categorias/actualizar/:id` | `ADMIN` | 200 `{ exito, mensaje, categoria }` |
| 8 | DELETE | `/api/categorias/eliminar/:id` | `ADMIN` | 200 `{ exito, mensaje }` |
| 9 | GET | `/api/productos/obtenerVarios` | Público | 200 `{ exito, productos: Producto[] }` |
| 10 | GET | `/api/productos/obtenerUno/:id` | Público | 200 `{ exito, producto }` |
| 11 | POST | `/api/productos/alta` | Con sesión | 201 `{ exito, mensaje, producto }` |
| 12 | PUT | `/api/productos/actualizar/:id` | Con sesión | 200 `{ exito, mensaje, producto }` |
| 13 | DELETE | `/api/productos/eliminar/:id` | `ADMIN` | 200 `{ exito, mensaje }` |

- Los `PUT` aceptan cuerpos parciales: solo cambian los campos enviados.
- No hay paginación ni filtros en el servidor. Los productos llegan del más nuevo al más antiguo; las categorías, por nombre y **solo las activas**.
- Las consultas `GET` son públicas: un token vencido no falla al listar, sino al guardar. Por eso existe RF-18.

## Contrato de datos

Comprobado con peticiones reales al backend el 22 de diciembre de 2026.

### Reglas generales

| Tema | Regla |
|---|---|
| Envoltura | Éxito: `exito: true` más el recurso con su nombre (`producto`, `categorias`…). Error: `{ "exito": false, "mensaje": "…" }`. **No hay códigos de error en texto**; se distinguen por el código HTTP y la ruta. |
| Identificadores | String de 24 caracteres hexadecimales en `_id`. Excepción: `Usuario` usa `id`. |
| Números | Se envían como números de JSON, no como texto. |
| Fechas | String ISO 8601 en UTC. |
| Campos extra | El backend ignora los campos que no conoce, sin avisar. La app ignora `__v`. |
| Nulos | La app trata como opcional todo campo recibido y define qué mostrar si falta. |

### `Usuario`

| Campo | Tipo | Notas |
|---|---|---|
| `id` | string | |
| `nombre` | string | |
| `email` | string | El backend lo guarda en minúsculas |
| `rol` | string | `"ADMIN"` o `"VENDEDOR"` |

El token es un JWT HS256 con `sub`, `email`, `rol`, `iat` y `exp` (en segundos). Dura **1 hora** y no se renueva.

### `Categoria`

| Campo | Tipo | Al crear | Notas |
|---|---|---|---|
| `_id` | string | — | |
| `nombre` | string | Requerido | Único, sin distinguir mayúsculas |
| `descripcion` | string | Requerido | |
| `codigoPasillo` | string | Requerido | Ejemplo: `"A1"` |
| `activo` | boolean | Opcional | `true` por defecto. La app no lo modifica (D5) |
| `createdAt`, `updatedAt` | string | — | |

### `Producto`

| Campo | Tipo | Al crear | Notas |
|---|---|---|---|
| `_id` | string | — | |
| `nombre` | string | Requerido | Se permiten nombres repetidos |
| `descripcion` | string | Opcional | No aparece en la respuesta si nunca se envió; puede llegar vacía (`""`) |
| `pokemonEspecie` | string | Requerido | Nombre en PokéAPI: letras sin acento, números y guiones |
| `categoriaId` | **objeto** `{ _id, nombre, codigoPasillo }` al recibir; **string** al enviar | Requerido | Debe existir y estar activa. Puede llegar `null` si la categoría se borró directo en la base |
| `ubicacion` | string | Requerido | Ejemplo: `"Estante 3"` |
| `precio` | number | Requerido | Mínimo 0.01 |
| `stock` | number (entero) | Requerido en la app | 0 o más |
| `datosExternos.pokedexId` | number | — | Lo llena el backend |
| `datosExternos.tipoPrincipal` | string | — | En inglés (`"electric"`); la app lo traduce |
| `datosExternos.spriteOficial` | string | — | URL HTTPS de un PNG. Puede faltar |
| `fechaCreacion` | string | — | |

### `Salud`

`{ status: "OK", servicio, dbEstado, dbTipo, timestamp }`. La app solo considera *Conectado* un 200 con `status: "OK"`; no usa `dbEstado` (D6).

### Validaciones de los formularios

La app valida antes de enviar porque algunos mensajes del backend llegan en inglés (D7).

| Campo | Regla | Mensaje |
|---|---|---|
| Correo | No vacío y con forma `texto@dominio.ext` | "Escribe un correo válido" |
| Contraseña (login) | No vacía | "Escribe tu contraseña" |
| Contraseña (registro) | 8 caracteres o más | "Usa al menos 8 caracteres" |
| Nombre, ubicación, pasillo y descripción **de la categoría** | No vacíos, sin contar espacios | "Este campo es obligatorio" |
| Descripción **del producto** | Opcional | — |
| Especie | Se pasa a minúsculas y sin espacios al inicio o al final; solo `a-z`, `0-9` y `-` | "Usa letras sin acento, números o guiones. Ejemplo: mr-mime" |
| Categoría | Una opción elegida | "Elige una categoría" |
| Precio | Número de 0.01 o más, con 2 decimales como máximo; acepta punto o coma decimal | "Escribe un precio mayor a 0" |
| Stock | Entero de 0 o más | "Escribe un número entero, 0 o más" |

El límite de 2 decimales lo pone la app; el backend no lo exige.

### Códigos de error

| Situación | Qué significa | Qué hace la app |
|---|---|---|
| 400 | Dato no válido o repetido | Muestra `mensaje` en el formulario |
| 401 en `/api/auth/login` | Credenciales incorrectas | Muestra `mensaje` en el Login (RF-10) |
| 401 en otra ruta | Token ausente, vencido o no válido, o cuenta eliminada | Cierra la sesión (RF-5) |
| 403 | El rol no lo permite | Muestra `mensaje` y sugiere volver a entrar (RF-43) |
| 404 | No existe | "No encontrado", con opción de volver |
| 409 | La categoría tiene productos | Muestra `mensaje` (RF-40) |
| 429 | Demasiados intentos de login | Muestra `mensaje` (RF-11) |
| 503 con `mensaje` | PokéAPI no responde | Muestra `mensaje` y conserva el formulario (RF-34) |
| 500 | Error interno | Muestra `mensaje` ("Error interno del servidor") |
| 502, 503 o 504 sin `mensaje` | Railway no pudo comunicarse con la API, o estaba dormida | "El servidor no está disponible. Intenta de nuevo en un momento" |
| Tiempo agotado | Sin respuesta en 40 segundos | "El servidor tardó demasiado en responder"; en un alta, RF-36 |
| Sin conexión | Sin internet, IP cambiada o backend apagado: la petición nunca salió | "No se pudo conectar al servidor" |
| Conexión cortada | Se perdió la conexión cuando la petición ya pudo haberse enviado | "No se pudo conectar al servidor"; en un alta, RF-36 |

## Requisitos no funcionales

- **Tecnología:** Kotlin, Jetpack Compose, Material 3, Retrofit, Gson, OkHttp, corrutinas, DataStore y Coil. Las versiones están en `plan.md`, sección 11.
- **Restricciones del docente (obligatorias):** Java 17, con `sourceCompatibility` y `targetCompatibility` en `VERSION_17`, y Retrofit 2.x. No se usa Retrofit 3.
- **Compatibilidad:** Android 8.0 (API 26) en adelante, solo en vertical y en teléfonos.
- **`targetSdk 36`:** desde el 37, Android 17 exige pedir el permiso `ACCESS_LOCAL_NETWORK` para conectarse a una IP local. Con el 36 no hace falta.
- **Idioma y formato:** español de México. Precios en pesos (`$299.90`).
- **Seguridad:** el token vive solo en DataStore, dentro del almacenamiento privado de la app, y queda fuera de las copias de seguridad (`android:allowBackup="false"`). No se escriben contraseñas ni tokens en Logcat. En la nube, la API se usa siempre por HTTPS.
- **Accesibilidad:** textos con contraste mínimo de 4.5:1 y tamaño de letra según el sistema.

## Casos límite

- API sin uso reciente: Railway puede dormirla. La primera petición tarda unos segundos más (RF-7) o responde 502 (RF-49); al reintentar, funciona.
- El token vence con el formulario abierto: al guardar llega un 401, se cierra la sesión y se pierde lo escrito. RF-18 lo hace menos probable.
- Llega tarde un 401 de una sesión anterior cuando ya hay otra iniciada: no debe cerrar la nueva.
- La hora del celular está mal: la app puede dar por vencido un token que todavía sirve.
- El rol cambia mientras hay sesión: el backend lo aplica de inmediato, pero la app muestra el rol anterior hasta volver a entrar (RF-43).
- Otra persona eliminó el producto que se está viendo o editando: 404 (RF-27).
- Producto con la categoría inactiva o borrada: se muestra sin fallar. Si no hay nombre, dice "Sin categoría".
- Producto creado antes de D3, sin descripción: el detalle omite esa parte (RF-24).
- Producto sin sprite, o sin internet para descargarlo: vector de reemplazo (RF-51).
- Pokémon que no existe en PokéAPI: "El Pokémon especificado no existe en la PokéAPI oficial".
- Girar el celular no aplica (solo vertical), pero al cambiar de app y volver, el formulario conserva sus datos.
- Doble toque en Guardar: una sola petición (RF-47).
- Nombres muy largos: se cortan con puntos suspensivos en la tarjeta y se leen completos en el detalle.

## Fuera de alcance

- Cambiar roles, editar el perfil, recuperar la contraseña o renovar el token.
- Activar o desactivar categorías (D5).
- Subir imágenes, modo sin conexión con base de datos local, notificaciones y ventas.
- Paginación o búsqueda en el servidor.
- Tabletas, orientación horizontal y publicación en Google Play.
- Cambios al backend distintos de los de *Decisiones sobre el backend*.

## Criterios de finalización

- La API responde en su URL pública HTTPS y la app la usa desde un celular con datos móviles.
- Todos los RF obligatorios (RF-1 a RF-52) tienen sus casos aprobados en `pruebas.md`.
- Flujo principal completo en un celular real: registro o login → crear categoría → crear producto → buscarlo → ver detalle → editar → intentar borrar la categoría (409) → eliminar producto → eliminar categoría → cerrar sesión.
- Ninguna pantalla se cierra al apagar el internet o el backend.

## Decisiones sobre el backend

Diferencias entre lo que pide la tarea y lo que hacía el backend, y qué se decidió el 22 de diciembre de 2026. D1 y D8 se ajustaron y D9 se agregó el 23, al cambiar AWS por Railway.

| # | Situación | Decisión | Estado |
|---|---|---|---|
| **D1** | En la nube, el límite de login contaba a todos los usuarios como una sola IP: 10 contraseñas incorrectas de una persona bloqueaban el login de todos durante 15 minutos. | Variable `TRUST_PROXY`. En Railway vale `2` (el motivo está en `docs/despliegue-railway.md`); en local no se define, porque permitiría falsificar la IP. | ✅ En el backend, con pruebas. Falta confirmarlo en Railway con CP-NUBE-02 |
| **D2** | La tarea pide no iniciar sesión cada vez que se abre la app, pero el token dura 1 hora. | **El token se queda en 1 hora.** Dentro de esa hora la app abre sin pedir login; después lo pide con un aviso (RF-18). | ✅ Sin cambios |
| **D3** | La tarea pide mostrar la descripción del producto y `Producto` no tenía ese campo. | Campo `descripcion` opcional, para que los productos ya creados sigan funcionando. | ✅ En el backend, con pruebas |
| **D4** | El backend solo guarda número, tipo principal e imagen de PokéAPI; no guarda estadísticas ni habilidades. | Se muestra lo que hay: la tarea pide "lo que devuelva tu backend". | ✅ Sin cambios |
| **D5** | Una categoría inactiva desaparece del listado y no hay ruta para encontrarla y reactivarla. | La app no ofrece desactivar categorías. | ✅ Sin cambios |
| **D6** | `dbEstado` se fija al arrancar y no cambia si MongoDB se cae después. | El indicador del Login solo confirma que la API responde. | ✅ Sin cambios |
| **D7** | Algunos mensajes de validación llegan en inglés (`Path "nombre" is required.`). | La validación previa de la app evita que aparezcan. | ✅ Sin cambios |
| **D8** | El límite de login se guarda en memoria. En Railway, la cuenta vuelve a cero cuando la API se reinicia, despierta o se publica otra versión. | Se acepta para el MVP: sigue frenando intentos repetidos, aunque el límite no es exacto. | ✅ Sin cambios |
| **D9** | La base de datos va en Railway, con 0.5 GB de disco. MongoDB no crea índices con menos de 500 MB libres, y sin ellos la API acepta categorías repetidas. | Se baja ese mínimo a 50 MB en MongoDB (`docs/despliegue-railway.md`, paso 2). El backend no cambia. | ⬜ Probado en local. Falta aplicarlo en Railway y confirmarlo con CP-NUBE-03 |

**Pendiente:** la fecha de entrega.
