import { Component, inject, input, OnDestroy, signal } from '@angular/core';
import { ToastService } from '../../../core/notifications/toast.service';
import { URLS } from '../../../core/routing/app-paths';
import { AuthAccountApi } from '../data/auth-account.api';

const RESEND_COOLDOWN_SECONDS = 60;

/** "Revisa tu correo": se muestra tras registrarse, con opción de reenviar el enlace. */
@Component({
  selector: 'app-email-sent',
  standalone: false,
  template: `
    <div class="card p-8 text-center">
      <span
        class="mx-auto mb-4 inline-flex rounded-full bg-brand-yellow-soft p-4 text-brand-orange"
      >
        <app-icon name="mail" size="size-8" />
      </span>
      <h1 class="text-2xl font-extrabold">Revisa tu correo</h1>
      <p class="mt-3 text-gray-600">
        Te enviamos un enlace a <strong class="text-ink">{{ email() }}</strong> para confirmar tu
        cuenta. Puedes abrirlo desde cualquier dispositivo.
      </p>
      <p class="mt-2 text-sm text-gray-500">¿No lo ves? Revisa la carpeta de spam.</p>
      <div class="mt-6 flex flex-col items-center gap-3">
        <button
          type="button"
          class="btn btn-secondary"
          [disabled]="sending() || cooldown() > 0"
          (click)="resend()"
        >
          @if (cooldown() > 0) {
            Reenviar en {{ cooldown() }} s
          } @else {
            Reenviar el correo
          }
        </button>
        <a [routerLink]="urls.login" class="link text-sm">Ir a iniciar sesión</a>
      </div>
    </div>
  `,
})
export class EmailSentComponent implements OnDestroy {
  private readonly api = inject(AuthAccountApi);
  private readonly toast = inject(ToastService);
  private timer: ReturnType<typeof setInterval> | null = null;

  readonly email = input.required<string>();

  protected readonly urls = URLS;
  protected readonly sending = signal(false);
  protected readonly cooldown = signal(RESEND_COOLDOWN_SECONDS);

  constructor() {
    this.startCooldown();
  }

  protected resend(): void {
    this.sending.set(true);
    this.api.resendConfirmation(this.email()).subscribe({
      next: (response) => {
        this.sending.set(false);
        this.toast.success(response.message);
        this.startCooldown();
      },
      error: (error: unknown) => {
        this.sending.set(false);
        this.toast.error(error);
      },
    });
  }

  private startCooldown(): void {
    this.stopTimer();
    this.cooldown.set(RESEND_COOLDOWN_SECONDS);
    this.timer = setInterval(() => {
      this.cooldown.update((seconds) => seconds - 1);
      if (this.cooldown() <= 0) {
        this.stopTimer();
      }
    }, 1000);
  }

  private stopTimer(): void {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = null;
    }
  }

  ngOnDestroy(): void {
    this.stopTimer();
  }
}
