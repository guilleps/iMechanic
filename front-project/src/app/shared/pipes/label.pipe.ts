import { Pipe, PipeTransform } from '@angular/core';

/** Traduce un valor de enum con su mapa de etiquetas: {{ order.status | label: ORDER_STATUS_LABELS }} */
@Pipe({ name: 'label' })
export class LabelPipe implements PipeTransform {
  transform<K extends string>(value: K | null | undefined, labels: Record<K, string>): string {
    return value ? (labels[value] ?? value) : '';
  }
}
