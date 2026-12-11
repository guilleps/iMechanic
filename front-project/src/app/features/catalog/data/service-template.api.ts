import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ServiceOffering, ServiceTemplate } from './catalog.models';

/** Plantillas de servicios comunes para importar al catálogo (ServiceTemplateController). */
@Injectable({ providedIn: 'root' })
export class ServiceTemplateApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/workshop/service-templates';

  list(): Observable<ServiceTemplate[]> {
    return this.http.get<ServiceTemplate[]>(this.url);
  }

  import(id: number, basePrice: number): Observable<ServiceOffering> {
    return this.http.post<ServiceOffering>(`${this.url}/${id}/import`, { basePrice });
  }
}
