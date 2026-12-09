# Proyecto Integrador: Biblioteca

Sistema de biblioteca con 3 aplicaciones que se comunican por HTTP:

```
[Usuario en Telegram] <-> [Bot de Telegram (local)] <-> [Servicio Principal (nube)] <-> [Servicio Auxiliar (nube)]
```

- El bot **solo** habla con el Servicio Principal.
- El Servicio Principal le pregunta la multa al Servicio Auxiliar y la agrega a su respuesta.
- Si el Servicio Auxiliar falla, el Principal responde igual (con la multa en `null`).

## Estructura del repositorio

| Carpeta | Que es | Tecnologia |
|---|---|---|
| `servicio-auxiliar/` | Calculo de multas por atraso (sin base de datos) | Java 17, Spring Boot (Web) |
| `servicio-principal/` | Catalogo de autores y libros | Java 17, Spring Boot (Web, JPA, Security, Validation), MySQL |
| `bot-telegram/` | Bot que consulta y registra libros | Java 17, TelegramBots, HttpClient |

---

## URLs y datos del proyecto

| Dato | Valor |
|---|---|
| Servicio Principal (URL publica) | https://artistic-wholeness-production-9a5c7955.up.railway.app |
| Servicio Auxiliar (URL publica) | https://biblioteca-integradora-production-25604040.up.railway.app |
| Bot de Telegram | [@biblioteca_dulcejanet_bot](https://t.me/biblioteca_dulcejanet_bot) |

### Credenciales de prueba (Basic Auth)

| Usuario | Contrasena |
|---|---|
| `admin` | `biblioteca2026` |

Solo se piden en las escrituras (`POST`). Todos los `GET` son publicos.

---

## Tarifas de multa por seccion

| Seccion | Multa por dia |
|---|---|
| Infantil | $3 |
| General | $5 |
| Tecnologia | $8 |
| Referencia | $10 |

`multaTotal = multaPorDia x diasAtraso`. Ejemplo: Infantil con 3 dias = $9.
La seccion se reconoce sin importar mayusculas ni acentos (`tecnología` = `Tecnologia`).

---

## Endpoints

### Servicio Auxiliar

| Metodo | Ruta | Respuesta |
|---|---|---|
| GET | `/api/multa?seccion=Infantil&diasAtraso=3` | `200` `{"seccion":"Infantil","diasAtraso":3,"multaPorDia":3,"multaTotal":9}` / `400` si la seccion no existe o falta un dato |
| GET | `/api/tarifas` | `200` tabla de tarifas |

### Servicio Principal

| Metodo | Ruta | Auth | Respuestas |
|---|---|---|---|
| GET | `/api/libros` | No | `200` lista de libros con `multaPorDia` y `multaTotal` |
| GET | `/api/libros/{id}` | No | `200` / `404` |
| GET | `/api/autores` | No | `200` autores con sus libros |
| GET | `/api/autores/{id}` | No | `200` / `404` |
| GET | `/api/autores/{id}/libros` | No | `200` libros del autor con su multa / `404` si el autor no existe |
| POST | `/api/autores` | Si | `201` / `400` / `401` |
| POST | `/api/libros` | Si | `201` / `400` / `401` |

Ejemplo de `POST /api/autores`:
```json
{ "nombre": "Antoine de Saint-Exupery", "nacionalidad": "Francesa" }
```

Ejemplo de `POST /api/libros` (`diasAtraso` es opcional, por defecto 0):
```json
{ "titulo": "El Principito", "isbn": "9788478887194", "seccion": "Infantil", "diasAtraso": 2, "autorId": 1 }
```

Pruebas de seguridad:

| Prueba | Resultado esperado |
|---|---|
| `POST` sin credenciales | `401` |
| `POST` con contrasena incorrecta | `401` |
| `POST` con `admin` / `biblioteca2026` | `201` |
| `GET` sin credenciales | `200` |

Al arrancar por primera vez, el Servicio Principal carga 3 autores y 6 libros de ejemplo.

---

## Ejecutar el bot localmente

1. Tener Java 17 y Maven.
2. Dentro de `bot-telegram/` (junto al `pom.xml`) crear estos dos archivos:

   **`token.txt`**: el token que da BotFather, en una sola linea:
   ```
   1234567890:AAxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
   ```

   **`credenciales.txt`**: usuario y contrasena del Basic Auth separados por `:`:
   ```
   admin:biblioteca2026
   ```

   Hay ejemplos en `token.txt.example` y `credenciales.txt.example`.
   Estos archivos **no se suben a GitHub** (estan en el `.gitignore`).

3. En `bot-telegram/config.properties` poner la URL publica del Servicio Principal:
   ```properties
   api.url=https://artistic-wholeness-production-9a5c7955.up.railway.app
   bot.username=biblioteca_dulcejanet_bot
   ```
4. Correr la clase `mx.utez.bot.BotApp` desde el IDE, o en la terminal:
   ```
   cd bot-telegram
   mvn compile exec:java
   ```
5. En Telegram, abrir el bot y escribir `ayuda`.

Para probar sin Telegram se puede correr la clase `ConsolaPrueba`.

### Comandos del bot

| Comando | Que hace |
|---|---|
| `listar` o `/listar` | Lista los libros con su multa por dia |
| `buscar <id>` | Muestra un libro; si no existe avisa con un mensaje |
| `autores` | Muestra los autores con sus libros |
| `agregar` | Registra un libro paso a paso (`cancelar` para salir) |
| `agregar Titulo \| ISBN \| Seccion \| DiasAtraso \| AutorId` | Registra un libro en una sola linea |
| `ayuda` | Muestra los comandos |

Si el Servicio Principal no responde, el bot avisa con un mensaje y sigue funcionando.

---

## Ejecutar los servicios localmente

1. Tener MySQL corriendo (por ejemplo con XAMPP). La base `biblioteca` se crea sola.
2. Correr `servicio-auxiliar` (puerto `8081`).
3. En `servicio-principal/` copiar `local.properties.example` como `local.properties`
   (no se sube a GitHub) y ajustar los valores:
   ```properties
   APP_USER=admin
   APP_PASSWORD=biblioteca2026
   AUXILIAR_URL=http://localhost:8081
   MYSQLUSER=root
   MYSQLPASSWORD=
   ```
4. Correr `servicio-principal` (puerto `8080`).

---

## Despliegue en Railway

Los dos servicios se despliegan en el **mismo proyecto** de Railway, desde este repositorio.
Cada carpeta trae su `Dockerfile`, Railway lo detecta solo.

### 1. Servicio Auxiliar
1. New Project -> Deploy from GitHub repo -> elegir este repositorio.
2. En el servicio: Settings -> **Root Directory** = `/servicio-auxiliar`.
3. Settings -> Networking -> **Generate Domain**.
4. Probar: `https://<dominio-auxiliar>/api/tarifas`.

### 2. Base de datos MySQL
1. En el mismo proyecto: New -> Database -> **MySQL**.

### 3. Servicio Principal
1. New -> GitHub Repo -> el mismo repositorio.
2. Settings -> **Root Directory** = `/servicio-principal`.
3. Pestana **Variables**:

| Variable | Valor |
|---|---|
| `MYSQLHOST` | `${{MySQL.MYSQLHOST}}` |
| `MYSQLPORT` | `${{MySQL.MYSQLPORT}}` |
| `MYSQLDATABASE` | `${{MySQL.MYSQLDATABASE}}` |
| `MYSQLUSER` | `${{MySQL.MYSQLUSER}}` |
| `MYSQLPASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
| `AUXILIAR_URL` | `https://<dominio-auxiliar>` (sin `/` al final) |
| `APP_USER` | `admin` |
| `APP_PASSWORD` | `biblioteca2026` |

`PORT` no se configura: Railway la asigna sola.

4. Settings -> Networking -> **Generate Domain**.
5. Probar: `https://<dominio-principal>/api/libros`.
6. Poner esa URL en `bot-telegram/config.properties` y en la tabla de arriba.

### Problemas comunes
- **Multa en `null`:** revisar `AUXILIAR_URL` (que empiece con `https://` y no termine en `/`).
- **Error de conexion a MySQL:** revisar que las variables `MYSQL*` apunten al servicio MySQL del proyecto.
- **El principal no arranca:** faltan `APP_USER` o `APP_PASSWORD`.
