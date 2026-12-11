import { NgModule } from '@angular/core';
import { SharedModule } from '../../../shared/shared.module';
import { ChangePasswordFormComponent } from '../../auth/components/change-password-form.component';
import { EvidenceGalleryComponent } from '../components/evidence-gallery.component';
import { ItemStatusBadgeComponent } from '../components/order-status-badge.component';
import { TaskCardComponent } from './components/task-card.component';
import { MechanicTasksRoutingModule } from './mechanic-tasks-routing.module';
import { MechanicProfilePage } from './pages/mechanic-profile/mechanic-profile.page';
import { TaskDetailPage } from './pages/task-detail/task-detail.page';
import { TaskHistoryPage } from './pages/task-history/task-history.page';
import { TaskListPage } from './pages/task-list/task-list.page';

/** Área del mecánico: sus tareas, el checklist, las fotos del trabajo y su perfil. */
@NgModule({
  declarations: [
    TaskListPage,
    TaskHistoryPage,
    TaskDetailPage,
    MechanicProfilePage,
    TaskCardComponent,
  ],
  imports: [
    SharedModule,
    MechanicTasksRoutingModule,
    EvidenceGalleryComponent,
    ItemStatusBadgeComponent,
    ChangePasswordFormComponent,
  ],
})
export class MechanicTasksModule {}
