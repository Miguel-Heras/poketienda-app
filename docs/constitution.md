# Constitución — PokéTienda (app Android)

Principios no negociables del proyecto. Todo documento, tarea y línea de código los respeta. Si una decisión choca con alguno, gana la constitución. Para cambiar un principio, se hace en un commit propio que explique el motivo.

## 1. Primero la especificación, después el código
Nada se programa sin un requisito en `specs/001-poketienda-mvp/spec.md`. Cada pantalla, botón o validación sale de un RF (RF-1 a RF-55). Si falta un requisito o algo es ambiguo, primero se actualiza la spec y luego se programa.

## 2. Trazabilidad completa
Todo cambio se puede seguir de punta a punta: **RF → historia (H1–H11) → tarea (T-xx) → commit y Pull Request → prueba (CP-RFxx)**. Ningún commit va sin su tarea y ninguna tarea se cierra sin su prueba.

## 3. El backend es la fuente de verdad
La app solo consume la API: no inventa datos ni llama a PokéAPI directamente. Valida los campos para ayudar al usuario, pero quien decide es el servidor, y su `mensaje` es el que se muestra. El backend no se modifica desde este proyecto; las únicas excepciones son las que se aprueben en *Decisiones sobre el backend* de la spec, cada una en su propia tarea.

## 4. Seguridad por defecto
- El JWT viaja solo en la cabecera `Authorization`, agregada por el interceptor.
- Un 401 fuera del login cierra la sesión.
- El token se guarda en DataStore y nunca se escribe en Logcat, igual que las contraseñas.
- En la nube, solo HTTPS. HTTP se permite únicamente contra el backend local.
- `local.properties`, contraseñas y llaves de firma (`.jks`) jamás se suben al repositorio.
- Ocultar un botón por rol es comodidad, no seguridad: el permiso real lo aplica el backend.

## 5. Una app de celular, no una web en pequeño
- Todo en Kotlin, Jetpack Compose y Material 3, dentro de contenedores claros: `Scaffold`, `Column`, `Row`, `Box` y `LazyColumn`.
- Navegación nativa: `TopAppBar`, `NavigationBar`, botón Atrás del sistema, deslizar para recargar y Snackbar.
- Nada de tablas horizontales, columnas apretadas ni formularios interminables.
- Íconos e ilustraciones como Vector Drawables; de la red solo se cargan los sprites.

## 6. Ninguna pantalla se queda en blanco ni se cierra
Toda pantalla conectada a la API maneja **Cargando, Éxito, Vacío y Error**. Un error de red es un caso normal, no una excepción sin atrapar.

## 7. Simple, consistente y en español
- Interfaz, mensajes y nombres de dominio en español (`producto`, `categoria`, `sesion`).
- Un solo cliente de Retrofit, una sola función para traducir errores y componentes compartidos antes que estilos sueltos.
- Código claro antes que ingenioso, funciones pequeñas y ninguna librería fuera del plan.

## 8. Hecho significa probado en un celular
Una tarea está terminada cuando cumple sus RF, la app funciona contra la API en la nube, sus casos de `pruebas.md` pasaron y Logcat no muestra errores de la app. El emulador sirve para avanzar; la prueba final se hace en un celular real.
