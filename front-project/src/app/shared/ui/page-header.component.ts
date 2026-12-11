import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { IconComponent } from './icon.component';

/** Encabezado de página: título, subtítulo, enlace para volver y acciones (contenido proyectado). */
@Component({
  selector: 'app-page-header',
  imports: [RouterLink, IconComponent],
  host: { class: 'mb-6 block' },
  template: `
    @if (backLink(); as link) {
      <a
        [routerLink]="link"
        class="mb-2 inline-flex items-center gap-1 text-sm font-semibold text-gray-500 hover:text-ink print:hidden"
      >
        <app-icon name="chevron-left" size="size-4" />
        {{ backLabel() }}
      </a>
    }
    <div class="flex flex-wrap items-end justify-between gap-4">
      <div class="min-w-0">
        <h1 class="text-2xl font-bold sm:text-3xl">{{ title() }}</h1>
        @if (subtitle()) {
          <p class="mt-1 text-sm text-gray-500">{{ subtitle() }}</p>
        }
      </div>
      <div class="flex flex-wrap items-center gap-2 print:hidden">
        <ng-content />
      </div>
    </div>
  `,
})
export class PageHeaderComponent {
  readonly title = input.required<string>();
  readonly subtitle = input<string | null>(null);
  readonly backLink = input<string | null>(null);
  readonly backLabel = input('Volver');
}
