import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { MyVehiclesPage } from './pages/my-vehicles/my-vehicles.page';

const routes: Routes = [{ path: '', component: MyVehiclesPage, title: 'Mis vehículos' }];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class CustomerVehiclesRoutingModule {}
