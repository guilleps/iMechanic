import { AccountStatus } from '../../../core/auth/session.models';
import { BadgeTone } from '../../../shared/ui/badge.component';

export interface Customer {
  id: number;
  firstName: string;
  lastName: string;
  fullName: string;
  documentNumber: string | null;
  phone: string | null;
  email: string | null;
  /** null: el cliente no tiene cuenta (solo lo registró el taller). */
  accountStatus: AccountStatus | null;
  /** false cuando el cliente administra sus datos con su propia cuenta. */
  editable: boolean;
  createdAt: string;
}

export interface CustomerSummary {
  id: number;
  fullName: string;
  documentNumber: string | null;
  phone: string | null;
  email: string | null;
}

export interface CustomerCreated {
  customer: Customer;
  /** true si ya existía en la plataforma y solo se vinculó al taller. */
  existing: boolean;
}

export interface CustomerCreateRequest {
  firstName: string;
  lastName: string;
  email: string | null;
  documentNumber: string | null;
  phone: string | null;
  sendInvitation: boolean;
}

export interface CustomerUpdateRequest {
  firstName: string;
  lastName: string;
  documentNumber: string | null;
  phone: string | null;
}

export interface CustomerRegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  phone: string | null;
  documentNumber: string | null;
}

export function customerAccountLabel(status: AccountStatus | null): string {
  switch (status) {
    case 'ACTIVE':
      return 'Con cuenta';
    case 'PENDING':
      // Tiene correo pero aún no crea su contraseña (se le haya enviado o no la invitación)
      return 'Cuenta sin activar';
    case 'DISABLED':
      return 'Cuenta desactivada';
    default:
      return 'Sin cuenta';
  }
}

export function customerAccountTone(status: AccountStatus | null): BadgeTone {
  return status === 'ACTIVE' ? 'green' : status === 'PENDING' ? 'yellow' : 'gray';
}
