import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Workshop, WorkshopProfileRequest } from './workshop.models';

/** Datos del taller (WorkshopController). Editar es solo para el administrador. */
@Injectable({ providedIn: 'root' })
export class WorkshopProfileApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/workshop/profile';

  get(): Observable<Workshop> {
    return this.http.get<Workshop>(this.url);
  }

  update(request: WorkshopProfileRequest): Observable<Workshop> {
    return this.http.put<Workshop>(this.url, request);
  }
}
