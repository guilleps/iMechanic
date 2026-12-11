import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CustomerCreatePage } from './pages/customer-create/customer-create.page';
import { CustomerDetailPage } from './pages/customer-detail/customer-detail.page';
import { CustomerListPage } from './pages/customer-list/customer-list.page';

const routes: Routes = [
  { path: '', component: CustomerListPage, title: 'Clientes' },
  { path: 'new', component: CustomerCreatePage, title: 'Nuevo cliente' },
  { path: ':id', component: CustomerDetailPage, title: 'Cliente' },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class WorkshopCustomersRoutingModule {}
