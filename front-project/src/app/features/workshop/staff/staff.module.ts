import { NgModule } from '@angular/core';
import { SharedModule } from '../../../shared/shared.module';
import { SpecialtiesEditorComponent } from './components/specialties-editor.component';
import { StaffFormComponent } from './components/staff-form.component';
import { StaffDetailPage } from './pages/staff-detail/staff-detail.page';
import { StaffListPage } from './pages/staff-list/staff-list.page';
import { StaffRoutingModule } from './staff-routing.module';

/** Personal del taller (solo administrador): invitar, editar, especialidades y estado de la cuenta. */
@NgModule({
  declarations: [StaffListPage, StaffDetailPage, StaffFormComponent, SpecialtiesEditorComponent],
  imports: [SharedModule, StaffRoutingModule],
})
export class StaffModule {}
