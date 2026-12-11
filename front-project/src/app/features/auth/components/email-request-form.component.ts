import { Component, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import { MessageResponse } from '../../../core/http/api.types';
import { errorMessage } from '../../../core/http/api-error';

/** Pide un correo y muestra la respuesta del backend (que es la misma exista o no la cuenta). */
@Component({
  selector: 'app-email-request-form',
  standalone: false,
  template: `
    @if (sentMessage(); as message) {
      <app-alert tone="success" class="mt-8">{{ message }}</app-alert>
    } @else {
      <form [formGroup]="form" (ngSubmit)="submit()" class="mt-8 space-y-4" novalidate>
        @if (error(); as message) {
          <app-alert>{{ message }}</app-alert>
        }
        <app-form-field label="Correo" for="email" [control]="form.controls.email">
          <input
            id="email"
            type="email"
            class="input"
            formControlName="email"
            autocomplete="email"
          />
        </app-form-field>
        <button
          type="submit"
          class="btn btn-primary w-full py-3 text-base"
          [disabled]="submitting()"
        >
          {{ submitting() ? 'Enviando...' : submitLabel() }}
        </button>
      </form>
    }
  `,
})
export class EmailRequestFormComponent {
  readonly send = input.required<(email: string) => Observable<MessageResponse>>();
  readonly submitLabel = input('Enviar enlace');
  readonly sent = output<string>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
  });
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly sentMessage = signal<string | null>(null);

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.error.set(null);
    this.send()(this.form.getRawValue().email.trim()).subscribe({
      next: (response) => this.sentMessage.set(response.message),
      error: (error: unknown) => {
        this.submitting.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }
}
