import { CustomerSummary } from '../../customer/data/customer.models';

export type VehicleType = 'CAR' | 'SUV' | 'PICKUP' | 'VAN' | 'MOTORCYCLE' | 'TRUCK' | 'OTHER';

export const VEHICLE_TYPES: readonly VehicleType[] = [
  'CAR',
  'SUV',
  'PICKUP',
  'VAN',
  'MOTORCYCLE',
  'TRUCK',
  'OTHER',
];

export const VEHICLE_TYPE_LABELS: Record<VehicleType, string> = {
  CAR: 'Auto',
  SUV: 'SUV',
  PICKUP: 'Pickup',
  VAN: 'Van / furgoneta',
  MOTORCYCLE: 'Moto',
  TRUCK: 'Camión',
  OTHER: 'Otro',
};

export interface Vehicle {
  id: number;
  plate: string;
  brand: string;
  model: string;
  modelId: number | null;
  year: number | null;
  color: string | null;
  type: VehicleType;
  /** false: el propietario lo retiró de su cuenta. */
  active: boolean;
  owner: CustomerSummary;
  createdAt: string;
}

export interface VehicleLookup {
  vehicle: Vehicle;
  /** false: el propietario no es cliente del taller (solo se muestra su nombre). */
  ownerLinked: boolean;
}

/** modelId del catálogo, o marca y modelo escritos a mano. */
export interface VehicleRequest {
  plate: string;
  modelId: number | null;
  brand: string | null;
  model: string | null;
  year: number | null;
  color: string | null;
  type: VehicleType;
}

export interface Brand {
  id: number;
  name: string;
}

export interface VehicleModel {
  id: number;
  name: string;
}

export interface VehicleSearch {
  q?: string | null;
  customerId?: number | null;
  includeArchived?: boolean;
  page?: number;
  size?: number;
}
