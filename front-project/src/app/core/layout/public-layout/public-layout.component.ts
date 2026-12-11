import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

/** Marco de las páginas públicas de cuenta (login, registro, enlaces del correo). */
@Component({
  selector: 'app-public-layout',
  imports: [RouterOutlet, RouterLink],
  template: `
    <div class="flex min-h-screen flex-col lg:flex-row">
      <aside
        class="flex flex-col items-center justify-center gap-6 bg-brand-yellow px-6 py-8 lg:min-h-screen lg:w-2/5 lg:py-12"
      >
        <a routerLink="/" aria-label="Ir a la página principal">
          <img src="img/logo.png" alt="iMechanic" class="h-8 lg:h-10" />
        </a>
        <img
          src="img/mascot.png"
          alt=""
          class="hidden max-h-[45vh] w-auto drop-shadow-xl lg:block"
        />
        <p class="hidden max-w-sm text-center text-lg font-semibold text-ink/80 lg:block">
          Gestiona tu taller y sigue cada reparación en tiempo real.
        </p>
      </aside>
      <main
        class="flex flex-1 items-start justify-center bg-white px-4 py-10 sm:px-8 lg:items-center"
      >
        <div class="w-full max-w-lg">
          <router-outlet />
        </div>
      </main>
    </div>
  `,
})
export class PublicLayoutComponent {}
