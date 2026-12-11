import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, NonNullableFormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiError, errorMessage } from '../../../../../core/http/api-error';
import { ToastService } from '../../../../../core/notifications/toast.service';
import { URLS } from '../../../../../core/routing/app-paths';
import { AppValidators } from '../../../../../shared/forms/app-validators';
import { applyServerErrors, blankToNull } from '../../../../../shared/forms/server-errors';
import { SERVICE_CATEGORY_LABELS, ServiceOffering } from '../../../../catalog/data/catalog.models';
import { ServiceOfferingApi } from '../../../../catalog/data/service-offering.api';
import { Customer, CustomerCreated } from '../../../../customer/data/customer.models';
import { Vehicle, VehicleLookup, VehicleRequest } from '../../../../vehicle/data/vehicle.models';
import { WorkshopVehicleApi } from '../../../../vehicle/data/workshop-vehicle.api';
import { MAX_ORDER_ITEMS } from '../../../data/order.models';
import { WorkshopOrderApi } from '../../../data/workshop-order.api';

/** Cómo elegir al propietario cuando la placa no está registrada o el vehículo fue retirado. */
type OwnerMode = 'search' | 'create';

/**
 * Recepción de un vehículo en tres pasos: placa (y alta del vehículo o del cliente si hace
 * falta), servicios con su mecánico, y descripción y kilometraje.
 */
