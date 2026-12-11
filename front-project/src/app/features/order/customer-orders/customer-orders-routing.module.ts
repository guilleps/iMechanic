import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CustomerOrderDetailPage } from './pages/order-detail/customer-order-detail.page';
import { CustomerOrderListPage } from './pages/order-list/customer-order-list.page';

const routes: Routes = [
  { path: '', component: CustomerOrderListPage, title: 'Mis órdenes' },
  { path: ':id', component: CustomerOrderDetailPage, title: 'Orden' },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class CustomerOrdersRoutingModule {}
