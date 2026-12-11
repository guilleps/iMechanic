import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { OrderBoardPage } from './pages/order-board/order-board.page';
import { OrderCreatePage } from './pages/order-create/order-create.page';
import { OrderDetailPage } from './pages/order-detail/order-detail.page';
import { OrderHistoryPage } from './pages/order-history/order-history.page';

const routes: Routes = [
  { path: '', component: OrderBoardPage, title: 'Órdenes' },
  { path: 'history', component: OrderHistoryPage, title: 'Historial de órdenes' },
  { path: 'new', component: OrderCreatePage, title: 'Nueva orden' },
  { path: ':id', component: OrderDetailPage, title: 'Orden' },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class WorkshopOrdersRoutingModule {}
