import { DOCUMENT } from '@angular/common';
import { DestroyRef, inject } from '@angular/core';

/**
 * Ejecuta refresh cada intervalMs mientras la pestaña está visible, y al volver a ella.
 * Se llama en el constructor (contexto de inyección); se detiene al destruir el componente.
 */
export function pollWhileVisible(refresh: () => void, intervalMs = 30_000): void {
  const document = inject(DOCUMENT);
  const visible = () => document.visibilityState === 'visible';

  const timer = setInterval(() => visible() && refresh(), intervalMs);
  const onVisibilityChange = () => visible() && refresh();
  document.addEventListener('visibilitychange', onVisibilityChange);

  inject(DestroyRef).onDestroy(() => {
    clearInterval(timer);
    document.removeEventListener('visibilitychange', onVisibilityChange);
  });
}
