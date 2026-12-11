import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { VehicleDetailPage } from './pages/vehicle-detail/vehicle-detail.page';
import { VehicleListPage } from './pages/vehicle-list/vehicle-list.page';

const routes: Routes = [
  { path: '', component: VehicleListPage, title: 'Vehículos' },
  { path: ':id', component: VehicleDetailPage, title: 'Vehículo' },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class WorkshopVehiclesRoutingModule {}
