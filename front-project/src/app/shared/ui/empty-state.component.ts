import { Component, input } from '@angular/core';
import { IconComponent, IconName } from './icon.component';

@Component({
  selector: 'app-empty-state',
  imports: [IconComponent],
  host: { class: 'flex flex-col items-center gap-2 px-6 py-12 text-center' },
  template: `
    <span class="mb-1 rounded-full bg-brand-yellow-soft p-3 text-brand-orange">
      <app-icon [name]="icon()" size="size-6" />
    </span>
    <p class="font-semibold">{{ title() }}</p>
    @if (message()) {
      <p class="max-w-md text-sm text-gray-500">{{ message() }}</p>
    }
    <div class="mt-2"><ng-content /></div>
  `,
})
export class EmptyStateComponent {
  readonly title = input.required<string>();
  readonly message = input<string | null>(null);
  readonly icon = input<IconName>('clipboard');
}
