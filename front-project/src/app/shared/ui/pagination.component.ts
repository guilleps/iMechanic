import { Component, computed, input, output } from '@angular/core';
import { IconComponent } from './icon.component';

/** Paginación simple (páginas desde 0, como el backend). */
@Component({
  selector: 'app-pagination',
  imports: [IconComponent],
  host: { class: 'block' },
  template: `
    @if (totalPages() > 1) {
      <nav
        class="flex items-center justify-between gap-4 px-4 py-3 text-sm text-gray-600"
        aria-label="Paginación"
      >
        <span
          >{{ totalElements() }} resultado(s) · página {{ page() + 1 }} de {{ totalPages() }}</span
        >
        <div class="flex gap-2">
          <button
            type="button"
            class="btn btn-secondary btn-sm"
            [disabled]="!hasPrevious()"
            (click)="pageChange.emit(page() - 1)"
          >
            <app-icon name="chevron-left" size="size-4" /> Anterior
          </button>
          <button
            type="button"
            class="btn btn-secondary btn-sm"
            [disabled]="!hasNext()"
            (click)="pageChange.emit(page() + 1)"
          >
            Siguiente <app-icon name="chevron-right" size="size-4" />
          </button>
        </div>
      </nav>
    }
  `,
})
export class PaginationComponent {
  readonly page = input(0);
  readonly totalPages = input(0);
  readonly totalElements = input(0);
  readonly pageChange = output<number>();

  protected readonly hasPrevious = computed(() => this.page() > 0);
  protected readonly hasNext = computed(() => this.page() + 1 < this.totalPages());
}
