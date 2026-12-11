import { formatCurrency } from '@angular/common';
import { inject, LOCALE_ID, Pipe, PipeTransform } from '@angular/core';

/** Montos en soles: S/ 1,250.00 */
@Pipe({ name: 'money' })
export class MoneyPipe implements PipeTransform {
  private readonly locale = inject(LOCALE_ID);

  transform(value: number | string | null | undefined): string {
    const amount = typeof value === 'string' ? Number(value) : (value ?? 0);
    return formatCurrency(Number.isFinite(amount) ? amount : 0, this.locale, 'S/', 'PEN', '1.2-2');
  }
}
