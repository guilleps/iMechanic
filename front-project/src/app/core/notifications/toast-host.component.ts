import { Component, inject } from '@angular/core';
import { IconComponent } from '../../shared/ui/icon.component';
import { ToastKind, ToastService } from './toast.service';

const TONES: Record<ToastKind, string> = {
  success: 'border-green-600 bg-green-50 text-green-900',
  error: 'border-brand-red bg-red-50 text-red-900',
  info: 'border-brand-orange bg-brand-yellow-soft text-ink',
};

@Component({
  selector: 'app-toast-host',
  imports: [IconComponent],
  template: `
    <div
      class="pointer-events-none fixed inset-x-0 bottom-4 z-[60] flex flex-col items-center gap-2 px-4 sm:items-end"
      aria-live="polite"
    >
      @for (toast of toasts.toasts(); track toast.id) {
        <div
          class="pointer-events-auto flex w-full max-w-sm items-start gap-3 rounded-lg border-l-4 px-4 py-3 text-sm shadow-lg"
          [class]="tone(toast.kind)"
          role="status"
        >
          <app-icon class="mt-0.5" [name]="toast.kind === 'success' ? 'check-circle' : 'alert'" />
          <p class="flex-1">{{ toast.message }}</p>
          <button
            type="button"
            class="cursor-pointer opacity-60 hover:opacity-100"
            aria-label="Cerrar aviso"
            (click)="toasts.dismiss(toast.id)"
          >
            <app-icon name="x" size="size-4" />
          </button>
        </div>
      }
    </div>
  `,
})
export class ToastHostComponent {
  protected readonly toasts = inject(ToastService);

  protected tone(kind: ToastKind): string {
    return TONES[kind];
  }
}
