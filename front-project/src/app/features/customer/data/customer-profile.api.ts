import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Customer, CustomerUpdateRequest } from './customer.models';

/** Datos del propio cliente (CustomerProfileController). */
@Injectable({ providedIn: 'root' })
export class CustomerProfileApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/customer/profile';

  get(): Observable<Customer> {
    return this.http.get<Customer>(this.url);
  }

  update(request: CustomerUpdateRequest): Observable<Customer> {
    return this.http.put<Customer>(this.url, request);
  }
}
