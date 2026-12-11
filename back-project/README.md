# iMechanic API

Backend de iMechanic: gestión de talleres mecánicos (clientes, vehículos, órdenes de servicio con checklist y fotos) y portal para que el cliente siga el avance de su vehículo.

Spring Boot 4 · Java 21 · MySQL 8 · Flyway · Spring Security (JWT en cookies HttpOnly).

## Puesta en marcha

```bash
# 1. Base de datos (MySQL en el puerto 3306) y correo de pruebas (Mailpit en http://localhost:8026)
cd ..            # carpeta iMechanic
docker compose up -d

# 2. Variables locales
cd back-project
cp .env.example .env          # completa JWT_SECRET con: openssl rand -base64 48

# 3. Arrancar (perfil dev por defecto)
./mvnw spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html (solo en el perfil `dev`). Inicia sesión con `POST /api/auth/login`: la cookie queda guardada en el navegador.
- Los correos (confirmación, invitaciones, "tu vehículo está listo") llegan a Mailpit.
- Flyway crea el esquema y carga el catálogo de marcas y modelos y las plantillas de servicios. Hibernate solo valida (`ddl-auto=validate`).

## Tests

```bash
./mvnw test
```

Usan la base `imechanic_test` del mismo MySQL de Docker; se vacía y se vuelve a migrar al iniciar. Los correos se capturan en memoria y el reloj se puede adelantar (`MutableClock`).

## Estructura

Un paquete por módulo de negocio; cada módulo tiene las mismas capas:

```
com.imechanic.back_project
├── common      Infraestructura compartida: seguridad, errores (RFC 9457), correo, almacenamiento de fotos,
│               rate limiting, paginación, validaciones
├── auth        Cuentas, inicio de sesión, sesiones (refresh token), enlaces por correo
├── workshop    Taller, registro de talleres y personal
├── catalog     Servicios del taller (precio y checklist), plantillas y especialidades de los mecánicos
├── customer    Clientes (compartidos entre talleres) y su vínculo con cada taller
├── vehicle     Vehículos y catálogo de marcas y modelos
├── order       Órdenes, servicios de la orden, checklist, fotos, historial y avisos
└── dashboard   Indicadores del administrador

<módulo>
├── controller          REST (+ request/ y response/: records)
├── entity              JPA, con sus reglas de negocio (sin setters públicos)
├── enumeration
├── mapper              entidad → respuesta
├── repository
└── service             interfaces (+ impl/)
```

Las dependencias van en un solo sentido: `common ← auth ← workshop ← catalog ← customer ← vehicle ← order ← dashboard`. Cuando un módulo de abajo necesita algo de uno de arriba, define una interfaz que el de arriba implementa:

| Interfaz | Definida en | Implementada en | Para qué |
|---|---|---|---|
| `SessionValidator` | common | auth | Cada petición comprueba que la sesión siga abierta y la cuenta activa |
| `AccountProfileResolver` | auth | workshop, customer | Datos de la persona detrás de una cuenta (nombre, taller) |
| `StaffUsageChecker` | workshop | order | No borrar personal con historial; no desactivar mecánicos con tareas abiertas |

## Roles

| Rol | Puede |
|---|---|
| `WORKSHOP_ADMIN` | Todo lo del taller: datos del taller, personal, catálogo de servicios, especialidades, indicadores, y lo mismo que atención |
| `RECEPTIONIST` | Atención al cliente: clientes, vehículos, órdenes (abrir, agregar o quitar servicios, reasignar mecánico, fotos de recepción, entregar, cancelar) |
| `MECHANIC` | Sus tareas: iniciar, marcar el checklist, subir fotos, terminar |
| `CUSTOMER` | Su perfil, sus vehículos y sus órdenes en todos los talleres |

Las rutas reflejan el rol: `/api/workshop/**`, `/api/mechanic/**`, `/api/customer/**`. El taller siempre sale del token, nunca de la URL: un taller no puede ver datos de otro (responde 404).

## Reglas de las órdenes

- Cada servicio de la orden pasa siempre por **pendiente → en progreso → terminado**. El checklist es opcional; si existe, debe completarse para terminar.
- El estado de la orden se deriva de sus servicios: todos pendientes = `OPEN`; alguno iniciado = `IN_PROGRESS`; todos terminados = `READY` (se avisa al cliente por correo). `DELIVERED` y `CANCELLED` son acciones explícitas; solo se cancela si nada empezó.
- Al agregarse, cada servicio copia nombre, precio base y checklist del catálogo: cambiar el catálogo no altera órdenes registradas.
- Un vehículo tiene a lo sumo una orden activa por taller. El mecánico debe tener la especialidad; si no se indica, se asigna al especialista con menos tareas abiertas.
- Toda modificación bloquea la fila de la orden (`OrderLocks`), así dos mecánicos que terminan a la vez no pierden el paso a `READY`.

## Seguridad

- Token de acceso JWT (15 min) y refresh token opaco y rotativo (7 días) en cookies HttpOnly. El refresh se guarda con hash; reutilizar uno ya rotado cierra la sesión.
- CSRF con cookie `XSRF-TOKEN` + cabecera `X-XSRF-TOKEN` (`GET /api/auth/csrf` devuelve el token).
- Registro con confirmación de correo; el personal y los clientes registrados por un taller reciben una invitación para crear su contraseña.
- 5 intentos fallidos bloquean el correo 15 minutos; límites por IP en los endpoints públicos.
- Las fotos se validan por su contenido (JPEG, PNG, WEBP), no por la extensión.
