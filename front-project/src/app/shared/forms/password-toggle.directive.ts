import { Directive, ElementRef, inject, signal } from '@angular/core';

/**
 * Permite ver la contraseña escrita: <input appPasswordToggle #pwd="passwordToggle" />
 * y un botón que llame a pwd.toggle(). Útil en el celular, donde es fácil equivocarse.
 */
@Directive({
  selector: 'input[appPasswordToggle]',
  exportAs: 'passwordToggle',
  host: { '[type]': "visible() ? 'text' : 'password'" },
})
export class PasswordToggleDirective {
  readonly visible = signal(false);
  private readonly element = inject<ElementRef<HTMLInputElement>>(ElementRef);

  toggle(): void {
    this.visible.update((visible) => !visible);
    this.element.nativeElement.focus();
  }
}
