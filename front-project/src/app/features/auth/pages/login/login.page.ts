import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../../core/auth/auth.service';
import { safeReturnUrl } from '../../../../core/auth/roles';
import { errorMessage } from '../../../../core/http/api-error';
import { URLS } from '../../../../core/routing/app-paths';

@Component({
  selector: 'app-login-page',
  standalone: false,
  templateUrl: './login.page.html',
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** Ruta a la que volver después de iniciar sesión (query param). */
  readonly returnUrl = input<string>();

  protected readonly urls = URLS;
  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.error.set(null);
    const { email, password } = this.form.getRawValue();
    this.auth.login({ email: email.trim(), password }).subscribe({
      next: (user) => void this.router.navigateByUrl(safeReturnUrl(this.returnUrl(), user.role)),
      error: (error: unknown) => {
        this.submitting.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }
}
