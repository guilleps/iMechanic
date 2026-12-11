import { Component, computed, input, output } from '@angular/core';
import { errorMessage } from '../../core/http/api-error';
import { IconComponent } from './icon.component';

/** Error al cargar datos, con botón para reintentar. */
@Component({
  selector: 'app-error-state',
  imports: [IconComponent],
  host: { class: 'block' },
  template: `
    <div
      class="flex flex-col items-center gap-3 rounded-xl border border-red-200 bg-red-50 px-6 py-8 text-center text-sm text-red-900"
      role="alert"
    >
      <app-icon name="alert" size="size-6" class="text-brand-red" />
      <p>{{ message() }}</p>
      <button type="button" class="btn btn-secondary btn-sm" (click)="retry.emit()">
        <app-icon name="refresh" size="size-4" />
        Reintentar
      </button>
    </div>
  `,
})
export class ErrorStateComponent {
  readonly error = input<unknown>();
  readonly retry = output<void>();

  protected readonly message = computed(() => errorMessage(this.error()));
}
