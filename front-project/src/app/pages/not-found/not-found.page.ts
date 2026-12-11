import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-not-found-page',
  imports: [RouterLink],
  template: `
    <div
      class="flex min-h-screen flex-col items-center justify-center gap-4 bg-brand-yellow p-6 text-center"
    >
      <img src="img/mascot.png" alt="" class="max-h-56 w-auto" />
      <h1 class="text-3xl font-extrabold">Página no encontrada</h1>
      <p class="max-w-md text-ink/80">La dirección no existe o ya no está disponible.</p>
      <a [routerLink]="auth.isAuthenticated() ? auth.homeUrl() : '/'" class="btn btn-primary">
        Volver al inicio
      </a>
    </div>
  `,
})
export class NotFoundPage {
  protected readonly auth = inject(AuthService);
}
