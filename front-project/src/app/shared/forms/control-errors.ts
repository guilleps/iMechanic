import { AbstractControl, ValidationErrors } from '@angular/forms';

/** Mensajes de los validadores de Angular. Los validadores propios devuelven ya su mensaje. */
function builtInMessage(key: string, value: unknown): string | null {
  const detail = value as Record<string, number>;
  switch (key) {
    case 'required':
      return 'Este campo es obligatorio.';
    case 'email':
      return 'Ingresa un correo válido.';
    case 'minlength':
      return `Debe tener al menos ${detail['requiredLength']} caracteres.`;
    case 'maxlength':
      return `Admite hasta ${detail['requiredLength']} caracteres.`;
    case 'min':
      return `El valor mínimo es ${detail['min']}.`;
    case 'max':
      return `El valor máximo es ${detail['max']}.`;
    case 'pattern':
      return 'El formato no es válido.';
    default:
      return null;
  }
}

/** Primer mensaje de error de un control, o null si es válido. */
export function firstErrorMessage(errors: ValidationErrors | null): string | null {
  if (!errors) {
    return null;
  }
  for (const [key, value] of Object.entries(errors)) {
    if (typeof value === 'string') {
      return value;
    }
    const message = builtInMessage(key, value);
    if (message) {
      return message;
    }
  }
  return 'Revisa este campo.';
}

/** Muestra el error solo cuando la persona ya interactuó con el campo (o intentó enviar). */
export function visibleError(control: AbstractControl | null): string | null {
  if (!control || !control.invalid || !(control.touched || control.dirty)) {
    return null;
  }
  return firstErrorMessage(control.errors);
}
