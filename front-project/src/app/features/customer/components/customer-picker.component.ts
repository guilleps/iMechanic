import { Component, computed, inject, input, output, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { switchMap, timer } from 'rxjs';
import { ErrorStateComponent } from '../../../shared/ui/error-state.component';
import { IconComponent } from '../../../shared/ui/icon.component';
import { SpinnerComponent } from '../../../shared/ui/spinner.component';
import { Customer } from '../data/customer.models';
import { WorkshopCustomerApi } from '../data/workshop-customer.api';

/** Buscador de clientes del taller (nombre, documento, teléfono o correo). Emite el elegido. */
@Component({
  selector: 'app-customer-picker',
  imports: [IconComponent, SpinnerComponent, ErrorStateComponent],
  template: `
    <label class="relative block">
      <span class="sr-only">Buscar cliente</span>
      <app-icon
        name="search"
        size="size-4"
        class="absolute top-1/2 left-3 -translate-y-1/2 text-gray-400"
      />
      <input
        type="search"
        class="input pl-9"
        placeholder="Nombre, documento, teléfono o correo"
        [value]="q()"
        (input)="q.set($any($event.target).value)"
        autocomplete="off"
      />
    </label>
    <div class="mt-3">
      @if (q().trim().length < 2) {
        <p class="text-sm text-gray-500">Escribe al menos 2 caracteres para buscar.</p>
      } @else if (results.hasValue()) {
        <ul
          class="max-h-72 divide-y divide-gray-100 overflow-y-auto rounded-lg border border-gray-200"
        >
          @for (customer of options(); track customer.id) {
            <li>
              <button
                type="button"
                class="flex w-full items-center gap-3 px-3 py-2 text-left hover:bg-brand-yellow-soft"
                (click)="selected.emit(customer)"
              >
                <app-icon name="user" size="size-4" class="text-gray-400" />
                <span class="flex-1">
                  <span class="block font-semibold">{{ customer.fullName }}</span>
                  <span class="block text-xs text-gray-500">
                    {{ customer.documentNumber ?? 'Sin documento' }} ·
                    {{ customer.phone ?? customer.email ?? 'Sin contacto' }}
                  </span>
                </span>
                <app-icon name="chevron-right" size="size-4" class="text-gray-400" />
              </button>
            </li>
          } @empty {
            <li class="p-3 text-sm text-gray-500">No se encontraron clientes.</li>
          }
        </ul>
      } @else if (results.error()) {
        <app-error-state [error]="results.error()" (retry)="results.reload()" />
      } @else {
        <app-spinner label="Buscando..." />
      }
    </div>
  `,
})
export class CustomerPickerComponent {
  private readonly api = inject(WorkshopCustomerApi);

  /** Cliente que no se ofrece (por ejemplo, el propietario actual al transferir). */
  readonly excludeId = input<number | null>(null);
  readonly selected = output<Customer>();

  protected readonly q = signal('');
  protected readonly results = rxResource({
    params: () => {
      const q = this.q().trim();
      return q.length >= 2 ? q : undefined;
    },
    stream: ({ params: q }) => timer(300).pipe(switchMap(() => this.api.search(q, 0, 8))),
  });
  protected readonly options = computed(() =>
    this.results.hasValue()
      ? this.results.value().content.filter((c) => c.id !== this.excludeId())
      : [],
  );
}
