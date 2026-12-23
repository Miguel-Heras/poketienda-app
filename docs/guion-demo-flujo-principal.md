# Guion de la demo del flujo principal — PokéTienda

- **Tarea:** T-28
- **Objetivo:** mostrar en un celular real el flujo completo contra la API en la nube: sesión, CRUD de categorías y productos, permisos por rol y manejo de errores.

---

## 1. Preparación

**El día anterior**

- [ ] Ensayar el guion completo con la misma versión que se va a presentar.
- [ ] Confirmar que existen las cuentas `ADMIN` y `VENDEDOR`, y guardar las contraseñas fuera del repositorio.
- [ ] Tener 4 o 5 productos ya creados, de especies y categorías distintas. Sirven si PokéAPI falla.
- [ ] Revisar en Railway que quede uso disponible del mes.
- [ ] Borrar los datos de ensayos anteriores: la categoría `Figuras Demo` y sus productos.

**10 minutos antes**

- [ ] Abrir `https://TU-URL/api/health` hasta que responda `"status":"OK"`, para que la API ya esté despierta. Si sale un 502, recargar.
- [ ] Tener datos móviles por si falla el Wi-Fi.
- [ ] Batería cargada, notificaciones silenciadas y pantalla compartida o proyectada.
- [ ] Cerrar la sesión en la app. El token dura 1 hora, así que conviene entrar durante la demo.

## 2. Datos

| Dato | Valor |
|---|---|
| Categoría | `Figuras Demo` · "Figuras articuladas de colección" · `B2` |
| Producto | `Figura de Charizard` · "Figura articulada de 15 cm" · especie `charizard` · `Vitrina 1` · `$549.90` · stock `8` |
| Datos que agrega PokéAPI | N.º 6, tipo Fuego e imagen oficial |

## 3. Flujo paso a paso

| # | Pantalla | Acción | Qué explicar | Resultado esperado |
|---|---|---|---|---|
| 1 | Login | Señalar el indicador. Fallar la contraseña una vez y luego entrar como `ADMIN`. | "La app revisa la conexión con `/api/health`. La API está en Railway y responde con un JWT." | *Conectado*. "Credenciales inválidas" y después Productos. |
| 2 | Productos | Cerrar la app desde recientes y abrirla. | "El token se guarda con DataStore; no hay que volver a entrar mientras esté vigente." | Abre directo en Productos. |
| 3 | Categorías | Botón flotante → crear `Figuras Demo`. | "El interceptor agrega el token en cada petición." | Snackbar "Categoría creada correctamente". |
| 4 | Productos | Botón flotante → Guardar vacío → llenar `Figura de Charizard` → Guardar. | "La app valida antes de enviar. El backend consulta PokéAPI y completa los datos." | Errores bajo cada campo; después, la tarjeta nueva con su imagen. |
| 5 | Productos | Buscar `chari`, usar el chip `Figuras Demo` y deslizar para recargar. | "La búsqueda se combina con la categoría y se conserva al recargar." | Solo aparece Charizard. |
| 6 | Detalle | Tocar la tarjeta. | "Número, tipo e imagen vienen de PokéAPI a través de nuestro backend." | Descripción, n.º 6, tipo Fuego, pasillo B2. |
| 7 | Formulario | Editar → cambiar el stock a `5` → Guardar. | "Es el mismo formulario y solo envía lo que cambió." | "Producto actualizado correctamente". |
| 8 | Categorías | Intentar eliminar `Figuras Demo`. | "El backend protege la relación entre categoría y productos." | Mensaje de que tiene productos asociados. |
| 9 | Productos | Activar modo avión, deslizar para recargar, abrir un detalle, quitar modo avión y Reintentar. | "Cada pantalla maneja carga, éxito, vacío y error. La app no se cierra." | Aviso de conexión y recuperación con Reintentar. |
| 10 | Detalle | Eliminar Charizard: cancelar y después confirmar. | "Toda eliminación pide confirmación." | "Producto eliminado correctamente". |
| 11 | Categorías | Eliminar `Figuras Demo`. | "Ya sin productos, sí se puede." | "Categoría eliminada correctamente". |
| 12 | Perfil | Mostrar el rol, cerrar sesión y tocar Atrás. | "Se borra el token y no se puede regresar." | Login. |
| 13 | Login | Entrar como `VENDEDOR` y abrir Categorías y un detalle. | "Un vendedor no puede eliminar. Además de ocultar el botón, el backend lo rechaza con 403." | Sin botones de eliminar ni de editar categoría. |

**Si hay extras:** cambiar a tema oscuro en Perfil y mostrar el widget.

## 4. Si algo falla

| Problema | Qué hacer |
|---|---|
| La primera carga tarda | Señalar el aviso "El servidor está despertando": Railway duerme la API sin uso y la inicia con la primera petición. Si sale un error, Reintentar. |
| "PokéAPI no está disponible…" | Mostrar que el formulario conserva los datos y seguir con un producto ya creado. |
| "Demasiados intentos fallidos…" | Esperar 15 minutos o cambiar de Wi-Fi a datos móviles. Por eso solo se falla la contraseña una vez. |
| "Tu sesión expiró…" | Volver a entrar y explicar que el token dura 1 hora. |
| No hay internet en el salón | Usar los datos del celular; la API no depende de la computadora. |

## 5. Preguntas probables

- **¿Por qué el manifiesto permite HTTP si la API usa HTTPS?** Para desarrollar con el backend en la red local. En la nube todo viaja por HTTPS.
- **¿Por qué no `localhost`?** En el celular, `localhost` es el propio celular, no la computadora.
- **¿Dónde se guarda el token?** En DataStore, dentro del almacenamiento privado de la app y fuera de las copias de seguridad.
- **¿Por qué Railway?** Publica la API directo desde GitHub, da una URL HTTPS sin administrar un servidor y tiene un plan gratuito.
- **¿Por qué la sesión dura 1 hora?** Es una decisión de seguridad: si alguien roba el token, le sirve poco tiempo.
- **¿Qué pasa si alguien se salta los botones ocultos?** El backend revisa el rol en la base de datos en cada petición y responde 403.
- **¿Por qué los datos de Pokémon no los pide la app?** Los pide el backend al crear el producto y los guarda; así la app hace una sola petición y no depende de PokéAPI para mostrarlos.
