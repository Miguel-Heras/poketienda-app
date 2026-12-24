# PokéTienda — App Android

App Android para administrar el inventario de una tienda de productos Pokémon. Consume la API REST de [`poketienda-api-sdd`](https://github.com/Miguel-Heras/poketienda-api-sdd), publicada en Railway.

> **Estado (24 de diciembre de 2026):** la app está terminada, salvo el widget opcional, y funciona en un celular con la API en Railway. Quedan casos de prueba por ejecutar; están en [`pruebas.md`](specs/001-poketienda-mvp/pruebas.md), y el avance, en [`tasks.md`](specs/001-poketienda-mvp/tasks.md).

Con la app, el personal de la tienda puede:

- registrarse, iniciar sesión y conservarla al cerrar la app;
- consultar, buscar y filtrar **productos**;
- crear y editar productos, con imagen, número y tipo obtenidos de PokéAPI;
- organizar los productos por **categorías**, cada una con su ícono;
- editar y eliminar categorías, y eliminar productos, si su cuenta es `ADMIN`;
- elegir el tema claro, el oscuro o el del sistema.

## Capturas

| Login | Productos | Detalle | Formulario |
|:---:|:---:|:---:|:---:|
| <img src="docs/capturas/login.png" width="180" alt="Login con el servidor conectado"> | <img src="docs/capturas/productos.png" width="180" alt="Lista de productos con búsqueda y filtros"> | <img src="docs/capturas/detalle.png" width="180" alt="Detalle del Peluche de Pikachu"> | <img src="docs/capturas/formulario.png" width="180" alt="Formulario para editar un producto"> |

| Categorías | Perfil | Tema oscuro |
|:---:|:---:|:---:|
| <img src="docs/capturas/categorias.png" width="180" alt="Lista de categorías con su ícono"> | <img src="docs/capturas/perfil.png" width="180" alt="Perfil con el rol y la elección de tema"> | <img src="docs/capturas/productos-oscuro.png" width="180" alt="Lista de productos en tema oscuro"> |

Son de un celular con una cuenta `ADMIN`. En Perfil se cubrieron el nombre y el correo.

## Tecnologías

Kotlin, Jetpack Compose, Material 3, Navigation, Retrofit, OkHttp, Gson, DataStore y Coil. Las versiones exactas están en el [plan, sección 11](specs/001-poketienda-mvp/plan.md#11-dependencias).

## Requisitos

- Android Studio con el SDK de Android 37. Debe ser compatible con el plugin de Android 9.5.3; si es más antiguo, avisa al abrir el proyecto y hay que actualizarlo.
- Git e internet: la primera vez se descargan Gradle y las dependencias.
- Un celular con Android 8.0 o superior y la depuración USB activada. El emulador también sirve, pero consume mucha memoria: con 8 GB de RAM o menos conviene el celular.
- La URL pública de la API, o el backend corriendo en tu computadora.
- Una cuenta. Se crea desde la app y queda como `VENDEDOR`; el rol `ADMIN` se asigna en la base de datos.

## Instalación

1. Clona el repositorio:

   ```powershell
   git clone https://github.com/Miguel-Heras/poketienda-app.git
   ```

2. Abre la carpeta `poketienda-app` en Android Studio. La primera sincronización se detiene con el mensaje "Define API_BASE_URL en local.properties": es normal, falta el paso siguiente.
3. Agrega la URL de la API a `local.properties`, el archivo de la raíz que Android Studio crea con la ruta del SDK. **No borres la línea `sdk.dir`:**

   ```properties
   API_BASE_URL=https://TU-SERVICIO.up.railway.app/
   ```

4. Elige **File → Sync Project with Gradle Files** y espera a que termine.
5. Conecta el celular con la depuración USB activada, acepta el permiso que aparece en su pantalla y pulsa **Run ▶**.
6. En el Login, espera a que diga *Conectado*. Toca **Crear una cuenta** o entra con la tuya.

La URL debe terminar en `/` y no lleva `/api`. Si falta o usa `localhost`, la compilación se detiene y explica el motivo. `local.properties` no se sube al repositorio; la plantilla es `local.properties.example`.

## Publicar la API en Railway

La API y su base de datos MongoDB se publican en **Railway**, con una URL HTTPS. Los pasos completos están en [`docs/despliegue-railway.md`](docs/despliegue-railway.md).

El plan gratuito incluye **5 USD de uso al mes** y no pide tarjeta. La API y la base gastan de ahí; si se acaban, las dos se detienen hasta el siguiente ciclo, así que revisa el consumo antes de la entrega.

## Usar el backend local

Sirve para desarrollar sin Railway. La app se entrega con la API en Railway, y esta forma de conectarla **todavía no se ha probado** (CP-RF03-01):

| Dónde corre la app | `API_BASE_URL` |
|---|---|
| Celular en la misma Wi-Fi | `http://IP-DE-TU-COMPUTADORA:8080/` |
| Emulador | `http://10.0.2.2:8080/` |

1. Obtén la IP con `ipconfig` (*Dirección IPv4* del adaptador Wi-Fi).
2. Arranca el backend con `npm run dev`.
3. Abre `http://TU-IP:8080/api/health` en el navegador del celular. Si no carga, permite Node.js en el Firewall de Windows para redes privadas.

## Comandos

En PowerShell, desde la raíz. Si dice que falta `JAVA_HOME`, usa el Java de Android Studio:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

| Comando | Qué hace |
|---|---|
| `.\gradlew.bat :app:installDebug` | Compila e instala en el celular conectado |
| `.\gradlew.bat :app:testDebugUnitTest` | Ejecuta las pruebas unitarias |
| `.\gradlew.bat :app:lintDebug` | Revisa el código |
| `.\gradlew.bat :app:assembleDebug` | Genera el APK en `app/build/outputs/apk/debug/` |

## Pantallas

| Pantalla | Qué hace |
|---|---|
| Login y Registro | Entrada, alta de cuenta e indicador de conexión con el servidor |
| Productos | Lista con búsqueda, filtro por categoría y recarga al deslizar |
| Detalle | Todos los datos del producto y de PokéAPI; editar y eliminar |
| Formulario | Alta y edición de productos |
| Categorías | Lista, alta, edición y eliminación |
| Perfil | Datos de la cuenta, elección de tema y cierre de sesión |

### Permisos

| Acción | `VENDEDOR` | `ADMIN` |
|---|:---:|:---:|
| Consultar productos y categorías | ✅ | ✅ |
| Crear categorías y productos, editar productos | ✅ | ✅ |
| Eliminar productos | ❌ | ✅ |
| Editar y eliminar categorías | ❌ | ✅ |

## Problemas frecuentes

| Síntoma | Causa probable |
|---|---|
| "No se pudo conectar al servidor" | Sin internet o, con backend local, la IP cambió, está apagado o lo bloquea el Firewall |
| La primera carga tarda unos segundos | La API llevaba un rato sin uso y Railway la está despertando |
| Pide iniciar sesión de nuevo | El token dura 1 hora |
| "El servidor no está disponible" | La API estaba dormida o no arrancó. Reintenta; si sigue igual, revisa los registros en Railway |
| "Demasiados intentos fallidos" a alguien que no falló | Revisa `TRUST_PROXY` en Railway (CP-NUBE-02) |
| No aparece el botón Eliminar | La cuenta es `VENDEDOR`. Si ya la cambiaste a `ADMIN`, cierra sesión y vuelve a entrar |
| La compilación se detiene por `API_BASE_URL` | Falta en `local.properties`, no termina en `/` o usa `localhost` |
| `requires libraries … to compile against version 37.1` | Se subió la versión de Compose; vuelve a la del plan |

## Documentación

| Archivo | Contenido |
|---|---|
| [`docs/constitution.md`](docs/constitution.md) | Principios del proyecto |
| [`specs/001-poketienda-mvp/spec.md`](specs/001-poketienda-mvp/spec.md) | Requisitos, contrato de datos y decisiones sobre el backend |
| [`specs/001-poketienda-mvp/plan.md`](specs/001-poketienda-mvp/plan.md) | Arquitectura, código base y versiones |
| [`specs/001-poketienda-mvp/tasks.md`](specs/001-poketienda-mvp/tasks.md) | Tareas y avance |
| [`specs/001-poketienda-mvp/pruebas.md`](specs/001-poketienda-mvp/pruebas.md) | Casos de prueba |
| [`docs/despliegue-railway.md`](docs/despliegue-railway.md) | Cómo publicar la API |
| [`docs/recursos-graficos.md`](docs/recursos-graficos.md) | Íconos e ilustraciones |
| [`docs/capturas/`](docs/capturas) | Capturas de este README |
| [`docs/guion-demo-flujo-principal.md`](docs/guion-demo-flujo-principal.md) | Guion de la presentación |
| [`AGENTS.md`](AGENTS.md) | Instrucciones para agentes de IA |

## Flujo de trabajo

`develop-miguel` → pull request → `develop` → pull request → `main`

Commits con el formato `tipo(alcance): T-xx descripción`, por ejemplo `feat(login): T-12 agrega indicador del servidor`.
