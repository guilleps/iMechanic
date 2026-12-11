import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { MechanicProfilePage } from './pages/mechanic-profile/mechanic-profile.page';
import { TaskDetailPage } from './pages/task-detail/task-detail.page';
import { TaskHistoryPage } from './pages/task-history/task-history.page';
import { TaskListPage } from './pages/task-list/task-list.page';

const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'tasks' },
  { path: 'tasks', component: TaskListPage, title: 'Mis tareas' },
  { path: 'tasks/history', component: TaskHistoryPage, title: 'Tareas terminadas' },
  { path: 'tasks/:id', component: TaskDetailPage, title: 'Tarea' },
  { path: 'profile', component: MechanicProfilePage, title: 'Mi perfil' },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class MechanicTasksRoutingModule {}
