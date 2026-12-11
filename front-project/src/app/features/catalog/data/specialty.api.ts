import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ServiceSummary } from './catalog.models';

/** Servicios que sabe hacer cada mecánico (SpecialtyController). */
@Injectable({ providedIn: 'root' })
export class SpecialtyApi {
  private readonly http = inject(HttpClient);

  list(mechanicId: number): Observable<ServiceSummary[]> {
    return this.http.get<ServiceSummary[]>(this.url(mechanicId));
  }

  replace(mechanicId: number, serviceIds: number[]): Observable<ServiceSummary[]> {
    return this.http.put<ServiceSummary[]>(this.url(mechanicId), { serviceIds });
  }

  private url(mechanicId: number): string {
    return `/api/workshop/staff/${mechanicId}/specialties`;
  }
}
