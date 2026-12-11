import { Component, computed, input } from '@angular/core';
import { IconComponent } from './icon.component';

type AlertTone = 'error' | 'success' | 'info' | 'warning';

const TONES: Record<AlertTone, string> = {
  error: 'border-red-200 bg-red-50 text-red-900',
  success: 'border-green-200 bg-green-50 text-green-900',
  info: 'border-sky-200 bg-sky-50 text-sky-900',
  warning: 'border-brand-yellow bg-brand-yellow-soft text-ink',
};

/** Mensaje destacado dentro de una página o formulario. */
@Component({
  selector: 'app-alert',
  imports: [IconComponent],
  host: {
    class: 'flex items-start gap-3 rounded-lg border px-4 py-3 text-sm',
    '[class]': 'toneClass()',
    '[attr.role]': "tone() === 'error' ? 'alert' : 'status'",
  },
  template: `
    <app-icon
      class="mt-0.5"
      [name]="tone() === 'success' ? 'check-circle' : 'alert'"
      size="size-4"
    />
    <div class="flex-1"><ng-content /></div>
  `,
})
export class AlertComponent {
  readonly tone = input<AlertTone>('error');

  protected readonly toneClass = computed(() => TONES[this.tone()]);
}
