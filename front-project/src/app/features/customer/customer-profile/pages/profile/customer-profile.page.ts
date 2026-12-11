import { Component, effect, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { AuthService } from '../../../../../core/auth/auth.service';
import { errorMessage } from '../../../../../core/http/api-error';
import { ToastService } from '../../../../../core/notifications/toast.service';
import { AppValidators } from '../../../../../shared/forms/app-validators';
import { applyServerErrors, blankToNull } from '../../../../../shared/forms/server-errors';
import { CustomerProfileApi } from '../../../data/customer-profile.api';

@Component({
  selector: 'app-customer-profile-page',
  standalone: false,
  templateUrl: './customer-profile.page.html',
})
export class CustomerProfilePage {
  private readonly api = inject(CustomerProfileApi);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);

  protected readonly profile = rxResource({ stream: () => this.api.get() });
  protected readonly form = inject(NonNullableFormBuilder).group({
    firstName: ['', [AppValidators.requiredText, Validators.maxLength(60)]],
    lastName: ['', [AppValidators.requiredText, Validators.maxLength(60)]],
    documentNumber: ['', AppValidators.document],
    phone: ['', AppValidators.phone],
  });
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  constructor() {
    effect(() => {
      if (this.profile.hasValue()) {
        const profile = this.profile.value();
        this.form.reset({
          firstName: profile.firstName,
          lastName: profile.lastName,
          documentNumber: profile.documentNumber ?? '',
          phone: profile.phone ?? '',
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
        firstName: value.firstName.trim(),
        lastName: value.lastName.trim(),
        documentNumber: blankToNull(value.documentNumber),
        phone: blankToNull(value.phone),
      })
      .subscribe({
        next: (profile) => {
          this.saving.set(false);
          this.profile.set(profile);
          this.auth.updateName(profile.firstName, profile.lastName);
          this.toast.success('Tus datos se guardaron.');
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
