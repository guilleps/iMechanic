import { Component, effect, inject, input, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FormControl, NonNullableFormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { errorMessage } from '../../../../core/http/api-error';
import { ToastService } from '../../../../core/notifications/toast.service';
import { URLS } from '../../../../core/routing/app-paths';
import { AppValidators } from '../../../../shared/forms/app-validators';
import { applyServerErrors, blankToNull } from '../../../../shared/forms/server-errors';
import {
  MAX_SERVICE_STEPS,
  SERVICE_CATEGORIES,
  SERVICE_CATEGORY_LABELS,
  ServiceCategory,
  ServiceOffering,
} from '../../data/catalog.models';
import { ServiceOfferingApi } from '../../data/service-offering.api';

/** Id opcional de la ruta: /catalog/new no lo trae. */
function optionalId(value: string | number | undefined): number | null {
  const id = Number(value);
  return value === undefined || Number.isNaN(id) ? null : id;
}

/** Precio con hasta 8 enteros y 2 decimales (igual que el backend). */
const PRICE = /^\d{1,8}(\.\d{1,2})?$/;

/** Alta y edición de un servicio con su checklist (solo administrador). */
@Component({
  selector: 'app-service-form-page',
  standalone: false,
  templateUrl: './service-form.page.html',
})
export class ServiceFormPage {
  private readonly api = inject(ServiceOfferingApi);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input(null, { transform: optionalId });

  protected readonly urls = URLS;
  protected readonly categories = SERVICE_CATEGORIES;
  protected readonly categoryLabels = SERVICE_CATEGORY_LABELS;
  protected readonly maxSteps = MAX_SERVICE_STEPS;

  protected readonly service = rxResource({
    params: () => this.id() ?? undefined,
    stream: ({ params: id }) => this.api.get(id),
  });
  protected readonly form = this.fb.group({
    name: ['', [AppValidators.requiredText, Validators.maxLength(100)]],
    description: ['', Validators.maxLength(500)],
    category: ['MAINTENANCE' as ServiceCategory, Validators.required],
    basePrice: [
      null as number | null,
      [Validators.required, Validators.min(0), Validators.pattern(PRICE)],
    ],
    steps: this.fb.array<FormControl<string>>([]),
  });
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  constructor() {
    effect(() => {
      if (this.service.hasValue()) {
        this.fill(this.service.value());
      }
    });
  }

  protected get steps() {
    return this.form.controls.steps;
  }

  protected addStep(): void {
    if (this.steps.length < MAX_SERVICE_STEPS) {
      this.steps.push(this.stepControl(''));
      this.steps.markAsDirty();
    }
  }

  protected removeStep(index: number): void {
    this.steps.removeAt(index);
    this.steps.markAsDirty();
  }

  protected moveStep(index: number, offset: -1 | 1): void {
    const target = index + offset;
    if (target < 0 || target >= this.steps.length) {
      return;
    }
    const control = this.steps.at(index);
    this.steps.removeAt(index, { emitEvent: false });
    this.steps.insert(target, control);
    this.steps.markAsDirty();
  }

  protected save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    const request = {
      name: value.name.trim(),
      description: blankToNull(value.description),
      category: value.category,
      basePrice: Number(value.basePrice),
      steps: value.steps.map((step) => step.trim()),
    };
    const id = this.id();
    this.saving.set(true);
    this.error.set(null);
    (id === null ? this.api.create(request) : this.api.update(id, request)).subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.toast.success(id === null ? `Servicio "${saved.name}" creado.` : 'Cambios guardados.');
        void this.router.navigateByUrl(URLS.workshop.services);
      },
      error: (error: unknown) => {
        this.saving.set(false);
        if (!applyServerErrors(this.form, error)) {
          this.error.set(errorMessage(error));
        }
      },
    });
  }

  private fill(service: ServiceOffering): void {
    this.steps.clear({ emitEvent: false });
    service.steps.forEach((step) => this.steps.push(this.stepControl(step), { emitEvent: false }));
    this.form.reset({
      name: service.name,
      description: service.description ?? '',
      category: service.category,
      basePrice: service.basePrice,
      steps: service.steps,
    });
  }

  private stepControl(value: string): FormControl<string> {
    return this.fb.control(value, [AppValidators.requiredText, Validators.maxLength(150)]);
  }
}
