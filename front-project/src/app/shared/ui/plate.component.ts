import { Component, input } from '@angular/core';

/** Placa del vehículo con aspecto de placa real. */
@Component({
  selector: 'app-plate',
  host: {
    class:
      'inline-flex items-center rounded-md border-2 border-ink bg-white px-2 py-0.5 font-mono text-sm font-bold tracking-widest whitespace-nowrap text-ink',
  },
  template: `{{ plate() }}`,
})
export class PlateComponent {
  readonly plate = input.required<string>();
}
