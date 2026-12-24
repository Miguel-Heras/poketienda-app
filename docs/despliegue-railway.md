# Publicar la API en Railway

Guía para la tarea T-03: publicar `poketienda-api-sdd` y su base de datos MongoDB en **Railway**, y obtener la URL HTTPS que usará la app.

> **Estado (24 de diciembre de 2026):** la API y MongoDB ya están publicadas y funcionando en Railway. Pasaron CP-NUBE-01 (la API responde con datos móviles y la base está conectada) y CP-NUBE-03 (rechaza categorías repetidas). **Falta CP-NUBE-02**, que comprueba el límite de intentos por red y el valor de `TRUST_PROXY`. Las 62 pruebas del backend pasan. Si algún paso de la guía ya no coincide con Railway, anota aquí la diferencia.

## Por qué Railway

- La API y la base de datos quedan en un solo proyecto.
- Publica directo desde GitHub: no hay que armar paquetes ni configurar adaptadores.
- Incluye una URL HTTPS.
- El código del backend no cambia.

Sustituye a AWS Lambda con MongoDB Atlas, la opción anterior ([`despliegue-aws.md`](despliegue-aws.md)).

## Qué significa "gratis"

Según la [página del plan gratuito](https://docs.railway.com/reference/pricing/free-trial) y la de [precios](https://docs.railway.com/pricing/plans):

| | Prueba (primeros 30 días) | Plan gratuito |
|---|---|---|
| Uso incluido | 5 USD, una sola vez | 5 USD cada mes, no acumulables |
| Memoria por servicio | 1 GB | 0.5 GB |
| Disco de la base de datos | 0.5 GB | 0.5 GB |
| Tarjeta | No la pide | No la pide |

- **La API y MongoDB gastan del mismo uso.** La memoria cuesta 10 USD por GB al mes. Se estiman de 2 a 4 USD mensuales entre los dos; revisa el consumo real durante los primeros días.
- Si el uso incluido se acaba, **se detienen la API y la base de datos** hasta el siguiente ciclo o hasta que pases a un plan de pago (Hobby, 5 USD al mes).
- En el plan gratuito, un servicio [se duerme](https://docs.railway.com/reference/app-sleeping) tras 5 a 10 minutos sin enviar tráfico. La primera petición lo despierta: tarda más y puede responder 502. Como la API y MongoDB se comunican cada pocos segundos, es posible que no lleguen a dormirse.

## Antes de empezar

- [ ] Los cambios D1 y D3 del backend están en la rama `main` de GitHub.
- [ ] Tienes una cuenta de Railway **conectada con GitHub**. Sin esa verificación, la prueba limita las conexiones de salida y la API podría no llegar a PokéAPI.
- [ ] Tienes MongoDB Compass, para asignar el primer `ADMIN`.
- [ ] Generaste un `JWT_SECRET` nuevo, distinto del local:

  ```bash
  node -e "console.log(require('crypto').randomBytes(48).toString('hex'))"
  ```

## 1. Crear el proyecto

1. En Railway, crea un proyecto con **Deploy from GitHub repo** y elige `poketienda-api-sdd`.
2. En **Settings** de ese servicio, confirma que la rama conectada es `main`.
3. En el mismo proyecto, pulsa **+ New** y agrega **MongoDB**.

Si el primer despliegue de la API falla, es normal: todavía no tiene las variables.

## 2. Ajustar MongoDB (obligatorio)

MongoDB no crea índices si quedan menos de 500 MB libres, y en estos planes el disco completo es de 0.5 GB. La API arrancaría y diría "OK", pero **aceptaría categorías repetidas** ("Peluches" y "peluches").

1. En el servicio **MongoDB → Settings**, busca el comando de inicio (*Custom Start Command*).
2. Sin borrar lo que ya tiene, agrega **al final**:

   ```
   --setParameter indexBuildMinAvailableDiskSpaceMB=50
   ```

3. Aplica el cambio con **Deploy**.

### Si no encuentras ese campo

Aplica el ajuste una sola vez desde tu computadora, después de completar el paso 3:

1. En **MongoDB → Settings → Networking**, agrega **Public Access** y copia `MONGO_PUBLIC_URL` de sus variables.
2. En tu terminal, conéctate con `mongosh "MONGO_PUBLIC_URL"` y ejecuta:

   ```js
   db.adminCommand({ setParameter: 1, indexBuildMinAvailableDiskSpaceMB: 50 })
   ```

   Debe responder `ok: 1`.
3. Vuelve a desplegar la API (**Redeploy**) sin reiniciar MongoDB antes: los índices se crean cuando la API arranca.
4. Quita el acceso público, o hazlo después de asignar el `ADMIN` (paso 6).

El ajuste se pierde si MongoDB se reinicia, pero los índices ya creados se conservan. Solo hay que repetirlo si se crea otra base de datos o si una versión nueva de la API agrega índices.

## 3. Variables de la API

En la pestaña **Variables** del servicio `poketienda-api-sdd`:

| Variable | Valor |
|---|---|
| `MONGO_URI` | La línea de abajo |
| `JWT_SECRET` | El secreto nuevo |
| `POKEAPI_BASE_URL` | `https://pokeapi.co/api/v2/pokemon` |
| `TRUST_PROXY` | `2` |
| `RAILPACK_NODE_VERSION` | `22`, la versión con la que pasan las pruebas del backend |

```
mongodb://${{MongoDB.MONGOUSER}}:${{MongoDB.MONGOPASSWORD}}@${{MongoDB.MONGOHOST}}:${{MongoDB.MONGOPORT}}/poketienda_db?authSource=admin
```

Copia `MONGO_URI` tal cual: Railway completa los datos. `MongoDB` debe ser el nombre exacto del servicio de la base de datos.

Los cambios quedan pendientes hasta que los revisas y pulsas **Deploy**. No definas `PORT`: Railway lo asigna y el backend ya lo usa. Estos valores solo se escriben en Railway, nunca en el repositorio.

### Por qué `TRUST_PROXY` vale 2

El límite de login necesita la IP real de cada persona. Railway puede enviarla seguida de la de un intermediario (`cliente, intermediario`):

| Valor | Llegan cliente e intermediario | Llega solo el cliente |
|---|---|---|
| `1` | ❌ Toma la del intermediario | ✅ |
| `2` | ✅ | ✅ |

Con `1`, varias personas podrían compartir el mismo límite, que es justo lo que D1 quería evitar.

`2` es seguro mientras Railway reemplace el `X-Forwarded-For` que envíe el cliente. Su equipo [dice que lo hace](https://station.railway.com/questions/need-authoritative-client-ip-proxy-tru-090eac86), pero también que la cantidad de intermediarios no es fija. Por eso CP-NUBE-02 es obligatoria. Si falla, la solución que recomiendan es leer la cabecera `X-Real-IP`, y eso requiere un cambio en el backend.

## 4. Comprobación de salud y URL pública

En **Settings** del servicio de la API:

1. Agrega una comprobación de salud (*healthcheck*) HTTP con la ruta `/api/health`. Así, una versión que no arranca no debería reemplazar a la que funciona.
2. En **Networking → Public Networking**, pulsa **Generate Domain**. Railway detecta el puerto solo.

## 5. Comprobar

1. Abre `https://TU-SERVICIO.up.railway.app/api/health`. Debe decir `"status":"OK"` y `"dbEstado":"conectado"`. Es normal que diga `"dbTipo":"Local"`: el backend usa ese texto para todo lo que no sea Atlas.
2. En los registros de la API **no** debe aparecer `No se pudo crear el índice de categorías`. Si aparece, revisa el paso 2 y vuelve a desplegar la API, que crea los índices al arrancar.
3. Ejecuta CP-NUBE-01 a CP-NUBE-03 de `pruebas.md`.
4. Pon esa URL en `API_BASE_URL`, sin `/api/health` y con la `/` final.

## 6. Crear el primer ADMIN

1. Registra tu cuenta desde la app o Postman.
2. En el servicio **MongoDB → Settings → Networking**, agrega **Public Access**. Railway crea la variable `MONGO_PUBLIC_URL`.
3. Conéctate con MongoDB Compass usando ese valor. En `poketienda_db → usuarios`, cambia `rol` a `ADMIN`.
4. **Quita el acceso público** al terminar. La API usa la red privada y no lo necesita.
5. Si ya tenías sesión, ciérrala y vuelve a entrar para ver los botones nuevos.

`MONGO_PUBLIC_URL` incluye la contraseña de la base: no la compartas ni la pongas en capturas.

## Publicar una versión nueva

Fusiona los cambios en `main`: Railway [publica solo](https://docs.railway.com/deployments/github-autodeploys) cada commit nuevo de esa rama. La URL, las variables y los datos no cambian. Ejecuta `npm test` antes, porque Railway no corre las pruebas.

## Cómo se comporta en Railway

- **Límite de login aproximado:** los intentos se cuentan en memoria. La cuenta vuelve a cero cuando la API se reinicia, despierta o se publica otra versión (D8 de la spec).
- **Espacio:** una base casi vacía ya ocupa unos 200 MB de los 500. Alcanza para este proyecto, porque las imágenes no se guardan ahí.
- **Registros:** en **Observability**, o al abrir un despliegue. El plan gratuito los [guarda 3 días](https://docs.railway.com/observability/logs).

## Problemas frecuentes

| Síntoma | Causa probable |
|---|---|
| El despliegue de la API falla o se reinicia | Revisa los registros: la API escribe el motivo. Lo más común es `MONGO_URI` mal copiada o un `JWT_SECRET` de menos de 32 caracteres |
| `Authentication failed` | Falta `?authSource=admin` al final de `MONGO_URI` |
| `ENOTFOUND`, o la dirección de MongoDB sale vacía | El servicio de la base no se llama `MongoDB`; usa su nombre exacto en `MONGO_URI` |
| Se pueden crear categorías repetidas | Falta el paso 2. Borra las repetidas, aplica el ajuste y vuelve a desplegar la API |
| `502` una sola vez | La API estaba dormida. Vuelve a intentarlo |
| `502` siempre | La API no arrancó, o el dominio apunta a otro puerto. Revisa los registros y **Networking** |
| `404` con `Application not found` | La URL está mal escrita o el servicio no está publicado |
| Personas distintas reciben "Demasiados intentos fallidos" | Revisa `TRUST_PROXY` y repite CP-NUBE-02 |
| La API dejó de responder a mitad de mes | Se acabaron los 5 USD de uso |
