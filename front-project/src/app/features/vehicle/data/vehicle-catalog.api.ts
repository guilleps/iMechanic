import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, shareReplay } from 'rxjs';
import { Brand, VehicleModel } from './vehicle.models';

/** Marcas y modelos de referencia (VehicleCatalogController). Cambian poco: se guardan en memoria. */
@Injectable({ providedIn: 'root' })
export class VehicleCatalogApi {
  private readonly http = inject(HttpClient);
  private brands$: Observable<Brand[]> | null = null;
  private readonly models = new Map<number, Observable<VehicleModel[]>>();

  brands(): Observable<Brand[]> {
    this.brands$ ??= this.http
      .get<Brand[]>('/api/vehicle-catalog/brands')
      .pipe(shareReplay({ bufferSize: 1, refCount: false }));
    return this.brands$;
  }

  modelsOf(brandId: number): Observable<VehicleModel[]> {
    let models$ = this.models.get(brandId);
    if (!models$) {
      models$ = this.http
        .get<VehicleModel[]>(`/api/vehicle-catalog/brands/${brandId}/models`)
        .pipe(shareReplay({ bufferSize: 1, refCount: false }));
      this.models.set(brandId, models$);
    }
    return models$;
  }
}
