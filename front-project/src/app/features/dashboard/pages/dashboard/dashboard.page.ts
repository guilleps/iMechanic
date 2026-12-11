import { Component, computed, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { AuthService } from '../../../../core/auth/auth.service';
import { URLS } from '../../../../core/routing/app-paths';
import { pollWhileVisible } from '../../../../core/utils/polling';
import { IconName } from '../../../../shared/ui/icon.component';
import { DashboardApi } from '../../data/dashboard.api';

interface Kpi {
  label: string;
  value: number;
  icon: IconName;
  tone: string;
  link?: string;
}

/** Resumen del taller para el administrador; se actualiza cada minuto. */
@Component({
  selector: 'app-dashboard-page',
  standalone: false,
  templateUrl: './dashboard.page.html',
})
export class DashboardPage {
  private readonly api = inject(DashboardApi);
  protected readonly auth = inject(AuthService);

  protected readonly urls = URLS;
  protected readonly dashboard = rxResource({ stream: () => this.api.get() });

  protected readonly kpis = computed<Kpi[]>(() => {
    if (!this.dashboard.hasValue()) {
      return [];
    }
    const d = this.dashboard.value();
    return [
      {
        label: 'Abiertas',
        value: d.openOrders,
        icon: 'clipboard',
        tone: 'bg-brand-yellow-soft text-ink',
        link: URLS.workshop.board,
      },
      {
        label: 'En progreso',
        value: d.inProgressOrders,
        icon: 'tool',
        tone: 'bg-orange-100 text-brand-orange-dark',
        link: URLS.workshop.board,
      },
      {
        label: 'Listas para entregar',
        value: d.readyOrders,
        icon: 'check-circle',
        tone: 'bg-green-100 text-green-700',
        link: URLS.workshop.board,
      },
      {
        label: 'Vehículos en el taller',
        value: d.vehiclesInWorkshop,
        icon: 'car',
        tone: 'bg-blue-100 text-blue-700',
      },
      {
        label: 'Clientes',
        value: d.customers,
        icon: 'users',
        tone: 'bg-gray-100 text-ink',
        link: URLS.workshop.customers,
      },
    ];
  });

  /** Para dibujar la carga de cada mecánico en proporción al más ocupado. */
  protected readonly maxLoad = computed(() =>
    Math.max(
      1,
      ...(this.dashboard.hasValue()
        ? this.dashboard.value().mechanics.map((m) => m.openTasks)
        : []),
    ),
  );

  constructor() {
    pollWhileVisible(() => this.dashboard.reload(), 60_000);
  }
}
