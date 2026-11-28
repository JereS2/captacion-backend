# captacion-backend

Backend de la app Android **Captación de Prospectos** (Duoc UC, DSY1105). La app digitaliza el cupón en papel que se llena en ferias y colegios, y este backend recibe y administra esos datos.

Son dos microservicios independientes, cada uno con su propio proyecto Maven y su propia base de datos:

| Servicio | Puerto | Base de datos | Responsabilidad |
|---|---|---|---|
| [ms-prospectos](ms-prospectos/README.md) | 8081 | `captacion_prospectos` | Cupones captados: CRUD, sincronización masiva desde la app y reporte de carreras |
| [ms-eventos](ms-eventos/README.md) | 8082 | `captacion_eventos` | Eventos de captación (ferias, colegios): CRUD |

**Tecnologías:** Java 17, Spring Boot 3.5, Spring Data JPA, Bean Validation, MySQL 8 (H2 como respaldo), springdoc-openapi y JUnit 5 + Mockito.

## Inicio rápido

```bash
# 1. Base de datos MySQL 8 (crea ambos esquemas y el usuario captacion/captacion)
docker compose up -d

# 2. Cada servicio en su propia terminal
cd ms-prospectos && ./mvnw spring-boot:run
cd ms-eventos    && ./mvnw spring-boot:run
```

Sin Docker, cada servicio puede correr con H2 en memoria:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

Documentación interactiva:

- http://localhost:8081/swagger-ui.html (prospectos)
- http://localhost:8082/swagger-ui.html (eventos)

## Conectar la app desde un teléfono físico

Los servicios escuchan en `0.0.0.0`, así que un teléfono en la misma red Wi-Fi puede usarlos:

1. Busca la IP del computador (`ipconfig` en Windows) y usa como URL base, por ejemplo, `http://192.168.1.50:8081/`.
2. En Windows, permite Java en el Firewall para redes privadas, o abre los puertos 8081 y 8082.
3. En el emulador de Android, el computador es `http://10.0.2.2:8081/`.
4. Como la conexión es HTTP sin TLS, la app necesita `android:usesCleartextTraffic="true"` (o un `network_security_config`) para conectarse.

## Decisiones de diseño

- **Id UUID generado en el teléfono.** La app guarda primero en Room y sincroniza después; con el mismo id en ambos lados, `POST /batch` es idempotente y reintentar no crea duplicados.
- **Sincronización tolerante a errores.** Cada cupón del lote va en su propia transacción. Un cupón inválido aparece en `rechazados` y no impide guardar los demás.
- **El RUT se valida dos veces.** El formato se revisa con Bean Validation en el DTO y el dígito verificador (módulo 11) en el servicio. Además, la base tiene una restricción `UNIQUE` sobre el RUT.
- **Microservicios desacoplados.** `eventoId` es una referencia lógica. ms-prospectos no consulta a ms-eventos, así que uno puede funcionar aunque el otro esté caído.
- **Mismo formato de error en ambos servicios:** `{timestamp, status, error, message, fields}`.

## Estructura

```
captacion-backend/
├── docker-compose.yml     MySQL 8 con ambos esquemas
├── docker/mysql/init.sql  Crea las bases y los permisos
├── ms-prospectos/         Microservicio de prospectos (puerto 8081)
└── ms-eventos/            Microservicio de eventos (puerto 8082)
```

Cada servicio sigue la misma organización en capas: `controller`, `service`, `repository`, `dto`, `mapper`, `exception`, `entity` y `config`.
