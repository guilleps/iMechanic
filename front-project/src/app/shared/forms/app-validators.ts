import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/** Mismas reglas que valida el backend, con los mismos mensajes. */
const PASSWORD = /^(?=.*[A-Za-z])(?=.*\d).{8,72}$/;
const PHONE = /^\+?[0-9 ]{6,20}$/;
const PLATE = /^[A-Za-z0-9 -]{4,12}$/;
const DOCUMENT = /^[A-Za-z0-9]{6,20}$/;

function pattern(regex: RegExp, key: string, message: string): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = (control.value ?? '').toString().trim();
    if (value === '') {
      return null;
    }
    return regex.test(value) ? null : { [key]: message };
  };
}

export const AppValidators = {
  password: pattern(
    PASSWORD,
    'password',
    'Usa de 8 a 72 caracteres, con al menos una letra y un número.',
  ),
  phone: pattern(PHONE, 'phone', 'Ingresa un teléfono válido (6 a 20 dígitos).'),
  plate: pattern(PLATE, 'plate', 'Ingresa una placa válida (4 a 12 letras, números o guion).'),
  document: pattern(DOCUMENT, 'document', 'El documento debe tener de 6 a 20 letras o números.'),

  /** Campo obligatorio que no acepta solo espacios. */
  requiredText: ((control: AbstractControl): ValidationErrors | null =>
    (control.value ?? '').toString().trim() === '' ? { required: true } : null) as ValidatorFn,

  /** Validador de grupo: error "mismatch" en el formulario si los dos campos no coinciden. */
  matching(field: string, confirmField: string): ValidatorFn {
    return (group: AbstractControl): ValidationErrors | null => {
      const value = group.get(field)?.value;
      const confirm = group.get(confirmField)?.value;
      return confirm && value !== confirm ? { mismatch: 'Las contraseñas no coinciden.' } : null;
    };
  },
};
