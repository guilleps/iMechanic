import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { ConfirmService } from '../../../../../core/notifications/confirm.service';
import { ToastService } from '../../../../../core/notifications/toast.service';
import { URLS } from '../../../../../core/routing/app-paths';
import { Customer } from '../../../../customer/data/customer.models';
import { WorkshopCustomerApi } from '../../../../customer/data/workshop-customer.api';
import { WorkshopOrderApi } from '../../../../order/data/workshop-order.api';
import { Vehicle, VEHICLE_TYPE_LABELS, VehicleRequest } from '../../../data/vehicle.models';
import { WorkshopVehicleApi } from '../../../data/workshop-vehicle.api';

@Component({
  selector: 'app-vehicle-detail-page',
  standalone: false,
  templateUrl: './vehicle-detail.page.html',
})
export class VehicleDetailPage {
  private readonly api = inject(WorkshopVehicleApi);
  private readonly customerApi = inject(WorkshopCustomerApi);
  private readonly orderApi = inject(WorkshopOrderApi);
  private readonly confirm = inject(ConfirmService);
  private readonly toast = inject(ToastService);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly urls = URLS;
  protected readonly typeLabels = VEHICLE_TYPE_LABELS;

  protected readonly vehicle = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.api.get(id),
  });
  /** Ficha del propietario: indica si el taller puede editar sus datos y vehículos. */
  protected readonly owner = rxResource({
    params: () => (this.vehicle.hasValue() ? this.vehicle.value().owner.id : undefined),
    stream: ({ params: ownerId }) => this.customerApi.get(ownerId),
  });
  protected readonly ordersPage = signal(0);
  protected readonly orders = rxResource({
    params: () => ({ vehicleId: this.id(), page: this.ordersPage() }),
    stream: ({ params }) => this.orderApi.search(params),
  });

  protected readonly editing = signal(false);
  protected readonly transferring = signal(false);

  /** El propietario con cuenta propia administra sus vehículos; uno retirado no se edita. */
  protected readonly editable = computed(
    () =>
      this.vehicle.hasValue() &&
      this.vehicle.value().active &&
      this.owner.hasValue() &&
      this.owner.value().editable,
  );

  protected readonly updateVehicle = (request: VehicleRequest) =>
    this.api.update(this.id(), request);

  protected onSaved(vehicle: Vehicle): void {
    this.editing.set(false);
    this.vehicle.set(vehicle);
    this.toast.success('Vehículo actualizado.');
  }

  protected async transferTo(vehicle: Vehicle, customer: Customer): Promise<void> {
    const accepted = await this.confirm.ask({
      title: 'Cambiar propietario',
      message: `El vehículo ${vehicle.plate} pasará de ${vehicle.owner.fullName} a ${customer.fullName}. Las órdenes anteriores siguen en el historial del propietario anterior.`,
      confirmText: 'Cambiar propietario',
    });
    if (!accepted) {
      return;
    }
    this.api.transfer(vehicle.id, customer.id).subscribe({
      next: (updated) => {
        this.transferring.set(false);
        this.vehicle.set(updated);
        this.toast.success(`Ahora el vehículo está a nombre de ${updated.owner.fullName}.`);
      },
      error: (error: unknown) => this.toast.error(error),
    });
  }
}
