# Publicar la API en AWS

> **Guía descartada el 23 de diciembre de 2026.** La API se publica en Railway: usa [`despliegue-railway.md`](despliegue-railway.md). Esta se conserva por si hiciera falta volver a AWS.

Guía para la tarea T-03: publicar `poketienda-api-sdd` en **AWS Lambda** y obtener la URL HTTPS que usará la app. La base de datos va en MongoDB Atlas.

> **Estado:** el paquete se probó en local (instala, pesa 20 MB y arranca). Los pasos dentro de AWS salen de la documentación oficial y **todavía no se han ejecutado**; anota aquí cualquier diferencia que encuentres.

## Por qué Lambda

| Opción | HTTPS | Costo | Conclusión |
|---|---|---|---|
| **Lambda con URL de función** | Incluido | [1 millón de peticiones y 400,000 GB-segundo gratis cada mes](https://aws.amazon.com/lambda/pricing/) | ✅ Elegida |
| EC2 o Elastic Beanstalk | Hay que configurarlo aparte | Gastan los créditos mientras están encendidos | Más trabajo y se agota |
| Lambda Web Functions | Incluido | Se cobra por CPU y memoria usadas | Reciente y obliga a cambiar el código |
| App Runner | Incluido | — | [Cerrado a clientes nuevos](https://docs.aws.amazon.com/apprunner/latest/dg/apprunner-availability-change.html) |

El backend no cambia: [Lambda Web Adapter](https://aws.github.io/aws-lambda-web-adapter/), una capa oficial de AWS, recibe cada petición y se la pasa a Express en el puerto 8080.

## Qué significa "gratis"

Según las [preguntas frecuentes de AWS](https://aws.amazon.com/free/faqs/):

- Una **cuenta nueva** entra al plan gratuito: hasta 200 USD en créditos y **6 meses como máximo**. Mientras dure, no se cobra nada y normalmente no piden tarjeta.
- Al terminar, AWS **suspende la cuenta y la API deja de responder**, salvo que pases al plan de pago. Tienes 90 días para hacerlo antes de que borren los datos.
- Si **ya tenías una cuenta**, no recibes ese plan, pero sí el uso gratuito mensual de Lambda. En ese caso, crea primero una alerta en **Billing → Budgets** de 1 USD.

Con 512 MB de memoria, el uso gratuito alcanza para unas 220 horas de ejecución al mes. Lambda solo cuenta el tiempo en que atiende peticiones.

## Antes de empezar

- [ ] Los cambios D1 y D3 del backend están en la rama `main` de GitHub.
- [ ] Tienes la cuenta de AWS y la de MongoDB Atlas.
- [ ] Generaste un `JWT_SECRET` nuevo, distinto del local:

  ```bash
  node -e "console.log(require('crypto').randomBytes(48).toString('hex'))"
  ```

## 1. MongoDB Atlas

1. Crea un clúster gratuito en AWS, región **N. Virginia (us-east-1)**, la misma que tendrá Lambda.
2. En **Database Access**, crea un usuario con una contraseña larga de letras y números. Los símbolos obligan a codificarla en la cadena de conexión.
3. En **Network Access**, agrega `0.0.0.0/0`. Lambda no tiene una IP fija, así que la protección queda en esa contraseña.
4. Copia la cadena de conexión y agrega el nombre de la base: `mongodb+srv://USUARIO:CLAVE@CLUSTER.mongodb.net/poketienda_db?retryWrites=true&w=majority`.

## 2. Crear la función

En la consola de AWS, elige la región **N. Virginia (us-east-1)** y abre **Lambda → Create function → Author from scratch**:

| Campo | Valor |
|---|---|
| Function name | `poketienda-api` |
| Runtime | **Node.js 22.x**, la versión con la que pasan las pruebas del backend |
| Architecture | `x86_64` |
| Function URL | Actívala, con **Auth type: NONE** |

`NONE` significa que AWS no pide credenciales propias; de la seguridad se sigue encargando el JWT del backend. No actives CORS ahí: ya lo maneja Express.

## 3. Configurarla

En **Configuration → General configuration**:

| Campo | Valor | Motivo |
|---|---|---|
| Memory | 512 MB | Con menos memoria también hay menos CPU y el login se vuelve lento |
| Timeout | 30 segundos | El valor inicial, 3 segundos, no alcanza para arrancar y consultar PokéAPI |

En **Configuration → Environment variables**:

| Variable | Valor |
|---|---|
| `MONGO_URI` | La cadena de Atlas |
| `JWT_SECRET` | El secreto nuevo |
| `POKEAPI_BASE_URL` | `https://pokeapi.co/api/v2/pokemon` |
| `TRUST_PROXY` | `1` |
| `AWS_LAMBDA_EXEC_WRAPPER` | `/opt/bootstrap` |

No definas `PORT`: el backend y el adaptador ya usan el 8080. Estos valores solo se escriben en AWS, nunca en el repositorio.

## 4. Subir el código

Hazlo en **CloudShell**, la terminal de la consola de AWS (ícono `>_`), y no en Windows: un `.zip` creado en Windows pierde el permiso de ejecución de `run.sh` y la función no arranca.

```bash
rm -rf poketienda poketienda.zip
git clone --depth 1 --branch main https://github.com/Miguel-Heras/poketienda-api-sdd.git poketienda
cd poketienda
npm ci --omit=dev
printf '#!/bin/sh\nexec node app.js\n' > run.sh
chmod 755 run.sh
zip -qr ../poketienda.zip . -x '.git/*' 'tests/*'
cd ..

aws lambda update-function-code --region us-east-1 --function-name poketienda-api \
  --zip-file fileb://poketienda.zip --query LastUpdateStatus
aws lambda wait function-updated --region us-east-1 --function-name poketienda-api
```

Solo la primera vez, conecta el adaptador:

```bash
aws lambda update-function-configuration --region us-east-1 --function-name poketienda-api \
  --handler run.sh --query LastUpdateStatus \
  --layers arn:aws:lambda:us-east-1:753240598075:layer:LambdaAdapterLayerX86:30
```

`--query LastUpdateStatus` evita que la terminal muestre tus variables secretas. El número de la capa (`:30`) puede subir; el vigente está en la [guía del adaptador](https://aws.github.io/aws-lambda-web-adapter/getting-started/zip-packages.html).

## 5. Comprobar

1. Copia la **Function URL**: `https://TU-ID.lambda-url.us-east-1.on.aws/`.
2. Abre `https://TU-ID.lambda-url.us-east-1.on.aws/api/health`. Debe decir `"status":"OK"` y `"dbTipo":"MongoDB Atlas"`.
3. Ejecuta CP-NUBE-01 y CP-NUBE-02 de `pruebas.md`. El segundo confirma que `TRUST_PROXY` funciona en AWS.
4. Pon esa URL en `API_BASE_URL`, con la `/` final.

## 6. Crear el primer ADMIN

1. Registra tu cuenta desde la app o Postman.
2. En Atlas, **Browse Collections → `poketienda_db` → `usuarios`**, cambia `rol` a `ADMIN`.
3. Si ya tenías sesión, ciérrala y vuelve a entrar para ver los botones nuevos.

## Publicar una versión nueva

Fusiona los cambios en `main` y repite el primer bloque del paso 4. La URL y las variables no cambian.

## Cómo se comporta en Lambda

- **Arranque en frío:** tras un rato sin uso, la primera petición tarda unos segundos más, porque se inicia Node.js y se conecta a MongoDB.
- **Límite de login aproximado:** los intentos se cuentan en la memoria de cada instancia. Si AWS crea otra o la reinicia, la cuenta empieza de nuevo (D8 de la spec).
- **Registros:** en **Monitor → View CloudWatch logs**. Ahí aparecen los errores del backend.

## Problemas frecuentes

| Síntoma | Causa probable |
|---|---|
| `Forbidden` al abrir la URL | La URL se creó con `AWS_IAM`. Cámbiala a `NONE` en **Configuration → Function URL** |
| `Internal Server Error` | Revisa CloudWatch. Lo más común: `MONGO_URI` mal escrita, falta `0.0.0.0/0` en Atlas o `JWT_SECRET` tiene menos de 32 caracteres |
| `cannot execute: required file not found` o `Permission denied` | El `.zip` se creó en Windows. Repite el paso 4 en CloudShell |
| `Task timed out after 3.00 seconds` | Falta subir el Timeout a 30 segundos |
| `Cannot find module 'run'` | Falta la capa o la variable `AWS_LAMBDA_EXEC_WRAPPER` |
| Todos reciben "Demasiados intentos fallidos" | Falta `TRUST_PROXY=1`, o el código publicado es anterior a D1 |
| La API dejó de responder tras meses | Terminó el plan gratuito de la cuenta |
