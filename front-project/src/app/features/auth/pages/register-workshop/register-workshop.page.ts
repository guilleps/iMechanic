import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { ApiError, errorMessage } from '../../../../core/http/api-error';
import { URLS } from '../../../../core/routing/app-paths';
import { AppValidators } from '../../../../shared/forms/app-validators';
import { applyServerErrors, blankToNull } from '../../../../shared/forms/server-errors';
import { WorkshopRegistrationApi } from '../../../workshop/data/workshop-registration.api';

@Component({
  selector: 'app-register-workshop-page',
  standalone: false,
  templateUrl: './register-workshop.page.html',
})
export class RegisterWorkshopPage {
  private readonly api = inject(WorkshopRegistrationApi);

  protected readonly urls = URLS;
  protected readonly form = inject(NonNullableFormBuilder).group(
    {
      workshopName: ['', [AppValidators.requiredText, Validators.maxLength(120)]],
      taxId: ['', Validators.maxLength(20)],
      address: ['', [AppValidators.requiredText, Validators.maxLength(200)]],
      workshopPhone: ['', [Validators.required, AppValidators.phone]],
      firstName: ['', [AppValidators.requiredText, Validators.maxLength(60)]],
      lastName: ['', [AppValidators.requiredText, Validators.maxLength(60)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
      password: ['', [Validators.required, AppValidators.password]],
      confirmPassword: ['', Validators.required],
    },
    { validators: AppValidators.matching('password', 'confirmPassword') },
  );
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);
  /** Correo al que se envió la confirmación (muestra el aviso "revisa tu correo"). */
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
        workshopName: value.workshopName.trim(),
        taxId: blankToNull(value.taxId),
        address: value.address.trim(),
        workshopPhone: value.workshopPhone.trim(),
        firstName: value.firstName.trim(),
        lastName: value.lastName.trim(),
        email: value.email.trim(),
        password: value.password,
      })
      .subscribe({
        next: (response) => this.sentTo.set(response.email),
        error: (error: unknown) => {
          this.submitting.set(false);
          if (ApiError.from(error).hasStatus(409)) {
            this.form.controls.email.setErrors({ server: errorMessage(error) });
            return;
          }
          if (!applyServerErrors(this.form, error)) {
            this.error.set(errorMessage(error));
          }
        },
      });
  }
}
