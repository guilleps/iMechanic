import { Observable, switchMap, timer } from 'rxjs';

/**
 * Petición de una búsqueda mientras se escribe: con texto, espera ms antes de enviarla (si el
 * texto cambia antes, el resource cancela la espera); sin texto, la envía de inmediato.
 */
export function searchRequest<T>(
  request$: Observable<T>,
  query: string | null | undefined,
  ms = 300,
): Observable<T> {
  return query ? timer(ms).pipe(switchMap(() => request$)) : request$;
}
