import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { URLS } from '../../../../../core/routing/app-paths';
import { lastValue } from '../../../../../core/utils/last-value';
import { ORDER_STATUS_LABELS, ORDER_STATUSES, OrderStatus } from '../../../data/order.models';
import { WorkshopOrderApi } from '../../../data/workshop-order.api';
import { searchRequest } from '../../../../../core/utils/search';

/** Búsqueda de todas las órdenes del taller por estado, placa y fechas. */
@Component({
  selector: 'app-order-history-page',
  standalone: false,
  templateUrl: './order-history.page.html',
})
export class OrderHistoryPage {
  private readonly api = inject(WorkshopOrderApi);

  protected readonly urls = URLS;
  protected readonly statuses = ORDER_STATUSES;
  protected readonly statusLabels = ORDER_STATUS_LABELS;

  protected readonly status = signal<OrderStatus | null>(null);
  protected readonly plate = signal('');
  protected readonly from = signal('');
  protected readonly to = signal('');
  protected readonly page = signal(0);

  protected readonly orders = rxResource({
    params: () => ({
      status: this.status(),
      plate: this.plate().trim() || null,
      from: this.from() || null,
      to: this.to() || null,
      page: this.page(),
    }),
    stream: ({ params }) => searchRequest(this.api.search(params), params.plate),
  });
  protected readonly result = lastValue(this.orders);

  /** Cambiar un filtro vuelve a la primera página. */
  protected setFilter<T>(filter: { set(value: T): void }, value: T): void {
    filter.set(value);
    this.page.set(0);
  }

  protected clear(): void {
    this.status.set(null);
    this.plate.set('');
    this.from.set('');
    this.to.set('');
    this.page.set(0);
  }
}
