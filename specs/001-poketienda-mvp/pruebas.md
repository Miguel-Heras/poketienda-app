# Casos de prueba 001 — PokéTienda: app Android de inventario

Casos manuales de `spec.md`. Se ejecutan en un celular real contra la API en la nube. Todos empiezan en ⬜ y se marcan solo al ejecutarlos.

## Cómo usar este archivo

- **Identificador:** `CP-RF<número>-<consecutivo>`. Si un caso cubre varios RF, se nombra con el principal.
- **Estado:** ⬜ Pendiente · ✅ Pasó · ❌ Falló. Al ejecutarlo, agrega la fecha: `✅ 05/01`.
- **El resultado esperado sale de la spec**, no de lo que hace la app. Si no coinciden, el caso falla y se anota en *Defectos*.
- **Evidencia:** guarda la captura en `docs/evidencias/` con el nombre del caso, por ejemplo `CP-RF08-01.png`. Que no se vean contraseñas.

## Preparación

| Dato | Valor |
|---|---|
| Cuentas | Una `ADMIN` y una `VENDEDOR`. Las contraseñas se guardan fuera del repositorio |
| Categoría de prueba | `Peluches` · "Peluches oficiales" · `A1` |
| Producto de prueba | `Peluche de Pikachu` · "Peluche oficial de 30 cm" · `pikachu` · Peluches · `Estante 3` · `299.90` · `15` |
| Logcat | Abierto en Android Studio, filtrado con `package:mine level:error` |
| Simular falta de red | Modo avión |
| Simular token vencido | Esperar 1 hora, o adelantar 2 horas el reloj del celular **solo** para CP-RF18-01 |
| Simular 401 | Con la sesión abierta, borrar esa cuenta (que sea desechable) en la base de datos |

---

## 1. API en la nube

| Caso | Pasos | Resultado esperado | Estado |
|---|---|---|---|
| CP-NUBE-01 | Con datos móviles, abrir `https://TU-URL/api/health` en el navegador del celular. | 200 con `"status":"OK"` y `"dbEstado":"conectado"`. En Railway, `"dbTipo":"Local"` es normal. | ✅ 24/12 |
| CP-NUBE-02 | 1. Desde la computadora por Wi-Fi, enviar 10 logins con contraseña incorrecta. 2. Desde el celular con datos móviles, iniciar sesión con datos correctos. 3. Desde la computadora, repetir el login con la cabecera `X-Forwarded-For: 203.0.113.7`. | La computadora recibe 429 en el intento 11 y también en el paso 3. El celular entra sin problema. Si algo no coincide, revisa `TRUST_PROXY` en `docs/despliegue-railway.md`. | ⬜ |
| CP-NUBE-03 | Con sesión iniciada en Postman, crear la categoría `Prueba` y después `prueba`. Al terminar, borrar la que se creó con una cuenta `ADMIN`. | La primera responde 201 y la segunda, 400. Si las dos se crean, falta el paso 2 de `docs/despliegue-railway.md`. | ✅ 24/12, desde la app y con `Varios` y `varios` |

## 2. Conexión y seguridad (RF-1 a RF-7)

| Caso | Tipo | Pasos | Resultado esperado | Estado |
|---|---|---|---|---|
| CP-RF01-01 | Correcto | 1. Cambiar `API_BASE_URL` en `local.properties`. 2. Compilar. 3. Buscar `http` en `app/src/main/java`. | La app usa la URL nueva y no hay ninguna URL de la API en el código. | ⬜ Comprobado: la URL sale de `local.properties`, la app se conecta con ella a Railway y no hay ninguna URL en el código (24/12). Falta cambiarla, compilar y ver que la app usa la nueva; necesita el backend local. La app se entrega con la API en Railway. |
| CP-RF02-01 | Error | Compilar tres veces: sin `API_BASE_URL`, sin `/` final y con `http://localhost:8080/`. | Las tres se detienen con un mensaje que dice cómo corregirlo. | ✅ 23/12 |
| CP-RF03-01 | Correcto | Poner la IP local de la computadora (`http://192.168.x.x:8080/`) y abrir la app en la misma Wi-Fi. | El Login muestra *Conectado*. | ⬜ Comprobado: el manifiesto tiene `INTERNET` y `usesCleartextTraffic="true"`, y el Login muestra *Conectado* con Railway, por HTTPS. Falta probarlo por HTTP con la IP de la computadora; necesita el backend local. La app se entrega con la API en Railway. |
| CP-RF04-01 | Correcto | Ejecutar `RedTest`. | El token va en las rutas protegidas y no va en `/api/auth/*`. | ✅ 23/12 |
| CP-RF05-01 | Error | Con sesión abierta, simular un 401 y guardar un producto. | Vuelve al Login con "Tu sesión expiró. Inicia sesión de nuevo". Atrás no regresa al formulario. | ✅ 24/12, con una cuenta desechable que se borró de la base |
| CP-RF06-01 | Correcto | Abrir el Login con internet, apagar el Wi-Fi, activar el modo avión y tocar el indicador. | Pasa de *Comprobando* a *Conectado* y luego a *Sin conexión*. | ✅ 23/12 |
| CP-RF07-01 | Límite | Agregar temporalmente `delay(8_000)` al listar en `ProductoRepositorio` y abrir Productos. | A los 5 segundos aparece "El servidor está despertando…". Al final carga la lista. | ✅ 24/12 |

