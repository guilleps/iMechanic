import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { ToastService } from '../../../../../core/notifications/toast.service';
import { URLS } from '../../../../../core/routing/app-paths';
import { blankToNull } from '../../../../../shared/forms/server-errors';
import { WorkshopOrderApi } from '../../../../order/data/workshop-order.api';
import {
  Vehicle,
  VEHICLE_TYPE_LABELS,
  VehicleRequest,
} from '../../../../vehicle/data/vehicle.models';
import { WorkshopVehicleApi } from '../../../../vehicle/data/workshop-vehicle.api';
import { Customer, customerAccountLabel, customerAccountTone } from '../../../data/customer.models';
import { WorkshopCustomerApi } from '../../../data/workshop-customer.api';

@Component({
  selector: 'app-customer-detail-page',
  standalone: false,
  templateUrl: './customer-detail.page.html',
})
export class CustomerDetailPage {
  private readonly api = inject(WorkshopCustomerApi);
  private readonly vehicleApi = inject(WorkshopVehicleApi);
  private readonly orderApi = inject(WorkshopOrderApi);
  private readonly toast = inject(ToastService);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly urls = URLS;
  protected readonly typeLabels = VEHICLE_TYPE_LABELS;
  protected readonly accountLabel = customerAccountLabel;
  protected readonly accountTone = customerAccountTone;

  protected readonly customer = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.api.get(id),
  });
  protected readonly vehicles = rxResource({
    params: () => this.id(),
    stream: ({ params: customerId }) => this.vehicleApi.search({ customerId, size: 50 }),
  });
  protected readonly ordersPage = signal(0);
  protected readonly orders = rxResource({
    params: () => ({ customerId: this.id(), page: this.ordersPage() }),
    stream: ({ params }) => this.orderApi.search(params),
  });

  protected readonly editing = signal(false);
  protected readonly inviting = signal(false);
  protected readonly addingVehicle = signal(false);
  protected readonly sendingInvite = signal(false);
  protected readonly inviteForm = new FormGroup({
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.email, Validators.maxLength(100)],
    }),
  });

  /** Se puede invitar si aún no tiene cuenta o si su invitación sigue pendiente. */
  protected readonly canInvite = computed(() => {
    if (!this.customer.hasValue()) {
      return false;
    }
    const status = this.customer.value().accountStatus;
    return status === null || status === 'PENDING';
  });

  protected readonly createVehicle = (request: VehicleRequest) =>
    this.vehicleApi.create(this.id(), request);

  protected onUpdated(customer: Customer): void {
    this.editing.set(false);
    this.customer.set(customer);
    this.toast.success('Datos actualizados.');
  }

  protected openInvite(customer: Customer): void {
    this.inviteForm.reset({ email: customer.email ?? '' });
    this.inviting.set(true);
  }

  protected sendInvite(customer: Customer): void {
    const email = blankToNull(this.inviteForm.controls.email.value);
    if (this.inviteForm.invalid || (!email && !customer.email)) {
      this.inviteForm.controls.email.setErrors({
        ...(this.inviteForm.controls.email.errors ?? {}),
        required: true,
      });
      this.inviteForm.markAllAsTouched();
      return;
    }
    this.sendingInvite.set(true);
    // Solo se envía el correo si cambió: con null el backend reenvía al correo registrado
    this.api.invite(customer.id, email === customer.email ? null : email).subscribe({
      next: (updated) => {
        this.sendingInvite.set(false);
        this.inviting.set(false);
        this.customer.set(updated);
        this.toast.success(`Invitación enviada a ${updated.email}.`);
      },
      error: (error: unknown) => {
        this.sendingInvite.set(false);
        this.toast.error(error);
      },
    });
  }

  protected onVehicleSaved(vehicle: Vehicle): void {
    this.addingVehicle.set(false);
    this.vehicles.reload();
    this.toast.success(`Vehículo ${vehicle.plate} registrado.`);
  }
}
