import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { publicRequest } from '../../../core/http/http-context';
import { RegisterResponse } from '../../auth/data/auth-account.models';
import { CustomerRegisterRequest } from './customer.models';

/** Registro de un cliente por su cuenta (CustomerRegistrationController). */
@Injectable({ providedIn: 'root' })
export class CustomerRegistrationApi {
  private readonly http = inject(HttpClient);

  register(request: CustomerRegisterRequest): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(
      '/api/auth/register/customer',
      request,
      publicRequest(),
    );
  }
}
