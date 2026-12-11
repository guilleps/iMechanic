import { NgModule } from '@angular/core';
import { SharedModule } from '../../../shared/shared.module';
import { CustomerPickerComponent } from '../../customer/components/customer-picker.component';
import { OrderTableComponent } from '../../order/components/order-table.component';
import { VehicleFormComponent } from '../components/vehicle-form.component';
import { VehicleDetailPage } from './pages/vehicle-detail/vehicle-detail.page';
import { VehicleListPage } from './pages/vehicle-list/vehicle-list.page';
import { WorkshopVehiclesRoutingModule } from './workshop-vehicles-routing.module';

/** Vehículos de los clientes del taller: búsqueda, ficha, edición, cambio de propietario e historial. */
@NgModule({
  declarations: [VehicleListPage, VehicleDetailPage],
  imports: [
    SharedModule,
    WorkshopVehiclesRoutingModule,
    VehicleFormComponent,
    CustomerPickerComponent,
    OrderTableComponent,
  ],
})
export class WorkshopVehiclesModule {}
