import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { URLS } from '../../../../../core/routing/app-paths';
import { lastValue } from '../../../../../core/utils/last-value';
import { Vehicle, VEHICLE_TYPE_LABELS } from '../../../data/vehicle.models';
import { WorkshopVehicleApi } from '../../../data/workshop-vehicle.api';
import { searchRequest } from '../../../../../core/utils/search';

@Component({
  selector: 'app-vehicle-list-page',
  standalone: false,
  templateUrl: './vehicle-list.page.html',
})
export class VehicleListPage {
  private readonly api = inject(WorkshopVehicleApi);
  private readonly router = inject(Router);

  protected readonly urls = URLS;
  protected readonly typeLabels = VEHICLE_TYPE_LABELS;

  protected readonly q = signal('');
  protected readonly includeArchived = signal(false);
  protected readonly page = signal(0);
  protected readonly vehicles = rxResource({
    params: () => ({
      q: this.q().trim(),
      includeArchived: this.includeArchived(),
      page: this.page(),
    }),
    stream: ({ params }) => searchRequest(this.api.search(params), params.q),
  });
  protected readonly result = lastValue(this.vehicles);

  protected search(value: string): void {
    this.q.set(value);
    this.page.set(0);
  }

  protected toggleArchived(value: boolean): void {
    this.includeArchived.set(value);
    this.page.set(0);
  }

  protected open(vehicle: Vehicle): void {
    void this.router.navigateByUrl(URLS.workshop.vehicle(vehicle.id));
  }
}
