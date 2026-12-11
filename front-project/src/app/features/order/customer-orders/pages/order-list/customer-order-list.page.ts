import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { URLS } from '../../../../../core/routing/app-paths';
import { lastValue } from '../../../../../core/utils/last-value';
import { CustomerOrderApi } from '../../../data/customer-order.api';
import { ORDER_STATUS_LABELS, OrderStatus } from '../../../data/order.models';

@Component({
  selector: 'app-customer-order-list-page',
  standalone: false,
  template: `
    <app-page-header
      title="Mis órdenes"
      subtitle="Sigue el trabajo en tus vehículos en todos los talleres que te atienden."
    />

    <div class="mb-4 flex flex-wrap gap-2">
      @for (filter of filters; track filter.label) {
        <button
          type="button"
          class="chip"
          [class.chip-active]="status() === filter.status"
          [attr.aria-pressed]="status() === filter.status"
          (click)="setStatus(filter.status)"
        >
          {{ filter.label }}
        </button>
      }
    </div>

    <section class="card overflow-hidden" [class.opacity-60]="orders.isLoading() && result()">
      @if (result(); as data) {
        @if (data.content.length === 0) {
          <app-empty-state
            icon="clipboard"
            title="No hay órdenes"
            message="Cuando un taller reciba uno de tus vehículos, verás aquí su avance."
          />
        } @else {
          <app-order-table
            [orders]="data.content"
            [link]="orderLink"
            [showCustomer]="false"
            [showWorkshop]="true"
          />
          <app-pagination
            [page]="data.page"
            [totalPages]="data.totalPages"
            [totalElements]="data.totalElements"
            (pageChange)="page.set($event)"
          />
        }
      } @else if (orders.error()) {
        <app-error-state class="m-4" [error]="orders.error()" (retry)="orders.reload()" />
      } @else {
        <app-spinner />
      }
    </section>
  `,
})
export class CustomerOrderListPage {
  private readonly api = inject(CustomerOrderApi);

  protected readonly orderLink = URLS.customer.order;
  protected readonly filters: { label: string; status: OrderStatus | null }[] = [
    { label: 'Todas', status: null },
    ...(['OPEN', 'IN_PROGRESS', 'READY', 'DELIVERED', 'CANCELLED'] as const).map((status) => ({
      label: ORDER_STATUS_LABELS[status],
      status,
    })),
  ];

  protected readonly status = signal<OrderStatus | null>(null);
  protected readonly page = signal(0);
  protected readonly orders = rxResource({
    params: () => ({ status: this.status(), page: this.page() }),
    stream: ({ params }) => this.api.list(params.status, params.page),
  });
  protected readonly result = lastValue(this.orders);

  protected setStatus(status: OrderStatus | null): void {
    this.status.set(status);
    this.page.set(0);
  }
}
