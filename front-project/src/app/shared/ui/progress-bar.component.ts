import { Component, computed, input } from '@angular/core';

@Component({
  selector: 'app-progress-bar',
  host: { class: 'flex items-center gap-3' },
  template: `
    <div
      class="h-2.5 flex-1 overflow-hidden rounded-full bg-gray-200"
      role="progressbar"
      aria-valuemin="0"
      aria-valuemax="100"
      [attr.aria-valuenow]="clamped()"
    >
      <div
        class="h-full rounded-full transition-all duration-500"
        [class]="clamped() === 100 ? 'bg-green-500' : 'bg-brand-orange'"
        [style.width.%]="clamped()"
      ></div>
    </div>
    @if (showLabel()) {
      <span class="w-10 text-right text-xs font-semibold text-gray-600">{{ clamped() }}%</span>
    }
  `,
})
export class ProgressBarComponent {
  readonly value = input(0);
  readonly showLabel = input(true);

  protected readonly clamped = computed(() => Math.max(0, Math.min(100, Math.round(this.value()))));
}