## 3. Login, registro y sesión (RF-8 a RF-18)

| Caso | Tipo | Pasos | Resultado esperado | Estado |
|---|---|---|---|---|
| CP-RF08-01 | Correcto | Iniciar sesión con datos correctos. | Abre Productos. | ✅ 23/12 |
| CP-RF09-01 | Error | Enviar vacío y luego con el correo `abc`. | Error bajo cada campo. No sale ninguna petición en Logcat. | ✅ 23/12 |
| CP-RF10-01 | Error | Correo existente con contraseña incorrecta. | "Credenciales inválidas" en el Login. El correo sigue escrito y no aparece el aviso de sesión vencida. | ✅ 23/12 |
| CP-RF11-01 | Error | Fallar la contraseña 11 veces. | "Demasiados intentos fallidos. Intenta de nuevo en unos minutos". | ⬜ |
| CP-RF12-01 | Correcto | Abrir Registro, escribir la contraseña y tocar el ojo. | La contraseña se muestra y se oculta. | ✅ 23/12 |
| CP-RF13-01 | Correcto | Registrar una cuenta nueva. | Entra directo a Productos. En Perfil aparece como Vendedor. | ✅ 23/12 |
| CP-RF14-01 | Error | Registrar con nombre de solo espacios, correo `abc` y contraseña de 7 caracteres. | Un error bajo cada campo. No se envía nada. | ✅ 23/12 |
| CP-RF15-01 | Error | Registrar un correo existente, escrito en mayúsculas. | "El email ya está registrado". Los datos siguen escritos. | ✅ 23/12 |
| CP-RF16-01 | Correcto | Iniciar sesión, cerrar la app desde recientes y abrirla. | Entra directo a Productos y Perfil conserva los datos. | ✅ 23/12 |
| CP-RF17-01 | Correcto | Repetir CP-RF16-01 mirando el arranque. | Se ve la pantalla de carga; el Login no aparece ni un instante. | ✅ 23/12 |
| CP-RF18-01 | Límite | Con sesión abierta, mandar la app a segundo plano, simular token vencido y volver. | Muestra el Login con el aviso de sesión vencida. | ✅ 23/12 |

## 4. Catálogo (RF-19 a RF-23)

| Caso | Tipo | Pasos | Resultado esperado | Estado |
|---|---|---|---|---|
| CP-RF19-01 | Correcto | Abrir Productos con 3 o más productos. | Tarjetas con imagen, nombre, precio (`$299.90`), stock y categoría. El más nuevo va primero. | ✅ 23/12 |
| CP-RF20-01 | Correcto | Buscar `PIKA`, luego elegir otra categoría y después "Todas". | Filtra sin importar mayúsculas ni acentos y combina búsqueda con categoría. | ✅ 23/12 |
| CP-RF21-01 | Correcto | Con un filtro activo, crear un producto desde Postman y deslizar hacia abajo. | La lista se actualiza y el filtro sigue activo. | ✅ 23/12 |
| CP-RF21-02 | Error | Con la lista cargada, activar el modo avión y deslizar hacia abajo. | La lista sigue visible y un Snackbar dice "No se pudo conectar al servidor". | ✅ 23/12 |
| CP-RF22-01 | Límite | Abrir Productos sin ningún producto en la base. | "Aún no hay productos" con botón que abre el formulario. | ✅ 23/12 |
| CP-RF22-02 | Límite | Buscar `zzzz`. | "Sin resultados" con botón para limpiar los filtros. | ✅ 23/12 |
| CP-RF23-01 | Correcto | Tocar el botón flotante. | Abre el formulario vacío. | ✅ 23/12 |

