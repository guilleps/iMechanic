import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import {
  ACCOUNT_STATUS_LABELS,
  ACCOUNT_STATUS_TONES,
  ROLE_LABELS,
} from '../../../../../core/auth/roles';
import { Role } from '../../../../../core/auth/session.models';
import { ToastService } from '../../../../../core/notifications/toast.service';
import { URLS } from '../../../../../core/routing/app-paths';
import { StaffApi } from '../../../data/staff.api';
import { StaffMember } from '../../../data/workshop.models';

@Component({
  selector: 'app-staff-list-page',
  standalone: false,
  templateUrl: './staff-list.page.html',
})
export class StaffListPage {
  private readonly api = inject(StaffApi);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  protected readonly urls = URLS;
  protected readonly roleLabels = ROLE_LABELS;
  protected readonly statusLabels = ACCOUNT_STATUS_LABELS;
  protected readonly statusTones = ACCOUNT_STATUS_TONES;
  protected readonly filters: { label: string; role: Role | null }[] = [
    { label: 'Todos', role: null },
    { label: 'Atención', role: 'RECEPTIONIST' },
    { label: 'Mecánicos', role: 'MECHANIC' },
  ];

  protected readonly role = signal<Role | null>(null);
  protected readonly inviting = signal(false);
  protected readonly staff = rxResource({
    params: () => ({ role: this.role() }),
    stream: ({ params }) => this.api.list(params.role),
  });

  protected open(member: StaffMember): void {
    void this.router.navigateByUrl(URLS.workshop.staffMember(member.id));
  }

  protected onInvited(member: StaffMember): void {
    this.inviting.set(false);
    this.toast.success(`Invitación enviada a ${member.email}.`);
    this.staff.reload();
  }
}
