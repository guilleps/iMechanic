import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { TimeAgoPipe } from '../../../shared/pipes/time-ago.pipe';
import { IconComponent, IconName } from '../../../shared/ui/icon.component';
import { OrderEvent, OrderEventType } from '../data/order.models';

const EVENT_ICONS: Record<OrderEventType, IconName> = {
  CREATED: 'clipboard',
  UPDATED: 'edit',
  ITEM_ADDED: 'plus',
  ITEM_REMOVED: 'trash',
  MECHANIC_ASSIGNED: 'user',
  ITEM_STARTED: 'play',
  ITEM_COMPLETED: 'check',
  EVIDENCE_ADDED: 'camera',
  READY: 'check-circle',
  DELIVERED: 'truck',
  CANCELLED: 'x',
};

/** Historial de una orden, del evento más reciente al más antiguo. */
@Component({
  selector: 'app-order-timeline',
  imports: [IconComponent, DatePipe, TimeAgoPipe],
  template: `
    <ol class="relative space-y-4 border-l-2 border-gray-200 pl-6">
      @for (event of events(); track event.id) {
        <li class="relative">
          <span
            class="absolute top-0 -left-9.5 flex size-7 items-center justify-center rounded-full border-2 border-white"
            [class]="toneOf(event.type)"
          >
            <app-icon [name]="icons[event.type]" size="size-3.5" />
          </span>
          <p class="text-sm font-semibold">{{ event.message }}</p>
          <p class="text-xs text-gray-500">
            @if (event.actorName) {
              {{ event.actorName }} ·
            }
            <time
              [attr.datetime]="event.createdAt"
              [title]="event.createdAt | date: 'dd/MM/yyyy HH:mm'"
            >
              {{ event.createdAt | timeAgo }}
            </time>
          </p>
        </li>
      } @empty {
        <li class="text-sm text-gray-500">Sin movimientos todavía.</li>
      }
    </ol>
  `,
})
export class OrderTimelineComponent {
  readonly events = input.required<OrderEvent[]>();
  protected readonly icons = EVENT_ICONS;

  protected toneOf(type: OrderEventType): string {
    switch (type) {
      case 'READY':
      case 'ITEM_COMPLETED':
        return 'bg-green-100 text-green-700';
      case 'DELIVERED':
        return 'bg-blue-100 text-blue-700';
      case 'CANCELLED':
      case 'ITEM_REMOVED':
        return 'bg-red-100 text-brand-red';
      case 'ITEM_STARTED':
        return 'bg-orange-100 text-brand-orange-dark';
      default:
        return 'bg-brand-yellow-soft text-ink';
    }
  }
}
