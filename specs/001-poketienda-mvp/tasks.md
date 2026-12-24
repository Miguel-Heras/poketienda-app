# Tasks 001 — PokéTienda: app Android de inventario

Tareas de `spec.md` y `plan.md`, en orden de trabajo. Si algo aquí contradice la spec, gana la spec.

**Fecha de entrega:** por definir. Anótala aquí y reparte las fases hacia atrás desde ella.

## Cómo leer este archivo

| Columna | Significado |
|---|---|
| **ID** | Clave de la tarea (T-xx). Va en el commit. |
| **Depende de** | Tareas que deben estar terminadas antes. `—` = se puede empezar ya. |
| **Hecho cuando** | Condición verificable para cerrarla. |
| **Estado** | ⬜ Pendiente · 🔄 En curso · ✅ Terminada |

**Definition of Done de cualquier tarea de código:**

1. Cumple los RF que indica y respeta la sección 10 del plan.
2. La app compila y `.\gradlew.bat :app:testDebugUnitTest` pasa.
3. Sus casos de `pruebas.md` pasan en un celular contra la API.
4. Logcat no muestra errores de la app en el flujo de la tarea.
5. Commit con `tipo(alcance): T-xx descripción` y Pull Request hacia `develop`.

---

## Fase 0 · Documentación y API en la nube

| ID | Tarea | RF | Depende de | Hecho cuando | Estado |
|---|---|---|---|---|---|
| T-00 | Documentos SDD: constitución, spec, plan, tareas, pruebas, guion y README | — | — | Los archivos `.md` existen y los revisaste. | 🔄 |
| T-01 | **Backend, D1 y D3:** variable `TRUST_PROXY` y campo `descripcion` | RF-24 | — | `npm test` pasa en el backend y el cambio está en `main` con su PR. 62 pruebas pasan; PR #7 y #8. | ✅ |
| T-02 | Decidir la duración del token, la descripción del producto y la nube | RF-16, RF-24 | T-00 | Escrito en *Decisiones sobre el backend*: 1 hora, campo opcional y Railway. | ✅ |
| T-03 | Crear la base MongoDB y publicar la API en Railway (`docs/despliegue-railway.md`) | — | T-01 | CP-NUBE-01 a CP-NUBE-03 pasan con la URL pública. El 24/12 pasaron CP-NUBE-01 y CP-NUBE-03. Falta CP-NUBE-02. | 🔄 |
| T-04 | Crear la cuenta `ADMIN` y una `VENDEDOR` en la base de la nube | — | T-03 | Las dos inician sesión desde Postman y cada una tiene su rol. El 24/12 las dos se usan desde la app, cada una con su rol. | ✅ |

## Fase 1 · Base del proyecto

Bloquea a todas las pantallas.

| ID | Tarea | RF | Depende de | Archivos | Hecho cuando | Estado |
|---|---|---|---|---|---|---|
| T-05 | Proyecto en Android Studio (Empty Activity, `com.poketienda.app`), repositorio y `.gitignore` | — | — | Raíz, `gradle/libs.versions.toml` | Abre en el celular con las versiones de la sección 11 del plan; `local.properties` y `*.jks` están ignorados. | ✅ |
| T-06 | `API_BASE_URL`, manifiesto y `local.properties.example` | RF-1 a RF-3 | T-05 | `app/build.gradle.kts`, `AndroidManifest.xml` | CP-RF01-01, CP-RF02-01 y CP-RF03-01 pasan. Pasó CP-RF02-01; los otros dos necesitan el backend local. | 🔄 |
| T-07 | Retrofit, DTO, interceptor y traducción de errores | RF-4, RF-5, RF-49 | T-06 | `data/red/` | `RedTest` pasa. Pasó el 23/12 (10 pruebas). PR #1. | ✅ |
| T-08 | `SesionStore` y lectura de `exp` | RF-16 a RF-18 | T-05 | `data/sesion/` | `JwtTest` pasa y la sesión sigue ahí al reabrir la app. Pasó el 23/12: `JwtTest` y `SesionStoreTest` (10 pruebas) y la sesión en un celular con Android 14. PR #2. | ✅ |
| T-09 | Vector Drawables e ícono de la app | RF-51 | T-05 | `res/drawable/` | Están todos los de `docs/recursos-graficos.md`. Pasó el 23/12 (24 vectores). PR #2. El 24/12 el ícono de la app cambió el rayo por una Pokébola. | ✅ |
| T-10 | Tema y componentes compartidos | RF-46, RF-47, RF-51, RF-52 | T-09 | `ui/tema/`, `ui/componentes/` | Cada componente tiene su `@Preview` en claro y oscuro. Pasó el 23/12, revisado también en un celular. PR #2. | ✅ |
| T-11 | Navegación, barra inferior y `ContenedorApp` | RF-17, RF-45, RF-50 | T-08, T-10 | `ui/navegacion/`, `MainActivity.kt`, `PokeTiendaApp.kt` | Se navega entre pantallas vacías y Atrás no regresa a una pantalla privada. Pasó el 23/12 en un celular, con pantallas y sesión temporales. PR #2. | ✅ |

