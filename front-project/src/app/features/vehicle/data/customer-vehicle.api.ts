import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Vehicle, VehicleRequest } from './vehicle.models';

/** Vehículos del propio cliente (CustomerVehicleController). */
@Injectable({ providedIn: 'root' })
export class CustomerVehicleApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/customer/vehicles';

  list(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(this.url);
  }

  get(id: number): Observable<Vehicle> {
    return this.http.get<Vehicle>(`${this.url}/${id}`);
  }

  create(request: VehicleRequest): Observable<Vehicle> {
    return this.http.post<Vehicle>(this.url, request);
  }

  update(id: number, request: VehicleRequest): Observable<Vehicle> {
    return this.http.put<Vehicle>(`${this.url}/${id}`, request);
  }

  /** Lo retira de la cuenta; el historial de órdenes se conserva. */
  archive(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