@Component({
  selector: 'app-order-create-page',
  standalone: false,
  templateUrl: './order-create.page.html',
})
export class OrderCreatePage implements OnInit {
  private readonly orderApi = inject(WorkshopOrderApi);
  private readonly vehicleApi = inject(WorkshopVehicleApi);
  private readonly serviceApi = inject(ServiceOfferingApi);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);

  /** ?plate=ABC123 desde la ficha del cliente o del vehículo. */
  readonly plateParam = input<string | undefined>(undefined, { alias: 'plate' });

  protected readonly urls = URLS;
  protected readonly categoryLabels = SERVICE_CATEGORY_LABELS;
  protected readonly maxItems = MAX_ORDER_ITEMS;

  // ---------------------------------------------------------------- paso 1: vehículo
  protected readonly plateForm = new FormGroup({
    plate: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, AppValidators.plate],
    }),
  });
  protected readonly searching = signal(false);
  protected readonly lookup = signal<VehicleLookup | null>(null);
  /** Placa buscada que no está registrada: hay que darla de alta. */
  protected readonly notFoundPlate = signal<string | null>(null);
  protected readonly ownerMode = signal<OwnerMode>('search');
  protected readonly newOwner = signal<Customer | null>(null);
  protected readonly transferring = signal(false);

  /** Vehículo listo para la orden (registrado y en uso). */
  protected readonly vehicle = computed(() => {
    const lookup = this.lookup();
    return lookup?.vehicle.active ? lookup.vehicle : null;
  });
  /** Vehículo retirado por su dueño anterior: se pasa a un cliente antes de crear la orden. */
  protected readonly archivedVehicle = computed(() => {
    const lookup = this.lookup();
    return lookup && !lookup.vehicle.active ? lookup.vehicle : null;
  });

  // ---------------------------------------------------------------- paso 2: servicios
  protected readonly services = rxResource({
    stream: () => this.serviceApi.list({ active: true }),
  });
  /** Servicio elegido → mecánico (null: asignación automática). */
  protected readonly selection = signal<ReadonlyMap<number, number | null>>(new Map());
  protected readonly selectedServices = computed(() => {
    const services = this.services.hasValue() ? this.services.value() : [];
    return services.filter((service) => this.selection().has(service.id));
  });
  protected readonly total = computed(() =>
    this.selectedServices().reduce((sum, service) => sum + service.basePrice, 0),
  );

  // ---------------------------------------------------------------- paso 3: detalles
  protected readonly details = inject(NonNullableFormBuilder).group({
    description: ['', Validators.maxLength(1000)],
    mileage: [null as number | null, [Validators.min(0), Validators.max(3_000_000)]],
  });
  protected readonly creating = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const plate = this.plateParam();
    if (plate) {
      this.plateForm.controls.plate.setValue(plate.toUpperCase());
      this.search();
    }
  }

  protected search(): void {
    const control = this.plateForm.controls.plate;
    if (control.invalid) {
      control.markAsTouched();
      return;
    }
    const plate = control.value.trim().toUpperCase();
    this.resetVehicle();
    this.searching.set(true);
    this.vehicleApi.lookup(plate).subscribe({
      next: (lookup) => {
        this.searching.set(false);
        this.lookup.set(lookup);
      },
      error: (error: unknown) => {
        this.searching.set(false);
        if (ApiError.from(error).hasStatus(404)) {
          this.notFoundPlate.set(plate);
        } else {
          this.toast.error(error);
        }
      },
    });
  }

  protected resetVehicle(): void {
    this.lookup.set(null);
    this.notFoundPlate.set(null);
    this.newOwner.set(null);
    this.ownerMode.set('search');
  }

  protected onCustomerCreated({ customer }: CustomerCreated): void {
    this.chooseOwner(customer);
  }

  protected chooseOwner(customer: Customer): void {
    const archived = this.archivedVehicle();
    if (archived) {
      this.transferTo(archived, customer);
    } else {
      this.newOwner.set(customer);
    }
  }

  protected readonly registerVehicle = (request: VehicleRequest) =>
    this.vehicleApi.create(this.newOwner()!.id, request);

  protected onVehicleRegistered(vehicle: Vehicle): void {
    this.toast.success(
      `Vehículo ${vehicle.plate} registrado a nombre de ${vehicle.owner.fullName}.`,
    );
    this.notFoundPlate.set(null);
    this.newOwner.set(null);
    this.lookup.set({ vehicle, ownerLinked: true });
  }

  protected isSelected(service: ServiceOffering): boolean {
    return this.selection().has(service.id);
  }

  protected toggleService(service: ServiceOffering): void {
    this.selection.update((current) => {
      const next = new Map(current);
      if (next.has(service.id)) {
        next.delete(service.id);
      } else if (next.size < MAX_ORDER_ITEMS) {
        next.set(service.id, null);
      }
      return next;
    });
  }

  protected mechanicOf(service: ServiceOffering): number | null {
    return this.selection().get(service.id) ?? null;
  }

  protected setMechanic(service: ServiceOffering, mechanicId: number | null): void {
    this.selection.update((current) => new Map(current).set(service.id, mechanicId));
  }

  protected create(): void {
    const vehicle = this.vehicle();
    if (!vehicle || this.selection().size === 0) {
      return;
    }
    if (this.details.invalid) {
      this.details.markAllAsTouched();
      return;
    }
    const value = this.details.getRawValue();
    this.creating.set(true);
    this.error.set(null);
    this.orderApi
      .create({
        vehicleId: vehicle.id,
        description: blankToNull(value.description),
        mileage:
          value.mileage === null || (value.mileage as unknown) === ''
            ? null
            : Number(value.mileage),
        items: [...this.selection()].map(([serviceId, mechanicId]) => ({ serviceId, mechanicId })),
      })
      .subscribe({
        next: (order) => {
          this.toast.success(`Orden ${order.code} creada.`);
          void this.router.navigateByUrl(URLS.workshop.order(order.id));
        },
        error: (error: unknown) => {
          this.creating.set(false);
          if (!applyServerErrors(this.details, error)) {
            this.error.set(errorMessage(error));
          }
        },
      });
  }

  private transferTo(vehicle: Vehicle, customer: Customer): void {
    this.transferring.set(true);
    this.vehicleApi.transfer(vehicle.id, customer.id).subscribe({
      next: (updated) => {
        this.transferring.set(false);
        this.toast.success(
          `El vehículo ${updated.plate} ahora está a nombre de ${updated.owner.fullName}.`,
        );
        this.lookup.set({ vehicle: updated, ownerLinked: true });
      },
      error: (error: unknown) => {
        this.transferring.set(false);
        this.toast.error(error);
      },
    });
  }
}
