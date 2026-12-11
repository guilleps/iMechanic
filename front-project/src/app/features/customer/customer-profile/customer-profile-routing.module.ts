import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CustomerProfilePage } from './pages/profile/customer-profile.page';

const routes: Routes = [{ path: '', component: CustomerProfilePage, title: 'Mi perfil' }];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class CustomerProfileRoutingModule {}
