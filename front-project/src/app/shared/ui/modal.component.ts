import {
  afterNextRender,
  Component,
  computed,
  ElementRef,
  input,
  output,
  viewChild,
} from '@angular/core';
import { IconComponent } from './icon.component';

const SIZES = { sm: 'max-w-md', md: 'max-w-xl', lg: 'max-w-3xl' } as const;

/**
 * Diálogo modal nativo (<dialog>): atrapa el foco, cierra con Escape y bloquea el fondo.
 * Se abre al crearse; el padre lo muestra u oculta con @if.
 */
@Component({
  selector: 'app-modal',
  imports: [IconComponent],
  template: `
    <dialog
      #dialog
      class="m-auto w-[calc(100%-2rem)] rounded-2xl bg-white p-0 text-ink shadow-2xl"
      [class]="sizeClass()"
      [attr.aria-label]="title()"
      (cancel)="onCancel($event)"
      (click)="onBackdropClick($event)"
    >
      <header
        class="flex items-center justify-between gap-4 border-b-4 border-brand-yellow px-6 py-4"
      >
        <h2 class="text-lg font-semibold text-brand-red">{{ title() }}</h2>
        <button
          type="button"
          class="cursor-pointer rounded-md p-1 text-gray-500 hover:bg-gray-100 hover:text-ink"
          aria-label="Cerrar"
          (click)="closed.emit()"
        >
          <app-icon name="x" />
        </button>
      </header>
      <div class="max-h-[75vh] overflow-y-auto px-6 py-5">
        <ng-content />
      </div>
    </dialog>
  `,
})
export class ModalComponent {
  readonly title = input.required<string>();
  readonly size = input<keyof typeof SIZES>('md');
  readonly closed = output<void>();

  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');
  protected readonly sizeClass = computed(() => SIZES[this.size()]);

  constructor() {
    afterNextRender(() => this.dialog().nativeElement.showModal());
  }

  protected onCancel(event: Event): void {
    event.preventDefault();
    this.closed.emit();
  }

  /** Un clic fuera del contenido cae sobre el propio <dialog> (el fondo). */
  protected onBackdropClick(event: MouseEvent): void {
    if (event.target === this.dialog().nativeElement) {
      this.closed.emit();
    }
  }
}
