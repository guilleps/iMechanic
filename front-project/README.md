# iMechanic · Frontend

Angular 22 (zoneless, señales) + Tailwind CSS 4. Consume la API de `../back-project`.

## Requisitos

- Node.js **22.22.3** o superior (`nvm use` toma la versión de `.nvmrc`).
- El backend corriendo en `http://localhost:8080` (ver `../back-project/README.md`).

## Comandos

```bash
npm install
npm start        # http://localhost:4200 (proxy de /api y /media al backend)
npm test         # pruebas con Vitest
npm run e2e      # prueba end-to-end de la API (ver abajo)
npm run build    # compilación de producción en dist/
```

### Prueba end-to-end (`e2e/api-e2e.mjs`)

Recorre los 79 endpoints con todos los roles, a través del proxy de `npm start`, como el navegador:
cookies de sesión, token CSRF y enlaces de los correos (los lee de Mailpit). Además compara cada
respuesta con las interfaces TypeScript del frontend y verifica permisos por rol y el aislamiento
entre talleres. Necesita frontend, backend y `docker compose up` (base de datos y Mailpit).

Cada ejecución crea datos nuevos (correos `@e2e.imechanic.test`). El backend limita los registros
a 10 por hora por IP y cada ejecución usa 4: no se puede correr más de 2 veces seguidas por hora.

En desarrollo, `proxy.conf.json` envía `/api` y `/media` al backend: el frontend y la API
comparten origen, así las cookies de sesión (HttpOnly) y el token CSRF funcionan sin CORS.
En producción, servir el frontend y la API bajo el mismo dominio.

## Estructura

La app sigue los mismos módulos que el backend:

```
src/app/
├── core/          Servicios únicos: sesión, HTTP (interceptores), layout, avisos, rutas.
├── shared/        Piezas standalone reutilizables (UI, pipes, validadores) + SharedModule.
├── pages/         Páginas sueltas standalone (inicio, 404).
├── features/      Una carpeta por módulo del backend:
│   ├── auth/      login, registro, confirmación, contraseña
│   ├── workshop/  staff (personal) y settings (datos del taller)
│   ├── catalog/   servicios, plantillas y especialidades
│   ├── customer/  clientes del taller y perfil del cliente
│   ├── vehicle/   vehículos del taller y del cliente
│   ├── order/     órdenes del taller, tareas del mecánico y órdenes del cliente
│   └── dashboard/ panel del administrador
└── testing/       Datos y utilidades para las pruebas.
```

Dentro de cada funcionalidad:

- `data/`: modelos (`*.models.ts`) y un servicio por controlador del backend (`*.api.ts`).
- `components/`: componentes **standalone** que se reutilizan entre módulos
  (p. ej. `vehicle-form`, `customer-picker`, `evidence-gallery`).
- Submódulos por área (`workshop-orders/`, `mechanic-tasks/`...): un **NgModule** con su
  `*-routing.module.ts`, cargado de forma diferida, que declara sus páginas (`standalone: false`)
  e importa `SharedModule` y los componentes standalone que usa.

Convenciones:

- Datos con `rxResource`; formularios reactivos tipados; detección de cambios OnPush (por defecto).
- Parámetros de ruta como `input()` (`withComponentInputBinding`).
- Acceso por rol con `roleGuard(...)` en `canMatch`: un rol sin permiso ni descarga el módulo.
- Rutas centralizadas en `core/routing/app-paths.ts` (los correos del backend enlazan a algunas).
- Colores de la marca en `src/styles.css` (`@theme`): amarillo `#fed338`, naranja `#f7941f`,
  rojo `#d82733`.
