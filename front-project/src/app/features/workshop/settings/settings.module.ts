import { NgModule } from '@angular/core';
import { SharedModule } from '../../../shared/shared.module';
import { ChangePasswordFormComponent } from '../../auth/components/change-password-form.component';
import { SettingsPage } from './pages/settings/settings.page';
import { SettingsRoutingModule } from './settings-routing.module';

/** Datos del taller y de la cuenta propia. */
@NgModule({
  declarations: [SettingsPage],
  imports: [SharedModule, SettingsRoutingModule, ChangePasswordFormComponent],
})
export class SettingsModule {}