## 5. Detalle y eliminación (RF-24 a RF-27)

| Caso | Tipo | Pasos | Resultado esperado | Estado |
|---|---|---|---|---|
| CP-RF24-01 | Correcto | Tocar "Peluche de Pikachu". | Imagen grande, "Peluche oficial de 30 cm", `$299.90`, stock 15, Peluches, pasillo A1, Estante 3, pikachu, n.º 25 y tipo Eléctrico. | ✅ 23/12 |
| CP-RF24-02 | Límite | Crear un producto sin descripción y abrir su detalle. | No aparece un hueco ni la palabra "null". | ✅ 23/12 |
| CP-RF25-01 | Correcto | Abrir el mismo detalle como `ADMIN` y como `VENDEDOR`. | `ADMIN`: Editar y Eliminar. `VENDEDOR`: solo Editar. | ✅ 23/12 |
| CP-RF26-01 | Correcto | Como `ADMIN`, tocar Eliminar, cancelar, y luego eliminar y confirmar. | Cancelar no borra nada. Al confirmar regresa al catálogo sin el producto y muestra "Producto eliminado correctamente". | ✅ 24/12 |
| CP-RF27-01 | Error | Ver la lista, borrar un producto desde Postman y tocar su tarjeta. | "Producto no encontrado" con botón para volver al catálogo. | ✅ 23/12 |

## 6. Formulario de producto (RF-28 a RF-36)

| Caso | Tipo | Pasos | Resultado esperado | Estado |
|---|---|---|---|---|
| CP-RF28-01 | Correcto | Tocar Editar en un detalle. | Se abre el mismo formulario con todos los datos cargados. | ✅ 24/12 |
| CP-RF29-01 | Correcto | Abrir el selector de categoría. | Muestra las mismas categorías que la pantalla Categorías. | ✅ 23/12 |
| CP-RF29-02 | Límite | Desactivar desde Postman (`{"activo": false}`) la categoría de un producto, editar su stock y guardar. | El selector conserva la categoría y se guarda sin error. | ✅ 24/12 |
| CP-RF30-01 | Correcto | Tocar especie, precio y stock. | Teclado sin autocorrección, decimal y numérico. | ✅ 23/12 |
| CP-RF31-01 | Error | Enviar vacío; luego con precio `0`, precio `1.999`, stock `1.5` y especie `flabébé`. | Error bajo cada campo. No se envía nada. | ✅ 23/12 |
| CP-RF32-01 | Correcto | Crear el producto de prueba escribiendo `299,90` como precio. | Regresa al catálogo con el producto y su imagen, y muestra "Producto creado correctamente". | ✅ 23/12 |
| CP-RF33-01 | Correcto | Editar un producto: mirar Guardar sin cambios, cambiar solo el stock y guardar. | Guardar empieza deshabilitado. Solo cambia el stock y muestra "Producto actualizado correctamente". | ✅ 24/12 |
| CP-RF33-02 | Límite | Editar un producto con descripción, borrarla y guardar. | El detalle ya no muestra descripción y los demás datos no cambian. | ✅ 24/12 |
| CP-RF34-01 | Error | Crear un producto con la especie `noexiste`. | "El Pokémon especificado no existe en la PokéAPI oficial". Los datos siguen escritos. | ✅ 23/12 |
| CP-RF35-01 | Límite | Sin categorías en la base, abrir el formulario de alta. | "Primero crea una categoría" con botón que lleva a Categorías. | ⬜ Comprobado el 23/12 en un celular con una API simulada: sale el mensaje y el botón lleva a Categorías. Falta con una API real sin categorías; necesita el backend local con una base vacía. La app se entrega con la API en Railway. |
| CP-RF36-01 | Error | Bajar temporalmente `readTimeout` a 1 segundo y crear un producto. | "No sabemos si se guardó…". No se envía una segunda petición. | ✅ 24/12, con 50 ms solo para el alta. Se guardó dos veces a mano y cada una envió un solo `POST`: la app no reintentó. |
| CP-RF36-02 | Error | 1. En modo avión, llenar un alta y guardar. 2. Quitar el modo avión, guardar y activarlo de inmediato, antes de que responda. | En el paso 1, "No se pudo conectar al servidor". En el 2, "No sabemos si se guardó…". Los datos siguen escritos. Después, revisar en la lista si el producto se creó. | ⬜ El 24/12 pasó el paso 1. Falta el 2. |

