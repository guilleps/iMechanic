import { DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { LabelPipe } from '../../../shared/pipes/label.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { IconComponent } from '../../../shared/ui/icon.component';
import { ProgressBarComponent } from '../../../shared/ui/progress-bar.component';
import { SERVICE_CATEGORY_LABELS } from '../../catalog/data/catalog.models';
import { OrderItem } from '../data/order.models';
import { ItemStatusBadgeComponent } from './order-status-badge.component';

/**
 * Servicios de una orden con su estado, mecánico, avance y checklist (solo lectura).
 * Con editable, muestra las acciones del taller: cambiar mecánico y quitar.
 */
@Component({
  selector: 'app-order-items',
  imports: [
    DatePipe,
    LabelPipe,
    MoneyPipe,
    IconComponent,
    ProgressBarComponent,
    ItemStatusBadgeComponent,
  ],
  template: `
    <ul class="divide-y divide-gray-100">
      @for (item of items(); track item.id) {
        <li class="py-4 first:pt-0 last:pb-0">
          <div class="flex flex-wrap items-start gap-3">
            <div class="min-w-0 flex-1">
              <div class="flex flex-wrap items-center gap-2">
                <h3 class="font-semibold">{{ item.serviceName }}</h3>
                <app-item-status-badge [status]="item.status" />
              </div>
              <p class="mt-1 text-xs text-gray-500">
                {{ item.category | label: categoryLabels }} ·
                {{ item.mechanic?.fullName ?? 'Sin mecánico asignado' }}
                @if (item.completedAt) {
                  · terminado el {{ item.completedAt | date: 'dd/MM HH:mm' }}
                } @else if (item.startedAt) {
                  · iniciado el {{ item.startedAt | date: 'dd/MM HH:mm' }}
                }
              </p>
            </div>
            @if (showPrices()) {
              <p class="font-semibold whitespace-nowrap">{{ item.price | money }}</p>
            }
          </div>
          <app-progress-bar class="mt-2 block" [value]="item.progress" />
          @if (item.steps.length) {
            <ul class="mt-3 grid gap-1 text-sm sm:grid-cols-2">
              @for (step of item.steps; track step.id) {
                <li class="flex items-center gap-2" [class.text-gray-400]="!step.completed">
                  <app-icon
                    [name]="step.completed ? 'check-circle' : 'clock'"
                    size="size-4"
                    [class.text-green-600]="step.completed"
                  />
                  <span [class.line-through]="step.completed">{{ step.name }}</span>
                </li>
              }
            </ul>
          }
          @if (editable() && item.status !== 'COMPLETED') {
            <div class="mt-3 flex flex-wrap gap-2 print:hidden">
              <button type="button" class="btn btn-ghost btn-sm" (click)="reassign.emit(item)">
                <app-icon name="user" size="size-4" /> Cambiar mecánico
              </button>
              @if (item.status === 'PENDING' && items().length > 1) {
                <button
                  type="button"
                  class="btn btn-ghost btn-sm text-brand-red"
                  (click)="remove.emit(item)"
                >
                  <app-icon name="trash" size="size-4" /> Quitar
                </button>
              }
            </div>
          }
        </li>
      }
    </ul>
  `,
})
export class OrderItemsComponent {
  readonly items = input.required<OrderItem[]>();
  readonly showPrices = input(true);
  readonly editable = input(false);
  readonly reassign = output<OrderItem>();
  readonly remove = output<OrderItem>();

  protected readonly categoryLabels = SERVICE_CATEGORY_LABELS;
}
