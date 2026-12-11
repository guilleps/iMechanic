import { Component, computed, input } from '@angular/core';

export type BadgeTone = 'gray' | 'yellow' | 'orange' | 'blue' | 'green' | 'red';

const TONES: Record<BadgeTone, string> = {
  gray: 'bg-gray-100 text-gray-700 ring-gray-300',
  yellow: 'bg-brand-yellow-soft text-yellow-900 ring-brand-yellow',
  orange: 'bg-orange-50 text-orange-800 ring-brand-orange/50',
  blue: 'bg-sky-50 text-sky-800 ring-sky-300',
  green: 'bg-green-50 text-green-800 ring-green-300',
  red: 'bg-red-50 text-red-800 ring-red-300',
};

@Component({
  selector: 'app-badge',
  host: {
    class:
      'inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold whitespace-nowrap ring-1 ring-inset',
    '[class]': 'toneClass()',
  },
  template: `<ng-content />`,
})
export class BadgeComponent {
  readonly tone = input<BadgeTone>('gray');

  protected readonly toneClass = computed(() => TONES[this.tone()]);
}
