import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { publicRequest } from '../../../core/http/http-context';
import { RegisterResponse } from '../../auth/data/auth-account.models';
import { WorkshopRegisterRequest } from './workshop.models';

/** Registro de un taller con su administrador (WorkshopRegistrationController). */
@Injectable({ providedIn: 'root' })
export class WorkshopRegistrationApi {
  private readonly http = inject(HttpClient);

  register(request: WorkshopRegisterRequest): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(
      '/api/auth/register/workshop',
      request,
      publicRequest(),
    );
  }
}
