import { Component, inject } from '@angular/core';
import { URLS } from '../../../../core/routing/app-paths';
import { AuthAccountApi } from '../../data/auth-account.api';

@Component({
  selector: 'app-forgot-password-page',
  standalone: false,
  template: `
    <h1 class="text-3xl font-extrabold">¿Olvidaste tu contraseña?</h1>
    <p class="mt-1 text-gray-500">Te enviaremos un enlace para crear una nueva.</p>
    <app-email-request-form [send]="send" />
    <p class="mt-6 text-center text-sm">
      <a [routerLink]="urls.login" class="link">Volver a iniciar sesión</a>
    </p>
  `,
})
export class ForgotPasswordPage {
  private readonly api = inject(AuthAccountApi);

  protected readonly urls = URLS;
  protected readonly send = (email: string) => this.api.forgotPassword(email);
}
