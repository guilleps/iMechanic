import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { ApiError, errorMessage } from '../../../../core/http/api-error';
import { URLS } from '../../../../core/routing/app-paths';
import { AppValidators } from '../../../../shared/forms/app-validators';
import { applyServerErrors, blankToNull } from '../../../../shared/forms/server-errors';
import { CustomerRegistrationApi } from '../../../customer/data/customer-registration.api';

@Component({
  selector: 'app-register-customer-page',
  standalone: false,
  templateUrl: './register-customer.page.html',
})
export class RegisterCustomerPage {
  private readonly api = inject(CustomerRegistrationApi);

  protected readonly urls = URLS;
  protected readonly form = inject(NonNullableFormBuilder).group(
    {
      firstName: ['', [AppValidators.requiredText, Validators.maxLength(60)]],
      lastName: ['', [AppValidators.requiredText, Validators.maxLength(60)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
      phone: ['', AppValidators.phone],
      documentNumber: ['', AppValidators.document],
      password: ['', [Validators.required, AppValidators.password]],
      confirmPassword: ['', Validators.required],
    },
    { validators: AppValidators.matching('password', 'confirmPassword') },
  );
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly sentTo = signal<string | null>(null);

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    this.submitting.set(true);
    this.error.set(null);
    this.api
      .register({
        firstName: value.firstName.trim(),
        lastName: value.lastName.trim(),
        email: value.email.trim(),
        password: value.password,
        phone: blankToNull(value.phone),
        documentNumber: blankToNull(value.documentNumber)?.toUpperCase() ?? null,
      })
      .subscribe({
        next: (response) => this.sentTo.set(response.email),
        error: (error: unknown) => {
          this.submitting.set(false);
          const apiError = ApiError.from(error);
          if (apiError.hasStatus(409) && !apiError.hasFieldErrors) {
            this.error.set(apiError.message);
            return;
          }
          if (!applyServerErrors(this.form, error)) {
            this.error.set(errorMessage(error));
          }
        },
      });
  }
}
