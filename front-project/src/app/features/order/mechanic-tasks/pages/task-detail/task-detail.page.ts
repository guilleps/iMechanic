import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Observable } from 'rxjs';
import { AuthService } from '../../../../../core/auth/auth.service';
import { ConfirmService } from '../../../../../core/notifications/confirm.service';
import { ToastService } from '../../../../../core/notifications/toast.service';
import { URLS } from '../../../../../core/routing/app-paths';
import { SERVICE_CATEGORY_LABELS } from '../../../../catalog/data/catalog.models';
import { VEHICLE_TYPE_LABELS } from '../../../../vehicle/data/vehicle.models';
import { Evidence, isClosedOrder, MechanicTask, OrderStep } from '../../../data/order.models';
import { MechanicTaskApi } from '../../../data/mechanic-task.api';

/** Trabajo sobre un servicio: iniciarlo, marcar el checklist, subir fotos y terminarlo. */
@Component({
  selector: 'app-task-detail-page',
  standalone: false,
  templateUrl: './task-detail.page.html',
})
export class TaskDetailPage {
  private readonly api = inject(MechanicTaskApi);
  private readonly confirm = inject(ConfirmService);
  private readonly toast = inject(ToastService);
  private readonly auth = inject(AuthService);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly urls = URLS;
  protected readonly categoryLabels = SERVICE_CATEGORY_LABELS;
  protected readonly typeLabels = VEHICLE_TYPE_LABELS;

  protected readonly task = rxResource({
    params: () => this.id(),
    stream: ({ params: id }) => this.api.get(id),
  });
  protected readonly busy = signal(false);
  protected readonly savingStep = signal<number | null>(null);

  /** La orden ya se entregó o canceló: todo queda en solo lectura. */
  protected readonly locked = computed(
    () => this.task.hasValue() && isClosedOrder(this.task.value().orderStatus),
  );
  protected readonly pendingSteps = computed(() =>
    this.task.hasValue() ? this.task.value().steps.filter((step) => !step.completed).length : 0,
  );
  protected readonly canUpload = computed(
    () => this.task.hasValue() && !this.locked() && this.task.value().status !== 'PENDING',
  );

  protected readonly uploadEvidence = (file: File, description: string | null) =>
    this.api.addEvidence(this.id(), file, description);
  protected readonly deleteEvidence = (evidence: Evidence) =>
    this.api.deleteEvidence(this.id(), evidence.id);
  /** El mecánico solo borra las fotos que subió él (profileId es su id de personal). */
  protected readonly isMine = (evidence: Evidence) =>
    evidence.uploadedBy?.id === this.auth.user()?.profile.profileId;

  protected start(): void {
    this.run(this.api.start(this.id()), 'Servicio iniciado.');
  }

  protected toggleStep(step: OrderStep): void {
    this.savingStep.set(step.id);
    this.api.setStep(this.id(), step.id, !step.completed).subscribe({
      next: (task) => {
        this.savingStep.set(null);
        this.task.set(task);
      },
      error: (error: unknown) => {
        this.savingStep.set(null);
        this.toast.error(error);
      },
    });
  }

  protected async complete(task: MechanicTask): Promise<void> {
    const accepted = await this.confirm.ask({
      title: 'Terminar servicio',
      message: `Confirma que "${task.serviceName}" está terminado. Ya no podrás cambiar su checklist.`,
      confirmText: 'Terminar',
    });
    if (accepted) {
      this.run(this.api.complete(this.id()), 'Servicio terminado. ¡Buen trabajo!');
    }
  }

  protected onEvidenceUploaded(evidence: Evidence): void {
    this.task.update((task) => task && { ...task, evidences: [...task.evidences, evidence] });
  }

  protected onEvidenceRemoved(evidence: Evidence): void {
    this.task.update(
      (task) => task && { ...task, evidences: task.evidences.filter((e) => e.id !== evidence.id) },
    );
  }

  private run(request$: Observable<MechanicTask>, message: string): void {
    this.busy.set(true);
    request$.subscribe({
      next: (task) => {
        this.busy.set(false);
        this.task.set(task);
        this.toast.success(message);
      },
      error: (error: unknown) => {
        this.busy.set(false);
        this.toast.error(error);
      },
    });
  }
}
