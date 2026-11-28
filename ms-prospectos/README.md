# ms-prospectos

Microservicio que guarda los **prospectos** captados con el cupón digital de la app Android. Ofrece CRUD, sincronización masiva desde el teléfono y un reporte de carreras más elegidas.

- Puerto: **8081**
- Base de datos: MySQL `captacion_prospectos` (perfil por defecto) o H2 en memoria (perfil `h2`)
- Swagger UI: http://localhost:8081/swagger-ui.html

## Cómo ejecutar

Requisitos: Java 17 o superior. Maven no hace falta, porque el proyecto trae el wrapper (`mvnw`).

**Con MySQL** (desde la raíz del repositorio, levanta la base con Docker):

```bash
docker compose up -d
cd ms-prospectos
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

Variables opcionales: `DB_HOST` (localhost), `DB_PORT` (3306), `DB_USER` (captacion), `DB_PASSWORD` (captacion).

**Sin MySQL** (demo con H2 en memoria; los datos se pierden al detenerlo):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

Con el perfil `h2` la consola web queda en http://localhost:8081/h2-console (JDBC URL `jdbc:h2:mem:captacion_prospectos`, usuario `sa`).

**Pruebas:**

```bash
./mvnw test
```

Al arrancar con la tabla vacía se cargan 5 prospectos de ejemplo con RUT válidos (asociados a los eventos 1 y 2 de ms-eventos).

## Modelo

| Campo | Tipo | Reglas |
|---|---|---|
| `id` | String (UUID) | Lo genera la app. Opcional en POST (si falta, lo genera el servidor) y obligatorio en `/batch` |
| `rut` | String | **Único**. Formato `^\d{7,8}-[\dkK]$` y dígito verificador módulo 11 correcto. Se guarda con K mayúscula |
| `nombre`, `apellidoPaterno` | String | Obligatorios, máx. 50 |
| `apellidoMaterno` | String | Opcional, máx. 50 |
| `fechaNacimiento` | LocalDate | Obligatoria y en el pasado (`yyyy-MM-dd`) |
| `genero` | String | Obligatorio (la app usa `Femenino`, `Masculino`, `No indica`) |
| `comuna` | String | Obligatoria |
| `celular` | String | `^9\d{8}$` (p. ej. `912345678`) |
| `email` | String | Correo válido; se guarda en minúsculas |
| `actividadActual` | String | Obligatoria (`4° Medio`, `Egresado Enseñanza Media`, `Otra`) |
| `otraActividad` | String | Obligatoria solo si `actividadActual` es `Otra` |
| `establecimiento`, `comunaEstablecimiento`, `jornada` | String | Obligatorios |
| `sedes` | List&lt;String&gt; | Al menos una |
| `carreras` | List&lt;String&gt; | Entre 1 y 3. **El orden es la prioridad** (la primera es la primera opción) |
| `nivelInteres` | String | `Alto`, `Medio` o `Bajo` |
| `afirmacion` | int | 1 a 4 (la afirmación del cupón con la que se identifica) |
| `eventoId` | Long | Opcional: id del evento en ms-eventos |
| `fechaCaptura` | Instant | Opcional (ISO-8601, p. ej. `2026-11-28T14:00:00Z`); si falta, se usa la hora del servidor |
| `createdAt`, `updatedAt` | Instant | Los asigna el servidor |

Los valores repetidos en `sedes` o `carreras` se descartan sin alterar el orden.

## Endpoints

Base: `/api/v1/prospectos`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/v1/prospectos` | Lista los prospectos, del más reciente al más antiguo. Filtro opcional `?eventoId=1` | 200 |
| GET | `/api/v1/prospectos/{id}` | Obtiene un prospecto | 200, 404 |
| POST | `/api/v1/prospectos` | Crea un prospecto | 201 (con `Location`), 400, 409 |
| PUT | `/api/v1/prospectos/{id}` | Reemplaza los datos (el id de la ruta manda sobre el del cuerpo) | 200, 400, 404, 409 |
| DELETE | `/api/v1/prospectos/{id}` | Elimina un prospecto | 204, 404 |
| POST | `/api/v1/prospectos/batch` | Sincronización masiva desde la app, idempotente por `id` (máx. 500 por lote) | 200, 400 |
| GET | `/api/v1/prospectos/reportes/carreras` | Carreras más elegidas. Filtro opcional `?eventoId=2` | 200 |

### Ejemplo: crear

```http
POST /api/v1/prospectos
Content-Type: application/json

{
  "id": "0b8f3a52-2c41-4e7a-9d1f-5a6b7c8d9e01",
  "rut": "10000013-k",
  "nombre": "Sofía",
  "apellidoPaterno": "Araya",
  "apellidoMaterno": "Núñez",
  "fechaNacimiento": "2008-08-21",
  "genero": "Femenino",
  "comuna": "Ñuñoa",
  "celular": "945612378",
  "email": "Sofia.Araya@Gmail.com",
  "actividadActual": "4° Medio",
  "establecimiento": "Liceo José Victorino Lastarria",
  "comunaEstablecimiento": "Providencia",
  "jornada": "Diurna - La V: 08.30 a 19.00 hrs",
  "sedes": ["Antonio Varas", "Alameda"],
  "carreras": ["Ingeniería en Informática", "Diseño Gráfico"],
  "nivelInteres": "Alto",
  "afirmacion": 2,
  "eventoId": 2,
  "fechaCaptura": "2026-11-28T14:00:00Z"
}
```

