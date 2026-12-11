import { linkedSignal, Resource, Signal } from '@angular/core';

/**
 * Último valor cargado de un resource. Al cambiar los filtros, el resource vuelve a "loading"
 * y pierde su valor; así la lista anterior sigue visible mientras llega la nueva.
 */
export function lastValue<T>(resource: Resource<T | undefined>): Signal<T | undefined> {
  return linkedSignal<T | undefined, T | undefined>({
    source: () => (resource.hasValue() ? resource.value() : undefined),
    computation: (next, previous) => next ?? previous?.value,
  });
}
