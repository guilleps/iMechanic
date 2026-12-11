import { PersonRef } from '../../../core/http/api.types';
import { BadgeTone } from '../../../shared/ui/badge.component';
import { ServiceCategory, ServiceSummary } from '../../catalog/data/catalog.models';
import { CustomerSummary } from '../../customer/data/customer.models';
import { VehicleType } from '../../vehicle/data/vehicle.models';

// ------------------------------------------------------------------ estados

export type OrderStatus = 'OPEN' | 'IN_PROGRESS' | 'READY' | 'DELIVERED' | 'CANCELLED';

export const ORDER_STATUSES: readonly OrderStatus[] = [
  'OPEN',
  'IN_PROGRESS',
  'READY',
  'DELIVERED',
  'CANCELLED',
];

export const ORDER_STATUS_LABELS: Record<OrderStatus, string> = {
  OPEN: 'Abierta',
  IN_PROGRESS: 'En progreso',
  READY: 'Lista para entregar',
  DELIVERED: 'Entregada',
  CANCELLED: 'Cancelada',
};

export const ORDER_STATUS_TONES: Record<OrderStatus, BadgeTone> = {
  OPEN: 'yellow',
  IN_PROGRESS: 'orange',
  READY: 'green',
  DELIVERED: 'blue',
  CANCELLED: 'gray',
};

/** Entregada o cancelada: la orden ya no cambia. */
export function isClosedOrder(status: OrderStatus): boolean {
  return status === 'DELIVERED' || status === 'CANCELLED';
}

/** Siempre tres estados por servicio, tenga o no checklist. */
export type ItemStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED';

export const ITEM_STATUS_LABELS: Record<ItemStatus, string> = {
  PENDING: 'Pendiente',
  IN_PROGRESS: 'En progreso',
  COMPLETED: 'Terminado',
};

export const ITEM_STATUS_TONES: Record<ItemStatus, BadgeTone> = {
  PENDING: 'yellow',
  IN_PROGRESS: 'orange',
  COMPLETED: 'green',
};

export type OrderEventType =
  | 'CREATED'
  | 'UPDATED'
  | 'ITEM_ADDED'
  | 'ITEM_REMOVED'
  | 'MECHANIC_ASSIGNED'
  | 'ITEM_STARTED'
  | 'ITEM_COMPLETED'
  | 'EVIDENCE_ADDED'
  | 'READY'
  | 'DELIVERED'
  | 'CANCELLED';

// ------------------------------------------------------------------ órdenes

export interface OrderSummary {
  id: number;
  code: string;
  status: OrderStatus;
  progress: number;
  workshopName: string;
  plate: string;
  vehicleName: string;
  customerName: string;
  itemCount: number;
  totalAmount: number;
  createdAt: string;
  readyAt: string | null;
  deliveredAt: string | null;
}

export interface OrderWorkshopInfo {
  id: number;
  name: string;
  taxId: string | null;
  address: string;
  phone: string;
}

export interface OrderVehicleInfo {
  id: number;
  plate: string;
  brand: string;
  model: string;
  year: number | null;
  color: string | null;
  type: VehicleType;
}

export interface OrderStep {
  id: number;
  position: number;
  name: string;
  completed: boolean;
  completedAt: string | null;
}

export interface OrderItem {
  id: number;
  serviceId: number;
  serviceName: string;
  category: ServiceCategory;
  price: number;
  status: ItemStatus;
  progress: number;
  mechanic: PersonRef | null;
  steps: OrderStep[];
  startedAt: string | null;
  completedAt: string | null;
}

export interface Evidence {
  id: number;
  /** null: foto de la orden (recepción o entrega); si no, del servicio. */
  itemId: number | null;
  url: string;
  contentType: string;
  description: string | null;
  uploadedBy: PersonRef | null;
  createdAt: string;
}

export interface OrderDetail {
  id: number;
  code: string;
  status: OrderStatus;
  progress: number;
  description: string | null;
  mileage: number | null;
  totalAmount: number;
  workshop: OrderWorkshopInfo;
  vehicle: OrderVehicleInfo;
  customer: CustomerSummary;
  createdBy: PersonRef | null;
  items: OrderItem[];
  evidences: Evidence[];
  createdAt: string;
  readyAt: string | null;
  deliveredAt: string | null;
  cancelledAt: string | null;
  cancelReason: string | null;
}

export interface OrderEvent {
  id: number;
  type: OrderEventType;
  message: string;
  actorName: string | null;
  itemId: number | null;
  createdAt: string;
}

export interface OrderBoard {
  open: OrderSummary[];
  inProgress: OrderSummary[];
  ready: OrderSummary[];
}

export interface OrderSearch {
  status?: OrderStatus | null;
  plate?: string | null;
  vehicleId?: number | null;
  customerId?: number | null;
  /** yyyy-MM-dd */
  from?: string | null;
  to?: string | null;
  page?: number;
  size?: number;
}

export interface MechanicOption {
  id: number;
  fullName: string;
  openTasks: number;
}

export interface OrderItemRequest {
  serviceId: number;
  /** null: se asigna al especialista con menos tareas abiertas. */
  mechanicId: number | null;
}

export interface CreateOrderRequest {
  vehicleId: number;
  description: string | null;
  mileage: number | null;
  items: OrderItemRequest[];
}

export interface UpdateOrderRequest {
  description: string | null;
  mileage: number | null;
}

/** Máximo de servicios por orden (igual que el backend). */
export const MAX_ORDER_ITEMS = 20;

// ------------------------------------------------------------------ mecánico

export interface MechanicTaskSummary {
  id: number;
  orderId: number;
  orderCode: string;
  plate: string;
  vehicleName: string;
  serviceName: string;
  category: ServiceCategory;
  status: ItemStatus;
  progress: number;
  totalSteps: number;
  completedSteps: number;
  createdAt: string;
  startedAt: string | null;
  completedAt: string | null;
}

export interface MechanicTask {
  id: number;
  orderId: number;
  orderCode: string;
  orderStatus: OrderStatus;
  orderDescription: string | null;
  mileage: number | null;
  vehicle: OrderVehicleInfo;
  serviceName: string;
  category: ServiceCategory;
  status: ItemStatus;
  progress: number;
  steps: OrderStep[];
  evidences: Evidence[];
  createdAt: string;
  startedAt: string | null;
  completedAt: string | null;
}

export interface MechanicProfile {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  workshopName: string;
  specialties: ServiceSummary[];
  pendingTasks: number;
  inProgressTasks: number;
  completedTasks: number;
}
