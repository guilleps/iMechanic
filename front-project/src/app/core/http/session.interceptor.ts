import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { PUBLIC_REQUEST } from './http-context';

/** El backend responde así cuando falta la cookie XSRF-TOKEN o no coincide con la cabecera. */
function isCsrfRejection(error: HttpErrorResponse): boolean {
  const title = (error.error as { title?: string } | null)?.title;
  return error.status === 403 && title === 'Solicitud rechazada';
}

/**
 * Mantiene viva la sesión basada en cookies:
 * - 401 en una petición privada: renueva la sesión una sola vez (refresh compartido) y repite la petición.
 * - 403 por CSRF: pide un token nuevo y repite la petición.
 * - Otro 403 en una petición privada: comprueba si las cookies pasaron a ser de otra cuenta
 *   (sesión iniciada en otra pestaña) y, si es así, sincroniza la pestaña.
 * El token CSRF lo agrega Angular (withXsrfConfiguration) después de este interceptor,
 * por eso cada reintento lleva el valor actualizado de la cookie.
 */
export const sessionInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const isPublic = req.context.get(PUBLIC_REQUEST);

  return next(req).pipe(
    catchError((error: unknown) => {
      if (!(error instanceof HttpErrorResponse)) {
        return throwError(() => error);
      }
      if (isCsrfRejection(error)) {
        return auth.loadCsrfToken().pipe(switchMap(() => next(req)));
      }
      if (error.status === 401 && !isPublic) {
        return auth.refreshSession().pipe(
          catchError(() => {
            auth.handleSessionExpired();
            return throwError(() => error);
          }),
          switchMap(() => next(req)),
        );
      }
      if (error.status === 403 && !isPublic) {
        auth.verifySessionIdentity();
      }
      return throwError(() => error);
    }),
  );
};
