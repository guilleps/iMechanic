import { Component, computed, inject, input, numberAttribute } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { URLS } from '../../../../../core/routing/app-paths';
import { pollWhileVisible } from '../../../../../core/utils/polling';
import { CustomerOrderApi } from '../../../data/customer-order.api';
import { isClosedOrder } from '../../../data/order.models';

/** Seguimiento de una orden por el cliente (los correos de aviso enlazan aquí). */
@Component({
  selector: 'app-customer-order-detail-page',
  standalone: false,
  templateUrl: './customer-order-detail.page.html',
})
export class CustomerOrderDetailPage {
  private readonly api = inject(CustomerOrderApi);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly urls = URLS;
  protected readonly order = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.api.get(id),
  });
  protected readonly timeline = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.api.timeline(id),
  });
  protected readonly itemNames = computed(() =>
    Object.fromEntries(
      (this.order.hasValue() ? this.order.value().items : []).map((i) => [i.id, i.serviceName]),
    ),
  );

  constructor() {
    // Una orden cerrada ya no cambia: no hace falta seguir consultándola
    pollWhileVisible(() => {
      if (!this.order.hasValue() || !isClosedOrder(this.order.value().status)) {
        this.order.reload();
        this.timeline.reload();
      }
    });
  }
}
