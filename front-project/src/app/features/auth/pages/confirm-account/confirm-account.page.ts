import { Component, inject, input, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../../../core/auth/auth.service';
import { ApiError } from '../../../../core/http/api-error';
import { ToastService } from '../../../../core/notifications/toast.service';
import { URLS } from '../../../../core/routing/app-paths';
import { AuthAccountApi } from '../../data/auth-account.api';

type ConfirmState = 'confirming' | 'expired' | 'invalid';

/** Destino del enlace de confirmación del correo: /auth/confirm?token=... */
@Component({
  selector: 'app-confirm-account-page',
  standalone: false,
  template: `
    @switch (state()) {
      @case ('confirming') {
        <app-spinner label="Confirmando tu correo..." />
      }
      @case ('expired') {
        <div class="card p-8 text-center">
          <h1 class="text-2xl font-extrabold">El enlace venció</h1>
          <p class="mt-3 text-gray-600">{{ message() }}</p>
          <a [routerLink]="urls.resendConfirmation" class="btn btn-primary mt-6"
            >Pedir un enlace nuevo</a
          >
        </div>
      }
      @case ('invalid') {
        <div class="card p-8 text-center">
          <h1 class="text-2xl font-extrabold">No pudimos confirmar tu correo</h1>
          <p class="mt-3 text-gray-600">{{ message() }}</p>
          <p class="mt-2 text-sm text-gray-500">Si ya confirmaste tu cuenta, solo inicia sesión.</p>
          <a [routerLink]="urls.login" class="btn btn-primary mt-6">Ir a iniciar sesión</a>
        </div>
      }
    }
  `,
})
export class ConfirmAccountPage implements OnInit {
  private readonly api = inject(AuthAccountApi);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  readonly token = input<string>();

  protected readonly urls = URLS;
  protected readonly state = signal<ConfirmState>('confirming');
  protected readonly message = signal('');

  ngOnInit(): void {
    const token = this.token();
    if (!token) {
      this.fail(new ApiError(400, 'El enlace no es válido. Ábrelo de nuevo desde el correo.'));
      return;
    }
    this.api.confirm(token).subscribe({
      next: (session) => {
        this.auth.startSession(session);
        this.toast.success('¡Listo! Tu correo quedó confirmado.');
        void this.router.navigateByUrl(this.auth.homeUrl(), { replaceUrl: true });
      },
      error: (error: unknown) => this.fail(ApiError.from(error)),
    });
  }

  private fail(error: ApiError): void {
    this.message.set(error.message);
    this.state.set(error.hasStatus(410) ? 'expired' : 'invalid');
  }
}
