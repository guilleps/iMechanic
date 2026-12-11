import { NgModule } from '@angular/core';
import { SharedModule } from '../../../shared/shared.module';
import { VehicleFormComponent } from '../components/vehicle-form.component';
import { CustomerVehiclesRoutingModule } from './customer-vehicles-routing.module';
import { MyVehiclesPage } from './pages/my-vehicles/my-vehicles.page';

/** Vehículos del cliente: agregar, editar y retirar de su cuenta. */
@NgModule({
  declarations: [MyVehiclesPage],
  imports: [SharedModule, CustomerVehiclesRoutingModule, VehicleFormComponent],
})
export class CustomerVehiclesModule {}