## Fase 2 · Pantallas

| ID | Tarea | Historia | RF | Depende de | Hecho cuando | Estado |
|---|---|---|---|---|---|---|
| T-12 | Login con indicador del servidor | H1, H10 | RF-6 a RF-11 | T-07, T-11 | CP-RF06-01 a CP-RF11-01 pasan. El 23/12 pasaron CP-RF06-01, CP-RF08-01, CP-RF09-01 y CP-RF10-01 en un celular. PR #4. El 24/12 pasó CP-RF07-01. Falta CP-RF11-01. | 🔄 |
| T-13 | Registro con entrada automática | H2 | RF-12 a RF-15 | T-12 | CP-RF12-01 a CP-RF15-01 pasan. Pasaron el 23/12 en un celular. PR #4. | ✅ |
| T-14 | Perfil y cierre de sesión | H9 | RF-44, RF-45 | T-12 | CP-RF44-01 y CP-RF45-01 pasan. Pasaron el 23/12 en un celular. PR #5. | ✅ |
| T-15 | Sesión vencida: al abrir, al volver y con un 401 | H3 | RF-5, RF-18 | T-12 | CP-RF05-01 y CP-RF18-01 pasan. El 23/12 pasó CP-RF18-01 en un celular. PR #5. El 24/12 pasó CP-RF05-01 en un celular con la API real. | ✅ |
| T-16 | Categorías: lista y alta | H8 | RF-37, RF-38, RF-41 | T-12 | CP-RF37-01 a CP-RF38-02 y CP-RF41-01 pasan. Pasaron el 23/12 en un celular. PR #6. | ✅ |
| T-17 | Categorías: editar y eliminar según el rol | H8 | RF-39, RF-40, RF-42, RF-43 | T-16 | CP-RF39-01 a CP-RF40-02, CP-RF42-01 y CP-RF43-01 pasan. El 23/12 pasaron CP-RF39-01, CP-RF40-01 y CP-RF40-02 en un celular, y el 24/12, CP-RF42-01 y CP-RF43-01. PR #6. | ✅ |
| T-18 | Catálogo: lista, recarga y estado vacío | H4 | RF-19, RF-21 a RF-23 | T-12 | CP-RF19-01 y CP-RF21-01 a CP-RF23-01 pasan. Pasaron el 23/12 en un celular. PR #7. | ✅ |
| T-19 | Catálogo: búsqueda y chips | H4 | RF-20 | T-18, T-16 | `FiltrosTest` y CP-RF20-01 pasan. Pasaron el 23/12, CP-RF20-01 en un celular. PR #7. | ✅ |
| T-20 | Detalle con datos de PokéAPI | H5 | RF-24, RF-25, RF-27 | T-18 | CP-RF24-01, CP-RF25-01 y CP-RF27-01 pasan. Pasaron el 23/12 en un celular. PR #8. | ✅ |
| T-21 | Formulario: alta | H6 | RF-28 a RF-32, RF-34 a RF-36 | T-16, T-18 | `ValidacionesTest` y los casos de esos RF pasan. El 23/12 pasaron `ValidacionesTest` y, en un celular con la API real, CP-RF29-01, CP-RF30-01, CP-RF31-01, CP-RF32-01 y CP-RF34-01. PR #8. El 24/12 se amplió RF-36 a la conexión cortada (PR #9). También pasó CP-RF36-01. Faltan CP-RF35-01, que necesita una base sin categorías, y el paso 2 de CP-RF36-02 (cortar la conexión). | 🔄 |
| T-22 | Formulario: edición | H6 | RF-28, RF-29, RF-33 | T-20, T-21 | CP-RF28-01, CP-RF29-02 y CP-RF33-01 pasan. Pasaron el 24/12 en un celular con la API real, igual que CP-RF33-02. PR #9. | ✅ |
| T-23 | Eliminar producto con confirmación | H7 | RF-26, RF-42 | T-20 | CP-RF26-01 y CP-RF42-01 pasan. Pasaron el 24/12 en un celular con la API real. PR #9. | ✅ |

