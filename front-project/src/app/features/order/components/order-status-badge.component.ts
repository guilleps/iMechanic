import { Component, input } from '@angular/core';
import { BadgeComponent } from '../../../shared/ui/badge.component';
import {
  ITEM_STATUS_LABELS,
  ITEM_STATUS_TONES,
  ItemStatus,
  ORDER_STATUS_LABELS,
  ORDER_STATUS_TONES,
  OrderStatus,
} from '../data/order.models';

@Component({
  selector: 'app-order-status-badge',
  imports: [BadgeComponent],
  template: `<app-badge [tone]="tones[status()]">{{ labels[status()] }}</app-badge>`,
})
export class OrderStatusBadgeComponent {
  readonly status = input.required<OrderStatus>();
  protected readonly labels = ORDER_STATUS_LABELS;
  protected readonly tones = ORDER_STATUS_TONES;
}

@Component({
  selector: 'app-item-status-badge',
  imports: [BadgeComponent],
  template: `<app-badge [tone]="tones[status()]">{{ labels[status()] }}</app-badge>`,
})
export class ItemStatusBadgeComponent {
  readonly status = input.required<ItemStatus>();
  protected readonly labels = ITEM_STATUS_LABELS;
  protected readonly tones = ITEM_STATUS_TONES;
}
