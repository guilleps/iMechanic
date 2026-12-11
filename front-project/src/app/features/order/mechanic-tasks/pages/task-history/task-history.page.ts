import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { URLS } from '../../../../../core/routing/app-paths';
import { lastValue } from '../../../../../core/utils/last-value';
import { SERVICE_CATEGORY_LABELS } from '../../../../catalog/data/catalog.models';
import { MechanicTaskApi } from '../../../data/mechanic-task.api';

@Component({
  selector: 'app-task-history-page',
  standalone: false,
  template: `
    <app-page-header
      title="Tareas terminadas"
      [backLink]="urls.mechanic.tasks"
      backLabel="Mis tareas"
    />

    <section class="card overflow-hidden" [class.opacity-60]="tasks.isLoading() && result()">
      @if (result(); as data) {
        @if (data.content.length === 0) {
          <app-empty-state icon="clipboard" title="Aún no terminas ninguna tarea" />
        } @else {
          <div class="overflow-x-auto">
            <table class="table">
              <thead>
                <tr>
                  <th>Servicio</th>
                  <th>Vehículo</th>
                  <th class="hidden md:table-cell">Orden</th>
                  <th>Terminado</th>
                </tr>
              </thead>
              <tbody>
                @for (task of data.content; track task.id) {
                  <tr>
                    <td>
                      <a
                        [routerLink]="urls.mechanic.task(task.id)"
                        class="font-semibold hover:underline"
                        >{{ task.serviceName }}</a
                      >
                      <span class="block text-xs text-gray-500">{{
                        task.category | label: categoryLabels
                      }}</span>
                    </td>
                    <td>
                      <app-plate [plate]="task.plate" />
                      <span class="block text-xs text-gray-500">{{ task.vehicleName }}</span>
                    </td>
                    <td class="hidden md:table-cell">{{ task.orderCode }}</td>
                    <td class="whitespace-nowrap">
                      {{ task.completedAt | date: 'dd/MM/yyyy HH:mm' }}
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
          <app-pagination
            [page]="data.page"
            [totalPages]="data.totalPages"
            [totalElements]="data.totalElements"
            (pageChange)="page.set($event)"
          />
        }
      } @else if (tasks.error()) {
        <app-error-state class="m-4" [error]="tasks.error()" (retry)="tasks.reload()" />
      } @else {
        <app-spinner />
      }
    </section>
  `,
})
export class TaskHistoryPage {
  private readonly api = inject(MechanicTaskApi);

  protected readonly urls = URLS;
  protected readonly categoryLabels = SERVICE_CATEGORY_LABELS;
  protected readonly page = signal(0);
  protected readonly tasks = rxResource({
    params: () => this.page(),
    stream: ({ params: page }) => this.api.completedTasks(page),
  });
  protected readonly result = lastValue(this.tasks);
}
