import { BadgeTone } from '../../shared/ui/badge.component';
import { AccountStatus, Role } from './session.models';

export const ROLE_LABELS: Record<Role, string> = {
  WORKSHOP_ADMIN: 'Administrador',
  RECEPTIONIST: 'Atención',
  MECHANIC: 'Mecánico',
  CUSTOMER: 'Cliente',
};

export const ACCOUNT_STATUS_LABELS: Record<AccountStatus, string> = {
  PENDING: 'Invitación pendiente',
  ACTIVE: 'Activa',
  DISABLED: 'Desactivada',
};

export const ACCOUNT_STATUS_TONES: Record<AccountStatus, BadgeTone> = {
  PENDING: 'yellow',
  ACTIVE: 'green',
  DISABLED: 'gray',
};

/** Página de inicio de cada rol después de iniciar sesión. */
export function homeUrlFor(role: Role): string {
  switch (role) {
    case 'WORKSHOP_ADMIN':
      return '/workshop/dashboard';
    case 'RECEPTIONIST':
      return '/workshop/orders';
    case 'MECHANIC':
      return '/mechanic/tasks';
    case 'CUSTOMER':
      return '/customer/orders';
  }
}

/** Solo permite volver a rutas internas del área del rol (evita redirecciones abiertas). */
export function safeReturnUrl(returnUrl: string | null | undefined, role: Role): string {
  if (!returnUrl || !returnUrl.startsWith('/') || returnUrl.startsWith('//')) {
    return homeUrlFor(role);
  }
  const area = role === 'MECHANIC' ? '/mechanic' : role === 'CUSTOMER' ? '/customer' : '/workshop';
  return returnUrl.startsWith(area) ? returnUrl : homeUrlFor(role);
}
