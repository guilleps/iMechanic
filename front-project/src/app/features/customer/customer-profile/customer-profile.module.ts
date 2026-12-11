import { NgModule } from '@angular/core';
import { SharedModule } from '../../../shared/shared.module';
import { ChangePasswordFormComponent } from '../../auth/components/change-password-form.component';
import { CustomerProfileRoutingModule } from './customer-profile-routing.module';
import { CustomerProfilePage } from './pages/profile/customer-profile.page';

/** Datos y contraseña del cliente. */
@NgModule({
  declarations: [CustomerProfilePage],
  imports: [SharedModule, CustomerProfileRoutingModule, ChangePasswordFormComponent],
})
export class CustomerProfileModule {}
