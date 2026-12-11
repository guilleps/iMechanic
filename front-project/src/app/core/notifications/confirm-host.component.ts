import { Component, inject } from '@angular/core';
import { ModalComponent } from '../../shared/ui/modal.component';
import { ConfirmService } from './confirm.service';

@Component({
  selector: 'app-confirm-host',
  imports: [ModalComponent],
  template: `
    @if (confirm.current(); as request) {
      <app-modal [title]="request.title" size="sm" (closed)="confirm.answer(false)">
        <p class="text-sm text-gray-700">{{ request.message }}</p>
        <div class="mt-6 flex justify-end gap-2">
          <button type="button" class="btn btn-secondary" (click)="confirm.answer(false)">
            {{ request.cancelText ?? 'Cancelar' }}
          </button>
          <button
            type="button"
            class="btn"
            [class.btn-danger]="request.tone === 'danger'"
            [class.btn-primary]="request.tone !== 'danger'"
            (click)="confirm.answer(true)"
          >
            {{ request.confirmText ?? 'Confirmar' }}
          </button>
        </div>
      </app-modal>
    }
  `,
})
export class ConfirmHostComponent {
  protected readonly confirm = inject(ConfirmService);
}
