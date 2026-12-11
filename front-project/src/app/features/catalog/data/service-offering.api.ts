import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { toHttpParams } from '../../../core/http/http-params';
import { ServiceFilter, ServiceOffering, ServiceOfferingRequest } from './catalog.models';

/** Servicios del taller (ServiceOfferingController). Crear y editar es solo para el administrador. */
@Injectable({ providedIn: 'root' })
export class ServiceOfferingApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/workshop/services';

  list(filter: ServiceFilter = {}): Observable<ServiceOffering[]> {
    return this.http.get<ServiceOffering[]>(this.url, {
      params: toHttpParams({ active: filter.active, category: filter.category, q: filter.q }),
    });
  }

  get(id: number): Observable<ServiceOffering> {
    return this.http.get<ServiceOffering>(`${this.url}/${id}`);
  }

  create(request: ServiceOfferingRequest): Observable<ServiceOffering> {
    return this.http.post<ServiceOffering>(this.url, request);
  }

  update(id: number, request: ServiceOfferingRequest): Observable<ServiceOffering> {
    return this.http.put<ServiceOffering>(`${this.url}/${id}`, request);
  }

  setActive(id: number, active: boolean): Observable<ServiceOffering> {
    return this.http.patch<ServiceOffering>(`${this.url}/${id}/status`, { active });
  }
}
