import { Component, computed, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { URLS } from '../../../../../core/routing/app-paths';
import { pollWhileVisible } from '../../../../../core/utils/polling';
import { MechanicTaskApi } from '../../../data/mechanic-task.api';

/** Trabajo pendiente del mecánico: primero lo que ya empezó. Se actualiza solo. */
@Component({
  selector: 'app-task-list-page',
  standalone: false,
  template: `
    <app-page-header
      title="Mis tareas"
      subtitle="Servicios asignados a ti. Se actualiza automáticamente."
    >
      <a [routerLink]="urls.mechanic.history" class="btn btn-secondary">
        <app-icon name="list" size="size-4" /> Terminadas
      </a>
    </app-page-header>

    @if (tasks.hasValue()) {
      @if (tasks.value().length === 0) {
        <div class="card">
          <app-empty-state
            icon="check-circle"
            title="No tienes tareas pendientes"
            message="Cuando te asignen un servicio aparecerá aquí."
          />
        </div>
      } @else {
        @for (group of groups(); track group.title) {
          @if (group.tasks.length) {
            <section class="mb-8">
              <h2 class="section-title mb-3">{{ group.title }} ({{ group.tasks.length }})</h2>
              <div class="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
                @for (task of group.tasks; track task.id) {
                  <app-task-card [task]="task" />
                }
              </div>
            </section>
          }
        }
      }
    } @else if (tasks.error()) {
      <app-error-state [error]="tasks.error()" (retry)="tasks.reload()" />
    } @else {
      <app-spinner />
    }
  `,
})
export class TaskListPage {
  private readonly api = inject(MechanicTaskApi);

  protected readonly urls = URLS;
  protected readonly tasks = rxResource({ stream: () => this.api.openTasks() });
  protected readonly groups = computed(() => {
    const tasks = this.tasks.hasValue() ? this.tasks.value() : [];
    return [
      { title: 'En progreso', tasks: tasks.filter((task) => task.status === 'IN_PROGRESS') },
      { title: 'Por empezar', tasks: tasks.filter((task) => task.status === 'PENDING') },
    ];
  });

  constructor() {
    pollWhileVisible(() => this.tasks.reload());
  }
}
