import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { DEFAULT_PAGE_SIZE, Page } from '../../../core/http/api.types';
import { toHttpParams } from '../../../core/http/http-params';
import { Vehicle, VehicleLookup, VehicleRequest, VehicleSearch } from './vehicle.models';

/** Vehículos de los clientes del taller (WorkshopVehicleController). */
@Injectable({ providedIn: 'root' })
export class WorkshopVehicleApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/workshop';

  search(search: VehicleSearch): Observable<Page<Vehicle>> {
    return this.http.get<Page<Vehicle>>(`${this.url}/vehicles`, {
      params: toHttpParams({
        q: search.q,
        customerId: search.customerId,
        includeArchived: search.includeArchived,
        page: search.page ?? 0,
        size: search.size ?? DEFAULT_PAGE_SIZE,
      }),
    });
  }

  /** Busca la placa en toda la plataforma (404 si no está registrada). */
  lookup(plate: string): Observable<VehicleLookup> {
    return this.http.get<VehicleLookup>(
      `${this.url}/vehicles/plate/${encodeURIComponent(plate.trim())}`,
    );
  }

  get(id: number): Observable<Vehicle> {
    return this.http.get<Vehicle>(`${this.url}/vehicles/${id}`);
  }

  create(customerId: number, request: VehicleRequest): Observable<Vehicle> {
    return this.http.post<Vehicle>(`${this.url}/customers/${customerId}/vehicles`, request);
  }

  update(id: number, request: VehicleRequest): Observable<Vehicle> {
    return this.http.put<Vehicle>(`${this.url}/vehicles/${id}`, request);
  }

  transfer(id: number, customerId: number): Observable<Vehicle> {
    return this.http.put<Vehicle>(`${this.url}/vehicles/${id}/owner`, { customerId });
  }
}
