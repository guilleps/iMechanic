import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../../core/auth/auth.service';
import { ApiError, errorMessage } from '../../../../core/http/api-error';
import { ToastService } from '../../../../core/notifications/toast.service';
import { URLS } from '../../../../core/routing/app-paths';
import { AppValidators } from '../../../../shared/forms/app-validators';
import { applyServerErrors } from '../../../../shared/forms/server-errors';
import { AuthAccountApi } from '../../data/auth-account.api';

/** Destino del correo de invitación (personal o cliente registrado por un taller): /auth/activate?token=... */
@Component({
  selector: 'app-activate-account-page',
  standalone: false,
  templateUrl: './activate-account.page.html',
})
export class ActivateAccountPage {
  private readonly api = inject(AuthAccountApi);
  private readonly auth = inject(AuthService);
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
  protected readonly expired = signal(false);

  protected submit(): void {
    const token = this.token();
    if (!token) {
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.error.set(null);
    this.api.activate({ token, password: this.form.getRawValue().password }).subscribe({
      next: (session) => {
        this.auth.startSession(session);
        this.toast.success('¡Bienvenido! Tu cuenta está activa.');
        void this.router.navigateByUrl(this.auth.homeUrl(), { replaceUrl: true });
      },
      error: (error: unknown) => {
        this.submitting.set(false);
        this.expired.set(ApiError.from(error).hasStatus(410));
        if (!applyServerErrors(this.form, error)) {
          this.error.set(errorMessage(error));
        }
      },
    });
  }
}
