# PokéTienda — App Android

App Android para administrar el inventario de una tienda de productos Pokémon. Consume la API REST de [`poketienda-api-sdd`](https://github.com/Miguel-Heras/poketienda-api-sdd), publicada en Railway.

> **Estado:** en documentación. La app todavía no está programada; el avance está en [`tasks.md`](specs/001-poketienda-mvp/tasks.md).

Con la app, el personal de la tienda puede:

- registrarse, iniciar sesión y conservarla al cerrar la app;
- consultar, buscar y filtrar **productos**;
- crear y editar productos, con imagen, número y tipo obtenidos de PokéAPI;
- organizar los productos por **categorías**;
- eliminar productos y categorías, si su cuenta es `ADMIN`.

## Tecnologías

Kotlin, Jetpack Compose, Material 3, Navigation, Retrofit, OkHttp, Gson, DataStore y Coil. Las versiones exactas están en el [plan, sección 11](specs/001-poketienda-mvp/plan.md#11-dependencias).

## Requisitos

- Android Studio con el SDK de Android 37.
- Un celular con Android 8.0 o superior y la depuración USB activada. El emulador también sirve, pero consume mucha memoria: con 8 GB de RAM o menos conviene el celular.
- La URL pública de la API, o el backend corriendo en tu computadora.
- Una cuenta. Se crea desde la app; el rol `ADMIN` se asigna en la base de datos.

## Instalación

1. Abre la carpeta del proyecto en Android Studio.
2. Agrega la URL de la API a `local.properties`, el archivo de la raíz que Android Studio crea con la ruta del SDK. **No borres la línea `sdk.dir`:**

   ```properties
   API_BASE_URL=https://TU-SERVICIO.up.railway.app/
   ```

3. Pulsa **Sync Now**, conecta el celular y pulsa **Run ▶**.

La URL debe terminar en `/` y no lleva `/api`. Si falta o usa `localhost`, la compilación se detiene y explica el motivo. `local.properties` no se sube al repositorio; la plantilla es `local.properties.example`.

### Crear el proyecto por primera vez (T-05)

Esta carpeta ya tiene los documentos, así que crea el proyecto aparte y júntalos:

1. En Android Studio: **New Project → Empty Activity**, nombre `PokeTienda`, paquete `com.poketienda.app`, Minimum SDK **API 26**, en una carpeta **vacía** fuera de esta.
2. Cierra el proyecto y copia todo su contenido a esta carpeta, sin reemplazar los `.md`.
3. Abre esta carpeta en Android Studio, ajusta las versiones según el plan y cambia `targetSdk` a **36**.
4. Revisa que `.gitignore` incluya `local.properties` y `*.jks` antes del primer commit.

## Publicar la API en Railway

La API y su base de datos MongoDB se publican en **Railway**, con una URL HTTPS. Los pasos completos están en [`docs/despliegue-railway.md`](docs/despliegue-railway.md).

El plan gratuito incluye **5 USD de uso al mes** y no pide tarjeta. La API y la base gastan de ahí; si se acaban, las dos se detienen hasta el siguiente ciclo, así que revisa el consumo antes de la entrega.

## Usar el backend local

Útil mientras Railway no está listo:

| Dónde corre la app | `API_BASE_URL` |
|---|---|
| Celular en la misma Wi-Fi | `http://IP-DE-TU-COMPUTADORA:8080/` |
| Emulador | `http://10.0.2.2:8080/` |

1. Obtén la IP con `ipconfig` (*Dirección IPv4* del adaptador Wi-Fi).
2. Arranca el backend con `npm run dev`.
3. Abre `http://TU-IP:8080/api/health` en el navegador del celular. Si no carga, permite Node.js en el Firewall de Windows para redes privadas.

## Comandos

En PowerShell, desde la raíz:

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
| Perfil | Datos de la cuenta y cierre de sesión |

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
| [`docs/guion-demo-flujo-principal.md`](docs/guion-demo-flujo-principal.md) | Guion de la presentación |
| [`AGENTS.md`](AGENTS.md) | Instrucciones para agentes de IA |

## Flujo de trabajo

`develop-miguel` → pull request → `develop` → pull request → `main`

Commits con el formato `tipo(alcance): T-xx descripción`, por ejemplo `feat(login): T-12 agrega indicador del servidor`.
