import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { errorMessage } from '../../../../core/http/api-error';
import { ToastService } from '../../../../core/notifications/toast.service';
import { URLS } from '../../../../core/routing/app-paths';
import { AppValidators } from '../../../../shared/forms/app-validators';
import { applyServerErrors } from '../../../../shared/forms/server-errors';
import { AuthAccountApi } from '../../data/auth-account.api';

/** Destino del correo "olvidé mi contraseña": /auth/reset-password?token=... */
@Component({
  selector: 'app-reset-password-page',
  standalone: false,
  template: `
    <h1 class="text-3xl font-extrabold">Crea una nueva contraseña</h1>
    <p class="mt-1 text-gray-500">Se cerrarán las sesiones abiertas en otros dispositivos.</p>

    @if (!token()) {
      <app-alert class="mt-6">El enlace no es válido. Pide uno nuevo.</app-alert>
    } @else {
      <form [formGroup]="form" (ngSubmit)="submit()" class="mt-8 space-y-4" novalidate>
        @if (error(); as message) {
          <app-alert>{{ message }}</app-alert>
        }
        <app-form-field
          label="Nueva contraseña"
          for="password"
          [control]="form.controls.password"
          hint="8 caracteres o más, con letras y números."
        >
          <input
            id="password"
            type="password"
            class="input"
            formControlName="password"
            autocomplete="new-password"
          />
        </app-form-field>
        <app-form-field
          label="Repite la contraseña"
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
        <button
          type="submit"
          class="btn btn-primary w-full py-3 text-base"
          [disabled]="submitting()"
        >
          {{ submitting() ? 'Guardando...' : 'Guardar contraseña' }}
        </button>
      </form>
    }
    <p class="mt-6 text-center text-sm">
      <a [routerLink]="urls.forgotPassword" class="link">Pedir un enlace nuevo</a>
    </p>
  `,
})
export class ResetPasswordPage {
  private readonly api = inject(AuthAccountApi);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  readonly token = input<string>();

  protected readonly urls = URLS;
  protected readonly form = inject(NonNullableFormBuilder).group(
    {
      password: ['', [Validators.required, AppValidators.password]],
      confirmPassword: ['', Validators.required],
    },
    { validators: AppValidators.matching('password', 'confirmPassword') },
  );
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);

  protected submit(): void {
    const token = this.token();
    if (!token || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.error.set(null);
    this.api.resetPassword({ token, password: this.form.getRawValue().password }).subscribe({
      next: (response) => {
        this.toast.success(response.message);
        void this.router.navigateByUrl(URLS.login, { replaceUrl: true });
      },
      error: (error: unknown) => {
        this.submitting.set(false);
        if (!applyServerErrors(this.form, error)) {
          this.error.set(errorMessage(error));
        }
      },
    });
  }
}
