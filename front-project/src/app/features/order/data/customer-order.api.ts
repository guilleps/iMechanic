import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { DEFAULT_PAGE_SIZE, Page } from '../../../core/http/api.types';
import { toHttpParams } from '../../../core/http/http-params';
import { OrderDetail, OrderEvent, OrderStatus, OrderSummary } from './order.models';

/** Órdenes del cliente en todos los talleres que lo atienden (CustomerOrderController). */
@Injectable({ providedIn: 'root' })
export class CustomerOrderApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/customer/orders';

  list(
    status: OrderStatus | null,
    page = 0,
    size = DEFAULT_PAGE_SIZE,
  ): Observable<Page<OrderSummary>> {
    return this.http.get<Page<OrderSummary>>(this.url, {
      params: toHttpParams({ status, page, size }),
    });
  }

  get(id: number): Observable<OrderDetail> {
    return this.http.get<OrderDetail>(`${this.url}/${id}`);
  }

  timeline(id: number): Observable<OrderEvent[]> {
    return this.http.get<OrderEvent[]>(`${this.url}/${id}/timeline`);
  }
}
