import { inject } from '@angular/core';
import { Routes } from '@angular/router';
import { guestGuard, roleGuard } from './core/auth/auth.guards';
import { AuthService } from './core/auth/auth.service';
import { PublicLayoutComponent } from './core/layout/public-layout/public-layout.component';
import { ShellComponent } from './core/layout/shell/shell.component';

/**
 * Rutas de primer nivel. Cada área carga sus módulos de funcionalidad (NgModule) de forma diferida;
 * las páginas sueltas (inicio, 404) son componentes standalone.
 */
export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    canActivate: [guestGuard],
    title: 'Gestión de talleres mecánicos',
    loadComponent: () => import('./pages/landing/landing.page').then((m) => m.LandingPage),
  },
  {
    path: 'auth',
    component: PublicLayoutComponent,
    loadChildren: () => import('./features/auth/auth.module').then((m) => m.AuthModule),
  },
  {
    // Administrador y atención
    path: 'workshop',
    canMatch: [roleGuard('WORKSHOP_ADMIN', 'RECEPTIONIST')],
    component: ShellComponent,
    children: [
      {
        path: '',
        pathMatch: 'full',
        redirectTo: () => (inject(AuthService).isAdmin() ? 'dashboard' : 'orders'),
      },
      {
        path: 'dashboard',
        canMatch: [roleGuard('WORKSHOP_ADMIN')],
        loadChildren: () =>
          import('./features/dashboard/dashboard.module').then((m) => m.DashboardModule),
      },
      {
        path: 'orders',
        loadChildren: () =>
          import('./features/order/workshop-orders/workshop-orders.module').then(
            (m) => m.WorkshopOrdersModule,
          ),
      },
      {
        path: 'customers',
        loadChildren: () =>
          import('./features/customer/workshop-customers/workshop-customers.module').then(
            (m) => m.WorkshopCustomersModule,
          ),
      },
      {
        path: 'vehicles',
        loadChildren: () =>
          import('./features/vehicle/workshop-vehicles/workshop-vehicles.module').then(
            (m) => m.WorkshopVehiclesModule,
          ),
      },
      {
        path: 'catalog',
        loadChildren: () =>
          import('./features/catalog/catalog.module').then((m) => m.CatalogModule),
      },
      {
        path: 'staff',
        canMatch: [roleGuard('WORKSHOP_ADMIN')],
        loadChildren: () =>
          import('./features/workshop/staff/staff.module').then((m) => m.StaffModule),
      },
      {
        path: 'settings',
        loadChildren: () =>
          import('./features/workshop/settings/settings.module').then((m) => m.SettingsModule),
      },
    ],
  },
  {
    path: 'mechanic',
    canMatch: [roleGuard('MECHANIC')],
    component: ShellComponent,
    loadChildren: () =>
      import('./features/order/mechanic-tasks/mechanic-tasks.module').then(
        (m) => m.MechanicTasksModule,
      ),
  },
  {
    path: 'customer',
    canMatch: [roleGuard('CUSTOMER')],
    component: ShellComponent,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'orders' },
      {
        path: 'orders',
        loadChildren: () =>
          import('./features/order/customer-orders/customer-orders.module').then(
            (m) => m.CustomerOrdersModule,
          ),
      },
      {
        path: 'vehicles',
        loadChildren: () =>
          import('./features/vehicle/customer-vehicles/customer-vehicles.module').then(
            (m) => m.CustomerVehiclesModule,
          ),
      },
      {
        path: 'profile',
        loadChildren: () =>
          import('./features/customer/customer-profile/customer-profile.module').then(
            (m) => m.CustomerProfileModule,
          ),
      },
    ],
  },
  {
    path: '**',
    title: 'Página no encontrada',
    loadComponent: () => import('./pages/not-found/not-found.page').then((m) => m.NotFoundPage),
  },
];
