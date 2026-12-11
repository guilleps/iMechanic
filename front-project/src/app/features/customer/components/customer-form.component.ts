import { Component, inject, input, OnInit, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { errorMessage } from '../../../core/http/api-error';
import { AppValidators } from '../../../shared/forms/app-validators';
import { applyServerErrors, blankToNull } from '../../../shared/forms/server-errors';
import { AlertComponent } from '../../../shared/ui/alert.component';
import { FormFieldComponent } from '../../../shared/ui/form-field.component';
import { Customer, CustomerCreated } from '../data/customer.models';
import { WorkshopCustomerApi } from '../data/workshop-customer.api';

/**
 * Registro (sin customer) o edición (con customer) de un cliente por el taller.
 * Standalone: se usa en su propia página y dentro del asistente de nueva orden.
 */
@Component({
  selector: 'app-customer-form',
  imports: [ReactiveFormsModule, FormFieldComponent, AlertComponent],
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()" class="space-y-4" novalidate>
      @if (error(); as message) {
        <app-alert>{{ message }}</app-alert>
      }
      <div class="grid gap-4 sm:grid-cols-2">
        <app-form-field label="Nombre" for="customerFirstName" [control]="form.controls.firstName">
          <input id="customerFirstName" class="input" formControlName="firstName" />
        </app-form-field>
        <app-form-field label="Apellido" for="customerLastName" [control]="form.controls.lastName">
          <input id="customerLastName" class="input" formControlName="lastName" />
        </app-form-field>
        <app-form-field
          label="DNI / documento"
          for="customerDocument"
          [control]="form.controls.documentNumber"
          [optional]="true"
        >
          <input id="customerDocument" class="input" formControlName="documentNumber" />
        </app-form-field>
        <app-form-field
          label="Teléfono"
          for="customerPhone"
          [control]="form.controls.phone"
          [optional]="true"
        >
          <input id="customerPhone" type="tel" class="input" formControlName="phone" />
        </app-form-field>
      </div>
      @if (!customer()) {
        <app-form-field
          label="Correo"
          for="customerEmail"
          [control]="form.controls.email"
          [optional]="true"
          hint="Con correo, el cliente recibe los avisos de su orden y puede seguirla en línea."
        >
          <input id="customerEmail" type="email" class="input" formControlName="email" />
        </app-form-field>
        @if (form.controls.email.value.trim()) {
          <label class="flex items-start gap-2 text-sm">
            <input
              type="checkbox"
              class="mt-0.5 size-4 accent-brand-orange"
              formControlName="sendInvitation"
            />
            <span>Invitarlo a crear su cuenta en iMechanic para ver sus órdenes y vehículos.</span>
          </label>
        }
        <p class="text-xs text-gray-500">
          Si la persona ya está registrada en iMechanic (mismo correo o documento), se vincula a tu
          taller con sus datos actuales.
        </p>
      }
      <div class="flex justify-end gap-2 pt-2">
        <button type="button" class="btn btn-secondary" (click)="cancelled.emit()">Cancelar</button>
        <button type="submit" class="btn btn-primary" [disabled]="saving()">
          {{ saving() ? 'Guardando...' : customer() ? 'Guardar cambios' : 'Registrar cliente' }}
        </button>
      </div>
    </form>
  `,
})
export class CustomerFormComponent implements OnInit {
  private readonly api = inject(WorkshopCustomerApi);

  readonly customer = input<Customer | null>(null);
  readonly created = output<CustomerCreated>();
  readonly updated = output<Customer>();
  readonly cancelled = output<void>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    firstName: ['', [AppValidators.requiredText, Validators.maxLength(60)]],
    lastName: ['', [AppValidators.requiredText, Validators.maxLength(60)]],
    documentNumber: ['', AppValidators.document],
    phone: ['', AppValidators.phone],
    email: ['', [Validators.email, Validators.maxLength(100)]],
    sendInvitation: [true],
  });
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const customer = this.customer();
    if (customer) {
      this.form.patchValue({
        firstName: customer.firstName,
        lastName: customer.lastName,
        documentNumber: customer.documentNumber ?? '',
        phone: customer.phone ?? '',
      });
      this.form.controls.email.disable();
    }
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    const data = {
      firstName: value.firstName.trim(),
      lastName: value.lastName.trim(),
      documentNumber: blankToNull(value.documentNumber),
      phone: blankToNull(value.phone),
    };
    const customer = this.customer();
    this.saving.set(true);
    this.error.set(null);
    const onError = (error: unknown) => {
      this.saving.set(false);
      if (!applyServerErrors(this.form, error)) {
        this.error.set(errorMessage(error));
      }
    };
    if (customer) {
      this.api.update(customer.id, data).subscribe({
        next: (updated) => {
          this.saving.set(false);
          this.updated.emit(updated);
        },
        error: onError,
      });
      return;
    }
    const email = blankToNull(value.email);
    this.api
      .create({ ...data, email, sendInvitation: email !== null && value.sendInvitation })
      .subscribe({
        next: (created) => {
          this.saving.set(false);
          this.created.emit(created);
        },
        error: onError,
      });
  }
}
