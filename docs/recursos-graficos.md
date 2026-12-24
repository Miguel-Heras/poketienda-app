# Recursos gráficos

Lista de los gráficos de la app y cómo agregarlos. Cumple RF-51: **los de la interfaz son Vector Drawables** en `app/src/main/res/drawable/`, y de la red solo se cargan los sprites de Pokémon.

> Este archivo vive en `docs/` a propósito: dentro de `res/` solo se permiten recursos de Android y un `.md` rompe la compilación.

## Cómo agregar un ícono

1. En Android Studio, clic derecho en `res/drawable` → **New → Vector Asset**.
2. Elige **Clip Art** y busca el nombre de la columna *Material*. Si no aparece, descarga el SVG en [fonts.google.com/icons](https://fonts.google.com/icons) y usa **Local file (SVG)**.
3. Ponle el nombre de la columna *Archivo* y tamaño de 24 dp.

Se usa así:

```kotlin
Icon(
    painter = painterResource(R.drawable.ic_agregar),
    contentDescription = "Agregar producto",
)
```

- El color lo pone `Icon` según el tema, así que el mismo archivo sirve en claro y oscuro.
- Si el ícono funciona como botón, `contentDescription` dice **qué hace** ("Eliminar producto"). Si solo acompaña a un texto, va en `null` para que TalkBack no lo repita.
- Nombres en español, en minúsculas y con guion bajo; Android no acepta guiones ni acentos.

## Íconos (24 dp)

| Archivo | Material | Dónde se usa |
|---|---|---|
| `ic_productos.xml` | inventory_2 | Barra inferior |
| `ic_categorias.xml` | category | Barra inferior, tarjeta de producto |
| `ic_perfil.xml` | person | Barra inferior, Registro, Perfil |
| `ic_atras.xml` | arrow_back | Barra superior de pantallas secundarias |
| `ic_agregar.xml` | add | Botones flotantes, estados vacíos |
| `ic_editar.xml` | edit | Detalle, Categorías |
| `ic_eliminar.xml` | delete | Detalle, Categorías |
| `ic_buscar.xml` | search | Barra de búsqueda |
| `ic_limpiar.xml` | close | Limpiar la búsqueda |
| `ic_correo.xml` | mail | Login, Registro, Perfil |
| `ic_contrasena.xml` | lock | Login, Registro |
| `ic_ver.xml` | visibility | Mostrar contraseña |
| `ic_ocultar.xml` | visibility_off | Ocultar contraseña |
| `ic_precio.xml` | sell | Tarjeta, Detalle, Formulario |
| `ic_stock.xml` | package_2 | Tarjeta, Detalle, Formulario |
| `ic_ubicacion.xml` | location_on | Detalle, Formulario, Categorías |
| `ic_reintentar.xml` | refresh | Estado de error |
| `ic_cerrar_sesion.xml` | logout | Perfil |
| `ic_tema.xml` | dark_mode | Perfil (opcional) |

`ic_atras` necesita `android:autoMirrored="true"` en `<vector>`, para idiomas que se leen de derecha a izquierda. Android Studio lo agrega si marcas **Enable auto mirroring**.

## Íconos por categoría (opcional, RF-55)

Se agregan en T-31, junto con los que hagan falta para las categorías que tenga la tienda en ese momento.

| Archivo | Material | Se usa si el nombre contiene |
|---|---|---|
| `ic_cat_peluches.xml` | — (dibujo propio: un osito) | peluche |
| `ic_cat_cartas.xml` | style | carta |
| `ic_cat_ropa.xml` | checkroom | ropa |
| `ic_categorias.xml` | category | Cualquier otro (el general, que ya existe) |

El osito reemplaza a *toys*, que en Material es un cochecito. La tabla vive en `util/IconosCategoria.kt`: para otra categoría se agrega ahí una línea y su vector.

## Ilustraciones

| Archivo | Material | Tamaño | Dónde se usa |
|---|---|---|---|
| `il_sin_productos.xml` | inventory_2 | 96 dp | "Aún no hay productos" |
| `il_sin_categorias.xml` | category | 96 dp | "Aún no hay categorías" |
| `il_sin_resultados.xml` | search_off | 96 dp | "Sin resultados" |
| `il_sin_conexion.xml` | cloud_off | 96 dp | Estado de error |
| `il_sin_imagen.xml` | image | 96 dp | Producto sin sprite, mientras carga o si falla |
| `il_pokebola.xml` | — (dibujo propio, con sus colores) | 96 dp | Indicador de carga (RF-46) |

## Ícono de la app

Es un dibujo propio: una bolsa blanca con una Pokébola, sobre fondo rojo. Son dos vectores, `ic_launcher_foreground.xml` y `ic_launcher_background.xml`, y el primero también se usa en el Login. La Pokébola está recortada en la bolsa, así que el mismo archivo sirve como ícono monocromático.

El logotipo de Pokémon y la Poké Ball son marcas registradas; para un trabajo escolar los sprites de PokéAPI bastan.

**Excepción:** dos gráficos sí tienen forma de Pokébola, por decisión del equipo: el indicador de carga (`il_pokebola.xml`), desde el 23 de diciembre de 2026, y el ícono de la app, desde el 24. Son dibujos propios y valen solo para este trabajo escolar; si la app se publicara, habría que cambiarlos.

## Sprites de Pokémon

- La URL llega del backend en `datosExternos.spriteOficial`: PNG por HTTPS desde `raw.githubusercontent.com`.
- Se cargan con el componente `SpritePokemon`, que usa Coil y muestra `il_sin_imagen` en tres casos: mientras carga, si falla y si no hay URL.
- La descripción es el nombre de la especie, por ejemplo "Imagen de pikachu".
- Coil guarda las imágenes en caché, así que no se descargan cada vez. No se copian a `res/`.
