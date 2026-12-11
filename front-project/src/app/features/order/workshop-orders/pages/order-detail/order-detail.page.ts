import { DOCUMENT } from '@angular/common';
import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import { AuthService } from '../../../../../core/auth/auth.service';
import { ConfirmService } from '../../../../../core/notifications/confirm.service';
import { ToastService } from '../../../../../core/notifications/toast.service';
import { URLS } from '../../../../../core/routing/app-paths';
import { pollWhileVisible } from '../../../../../core/utils/polling';
import { AppValidators } from '../../../../../shared/forms/app-validators';
import { applyServerErrors, blankToNull } from '../../../../../shared/forms/server-errors';
import { ServiceOfferingApi } from '../../../../catalog/data/service-offering.api';
import { VEHICLE_TYPE_LABELS } from '../../../../vehicle/data/vehicle.models';
import { Evidence, isClosedOrder, OrderDetail, OrderItem } from '../../../data/order.models';
import { WorkshopOrderApi } from '../../../data/workshop-order.api';

/** Ficha de la orden para el taller: servicios, fotos, historial, entrega, cancelación e impresión. */
@Component({
  selector: 'app-order-detail-page',
  standalone: false,
  templateUrl: './order-detail.page.html',
})
export class OrderDetailPage {
  private readonly api = inject(WorkshopOrderApi);
  private readonly serviceApi = inject(ServiceOfferingApi);
  private readonly confirm = inject(ConfirmService);
  private readonly toast = inject(ToastService);
  private readonly document = inject(DOCUMENT);
  private readonly fb = inject(NonNullableFormBuilder);
  protected readonly auth = inject(AuthService);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly urls = URLS;
  protected readonly typeLabels = VEHICLE_TYPE_LABELS;