## 7. Categorías y permisos (RF-37 a RF-43)

| Caso | Tipo | Pasos | Resultado esperado | Estado |
|---|---|---|---|---|
| CP-RF37-01 | Correcto | Abrir Categorías con datos y sin datos. | Tarjetas con nombre, descripción y pasillo, por orden alfabético. Sin datos, mensaje y botón para crear. | ✅ 23/12 |
| CP-RF38-01 | Correcto | Crear "Peluches" con el botón flotante. | La hoja se cierra, aparece en la lista y muestra "Categoría creada correctamente". | ✅ 23/12 |
| CP-RF38-02 | Error | Guardar la hoja con un campo vacío. | "Este campo es obligatorio". No se envía nada. | ✅ 23/12 |
| CP-RF39-01 | Correcto | Como `ADMIN`, cambiar solo el pasillo de una categoría. | Se actualiza y muestra "Categoría actualizada correctamente". | ✅ 23/12 |
| CP-RF40-01 | Correcto | Como `ADMIN`, eliminar una categoría sin productos. | Pide confirmación, desaparece y muestra "Categoría eliminada correctamente". | ✅ 23/12 |
| CP-RF40-02 | Error | Como `ADMIN`, eliminar una categoría con productos. | "No se puede eliminar la categoría porque tiene productos asociados". Sigue en la lista. | ✅ 23/12 |
| CP-RF41-01 | Error | Crear "peluches" cuando ya existe "Peluches". | Mensaje del backend dentro de la hoja. Los datos siguen escritos. | ✅ 23/12 |
| CP-RF42-01 | Correcto | Recorrer la app como `VENDEDOR`. | No ve Eliminar producto, Editar categoría ni Eliminar categoría. Sí puede crear categorías y productos. | ✅ 24/12 |
| CP-RF43-01 | Error | Entrar como `ADMIN`, cambiar esa cuenta a `VENDEDOR` en la base y eliminar un producto. | Mensaje de permiso y "Si cambiaron tu rol, vuelve a iniciar sesión". La sesión sigue abierta. | ✅ 24/12 |

## 8. Perfil y comportamiento general (RF-44 a RF-52)

| Caso | Tipo | Pasos | Resultado esperado | Estado |
|---|---|---|---|---|
| CP-RF44-01 | Correcto | Abrir Perfil. | Nombre, correo, rol y explicación del rol. | ✅ 23/12 |
| CP-RF45-01 | Correcto | Cerrar sesión, tocar Atrás y volver a abrir la app. | Login. Atrás sale de la app y al abrirla sigue en el Login. | ✅ 23/12 |
| CP-RF46-01 | Error | En modo avión, abrir Productos, un detalle, el formulario y Categorías. Quitar el modo avión y tocar Reintentar. | Mensaje y botón en cada pantalla. Reintentar carga los datos. Ninguna se cierra. | ✅ 24/12 |
| CP-RF47-01 | Límite | Tocar Guardar varias veces seguidas al crear un producto. | El botón se deshabilita con progreso y se crea un solo producto. | ✅ 23/12 |
| CP-RF48-01 | Correcto | Crear, editar y eliminar un producto y una categoría. | Un Snackbar confirma cada acción. | ✅ 24/12 |
| CP-RF49-01 | Error | En Railway, **Settings → Networking**, cambiar el puerto del dominio a uno que la API no use (por ejemplo, `9999`), recargar Productos y restaurarlo. | "El servidor no está disponible. Intenta de nuevo en un momento". No aparece HTML. | ✅ 24/12 |
| CP-RF50-01 | Correcto | Recorrer todas las pantallas. | Barra inferior solo en las tres principales; flecha atrás en las secundarias. Al cambiar de pestaña se conserva la posición. | ✅ 24/12 |
| CP-RF51-01 | Correcto | Sin internet y sin caché, ver una tarjeta; revisar `res/drawable`. | Aparece el vector de reemplazo. Todos los recursos de interfaz son `.xml`. | ✅ 24/12 |
| CP-RF52-01 | Límite | Poner la letra del sistema al máximo y activar TalkBack. | No se corta ningún botón y TalkBack lee cada ícono que se puede tocar. | ✅ 24/12 |

