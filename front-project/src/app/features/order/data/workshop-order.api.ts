import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { DEFAULT_PAGE_SIZE, Page } from '../../../core/http/api.types';
import { toHttpParams } from '../../../core/http/http-params';
import {
  CreateOrderRequest,
  Evidence,
  MechanicOption,
  OrderBoard,
  OrderDetail,
  OrderEvent,
  OrderItemRequest,
  OrderSearch,
  OrderSummary,
  UpdateOrderRequest,
} from './order.models';

/** Arma el multipart de una foto (parte "file", igual que el backend). */
export function evidenceForm(file: File): FormData {
  const form = new FormData();
  form.append('file', file, file.name);
  return form;
}

/** Órdenes del taller (WorkshopOrderController): atención y administrador. */
@Injectable({ providedIn: 'root' })
export class WorkshopOrderApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/workshop/orders';

  create(request: CreateOrderRequest): Observable<OrderDetail> {
    return this.http.post<OrderDetail>(this.url, request);
  }

  search(search: OrderSearch): Observable<Page<OrderSummary>> {
    return this.http.get<Page<OrderSummary>>(this.url, {
      params: toHttpParams({
        status: search.status,
        plate: search.plate,
        vehicleId: search.vehicleId,
        customerId: search.customerId,
        from: search.from,
        to: search.to,
        page: search.page ?? 0,
        size: search.size ?? DEFAULT_PAGE_SIZE,
      }),
    });
  }

  board(): Observable<OrderBoard> {
    return this.http.get<OrderBoard>(`${this.url}/board`);
  }

  get(id: number): Observable<OrderDetail> {
    return this.http.get<OrderDetail>(`${this.url}/${id}`);
  }

  timeline(id: number): Observable<OrderEvent[]> {
    return this.http.get<OrderEvent[]>(`${this.url}/${id}/timeline`);
  }

  update(id: number, request: UpdateOrderRequest): Observable<OrderDetail> {
    return this.http.patch<OrderDetail>(`${this.url}/${id}`, request);
  }

  addItem(id: number, request: OrderItemRequest): Observable<OrderDetail> {
    return this.http.post<OrderDetail>(`${this.url}/${id}/items`, request);
  }

  removeItem(id: number, itemId: number): Observable<OrderDetail> {
    return this.http.delete<OrderDetail>(`${this.url}/${id}/items/${itemId}`);
  }

  assignMechanic(id: number, itemId: number, mechanicId: number): Observable<OrderDetail> {
    return this.http.put<OrderDetail>(`${this.url}/${id}/items/${itemId}/mechanic`, { mechanicId });
  }

  deliver(id: number): Observable<OrderDetail> {
    return this.http.post<OrderDetail>(`${this.url}/${id}/deliver`, null);
  }

  cancel(id: number, reason: string): Observable<OrderDetail> {
    return this.http.post<OrderDetail>(`${this.url}/${id}/cancel`, { reason });
  }

  addEvidence(id: number, file: File, description: string | null): Observable<Evidence> {
    return this.http.post<Evidence>(`${this.url}/${id}/evidences`, evidenceForm(file), {
      params: toHttpParams({ description }),
    });
  }

  deleteEvidence(id: number, evidenceId: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}/evidences/${evidenceId}`);
  }

  /** Mecánicos activos (con esa especialidad si se indica el servicio) y su carga de trabajo. */
  mechanics(serviceId?: number | null): Observable<MechanicOption[]> {
    return this.http.get<MechanicOption[]>('/api/workshop/mechanics', {
      params: toHttpParams({ serviceId }),
    });
  }
}
