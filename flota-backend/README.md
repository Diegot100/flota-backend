# Transportes Rápido - Backend (flota-backend)

API REST con Spring Boot 3 para el control de flota. Cubre los pasos 1 al 4 de la EP3 de DSY1104 (incluye seguridad con JWT).

## Requisitos
- Java 17 o superior
- Maven 3.9 o superior (o el wrapper del IDE)

## Ejecutar en local
    mvn spring-boot:run

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Consola H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:flota`, usuario `sa`, sin contraseña)
- Todos los endpoints, salvo el login, requieren token: ver la sección Seguridad

El perfil `dev` usa H2 en memoria y carga datos de ejemplo al iniciar.

## Ejecutar las pruebas
    mvn test

## Perfil prod (AWS RDS MySQL)
Variables de entorno:

| Variable | Descripción |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL` | `jdbc:mysql://<endpoint-rds>:3306/flota` |
| `DB_USER` | usuario de la base de datos |
| `DB_PASSWORD` | contraseña de la base de datos |
| `JWT_SECRET` | clave de firma de los tokens, mínimo 32 caracteres, obligatoria en prod |
| `SEED_ENABLED` | `true` solo en el primer arranque para cargar datos de ejemplo |
| `SEED_PASSWORD` | contraseña de los usuarios de demostración (obligatoria si `SEED_ENABLED=true`) |
| `CORS_ALLOWED_ORIGINS` | orígenes del front permitidos, separados por coma (por ejemplo la URL del bucket S3) |

## Seguridad (paso 4)
- Autenticación con JWT: `POST /api/auth/login` entrega un access token de 15 minutos y un refresh token de 7 días.
- El access token se envía en el header `Authorization: Bearer <token>`. En Swagger se pega en el botón Authorize.
- `POST /api/auth/refresh` rota el refresh token: el usado queda revocado y se entrega uno nuevo. Si se vuelve a presentar un refresh token ya usado, se revocan todas las sesiones del usuario.
- Los refresh tokens se guardan hasheados (SHA-256) en la base de datos, nunca en texto plano.
- Las contraseñas se guardan con BCrypt.
- La API es stateless: sin sesión en el servidor, CSRF deshabilitado y CORS restringido a los orígenes configurados.
- Los permisos se aplican con `@PreAuthorize` por rol, y además un cliente solo accede a sus viajes y un conductor solo a los asignados a él.
- Errores: 401 si no hay sesión válida y 403 si el rol no tiene permiso.

### Usuarios de demostración
La contraseña de todos es la de `SEED_PASSWORD` (en dev: `Flota2026!`). Solo existen si `app.seed.enabled=true`.

| Usuario | Rol |
|---|---|
| `admin` | ADMIN |
| `supervisor` | SUPERVISOR |
| `jefe` | JEFE |
| `mantencion` | MANTENIMIENTO |
| `andes`, `sur`, `robles` | CLIENTE |
| `hector`, `marcela`, `ivan` | CONDUCTOR |

### Permisos por rol
| Recurso | Lectura | Escritura |
|---|---|---|
| Clientes y conductores | ADMIN, SUPERVISOR, JEFE | ADMIN |
| Vehículos | ADMIN, SUPERVISOR, JEFE, MANTENIMIENTO | ADMIN |
| Servicios | cualquier usuario autenticado | no aplica |
| Viajes | ADMIN, SUPERVISOR, JEFE, y CLIENTE y CONDUCTOR solo los propios | solicitar: CLIENTE y ADMIN; asignar y modificar: SUPERVISOR y ADMIN; cancelar: SUPERVISOR, JEFE y ADMIN; avanzar, novedades y ubicación: CONDUCTOR (propios), SUPERVISOR y ADMIN; eliminar: ADMIN |
| Mantenciones | ADMIN, SUPERVISOR, JEFE, MANTENIMIENTO | MANTENIMIENTO y ADMIN |
| Combustible | ADMIN, SUPERVISOR, JEFE, y CONDUCTOR solo el propio | CONDUCTOR (viajes propios), SUPERVISOR y ADMIN |

## Modelo de datos
Cliente, Conductor, Vehículo, TipoServicio, Viaje (con novedades), Mantención, CargaCombustible y Usuario (con Rol, para el paso 4).

## Endpoints
| Recurso | Endpoints |
|---|---|
| `/api/clientes` | GET, GET /{id}, POST, PUT /{id}, DELETE /{id} |
| `/api/conductores` | GET, GET /{id}, POST, PUT /{id}, DELETE /{id} |
| `/api/vehiculos` | GET, GET /alertas-mantencion, GET /{patente}, POST, PUT /{patente}, DELETE /{patente} |
| `/api/servicios` | GET, GET /{codigo} |
| `/api/auth` | POST /login, POST /refresh, POST /logout, GET /me |
| `/api/viajes` | GET (filtros clienteId, conductorId, estado), GET /{id}, POST, PUT /{id}, DELETE /{id}, PATCH /{id}/asignar, PATCH /{id}/cancelar, PATCH /{id}/avanzar, POST /{id}/novedades, PATCH /{id}/ubicacion |
| `/api/mantenciones` | GET (filtro patente), GET /{id}, POST, PATCH /{id}/iniciar, PATCH /{id}/cerrar |
| `/api/combustible` | GET (filtro patente), POST |

## Reglas de negocio principales
- El costo de un viaje es tarifa base más tarifa por km por los km estimados, y lo calcula el backend.
- Solo se asigna un viaje SOLICITADO con vehículo y conductor DISPONIBLES.
- No se asigna un vehículo que superó 20.000 km desde su última mantención.
- Estados de un viaje: SOLICITADO, ASIGNADO, EN_TRANSITO, ENTREGADO y CANCELADO, con transiciones validadas.
- Al entregar un viaje: el vehículo suma los km, vehículo y conductor quedan DISPONIBLES y el conductor suma un viaje completado.
- Al cancelar un viaje se liberan el vehículo y el conductor.
- Una mantención con fecha futura queda PROGRAMADA; al cerrarla el vehículo queda DISPONIBLE y se reinicia su km de mantención.

## Errores
Todas las respuestas de error usan el formato `ErrorResponse`: 400 por validación, 404 si no existe el recurso y 409 por regla de negocio o restricción de datos.
