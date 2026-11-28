# ms-eventos

Microservicio que administra los **eventos de captación**: las actividades en colegios y ferias donde se llenan los cupones de la app Android.

- Puerto: **8082**
- Base de datos: MySQL `captacion_eventos` (perfil por defecto) o H2 en memoria (perfil `h2`)
- Swagger UI: http://localhost:8082/swagger-ui.html

## Cómo ejecutar

Requisitos: Java 17 o superior. Maven no hace falta, porque el proyecto trae el wrapper (`mvnw`).

**Con MySQL** (desde la raíz del repositorio, levanta la base con Docker):

```bash
docker compose up -d
cd ms-eventos
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

Variables opcionales: `DB_HOST` (localhost), `DB_PORT` (3306), `DB_USER` (captacion), `DB_PASSWORD` (captacion).

**Sin MySQL** (demo con H2 en memoria; los datos se pierden al detenerlo):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

Con el perfil `h2` la consola web queda en http://localhost:8082/h2-console (JDBC URL `jdbc:h2:mem:captacion_eventos`, usuario `sa`).

**Pruebas:**

```bash
./mvnw test
```

Al arrancar con la tabla vacía se cargan 3 eventos de ejemplo (ids 1, 2 y 3).

## Modelo

| Campo | Tipo | Notas |
|---|---|---|
| `id` | Long | Autoincremental |
| `nombre` | String | Obligatorio, máx. 120 |
| `establecimiento` | String | Obligatorio, máx. 120 |
| `comuna` | String | Obligatorio, máx. 60 |
| `fecha` | LocalDate | Obligatoria, formato `yyyy-MM-dd` |
| `tipo` | Enum | `FERIA`, `COLEGIO`, `OTRO` |
| `estado` | Enum | `PLANIFICADO` (por defecto), `EN_CURSO`, `FINALIZADO` |
| `createdAt` | Instant | Lo asigna el servidor |

## Endpoints

Base: `/api/v1/eventos`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/v1/eventos` | Lista los eventos, del más reciente al más antiguo. Filtro opcional `?estado=EN_CURSO` | 200 |
| GET | `/api/v1/eventos/{id}` | Obtiene un evento | 200, 404 |
| POST | `/api/v1/eventos` | Crea un evento | 201 (con header `Location`), 400 |
| PUT | `/api/v1/eventos/{id}` | Reemplaza los datos de un evento | 200, 400, 404 |
| DELETE | `/api/v1/eventos/{id}` | Elimina un evento | 204, 404 |

### Ejemplo: crear

```http
POST /api/v1/eventos
Content-Type: application/json

{
  "nombre": "Feria Duoc Puente Alto",
  "establecimiento": "Mall Plaza Tobalaba",
  "comuna": "Puente Alto",
  "fecha": "2026-12-15",
  "tipo": "FERIA"
}
```

Respuesta `201 Created`:

```json
{
  "id": 4,
  "nombre": "Feria Duoc Puente Alto",
  "establecimiento": "Mall Plaza Tobalaba",
  "comuna": "Puente Alto",
  "fecha": "2026-12-15",
  "tipo": "FERIA",
  "estado": "PLANIFICADO",
  "createdAt": "2026-11-28T16:03:35.265308Z"
}
```

### Formato de errores

Todas las respuestas de error tienen la misma forma. `fields` solo viene con datos en errores de validación.

```json
{
  "timestamp": "2026-11-28T16:03:42.449Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Hay campos con errores",
  "fields": {
    "nombre": "no puede estar vacío",
    "fecha": "es obligatoria"
  }
}
```

| Código | Cuándo |
|---|---|
| 400 | Validación fallida, JSON mal formado, enum desconocido (p. ej. `"tipo": "CONCIERTO"`) o id no numérico |
| 404 | El evento o la ruta no existe |
| 405 | Método HTTP no permitido |
| 500 | Error inesperado (se registra en el log) |

## Estructura

```
src/main/java/cl/duoc/captacion/eventos
├── config/       CORS, OpenAPI y datos de ejemplo
├── controller/   EventoController (REST)
├── dto/          EventoRequest (con Bean Validation) y EventoResponse
├── entity/       Evento, TipoEvento, EstadoEvento
├── exception/    ApiError, RecursoNoEncontradoException, GlobalExceptionHandler
├── mapper/       EventoMapper (entidad <-> DTO)
├── repository/   EventoRepository (Spring Data JPA)
└── service/      EventoService (lógica de negocio)
```
