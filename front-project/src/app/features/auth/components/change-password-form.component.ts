import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { errorMessage } from '../../../core/http/api-error';
import { ToastService } from '../../../core/notifications/toast.service';
import { AppValidators } from '../../../shared/forms/app-validators';
import { applyServerErrors } from '../../../shared/forms/server-errors';
import { AlertComponent } from '../../../shared/ui/alert.component';
import { FormFieldComponent } from '../../../shared/ui/form-field.component';
import { AuthAccountApi } from '../data/auth-account.api';

/** Cambio de contraseña de la cuenta en sesión. Standalone: lo usan los perfiles de todos los roles. */
@Component({
  selector: 'app-change-password-form',
  imports: [ReactiveFormsModule, FormFieldComponent, AlertComponent],
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()" class="space-y-4" novalidate>
      @if (error(); as message) {
        <app-alert>{{ message }}</app-alert>
      }
      <app-form-field
        label="Contraseña actual"
        for="currentPassword"
        [control]="form.controls.currentPassword"
      >
        <input
          id="currentPassword"
          type="password"
          class="input"
          formControlName="currentPassword"
          autocomplete="current-password"
        />
      </app-form-field>
      <app-form-field
        label="Nueva contraseña"
        for="newPassword"
        [control]="form.controls.newPassword"
        hint="De 8 a 72 caracteres, con al menos una letra y un número."
      >
        <input
          id="newPassword"
          type="password"
          class="input"
          formControlName="newPassword"
          autocomplete="new-password"
        />
      </app-form-field>
      <app-form-field
        label="Repite la nueva contraseña"
        for="confirmPassword"
        [control]="form.controls.confirmPassword"
      >
        <input
          id="confirmPassword"
          type="password"
          class="input"
          formControlName="confirmPassword"
          autocomplete="new-password"
        />
        @if (form.errors?.['mismatch'] && form.controls.confirmPassword.touched) {
          <p class="mt-1 text-xs font-medium text-brand-red">{{ form.errors?.['mismatch'] }}</p>
        }
      </app-form-field>
      <p class="text-xs text-gray-500">
        Al cambiarla, se cerrarán tus sesiones en otros dispositivos.
      </p>
      <button type="submit" class="btn btn-primary" [disabled]="saving()">
        {{ saving() ? 'Guardando...' : 'Cambiar contraseña' }}
      </button>
    </form>
  `,
})
export class ChangePasswordFormComponent {
  private readonly api = inject(AuthAccountApi);
  private readonly toast = inject(ToastService);

  protected readonly form = inject(NonNullableFormBuilder).group(
    {
      currentPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, AppValidators.password]],
      confirmPassword: ['', Validators.required],
    },
    { validators: AppValidators.matching('newPassword', 'confirmPassword') },
  );
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { currentPassword, newPassword } = this.form.getRawValue();
    this.saving.set(true);
    this.error.set(null);
    this.api.changePassword({ currentPassword, newPassword }).subscribe({
      next: (response) => {
        this.saving.set(false);
        this.form.reset();
        this.toast.success(response.message);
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
