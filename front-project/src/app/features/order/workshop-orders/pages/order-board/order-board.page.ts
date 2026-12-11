import { Component, computed, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { URLS } from '../../../../../core/routing/app-paths';
import { pollWhileVisible } from '../../../../../core/utils/polling';
import { OrderStatus, OrderSummary } from '../../../data/order.models';
import { WorkshopOrderApi } from '../../../data/workshop-order.api';

interface BoardColumn {
  status: OrderStatus;
  title: string;
  hint: string;
  accent: string;
  orders: OrderSummary[];
}

/** Tablero de órdenes activas; se actualiza solo mientras la pestaña está visible. */
@Component({
  selector: 'app-order-board-page',
  standalone: false,
  templateUrl: './order-board.page.html',
})
export class OrderBoardPage {
  private readonly api = inject(WorkshopOrderApi);

  protected readonly urls = URLS;
  protected readonly plate = signal('');
  protected readonly board = rxResource({ stream: () => this.api.board() });

  protected readonly columns = computed<BoardColumn[]>(() => {
    const board = this.board.hasValue()
      ? this.board.value()
      : { open: [], inProgress: [], ready: [] };
    const plate = this.plate().replace(/[\s-]/g, '').toUpperCase();
    const matches = (order: OrderSummary) =>
      !plate || order.plate.replace(/[\s-]/g, '').includes(plate);
    return [
      {
        status: 'OPEN',
        title: 'Abiertas',
        hint: 'Esperan al mecánico',
        accent: 'border-brand-yellow',
        orders: board.open.filter(matches),
      },
      {
        status: 'IN_PROGRESS',
        title: 'En progreso',
        hint: 'Se están trabajando',
        accent: 'border-brand-orange',
        orders: board.inProgress.filter(matches),
      },
      {
        status: 'READY',
        title: 'Listas',
        hint: 'Para entregar al cliente',
        accent: 'border-green-500',
        orders: board.ready.filter(matches),
      },
    ];
  });

  constructor() {
    pollWhileVisible(() => this.board.reload());
  }
}
