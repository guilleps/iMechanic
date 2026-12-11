import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { OrderTableComponent } from '../order/components/order-table.component';
import { DashboardRoutingModule } from './dashboard-routing.module';
import { DashboardPage } from './pages/dashboard/dashboard.page';

/** Panel del administrador: órdenes activas, ingresos, carga de mecánicos y últimas órdenes. */
@NgModule({
  declarations: [DashboardPage],
  imports: [SharedModule, DashboardRoutingModule, OrderTableComponent],
})
export class DashboardModule {}
