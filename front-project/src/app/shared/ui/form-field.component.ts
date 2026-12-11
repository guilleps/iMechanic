import { Component, computed, effect, input, signal } from '@angular/core';
import { AbstractControl } from '@angular/forms';
import { visibleError } from '../forms/control-errors';

/**
 * Etiqueta + campo proyectado + mensaje de error. Escucha los eventos del control
 * (toque, estado, valor) para actualizarse aunque el formulario cambie fuera de la vista.
 */
@Component({
  selector: 'app-form-field',
  host: { class: 'block' },
  template: `
    @if (label()) {
      <label class="label" [attr.for]="for()">
        {{ label() }}
        @if (optional()) {
          <span class="font-normal text-gray-400">(opcional)</span>
        }
      </label>
    }
    <ng-content />
    @if (error(); as message) {
      <p class="mt-1 text-xs font-medium text-brand-red" role="alert">{{ message }}</p>
    } @else if (hint()) {
      <p class="mt-1 text-xs text-gray-500">{{ hint() }}</p>
    }
  `,
})
export class FormFieldComponent {
  readonly label = input<string | null>(null);
  /** id del campo proyectado, para asociar la etiqueta. */
  readonly for = input<string | null>(null);
  readonly control = input<AbstractControl | null>(null);
  readonly hint = input<string | null>(null);
  readonly optional = input(false);

  private readonly version = signal(0);

  protected readonly error = computed(() => {
    this.version();
    return visibleError(this.control());
  });

  constructor() {
    effect((onCleanup) => {
      const control = this.control();
      if (!control) {
        return;
      }
      const subscription = control.events.subscribe(() => this.version.update((v) => v + 1));
      onCleanup(() => subscription.unsubscribe());
    });
  }
}
