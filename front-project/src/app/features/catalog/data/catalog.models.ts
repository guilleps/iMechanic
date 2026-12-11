import { BadgeTone } from '../../../shared/ui/badge.component';

export type ServiceCategory = 'MAINTENANCE' | 'REPAIR' | 'DIAGNOSTIC' | 'OTHER';

export const SERVICE_CATEGORIES: readonly ServiceCategory[] = [
  'MAINTENANCE',
  'REPAIR',
  'DIAGNOSTIC',
  'OTHER',
];

export const SERVICE_CATEGORY_LABELS: Record<ServiceCategory, string> = {
  MAINTENANCE: 'Mantenimiento',
  REPAIR: 'Reparación',
  DIAGNOSTIC: 'Diagnóstico',
  OTHER: 'Otro',
};

export const SERVICE_CATEGORY_TONES: Record<ServiceCategory, BadgeTone> = {
  MAINTENANCE: 'blue',
  REPAIR: 'orange',
  DIAGNOSTIC: 'yellow',
  OTHER: 'gray',
};

/** Máximo de pasos del checklist de un servicio (igual que el backend). */
export const MAX_SERVICE_STEPS = 30;

export interface ServiceOffering {
  id: number;
  name: string;
  description: string | null;
  category: ServiceCategory;
  basePrice: number;
  active: boolean;
  steps: string[];
  createdAt: string;
  updatedAt: string;
}

export interface ServiceOfferingRequest {
  name: string;
  description: string | null;
  category: ServiceCategory;
  basePrice: number;
  steps: string[];
}

export interface ServiceSummary {
  id: number;
  name: string;
  category: ServiceCategory;
  active: boolean;
}

export interface ServiceTemplate {
  id: number;
  name: string;
  description: string | null;
  category: ServiceCategory;
  steps: string[];
  /** El taller ya lo agregó a su catálogo. */
  imported: boolean;
}

export interface ServiceFilter {
  active?: boolean | null;
  category?: ServiceCategory | null;
  q?: string | null;
}
