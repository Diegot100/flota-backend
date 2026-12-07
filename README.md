# Transportes Rápido - Backend (microservicios)

Backend del sistema de control de flota. Spring Boot 3.3, Java 17, MySQL 8 y un API Gateway que publica alias para cada microservicio.

## Estructura

| Módulo | Puerto | Base de datos | Función |
|---|---|---|---|
| gateway | 8080 | no tiene | Entrada única; el frontend solo conoce los alias |
| auth-service | 8081 | auth_db | Login, refresh y logout con JWT |
| usuarios-service | 8082 | usuarios_db | CRUD de usuarios del sistema (solo ADMIN) |
| clientes-service | 8083 | clientes_db | CRUD de clientes |
| conductores-service | 8084 | conductores_db | CRUD de conductores |
| vehiculos-service | 8085 | vehiculos_db | CRUD de vehículos y alertas de mantención |
| viajes-service | 8086 | viajes_db | Viajes y combustible: solicitar, asignar, avanzar, cancelar, novedades y cargas |
| facturacion-service | 8089 | facturacion_db | Facturas de viajes entregados: borrador, emisión y anulación con nota de crédito |
| reportes-service | 8090 | reportes_db | Reportes de ventas y operación, con historial de reportes guardados |
| mantenciones-service | 8087 | mantenciones_db | Mantenciones: registrar, modificar, eliminar, iniciar y cerrar |
| catalogo-service | 8088 | catalogo_db | CRUD de tipos de servicio y tarifas |
| flota-common | no aplica | no aplica | Librería compartida: validación JWT, errores, OpenAPI y clientes internos |

## Alias del gateway

El frontend llama siempre a `http://localhost:8080/api/<alias>/...`; el gateway reescribe la ruta hacia el servicio real.

| Alias público | Servicio real | Ruta interna |
|---|---|---|
| /api/acceso | auth-service | /api/auth |
| /api/cuentas | usuarios-service | /api/usuarios |
| /api/empresas | clientes | /api/clientes |
| /api/choferes | conductores | /api/conductores |
| /api/flota | vehiculos | /api/vehiculos |
| /api/despachos | viajes | /api/viajes |
| /api/consumos | viajes | /api/combustible |
| /api/taller | mantenciones | /api/mantenciones |
| /api/servicios | catalogo | /api/servicios |
| /api/cobranza | facturacion | /api/facturas |
| /api/informes | reportes | /api/reportes |

## Compilar

    mvn clean package -DskipTests

## Ejecutar

Todos los servicios a la vez, desde la raíz del proyecto (cada uno abre su propia ventana):

    powershell -ExecutionPolicy Bypass -File .\scripts\iniciar-todo.ps1

O uno por uno, en este orden (vehiculos-service debe estar antes que mantenciones-service):

    java -jar usuarios-service/target/usuarios-service-1.0.0.jar
    java -jar auth-service/target/auth-service-1.0.0.jar
    java -jar clientes-service/target/clientes-service-1.0.0.jar
    java -jar conductores-service/target/conductores-service-1.0.0.jar
    java -jar vehiculos-service/target/vehiculos-service-1.0.0.jar
    java -jar catalogo-service/target/catalogo-service-1.0.0.jar
    java -jar mantenciones-service/target/mantenciones-service-1.0.0.jar
    java -jar viajes-service/target/viajes-service-1.0.0.jar
    java -jar facturacion-service/target/facturacion-service-1.0.0.jar
    java -jar reportes-service/target/reportes-service-1.0.0.jar
    java -jar gateway/target/gateway-1.0.0.jar

Variables de entorno opcionales: `DB_USER` (por defecto root), `DB_PASSWORD`, `DB_HOST`, `JWT_SECRET`, `INTERNAL_KEY`, `SEED_PASSWORD`, `CORS_ALLOWED_ORIGINS`.

El `JWT_SECRET` y el `INTERNAL_KEY` deben ser iguales en todos los servicios.

## Swagger

- auth-service: http://localhost:8081/swagger-ui.html
- usuarios-service: http://localhost:8082/swagger-ui.html
- clientes-service: http://localhost:8083/swagger-ui.html
- conductores-service: http://localhost:8084/swagger-ui.html
- vehiculos-service: http://localhost:8085/swagger-ui.html
- viajes-service: http://localhost:8086/swagger-ui.html
- facturacion-service: http://localhost:8089/swagger-ui.html
- reportes-service: http://localhost:8090/swagger-ui.html
- mantenciones-service: http://localhost:8087/swagger-ui.html
- catalogo-service: http://localhost:8088/swagger-ui.html

## Seguridad

- El login valida credenciales contra usuarios-service mediante una ruta interna protegida con la cabecera `X-Internal-Key`; esa ruta no se publica en el gateway.
- El access token JWT (15 minutos) lleva el id, el rol y los vínculos del usuario, así cada servicio valida la firma sin consultar a otro.
- El refresh token (7 días) se guarda hasheado con SHA-256 en auth_db y rota en cada uso; reutilizar uno revocado cierra todas las sesiones del usuario.
- Las contraseñas se guardan con BCrypt.
- Las operaciones entre servicios usan compensación: si una llamada falla después de otra, se revierte el cambio anterior (por ejemplo al asignar un viaje).
- Los servicios se comunican entre sí por rutas `/internal/**` protegidas con la cabecera `X-Internal-Key`; el gateway no las publica.

## Usuarios de demostración

Se crean al primer arranque de usuarios-service. Contraseña por defecto: `Flota2026!`.

| Usuario | Rol |
|---|---|
| admin | ADMIN |
| supervisor | SUPERVISOR |
| jefe | JEFE |
| mantencion | MANTENIMIENTO |
| andes, sur, robles | CLIENTE |
| hector, marcela, ivan | CONDUCTOR |
