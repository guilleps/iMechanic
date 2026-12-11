import { AuthSessionResponse, Role } from '../core/auth/session.models';
import { Dashboard } from '../features/dashboard/data/dashboard.models';
import {
  MechanicTask,
  OrderBoard,
  OrderDetail,
  OrderEvent,
} from '../features/order/data/order.models';

/** Datos de prueba con la misma forma que las respuestas del backend. */
export function sessionFor(role: Role): AuthSessionResponse {
  const staff = role !== 'CUSTOMER';
  return {
    userId: 1,
    email: 'persona@taller.test',
    role,
    profile: {
      profileId: 10,
      firstName: 'Ana',
      lastName: 'Pérez',
      workshopId: staff ? 1 : null,
      workshopName: staff ? 'Taller Central' : null,
    },
    accessExpiresAt: '2030-01-01T00:00:00Z',
    sessionExpiresAt: '2030-01-01T00:00:00Z',
  };
}

export const EMPTY_BOARD: OrderBoard = { open: [], inProgress: [], ready: [] };

export const DASHBOARD: Dashboard = {
  openOrders: 2,
  inProgressOrders: 1,
  readyOrders: 1,
  vehiclesInWorkshop: 4,
  deliveredToday: 3,
  revenueToday: 450,
  deliveredThisMonth: 20,
  revenueThisMonth: 8200.5,
  customers: 35,
  mechanics: [{ id: 10, fullName: 'Luis Rojas', openTasks: 3 }],
  recentOrders: [],
};

export const VEHICLE_INFO = {
  id: 3,
  plate: 'ABC-123',
  brand: 'Toyota',
  model: 'Yaris',
  year: 2018,
  color: 'Rojo',
  type: 'CAR' as const,
};

export function mechanicTask(overrides: Partial<MechanicTask> = {}): MechanicTask {
  return {
    id: 5,
    orderId: 7,
    orderCode: 'OT-000007',
    orderStatus: 'IN_PROGRESS',
    orderDescription: 'Ruido al frenar',
    mileage: 52000,
    vehicle: VEHICLE_INFO,
    serviceName: 'Cambio de pastillas',
    category: 'REPAIR',
    status: 'IN_PROGRESS',
    progress: 50,
    steps: [
      {
        id: 1,
        position: 1,
        name: 'Desmontar ruedas',
        completed: true,
        completedAt: '2026-12-10T10:00:00Z',
      },
      { id: 2, position: 2, name: 'Cambiar pastillas', completed: false, completedAt: null },
    ],
    evidences: [],
    createdAt: '2026-12-10T09:00:00Z',
    startedAt: '2026-12-10T09:30:00Z',
    completedAt: null,
    ...overrides,
  };
}

export function orderDetail(overrides: Partial<OrderDetail> = {}): OrderDetail {
  return {
    id: 7,
    code: 'OT-000007',
    status: 'READY',
    progress: 100,
    description: 'Ruido al frenar',
    mileage: 52000,
    totalAmount: 180,
    workshop: {
      id: 1,
      name: 'Taller Central',
      taxId: null,
      address: 'Av. Principal 123',
      phone: '014445555',
    },
    vehicle: VEHICLE_INFO,
    customer: {
      id: 4,
      fullName: 'Carla Díaz',
      documentNumber: null,
      phone: '999888777',
      email: null,
    },
    createdBy: { id: 2, fullName: 'Ana Pérez' },
    items: [
      {
        id: 5,
        serviceId: 9,
        serviceName: 'Cambio de pastillas',
        category: 'REPAIR',
        price: 180,
        status: 'COMPLETED',
        progress: 100,
        mechanic: { id: 10, fullName: 'Luis Rojas' },
        steps: [],
        startedAt: '2026-12-10T09:30:00Z',
        completedAt: '2026-12-10T11:00:00Z',
      },
    ],
    evidences: [],
    createdAt: '2026-12-10T09:00:00Z',
    readyAt: '2026-12-10T11:00:00Z',
    deliveredAt: null,
    cancelledAt: null,
    cancelReason: null,
    ...overrides,
  };
}

export const TIMELINE: OrderEvent[] = [
  {
    id: 1,
    type: 'CREATED',
    message: 'Orden creada',
    actorName: 'Ana Pérez',
    itemId: null,
    createdAt: '2026-12-10T09:00:00Z',
  },
];
