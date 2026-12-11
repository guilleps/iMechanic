import { Component, inject } from '@angular/core';
import { URLS } from '../../../../core/routing/app-paths';
import { AuthAccountApi } from '../../data/auth-account.api';

/** Reenvía la confirmación del correo o la invitación pendiente. */
@Component({
  selector: 'app-resend-confirmation-page',
  standalone: false,
  template: `
    <h1 class="text-3xl font-extrabold">Reenviar enlace de activación</h1>
    <p class="mt-1 text-gray-500">
      Si tu cuenta está pendiente de confirmar o activar, te enviaremos un nuevo enlace.
    </p>
    <app-email-request-form [send]="send" submitLabel="Reenviar enlace" />
    <p class="mt-6 text-center text-sm">
      <a [routerLink]="urls.login" class="link">Volver a iniciar sesión</a>
    </p>
  `,
})
export class ResendConfirmationPage {
  private readonly api = inject(AuthAccountApi);

  protected readonly urls = URLS;
  protected readonly send = (email: string) => this.api.resendConfirmation(email);
}
