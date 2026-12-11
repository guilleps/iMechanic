import { HttpContext, HttpContextToken } from '@angular/common/http';

/**
 * Marca las peticiones que no requieren sesión (login, registro, enlaces del correo...).
 * Un 401 en ellas es la respuesta esperada y no intenta renovar la sesión.
 */
export const PUBLIC_REQUEST = new HttpContextToken<boolean>(() => false);

export function publicRequest(): { context: HttpContext } {
  return { context: new HttpContext().set(PUBLIC_REQUEST, true) };
}
