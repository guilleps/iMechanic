import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { AuthService } from '../../../../core/auth/auth.service';
import { ToastService } from '../../../../core/notifications/toast.service';
import { URLS } from '../../../../core/routing/app-paths';
import { lastValue } from '../../../../core/utils/last-value';
import {
  SERVICE_CATEGORIES,
  SERVICE_CATEGORY_LABELS,
  SERVICE_CATEGORY_TONES,
  ServiceCategory,
  ServiceOffering,
} from '../../data/catalog.models';
import { ServiceOfferingApi } from '../../data/service-offering.api';
import { searchRequest } from '../../../../core/utils/search';

type StatusFilter = 'active' | 'inactive' | 'all';

const ACTIVE_PARAM: Record<StatusFilter, boolean | null> = {
  active: true,
  inactive: false,
  all: null,
};

@Component({
  selector: 'app-services-list-page',
  standalone: false,
  templateUrl: './services-list.page.html',
})
export class ServicesListPage {
  private readonly api = inject(ServiceOfferingApi);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);

  protected readonly urls = URLS;
  protected readonly categories = SERVICE_CATEGORIES;
  protected readonly categoryLabels = SERVICE_CATEGORY_LABELS;
  protected readonly categoryTones = SERVICE_CATEGORY_TONES;
  protected readonly statusFilters: { value: StatusFilter; label: string }[] = [
    { value: 'active', label: 'Activos' },
    { value: 'inactive', label: 'Inactivos' },
    { value: 'all', label: 'Todos' },
  ];

  protected readonly q = signal('');
  protected readonly category = signal<ServiceCategory | null>(null);
  protected readonly status = signal<StatusFilter>('active');
  protected readonly expanded = signal<number | null>(null);
  protected readonly toggling = signal<number | null>(null);

  protected readonly services = rxResource({
    params: () => ({
      q: this.q().trim(),
      category: this.category(),
      active: ACTIVE_PARAM[this.status()],
    }),
    // Espera a que se deje de escribir antes de buscar (cambiar el filtro cancela la espera anterior)
    stream: ({ params }) => searchRequest(this.api.list(params), params.q),
  });
  protected readonly list = lastValue(this.services);

  protected toggleSteps(service: ServiceOffering): void {
    this.expanded.update((id) => (id === service.id ? null : service.id));
  }

  protected setActive(service: ServiceOffering, active: boolean): void {
    this.toggling.set(service.id);
    this.api.setActive(service.id, active).subscribe({
      next: (updated) => {
        this.toggling.set(null);
        this.services.update((items) =>
          items?.map((item) => (item.id === updated.id ? updated : item)),
        );
        this.toast.success(
          active
            ? `"${updated.name}" vuelve a estar disponible.`
            : `"${updated.name}" ya no se ofrece en nuevas órdenes.`,
        );
      },
      error: (error: unknown) => {
        this.toggling.set(null);
        this.toast.error(error);
      },
    });
  }
}
