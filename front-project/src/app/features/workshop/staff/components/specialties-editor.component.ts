import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { forkJoin } from 'rxjs';
import { ToastService } from '../../../../core/notifications/toast.service';
import { URLS } from '../../../../core/routing/app-paths';
import { SERVICE_CATEGORY_LABELS } from '../../../catalog/data/catalog.models';
import { ServiceOfferingApi } from '../../../catalog/data/service-offering.api';
import { SpecialtyApi } from '../../../catalog/data/specialty.api';

/**
 * Servicios que puede atender un mecánico. Al crear una orden, cada servicio se asigna
 * solo a mecánicos con esa especialidad.
 */
@Component({
  selector: 'app-specialties-editor',
  standalone: false,
  template: `
    @if (data.hasValue()) {
      @if (data.value().services.length === 0) {
        <app-empty-state
          icon="tag"
          title="Aún no hay servicios en el catálogo"
          message="Agrega servicios para asignarlos como especialidad."
        >
          <a [routerLink]="urls.workshop.services" class="btn btn-secondary btn-sm"
            >Ir a servicios</a
          >
        </app-empty-state>
      } @else {
        <p class="mb-3 text-sm text-gray-500">{{ selected().size }} servicio(s) seleccionados.</p>
        <ul class="grid gap-2 sm:grid-cols-2">
          @for (service of data.value().services; track service.id) {
            <li>
              <label
                class="flex cursor-pointer items-center gap-3 rounded-lg border border-gray-200 px-3 py-2 hover:bg-gray-50"
                [class.opacity-60]="!service.active"
              >
                <input
                  type="checkbox"
                  class="size-4 accent-brand-orange"
                  [checked]="selected().has(service.id)"
                  (change)="toggle(service.id)"
                />
                <span class="flex-1 text-sm">
                  <span class="font-semibold">{{ service.name }}</span>
                  <span class="block text-xs text-gray-500">
                    {{ service.category | label: categoryLabels
                    }}{{ service.active ? '' : ' · inactivo' }}
                  </span>
                </span>
              </label>
            </li>
          }
        </ul>
        <div class="mt-4 flex justify-end">
          <button
            type="button"
            class="btn btn-primary"
            [disabled]="saving() || !dirty()"
            (click)="save()"
          >
            {{ saving() ? 'Guardando...' : 'Guardar especialidades' }}
          </button>
        </div>
      }
    } @else if (data.error()) {
      <app-error-state [error]="data.error()" (retry)="data.reload()" />
    } @else {
      <app-spinner />
    }
  `,
})
export class SpecialtiesEditorComponent {
  private readonly specialtyApi = inject(SpecialtyApi);
  private readonly serviceApi = inject(ServiceOfferingApi);
  private readonly toast = inject(ToastService);

  readonly mechanicId = input.required<number>();

  protected readonly urls = URLS;
  protected readonly categoryLabels = SERVICE_CATEGORY_LABELS;
  protected readonly data = rxResource({
    params: () => this.mechanicId(),
    stream: ({ params: mechanicId }) =>
      forkJoin({
        services: this.serviceApi.list(),
        specialties: this.specialtyApi.list(mechanicId),
      }),
  });
  protected readonly selected = signal<ReadonlySet<number>>(new Set());
  protected readonly saving = signal(false);

  private readonly saved = signal<ReadonlySet<number>>(new Set());
  protected readonly dirty = computed(() => {
    const selected = this.selected();
    const saved = this.saved();
    return selected.size !== saved.size || [...selected].some((id) => !saved.has(id));
  });

  constructor() {
    effect(() => {
      if (this.data.hasValue()) {
        this.setSaved(this.data.value().specialties.map((service) => service.id));
      }
    });
  }

  protected toggle(serviceId: number): void {
    this.selected.update((current) => {
      const next = new Set(current);
      if (!next.delete(serviceId)) {
        next.add(serviceId);
      }
      return next;
    });
  }

  protected save(): void {
    this.saving.set(true);
    this.specialtyApi.replace(this.mechanicId(), [...this.selected()]).subscribe({
      next: (specialties) => {
        this.saving.set(false);
        this.setSaved(specialties.map((service) => service.id));
        this.toast.success('Especialidades guardadas.');
      },
      error: (error: unknown) => {
        this.saving.set(false);
        this.toast.error(error);
      },
    });
  }

  private setSaved(ids: number[]): void {
    this.selected.set(new Set(ids));
    this.saved.set(new Set(ids));
  }
}