  protected readonly order = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.api.get(id),
  });
  protected readonly timeline = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.api.timeline(id),
  });
  protected readonly busy = signal(false);

  protected readonly closed = computed(
    () => this.order.hasValue() && isClosedOrder(this.order.value().status),
  );
  protected readonly itemNames = computed(() =>
    Object.fromEntries(
      (this.order.hasValue() ? this.order.value().items : []).map((i) => [i.id, i.serviceName]),
    ),
  );

  // ---------------------------------------------------------------- fotos
  protected readonly uploadEvidence = (file: File, description: string | null) =>
    this.api.addEvidence(this.id(), file, description);
  protected readonly deleteEvidence = (evidence: Evidence) =>
    this.api.deleteEvidence(this.id(), evidence.id);

  // ---------------------------------------------------------------- descripción y kilometraje
  protected readonly editingDetails = signal(false);
  protected readonly detailsForm = this.fb.group({
    description: ['', Validators.maxLength(1000)],
    mileage: [null as number | null, [Validators.min(0), Validators.max(3_000_000)]],
  });

  // ---------------------------------------------------------------- servicios
  protected readonly addingItem = signal(false);
  protected readonly newServiceId = signal<number | null>(null);
  protected readonly newMechanicId = signal<number | null>(null);
  protected readonly activeServices = rxResource({
    params: () => (this.addingItem() ? true : undefined),
    stream: () => this.serviceApi.list({ active: true }),
  });
  protected readonly availableServices = computed(() => {
    const inOrder = new Set(
      (this.order.hasValue() ? this.order.value().items : []).map((i) => i.serviceId),
    );
    return (this.activeServices.hasValue() ? this.activeServices.value() : []).filter(
      (s) => !inOrder.has(s.id),
    );
  });
  protected readonly reassigning = signal<OrderItem | null>(null);
  protected readonly reassignTo = signal<number | null>(null);

  // ---------------------------------------------------------------- cancelación
  protected readonly cancelling = signal(false);
  protected readonly cancelForm = this.fb.group({
    reason: ['', [AppValidators.requiredText, Validators.maxLength(500)]],
  });

  constructor() {
    pollWhileVisible(() => {
      // No se refresca a mitad de una acción para no pisar su resultado
      if (!this.busy()) {
        this.order.reload();
        this.timeline.reload();
      }
    });
  }

  protected print(): void {
    this.document.defaultView?.print();
  }

  protected openDetails(order: OrderDetail): void {
    this.detailsForm.reset({ description: order.description ?? '', mileage: order.mileage });
    this.editingDetails.set(true);
  }

  protected saveDetails(): void {
    if (this.detailsForm.invalid) {
      this.detailsForm.markAllAsTouched();
      return;
    }
    const value = this.detailsForm.getRawValue();
    const mileage =
      value.mileage === null || (value.mileage as unknown) === '' ? null : Number(value.mileage);
    this.run(
      this.api.update(this.id(), { description: blankToNull(value.description), mileage }),
      'Datos de la recepción guardados.',
      () => this.editingDetails.set(false),
      (error) => applyServerErrors(this.detailsForm, error),
    );
  }

  protected openAddItem(): void {
    this.newServiceId.set(null);
    this.newMechanicId.set(null);
    this.addingItem.set(true);
  }

  protected selectNewService(value: string): void {
    this.newServiceId.set(value ? Number(value) : null);
    this.newMechanicId.set(null);
  }

  protected addItem(): void {
    const serviceId = this.newServiceId();
    if (serviceId === null) {
      return;
    }
    this.run(
      this.api.addItem(this.id(), { serviceId, mechanicId: this.newMechanicId() }),
      'Servicio agregado.',
      () => this.addingItem.set(false),
    );
  }

  protected openReassign(item: OrderItem): void {
    this.reassignTo.set(item.mechanic?.id ?? null);
    this.reassigning.set(item);
  }

  protected reassign(item: OrderItem): void {
    const mechanicId = this.reassignTo();
    if (mechanicId === null || mechanicId === item.mechanic?.id) {
      this.reassigning.set(null);
      return;
    }
    this.run(this.api.assignMechanic(this.id(), item.id, mechanicId), 'Mecánico asignado.', () =>
      this.reassigning.set(null),
    );
  }

  protected async removeItem(item: OrderItem): Promise<void> {
    const accepted = await this.confirm.ask({
      title: 'Quitar servicio',
      message: `Se quitará "${item.serviceName}" de la orden y se recalculará el total.`,
      confirmText: 'Quitar',
      tone: 'danger',
    });
    if (accepted) {
      this.run(this.api.removeItem(this.id(), item.id), 'Servicio quitado.');
    }
  }

  protected async deliver(order: OrderDetail): Promise<void> {
    const accepted = await this.confirm.ask({
      title: 'Entregar vehículo',
      message: `Confirma que ${order.customer.fullName} recibe el vehículo ${order.vehicle.plate}. La orden ya no se podrá modificar.`,
      confirmText: 'Entregar',
    });
    if (accepted) {
      this.run(this.api.deliver(this.id()), 'Orden entregada.');
    }
  }

  protected openCancel(): void {
    this.cancelForm.reset();
    this.cancelling.set(true);
  }

  protected cancelOrder(): void {
    if (this.cancelForm.invalid) {
      this.cancelForm.markAllAsTouched();
      return;
    }
    this.run(
      this.api.cancel(this.id(), this.cancelForm.getRawValue().reason.trim()),
      'Orden cancelada.',
      () => this.cancelling.set(false),
    );
  }

  protected onEvidenceUploaded(evidence: Evidence): void {
    this.order.update((order) => order && { ...order, evidences: [...order.evidences, evidence] });
    this.timeline.reload();
  }

  protected onEvidenceRemoved(evidence: Evidence): void {
    this.order.update(
      (order) =>
        order && { ...order, evidences: order.evidences.filter((e) => e.id !== evidence.id) },
    );
  }

  /** Ejecuta una acción que devuelve la orden actualizada y refresca el historial. */
  private run(
    request$: Observable<OrderDetail>,
    successMessage: string,
    onSuccess?: () => void,
    onError?: (error: unknown) => boolean,
  ): void {
    this.busy.set(true);
    request$.subscribe({
      next: (order) => {
        this.busy.set(false);
        this.order.set(order);
        this.timeline.reload();
        onSuccess?.();
        this.toast.success(successMessage);
      },
      error: (error: unknown) => {
        this.busy.set(false);
        if (!onError?.(error)) {
          this.toast.error(error);
        }
      },
    });
  }
}