## 9. Opcionales (RF-53 a RF-55)

| Caso | Pasos | Resultado esperado | Estado |
|---|---|---|---|
| CP-RF53-01 | Elegir tema oscuro, cerrar sesión y reabrir la app. | El tema oscuro se conserva. Con "Del sistema" sigue al celular. | ✅ 24/12 |
| CP-RF54-01 | Agregar el widget, crear un producto y tocar el acceso para agregar. | El conteo se actualiza y se abre el formulario, o el Login si no hay sesión. | ⬜ |
| CP-RF55-01 | Ver en Categorías "Peluches", "CARTAS", "Ropa" y "Varios". | Las tres primeras tienen su propio ícono, sin importar mayúsculas ni acentos. "Varios" tiene el general. | ✅ 24/12 |

## Defectos

| # | Caso | Qué pasó | Corrección (commit) | Estado |
|---|---|---|---|---|
| — | — | Sin registros | — | — |

## Matriz RF → prueba

Resultados al 24 de diciembre de 2026. Un RF pasa solo si pasan todos sus casos. La fecha es la del día en que se llenó la fila; la de cada caso está en su tabla.

| RF | Casos | Resultado |
|---|---|---|
| RF-1 a RF-4 | CP-RF01-01, CP-RF02-01, CP-RF03-01, CP-RF04-01 | ⬜ Pasan RF-2 y RF-4. No pasan todavía RF-1 y RF-3: faltan CP-RF01-01 y CP-RF03-01 |
| RF-5 | CP-RF05-01, CP-RF04-01 | ✅ 24/12 |
| RF-6, RF-7 | CP-RF06-01, CP-RF07-01 | ✅ 24/12 |
| RF-8 a RF-11 | CP-RF08-01, CP-RF09-01, CP-RF10-01, CP-RF11-01 | ⬜ Pasan RF-8, RF-9 y RF-10. No pasa todavía RF-11: falta CP-RF11-01 |
| RF-12 a RF-15 | CP-RF12-01, CP-RF13-01, CP-RF14-01, CP-RF15-01 | ✅ 24/12 |
| RF-16 a RF-18 | CP-RF16-01, CP-RF17-01, CP-RF18-01 | ✅ 24/12 |
| RF-19, RF-20 | CP-RF19-01, CP-RF20-01 | ✅ 24/12 |
| RF-21 | CP-RF21-01, CP-RF21-02 | ✅ 24/12 |
| RF-22, RF-23 | CP-RF22-01, CP-RF22-02, CP-RF23-01 | ✅ 24/12 |
| RF-24 a RF-27 | CP-RF24-01, CP-RF24-02, CP-RF25-01, CP-RF26-01, CP-RF27-01 | ✅ 24/12 |
| RF-28 a RF-30 | CP-RF28-01, CP-RF29-01, CP-RF29-02, CP-RF30-01 | ✅ 24/12 |
| RF-31 a RF-36 | CP-RF31-01, CP-RF32-01, CP-RF33-01, CP-RF33-02, CP-RF34-01, CP-RF35-01, CP-RF36-01, CP-RF36-02 | ⬜ Pasan RF-31, RF-32, RF-33 y RF-34. No pasan todavía RF-35 y RF-36: faltan CP-RF35-01 y CP-RF36-02 |
| RF-37 a RF-39 | CP-RF37-01, CP-RF38-01, CP-RF38-02, CP-RF39-01 | ✅ 24/12 |
| RF-40, RF-41 | CP-RF40-01, CP-RF40-02, CP-RF41-01 | ✅ 24/12 |
| RF-42, RF-43 | CP-RF42-01, CP-RF25-01, CP-RF43-01 | ✅ 24/12 |
| RF-44, RF-45 | CP-RF44-01, CP-RF45-01 | ✅ 24/12 |
| RF-46 a RF-49 | CP-RF46-01, CP-RF47-01, CP-RF48-01, CP-RF49-01 | ✅ 24/12 |
| RF-50 a RF-52 | CP-RF50-01, CP-RF51-01, CP-RF52-01 | ✅ 24/12 |
| RF-53 a RF-55 (opcionales) | CP-RF53-01, CP-RF54-01, CP-RF55-01 | ⬜ Pasan RF-53 y RF-55. No pasa todavía RF-54: falta CP-RF54-01 |
