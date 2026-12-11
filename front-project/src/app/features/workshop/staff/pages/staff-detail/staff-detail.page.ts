import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import {
  ACCOUNT_STATUS_LABELS,
  ACCOUNT_STATUS_TONES,
  ROLE_LABELS,
} from '../../../../../core/auth/roles';
import { ConfirmService } from '../../../../../core/notifications/confirm.service';
import { ToastService } from '../../../../../core/notifications/toast.service';
import { URLS } from '../../../../../core/routing/app-paths';
import { StaffApi } from '../../../data/staff.api';
import { StaffMember } from '../../../data/workshop.models';

@Component({
  selector: 'app-staff-detail-page',
  standalone: false,
  templateUrl: './staff-detail.page.html',
})
export class StaffDetailPage {
  private readonly api = inject(StaffApi);
  private readonly confirm = inject(ConfirmService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly urls = URLS;
  protected readonly roleLabels = ROLE_LABELS;
  protected readonly statusLabels = ACCOUNT_STATUS_LABELS;
  protected readonly statusTones = ACCOUNT_STATUS_TONES;

  protected readonly member = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.api.get(id),
  });
  protected readonly editing = signal(false);
  protected readonly busy = signal(false);

  /** El administrador del taller no se desactiva ni se elimina. */
  protected readonly manageable = computed(
    () => this.member.hasValue() && this.member.value().role !== 'WORKSHOP_ADMIN',
  );

  protected onSaved(member: StaffMember): void {
    this.editing.set(false);
    this.member.set(member);
    this.toast.success('Datos actualizados.');
  }

  protected resendInvitation(member: StaffMember): void {
    this.run(this.api.resendInvitation(member.id), (response) =>
      this.toast.success(response.message),
    );
  }

  protected async disable(member: StaffMember): Promise<void> {
    const accepted = await this.confirm.ask({
      title: 'Desactivar cuenta',
      message: `${member.fullName} ya no podrá iniciar sesión. Puedes volver a activarla cuando quieras.`,
      confirmText: 'Desactivar',
      tone: 'danger',
    });
    if (accepted) {
      this.run(this.api.disable(member.id), (updated) => {
        this.member.set(updated);
        this.toast.success('Cuenta desactivada.');
      });
    }
  }

  protected enable(member: StaffMember): void {
    this.run(this.api.enable(member.id), (updated) => {
      this.member.set(updated);
      this.toast.success('Cuenta activada.');
    });
  }

  protected async remove(member: StaffMember): Promise<void> {
    const accepted = await this.confirm.ask({
      title: 'Eliminar persona',
      message: `Se eliminará a ${member.fullName}. Solo es posible si aún no tiene trabajo registrado; si lo tiene, desactiva su cuenta.`,
      confirmText: 'Eliminar',
      tone: 'danger',
    });
    if (accepted) {
      this.run(this.api.delete(member.id), () => {
        this.toast.success('Persona eliminada.');
        void this.router.navigateByUrl(URLS.workshop.staff);
      });
    }
  }

  private run<T>(request$: Observable<T>, onSuccess: (value: T) => void): void {
    this.busy.set(true);
    request$.subscribe({
      next: (value) => {
        this.busy.set(false);
        onSuccess(value);
      },
      error: (error: unknown) => {
        this.busy.set(false);
        this.toast.error(error);
      },
    });
  }
}
