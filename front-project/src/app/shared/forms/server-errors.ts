import { AbstractControl, FormGroup } from '@angular/forms';
import { ApiError } from '../../core/http/api-error';

/**
 * Coloca los errores por campo del backend (400 con "errors") en los controles del formulario.
 * Devuelve true si aplicó alguno; si no, conviene mostrar el mensaje general.
 * aliases traduce nombres del backend a controles con otro nombre.
 */
export function applyServerErrors(
  form: FormGroup,
  error: unknown,
  aliases: Record<string, string> = {},
): boolean {
  const apiError = ApiError.from(error);
  let applied = false;
  for (const [field, message] of Object.entries(apiError.fieldErrors)) {
    // "steps[2]" (nombre de Spring para elementos de una lista) → "steps.2" (ruta de Angular)
    const path = (aliases[field] ?? field).replace(/\[(\d+)\]/g, '.$1');
    const control: AbstractControl | null = form.get(path);
    if (control) {
      control.setErrors({ ...(control.errors ?? {}), server: message });
      control.markAsTouched();
      applied = true;
    }
  }
  return applied;
}

/** Texto recortado o null si queda vacío (los campos opcionales del backend esperan null). */
export function blankToNull(value: string | null | undefined): string | null {
  const text = value?.trim() ?? '';
  return text === '' ? null : text;
}
