import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Observable } from 'rxjs';
import { ConfirmService } from '../../../../../core/notifications/confirm.service';
import { ToastService } from '../../../../../core/notifications/toast.service';
import { CustomerVehicleApi } from '../../../data/customer-vehicle.api';
import { Vehicle, VEHICLE_TYPE_LABELS, VehicleRequest } from '../../../data/vehicle.models';

/** Formulario abierto: vehicle null para agregar; save es la llamada que le corresponde. */
interface Editor {
  vehicle: Vehicle | null;
  save: (request: VehicleRequest) => Observable<Vehicle>;
}

@Component({
  selector: 'app-my-vehicles-page',
  standalone: false,
  templateUrl: './my-vehicles.page.html',
})
export class MyVehiclesPage {
  private readonly api = inject(CustomerVehicleApi);
  private readonly confirm = inject(ConfirmService);
  private readonly toast = inject(ToastService);

  protected readonly typeLabels = VEHICLE_TYPE_LABELS;
  protected readonly vehicles = rxResource({ stream: () => this.api.list() });
  protected readonly editing = signal<Editor | null>(null);

  protected openEditor(vehicle: Vehicle | null): void {
    this.editing.set({
      vehicle,
      save: vehicle
        ? (request) => this.api.update(vehicle.id, request)
        : (request) => this.api.create(request),
    });
  }

  protected onSaved(vehicle: Vehicle, isNew: boolean): void {
    this.editing.set(null);
    this.vehicles.reload();
    this.toast.success(isNew ? `Vehículo ${vehicle.plate} agregado.` : 'Vehículo actualizado.');
  }

  protected async archive(vehicle: Vehicle): Promise<void> {
    const accepted = await this.confirm.ask({
      title: 'Retirar vehículo',
      message: `${vehicle.plate} dejará de aparecer en tu cuenta (por ejemplo, si lo vendiste). Su historial de órdenes se conserva.`,
      confirmText: 'Retirar',
      tone: 'danger',
    });
    if (!accepted) {
      return;
    }
    this.api.archive(vehicle.id).subscribe({
      next: () => {
        this.vehicles.update((items) => items?.filter((item) => item.id !== vehicle.id));
        this.toast.success(`${vehicle.plate} se retiró de tu cuenta.`);
      },
      error: (error: unknown) => this.toast.error(error),
    });
  }
}
