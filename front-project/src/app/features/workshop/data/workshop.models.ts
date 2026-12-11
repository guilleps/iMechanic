import { AccountStatus, Role } from '../../../core/auth/session.models';

export interface WorkshopRegisterRequest {
  workshopName: string;
  taxId: string | null;
  address: string;
  workshopPhone: string;
  firstName: string;
  lastName: string;
  email: string;
  password: string;
}

export interface Workshop {
  id: number;
  name: string;
  taxId: string | null;
  address: string;
  phone: string;
  createdAt: string;
}

export interface WorkshopProfileRequest {
  name: string;
  taxId: string | null;
  address: string;
  phone: string;
}

/** Roles que el administrador puede invitar. */
export type InvitableRole = Extract<Role, 'RECEPTIONIST' | 'MECHANIC'>;

export const INVITABLE_ROLES: readonly InvitableRole[] = ['RECEPTIONIST', 'MECHANIC'];

export interface StaffMember {
  id: number;
  firstName: string;
  lastName: string;
  fullName: string;
  email: string;
  phone: string | null;
  role: Role;
  status: AccountStatus;
  createdAt: string;
}

export interface StaffCreateRequest {
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  role: InvitableRole;
}

export interface StaffUpdateRequest {
  firstName: string;
  lastName: string;
  phone: string | null;
}
