import { Component, inject, input, model } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { AuthService } from '../../../../core/auth/auth.service';
import { URLS } from '../../../../core/routing/app-paths';
import { WorkshopOrderApi } from '../../data/workshop-order.api';

/**
 * Mecánicos con la especialidad del servicio y su carga de trabajo.
 * Con allowAuto, la opción vacía deja que el backend asigne al de menos tareas abiertas.
 */
@Component({
  selector: 'app-mechanic-select',
  standalone: false,
  template: `
    <select
      class="input"
      [attr.aria-label]="label()"
      [disabled]="!mechanics.hasValue()"
      (change)="choose($any($event.target).value)"
    >
      @if (allowAuto()) {
        <option value="" [selected]="mechanicId() === null">
          Automático: quien tenga menos trabajo
        </option>
      } @else {
        <option value="" disabled [selected]="mechanicId() === null">Elige un mecánico</option>
      }
      @if (mechanics.hasValue()) {
        @for (mechanic of mechanics.value(); track mechanic.id) {
          <option [value]="'' + mechanic.id" [selected]="mechanic.id === mechanicId()">
            {{ mechanic.fullName }} · {{ mechanic.openTasks }} tarea(s) abierta(s)
          </option>
        }
      }
    </select>
    @if (mechanics.hasValue() && mechanics.value().length === 0) {
      <p class="mt-1 text-xs text-brand-red">
        Ningún mecánico activo tiene esta especialidad.
        @if (auth.isAdmin()) {
          <a [routerLink]="urls.workshop.staff" class="underline">Asígnala en Personal.</a>
        }
      </p>
    } @else if (mechanics.error()) {
      <p class="mt-1 text-xs text-brand-red">No se pudo cargar la lista de mecánicos.</p>
    }
  `,
})
export class MechanicSelectComponent {
  private readonly api = inject(WorkshopOrderApi);
  protected readonly auth = inject(AuthService);
  protected readonly urls = URLS;

  readonly serviceId = input.required<number>();
  readonly allowAuto = input(true);
  readonly label = input('Mecánico');
  readonly mechanicId = model<number | null>(null);

  protected readonly mechanics = rxResource({
    params: () => this.serviceId(),
    stream: ({ params: serviceId }) => this.api.mechanics(serviceId),
  });

  protected choose(value: string): void {
    this.mechanicId.set(value ? Number(value) : null);
  }
}
