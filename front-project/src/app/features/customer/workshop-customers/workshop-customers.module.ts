import { NgModule } from '@angular/core';
import { SharedModule } from '../../../shared/shared.module';
import { OrderTableComponent } from '../../order/components/order-table.component';
import { VehicleFormComponent } from '../../vehicle/components/vehicle-form.component';
import { CustomerFormComponent } from '../components/customer-form.component';
import { CustomerCreatePage } from './pages/customer-create/customer-create.page';
import { CustomerDetailPage } from './pages/customer-detail/customer-detail.page';
import { CustomerListPage } from './pages/customer-list/customer-list.page';
import { WorkshopCustomersRoutingModule } from './workshop-customers-routing.module';

/** Clientes del taller: búsqueda, registro, edición, invitación, vehículos y órdenes. */
@NgModule({
  declarations: [CustomerListPage, CustomerCreatePage, CustomerDetailPage],
  imports: [
    SharedModule,
    WorkshopCustomersRoutingModule,
    CustomerFormComponent,
    VehicleFormComponent,
    OrderTableComponent,
  ],
})
export class WorkshopCustomersModule {}
