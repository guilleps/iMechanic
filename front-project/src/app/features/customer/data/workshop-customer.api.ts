import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { DEFAULT_PAGE_SIZE, Page } from '../../../core/http/api.types';
import { toHttpParams } from '../../../core/http/http-params';
import {
  Customer,
  CustomerCreated,
  CustomerCreateRequest,
  CustomerUpdateRequest,
} from './customer.models';

/** Clientes del taller (WorkshopCustomerController): cada taller ve solo a sus clientes. */
@Injectable({ providedIn: 'root' })
export class WorkshopCustomerApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/workshop/customers';

  search(q: string | null, page = 0, size = DEFAULT_PAGE_SIZE): Observable<Page<Customer>> {
    return this.http.get<Page<Customer>>(this.url, { params: toHttpParams({ q, page, size }) });
  }

  get(id: number): Observable<Customer> {
    return this.http.get<Customer>(`${this.url}/${id}`);
  }

  /** Registra al cliente o, si ya existe en la plataforma (mismo correo o documento), lo vincula. */
  create(request: CustomerCreateRequest): Observable<CustomerCreated> {
    return this.http.post<CustomerCreated>(this.url, request);
  }

  update(id: number, request: CustomerUpdateRequest): Observable<Customer> {
    return this.http.put<Customer>(`${this.url}/${id}`, request);
  }

  /** Invita al cliente a crear su cuenta; con otro correo, lo corrige y reenvía. */
  invite(id: number, email: string | null): Observable<Customer> {
    return this.http.post<Customer>(`${this.url}/${id}/invitation`, { email });
  }
}
