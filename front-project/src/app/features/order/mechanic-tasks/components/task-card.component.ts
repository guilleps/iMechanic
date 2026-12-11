import { Component, input } from '@angular/core';
import { URLS } from '../../../../core/routing/app-paths';
import { SERVICE_CATEGORY_LABELS } from '../../../catalog/data/catalog.models';
import { MechanicTaskSummary } from '../../data/order.models';

/** Tarjeta de una tarea en la lista del mecánico. */
@Component({
  selector: 'app-task-card',
  standalone: false,
  template: `
    @let t = task();
    <a
      [routerLink]="urls.mechanic.task(t.id)"
      class="card block p-4 transition hover:-translate-y-0.5 hover:shadow-md"
    >
      <div class="flex items-center justify-between gap-2">
        <app-plate [plate]="t.plate" />
        <app-item-status-badge [status]="t.status" />
      </div>
      <p class="mt-3 font-bold">{{ t.serviceName }}</p>
      <p class="text-sm text-gray-500">
        {{ t.vehicleName }} · {{ t.category | label: categoryLabels }}
      </p>
      <app-progress-bar class="mt-3 block" [value]="t.progress" />
      <p class="mt-1 flex justify-between text-xs text-gray-500">
        <span>{{
          t.totalSteps ? t.completedSteps + ' de ' + t.totalSteps + ' pasos' : 'Sin checklist'
        }}</span>
        <span>{{ t.orderCode }} · {{ t.startedAt ?? t.createdAt | timeAgo }}</span>
      </p>
    </a>
  `,
})
export class TaskCardComponent {
  readonly task = input.required<MechanicTaskSummary>();
  protected readonly urls = URLS;
  protected readonly categoryLabels = SERVICE_CATEGORY_LABELS;
}
