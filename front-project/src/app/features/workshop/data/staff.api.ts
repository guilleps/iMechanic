import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Role } from '../../../core/auth/session.models';
import { MessageResponse } from '../../../core/http/api.types';
import { toHttpParams } from '../../../core/http/http-params';
import { StaffCreateRequest, StaffMember, StaffUpdateRequest } from './workshop.models';

/** Personal del taller (StaffController, solo administrador). */
@Injectable({ providedIn: 'root' })
export class StaffApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/workshop/staff';

  list(role?: Role | null): Observable<StaffMember[]> {
    return this.http.get<StaffMember[]>(this.url, { params: toHttpParams({ role }) });
  }

  get(id: number): Observable<StaffMember> {
    return this.http.get<StaffMember>(`${this.url}/${id}`);
  }

  create(request: StaffCreateRequest): Observable<StaffMember> {
    return this.http.post<StaffMember>(this.url, request);
  }

  update(id: number, request: StaffUpdateRequest): Observable<StaffMember> {
    return this.http.put<StaffMember>(`${this.url}/${id}`, request);
  }

  disable(id: number): Observable<StaffMember> {
    return this.http.post<StaffMember>(`${this.url}/${id}/disable`, null);
  }

  enable(id: number): Observable<StaffMember> {
    return this.http.post<StaffMember>(`${this.url}/${id}/enable`, null);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  resendInvitation(id: number): Observable<MessageResponse> {
    return this.http.post<MessageResponse>(`${this.url}/${id}/invitation`, null);
  }
}
