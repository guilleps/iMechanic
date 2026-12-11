import { Component, input } from '@angular/core';

@Component({
  selector: 'app-spinner',
  host: {
    class: 'flex items-center justify-center gap-3 py-10 text-sm text-gray-500',
    role: 'status',
  },
  template: `
    <span
      class="size-5 animate-spin rounded-full border-2 border-brand-orange border-t-transparent"
    ></span>
    <span>{{ label() }}</span>
  `,
})
export class SpinnerComponent {
  readonly label = input('Cargando...');
}
