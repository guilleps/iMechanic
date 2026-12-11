import { IconName } from '../../shared/ui/icon.component';
import { Role } from '../auth/session.models';
import { URLS } from '../routing/app-paths';

export interface NavItem {
  label: string;
  icon: IconName;
  link: string;
  /** Si se indica, solo esos roles ven la opción. */
  roles?: readonly Role[];
}

const WORKSHOP_NAV: NavItem[] = [
  { label: 'Resumen', icon: 'chart', link: URLS.workshop.dashboard, roles: ['WORKSHOP_ADMIN'] },
  { label: 'Órdenes', icon: 'clipboard', link: URLS.workshop.board },
  { label: 'Clientes', icon: 'users', link: URLS.workshop.customers },
  { label: 'Vehículos', icon: 'car', link: URLS.workshop.vehicles },
  { label: 'Servicios', icon: 'tag', link: URLS.workshop.services },
  { label: 'Personal', icon: 'user-plus', link: URLS.workshop.staff, roles: ['WORKSHOP_ADMIN'] },
  { label: 'Mi taller', icon: 'settings', link: URLS.workshop.settings },
];

const MECHANIC_NAV: NavItem[] = [
  { label: 'Mis tareas', icon: 'tool', link: URLS.mechanic.tasks },
  { label: 'Mi perfil', icon: 'user', link: URLS.mechanic.profile },
];

const CUSTOMER_NAV: NavItem[] = [
  { label: 'Mis órdenes', icon: 'clipboard', link: URLS.customer.orders },
  { label: 'Mis vehículos', icon: 'car', link: URLS.customer.vehicles },
  { label: 'Mi perfil', icon: 'user', link: URLS.customer.profile },
];

/** Menú lateral según el rol de la sesión. */
export function navItemsFor(role: Role): NavItem[] {
  const items =
    role === 'MECHANIC' ? MECHANIC_NAV : role === 'CUSTOMER' ? CUSTOMER_NAV : WORKSHOP_NAV;
  return items.filter((item) => !item.roles || item.roles.includes(role));
}
