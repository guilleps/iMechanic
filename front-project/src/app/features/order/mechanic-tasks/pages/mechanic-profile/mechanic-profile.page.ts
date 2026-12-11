import { Component, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { SERVICE_CATEGORY_LABELS } from '../../../../catalog/data/catalog.models';
import { MechanicTaskApi } from '../../../data/mechanic-task.api';

@Component({
  selector: 'app-mechanic-profile-page',
  standalone: false,
  template: `
    <app-page-header title="Mi perfil" />
    <div class="grid gap-6 lg:grid-cols-2">
      <section class="card p-5">
        @if (profile.hasValue()) {
          @let p = profile.value();
          <h2 class="section-title mb-1">{{ p.firstName }} {{ p.lastName }}</h2>
          <p class="text-sm text-gray-500">Mecánico en {{ p.workshopName }}</p>
          <dl class="mt-4 space-y-2 text-sm">
            <div>
              <dt class="text-gray-500">Correo</dt>
              <dd class="font-semibold break-all">{{ p.email }}</dd>
            </div>
            <div>
              <dt class="text-gray-500">Teléfono</dt>
              <dd class="font-semibold">{{ p.phone ?? '—' }}</dd>
            </div>
          </dl>
          <div class="mt-5 grid grid-cols-3 gap-3 text-center">
            <div class="rounded-lg bg-brand-yellow-soft p-3">
              <p class="text-2xl font-bold">{{ p.pendingTasks }}</p>
              <p class="text-xs text-gray-600">Por empezar</p>
            </div>
            <div class="rounded-lg bg-orange-50 p-3">
              <p class="text-2xl font-bold">{{ p.inProgressTasks }}</p>
              <p class="text-xs text-gray-600">En progreso</p>
            </div>
            <div class="rounded-lg bg-green-50 p-3">
              <p class="text-2xl font-bold">{{ p.completedTasks }}</p>
              <p class="text-xs text-gray-600">Terminadas</p>
            </div>
          </div>
          <h3 class="mt-6 mb-2 font-semibold">Especialidades</h3>
          <div class="flex flex-wrap gap-2">
            @for (service of p.specialties; track service.id) {
              <span class="chip" [title]="service.category | label: categoryLabels">{{
                service.name
              }}</span>
            } @empty {
              <p class="text-sm text-gray-500">El administrador aún no te asigna especialidades.</p>
            }
          </div>
        } @else if (profile.error()) {
          <app-error-state [error]="profile.error()" (retry)="profile.reload()" />
        } @else {
          <app-spinner />
        }
      </section>
      <section class="card p-5">
        <h2 class="section-title mb-4">Cambiar contraseña</h2>
        <app-change-password-form />
      </section>
    </div>
  `,
})
export class MechanicProfilePage {
  private readonly api = inject(MechanicTaskApi);
  protected readonly categoryLabels = SERVICE_CATEGORY_LABELS;
  protected readonly profile = rxResource({ stream: () => this.api.profile() });
}