## Fase 3 · Integración y cierre

| ID | Tarea | RF | Depende de | Hecho cuando | Estado |
|---|---|---|---|---|---|
| T-24 | Revisar los cuatro estados en todas las pantallas, con y sin internet | RF-46 a RF-49 | Fase 2 | CP-RF46-01 a CP-RF49-01 pasan y ninguna pantalla se cierra. Pasaron en un celular con la API real; el último, CP-RF49-01, el 24/12. | ✅ |
| T-25 | Revisar textos largos, letra grande, tema oscuro y áreas táctiles | RF-51, RF-52 | Fase 2 | CP-RF51-01 y CP-RF52-01 pasan. Pasaron el 24/12 en un celular, y se revisaron todas las pantallas en tema oscuro. | ✅ |
| T-26 | Ejecutar todos los casos y llenar la matriz | Todos | T-24, T-25 | `pruebas.md` no tiene casos pendientes de RF-1 a RF-52. El 24/12 se llenó la matriz. Faltan CP-RF01-01, CP-RF03-01, CP-RF11-01, CP-RF35-01 y CP-RF36-02. | 🔄 |
| T-27 | Actualizar el README con lo que quedó y sus capturas | — | T-26 | Otra persona instala la app solo con el README. El README y sus capturas están listos desde el 24/12. Falta que otra persona lo siga. | 🔄 |
| T-28 | Ensayar la demo con el guion | — | T-26 | Flujo completo sin errores, con la API en la nube. | ⬜ |

## Fase 4 · Opcional (puntos extra)

Solo si T-26 está terminada. **Excepción:** T-31 va después de T-23.

| ID | Tarea | RF | Depende de | Hecho cuando | Estado |
|---|---|---|---|---|---|
| T-29 | Interruptor de tema en Perfil | RF-53 | T-14 | CP-RF53-01 pasa. Pasó el 24/12 en un celular con la API real, igual que `AjustesStoreTest`. PR #12. | ✅ |
| T-30 | Widget con Jetpack Glance | RF-54 | T-18 | CP-RF54-01 pasa. | ⬜ |
| T-31 | Ícono de cada categoría según su nombre | RF-55 | T-17, T-23 | CP-RF55-01 pasa. Pasó el 24/12 en un celular con la API real, igual que `IconosCategoriaTest`. PR #11. | ✅ |

---

## Ruta crítica

```
T-01 (D1, D3) ─► T-03 (Railway) ─► T-04 (cuentas) ──────────┐
                                                            ▼
T-05 (proyecto) ─► T-06 (URL) ─► T-07 (red) ───────────────► T-12 (login) ─► T-16 ─► T-21 ─► T-22 ─► T-26 ─► T-28
      ├─► T-08 (sesión) ─┐                                  ▲               └► T-18 ─► T-20 ─► T-23 ──┘
      └─► T-09 ─► T-10 ──┴─► T-11 (navegación) ─────────────┘
```

Si Railway se atrasa, se avanza con el backend local: pon la IP de tu computadora en `API_BASE_URL` (README, *Usar el backend local*).

## Trazabilidad RF → tarea

| RF | Tareas |
|---|---|
| RF-1 a RF-3 | T-06 |
| RF-4, RF-5 | T-07, T-15 |
| RF-6 a RF-11 | T-12 |
| RF-12 a RF-15 | T-13 |
| RF-16 a RF-18 | T-08, T-11, T-15 |
| RF-19, RF-21 a RF-23 | T-18 |
| RF-20 | T-19 |
| RF-24, RF-25, RF-27 | T-20 |
| RF-26 | T-23 |
| RF-28 a RF-36 | T-21, T-22 |
| RF-37, RF-38, RF-41 | T-16 |
| RF-39, RF-40, RF-43 | T-17 |
| RF-42 | T-17, T-23 |
| RF-44, RF-45 | T-14, T-11 |
| RF-46 a RF-49 | T-07, T-10, T-24 |
| RF-50 | T-11 |
| RF-51, RF-52 | T-09, T-10, T-25 |
| RF-53, RF-54, RF-55 | T-29, T-30, T-31 |
