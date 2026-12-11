import { Component, effect, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { AuthService } from '../../../../../core/auth/auth.service';
import { ROLE_LABELS } from '../../../../../core/auth/roles';
import { errorMessage } from '../../../../../core/http/api-error';
import { ToastService } from '../../../../../core/notifications/toast.service';
import { AppValidators } from '../../../../../shared/forms/app-validators';
import { applyServerErrors, blankToNull } from '../../../../../shared/forms/server-errors';
import { WorkshopProfileApi } from '../../../data/workshop-profile.api';

/** Datos del taller (editables por el administrador) y la cuenta propia. */
@Component({
  selector: 'app-settings-page',
  standalone: false,
  templateUrl: './settings.page.html',
})
export class SettingsPage {
  private readonly api = inject(WorkshopProfileApi);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);

  protected readonly roleLabels = ROLE_LABELS;
  protected readonly workshop = rxResource({ stream: () => this.api.get() });
  protected readonly form = inject(NonNullableFormBuilder).group({
    name: ['', [AppValidators.requiredText, Validators.maxLength(120)]],
    taxId: ['', Validators.maxLength(20)],
    address: ['', [AppValidators.requiredText, Validators.maxLength(200)]],
    phone: ['', [Validators.required, AppValidators.phone]],
  });
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  constructor() {
    if (!this.auth.isAdmin()) {
      this.form.disable();
    }
    effect(() => {
      if (this.workshop.hasValue()) {
        const workshop = this.workshop.value();
        this.form.reset({
          name: workshop.name,
          taxId: workshop.taxId ?? '',
          address: workshop.address,
          phone: workshop.phone,
        });
      }
    });
  }

  protected save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    this.saving.set(true);
    this.error.set(null);
    this.api
      .update({
        name: value.name.trim(),
        taxId: blankToNull(value.taxId),
        address: value.address.trim(),
        phone: value.phone.trim(),
      })
      .subscribe({
        next: (workshop) => {
          this.saving.set(false);
          this.workshop.set(workshop);
          this.auth.updateWorkshopName(workshop.name);
          this.toast.success('Datos del taller guardados.');
        },
        error: (error: unknown) => {
          this.saving.set(false);
          if (!applyServerErrors(this.form, error)) {
            this.error.set(errorMessage(error));
          }
        },
      });
  }
}
