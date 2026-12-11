import { Component, inject, input, OnInit, output, signal } from '@angular/core';
import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import { ROLE_LABELS } from '../../../../core/auth/roles';
import { ApiError, errorMessage } from '../../../../core/http/api-error';
import { AppValidators } from '../../../../shared/forms/app-validators';
import { applyServerErrors, blankToNull } from '../../../../shared/forms/server-errors';
import { StaffApi } from '../../data/staff.api';
import { INVITABLE_ROLES, InvitableRole, StaffMember } from '../../data/workshop.models';

/** Invitar a una persona (sin member) o editar sus datos (con member). */
@Component({
  selector: 'app-staff-form',
  standalone: false,
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()" class="space-y-4" novalidate>
      @if (error(); as message) {
        <app-alert>{{ message }}</app-alert>
      }
      <div class="grid gap-4 sm:grid-cols-2">
        <app-form-field label="Nombre" for="staffFirstName" [control]="form.controls.firstName">
          <input id="staffFirstName" class="input" formControlName="firstName" />
        </app-form-field>
        <app-form-field label="Apellido" for="staffLastName" [control]="form.controls.lastName">
          <input id="staffLastName" class="input" formControlName="lastName" />
        </app-form-field>
      </div>
      @if (!member()) {
        <app-form-field
          label="Correo"
          for="staffEmail"
          [control]="form.controls.email"
          hint="Le enviaremos una invitación para que cree su contraseña."
        >
          <input id="staffEmail" type="email" class="input" formControlName="email" />
        </app-form-field>
        <app-form-field label="Rol" for="staffRole" [control]="form.controls.role">
          <select id="staffRole" class="input" formControlName="role">
            @for (role of roles; track role) {
              <option [value]="role">{{ roleLabels[role] }}</option>
            }
          </select>
        </app-form-field>
      }
      <app-form-field
        label="Teléfono"
        for="staffPhone"
        [control]="form.controls.phone"
        [optional]="true"
      >
        <input id="staffPhone" type="tel" class="input" formControlName="phone" />
      </app-form-field>
      <div class="flex justify-end gap-2 pt-2">
        <button type="button" class="btn btn-secondary" (click)="cancelled.emit()">Cancelar</button>
        <button type="submit" class="btn btn-primary" [disabled]="saving()">
          {{ saving() ? 'Guardando...' : member() ? 'Guardar cambios' : 'Enviar invitación' }}
        </button>
      </div>
    </form>
  `,
})
export class StaffFormComponent implements OnInit {
  private readonly api = inject(StaffApi);

  readonly member = input<StaffMember | null>(null);
  readonly saved = output<StaffMember>();
  readonly cancelled = output<void>();

  protected readonly roles = INVITABLE_ROLES;
  protected readonly roleLabels = ROLE_LABELS;
  protected readonly form = inject(NonNullableFormBuilder).group({
    firstName: ['', [AppValidators.requiredText, Validators.maxLength(60)]],
    lastName: ['', [AppValidators.requiredText, Validators.maxLength(60)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
    phone: ['', AppValidators.phone],
    role: ['MECHANIC' as InvitableRole, Validators.required],
  });
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const member = this.member();
    if (member) {
      this.form.patchValue({
        firstName: member.firstName,
        lastName: member.lastName,
        phone: member.phone ?? '',
      });
      // Al editar no se cambian el correo ni el rol
      this.form.controls.email.disable();
      this.form.controls.role.disable();
    }
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    const member = this.member();
    const names = {
      firstName: value.firstName.trim(),
      lastName: value.lastName.trim(),
      phone: blankToNull(value.phone),
    };
    const request$: Observable<StaffMember> = member
      ? this.api.update(member.id, names)
      : this.api.create({ ...names, email: value.email.trim(), role: value.role });
    this.saving.set(true);
    this.error.set(null);
    request$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.saved.emit(saved);
      },
      error: (error: unknown) => {
        this.saving.set(false);
        if (!member && ApiError.from(error).hasStatus(409)) {
          this.form.controls.email.setErrors({ server: errorMessage(error) });
          return;
        }
        if (!applyServerErrors(this.form, error)) {
          this.error.set(errorMessage(error));
        }
      },
    });
  }
}