Respuesta `201 Created` (con el RUT y el email normalizados):

```json
{
  "id": "0b8f3a52-2c41-4e7a-9d1f-5a6b7c8d9e01",
  "rut": "10000013-K",
  "nombre": "Sofía",
  "apellidoPaterno": "Araya",
  "apellidoMaterno": "Núñez",
  "fechaNacimiento": "2008-08-21",
  "genero": "Femenino",
  "comuna": "Ñuñoa",
  "celular": "945612378",
  "email": "sofia.araya@gmail.com",
  "actividadActual": "4° Medio",
  "otraActividad": null,
  "establecimiento": "Liceo José Victorino Lastarria",
  "comunaEstablecimiento": "Providencia",
  "jornada": "Diurna - La V: 08.30 a 19.00 hrs",
  "sedes": ["Antonio Varas", "Alameda"],
  "carreras": ["Ingeniería en Informática", "Diseño Gráfico"],
  "nivelInteres": "Alto",
  "afirmacion": 2,
  "eventoId": 2,
  "fechaCaptura": "2026-11-28T14:00:00Z",
  "createdAt": "2026-11-28T16:04:20.255443Z",
  "updatedAt": "2026-11-28T16:04:20.255443Z"
}
```

### Ejemplo: sincronización masiva

La app envía todos los cupones con `estadoSync = PENDIENTE`. Cada elemento se procesa en su propia transacción:

- si el `id` ya existe, se **actualiza**
- si no existe, se **crea**
- si tiene errores, se informa en `rechazados` y el resto del lote se guarda igual

Reenviar el mismo lote no duplica nada, así que la app puede reintentar sin riesgo. Todo lo que no aparezca en `rechazados` se puede marcar como `SINCRONIZADO`.

```http
POST /api/v1/prospectos/batch
Content-Type: application/json

[ { "id": "6f1c2a4e-...-1a01", "rut": "20456789-1", ... },
  { "id": "0b8f3a52-...-9e02", "rut": "7654321-6", ... },
  { "rut": "10000004-0", ... },
  { "id": "0b8f3a52-...-9e03", "rut": "19876543-0", ... } ]
```

```json
{
  "recibidos": 4,
  "creados": 1,
  "actualizados": 1,
  "rechazados": [
    { "indice": 2, "id": null, "rut": "10000004-0", "motivo": "id: es obligatorio al sincronizar" },
    { "indice": 3, "id": "0b8f3a52-2c41-4e7a-9d1f-5a6b7c8d9e03", "rut": "19876543-0",
      "motivo": "Ya existe un prospecto con RUT 19876543-0" }
  ]
}
```

### Ejemplo: reporte de carreras

`total` cuenta a los prospectos que eligieron la carrera en cualquier prioridad; `primeraOpcion` cuenta a los que la pusieron primera.

```http
GET /api/v1/prospectos/reportes/carreras?eventoId=2
```

```json
[
  { "carrera": "Ingeniería en Informática", "total": 3, "primeraOpcion": 1 },
  { "carrera": "Analista Programador", "total": 1, "primeraOpcion": 1 },
  { "carrera": "Diseño Gráfico", "total": 1, "primeraOpcion": 1 }
]
```

### Formato de errores

```json
{
  "timestamp": "2026-11-28T16:04:20.379Z",
  "status": 409,
  "error": "Conflict",
  "message": "Ya existe un prospecto con RUT 20456789-1",
  "fields": null
}
```

| Código | Cuándo |
|---|---|
| 400 | Bean Validation (`fields` trae cada campo con su mensaje), dígito verificador del RUT incorrecto, `otraActividad` faltante, JSON mal formado, lote vacío o de más de 500 |
| 404 | El prospecto o la ruta no existe |
| 409 | RUT ya registrado por otro prospecto, o `id` repetido en POST |
| 500 | Error inesperado (se registra en el log) |

## Estructura

```
src/main/java/cl/duoc/captacion/prospectos
├── config/       CORS, OpenAPI y datos de ejemplo
├── controller/   ProspectoController (REST)
├── dto/          ProspectoRequest (Bean Validation), ProspectoResponse, BatchResultado, CarreraReporte
├── entity/       Prospecto (sedes y carreras como @ElementCollection ordenadas)
├── exception/    ApiError, excepciones propias y GlobalExceptionHandler
├── mapper/       ProspectoMapper (entidad <-> DTO, normaliza RUT y email)
├── repository/   ProspectoRepository (consultas y reporte JPQL)
├── service/      ProspectoService (reglas de negocio y sincronización)
└── util/         RutValidator (módulo 11)
```
