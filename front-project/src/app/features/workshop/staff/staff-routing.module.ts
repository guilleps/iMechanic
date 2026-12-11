import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { StaffDetailPage } from './pages/staff-detail/staff-detail.page';
import { StaffListPage } from './pages/staff-list/staff-list.page';

const routes: Routes = [
  { path: '', component: StaffListPage, title: 'Personal' },
  { path: ':id', component: StaffDetailPage, title: 'Personal' },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class StaffRoutingModule {}
