import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { roleGuard } from '../../core/auth/auth.guards';
import { ServiceFormPage } from './pages/service-form/service-form.page';
import { ServicesListPage } from './pages/services-list/services-list.page';
import { TemplatesPage } from './pages/templates/templates.page';

const adminOnly = roleGuard('WORKSHOP_ADMIN');

const routes: Routes = [
  { path: '', component: ServicesListPage, title: 'Servicios' },
  {
    path: 'templates',
    component: TemplatesPage,
    canMatch: [adminOnly],
    title: 'Plantillas de servicios',
  },
  { path: 'new', component: ServiceFormPage, canMatch: [adminOnly], title: 'Nuevo servicio' },
  { path: ':id', component: ServiceFormPage, canMatch: [adminOnly], title: 'Editar servicio' },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class CatalogRoutingModule {}
