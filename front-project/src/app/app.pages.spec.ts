import { Role } from './core/auth/session.models';
import { RouteTest, startApp } from './testing/route-testing';

const EMPTY_PAGE = { content: [], page: 0, size: 20, totalElements: 0, totalPages: 0 };

interface PageCase {
  role: Role;
  url: string;
  responses: Record<string, object>;
  expected: string;
}

/** Cada página se dibuja con datos reales de su API sin errores en la plantilla. */
const CASES: PageCase[] = [
  {
    role: 'WORKSHOP_ADMIN',
    url: '/workshop/orders/history',
    responses: { '/api/workshop/orders': EMPTY_PAGE },
    expected: 'No hay órdenes con esos filtros',
  },
  {
    role: 'WORKSHOP_ADMIN',
    url: '/workshop/customers',
    responses: { '/api/workshop/customers': EMPTY_PAGE },
    expected: 'Aún no tienes clientes',
  },
  {
    role: 'WORKSHOP_ADMIN',
    url: '/workshop/customers/new',
    responses: {},
    expected: 'Registrar cliente',
  },
  {
    role: 'WORKSHOP_ADMIN',
    url: '/workshop/vehicles',
    responses: { '/api/workshop/vehicles': EMPTY_PAGE },
    expected: 'Aún no hay vehículos',
  },
  {
    role: 'WORKSHOP_ADMIN',
    url: '/workshop/catalog',
    responses: {
      '/api/workshop/services': [
        {
          id: 1,
          name: 'Cambio de aceite',
          description: null,
          category: 'MAINTENANCE',
          basePrice: 120,
          active: true,
          steps: ['Drenar'],
          createdAt: '',
          updatedAt: '',
        },
      ],
    },
    expected: 'Cambio de aceite',
  },
  { role: 'WORKSHOP_ADMIN', url: '/workshop/catalog/new', responses: {}, expected: 'Sin pasos' },
  {
    role: 'WORKSHOP_ADMIN',
    url: '/workshop/catalog/templates',
    responses: { '/api/workshop/service-templates': [] },
    expected: 'No hay plantillas',
  },
  {
    role: 'WORKSHOP_ADMIN',
    url: '/workshop/staff',
    responses: { '/api/workshop/staff': [] },
    expected: 'Todavía no hay personal',
  },
  {
    role: 'WORKSHOP_ADMIN',
    url: '/workshop/settings',
    responses: {
      '/api/workshop/profile': {
        id: 1,
        name: 'Taller Central',
        taxId: null,
        address: 'Av. 1',
        phone: '014445555',
        createdAt: '2026-01-01T00:00:00Z',
      },
    },
    expected: 'Cambiar contraseña',
  },
  {
    role: 'MECHANIC',
    url: '/mechanic',
    responses: { '/api/mechanic/tasks': [] },
    expected: 'No tienes tareas pendientes',
  },
  {
    role: 'MECHANIC',
    url: '/mechanic/tasks/history',
    responses: { '/api/mechanic/tasks/completed': EMPTY_PAGE },
    expected: 'Aún no terminas ninguna tarea',
  },
  {
    role: 'MECHANIC',
    url: '/mechanic/profile',
    responses: {
      '/api/mechanic/profile': {
        id: 10,
        firstName: 'Luis',
        lastName: 'Rojas',
        email: 'luis@taller.test',
        phone: null,
        workshopName: 'Taller Central',
        specialties: [{ id: 1, name: 'Frenos', category: 'REPAIR', active: true }],
        pendingTasks: 1,
        inProgressTasks: 2,
        completedTasks: 3,
      },
    },
    expected: 'Frenos',
  },
  {
    role: 'CUSTOMER',
    url: '/customer',
    responses: { '/api/customer/orders': EMPTY_PAGE },
    expected: 'No hay órdenes',
  },
  {
    role: 'CUSTOMER',
    url: '/customer/vehicles',
    responses: { '/api/customer/vehicles': [] },
    expected: 'Aún no tienes vehículos',
  },
  {
    role: 'CUSTOMER',
    url: '/customer/profile',
    responses: {
      '/api/customer/profile': {
        id: 4,
        firstName: 'Carla',
        lastName: 'Díaz',
        fullName: 'Carla Díaz',
        documentNumber: null,
        phone: null,
        email: 'carla@correo.test',
        accountStatus: 'ACTIVE',
        editable: false,
        createdAt: '2026-01-01T00:00:00Z',
      },
    },
    expected: 'carla@correo.test',
  },
];

describe('páginas', () => {
  let app: RouteTest | undefined;

  afterEach(() => app?.backend.verify());

  for (const page of CASES) {
    it(`${page.role} ve ${page.url}`, async () => {
      app = await startApp(page.role);
      await app.harness.navigateByUrl(page.url);
      await app.respond(page.responses);
      expect(app.text()).toContain(page.expected);
    });
  }
});
