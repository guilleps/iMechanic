import { provideHttpClient, withInterceptors, withXsrfConfiguration } from '@angular/common/http';
import { EnvironmentProviders } from '@angular/core';
import { apiErrorInterceptor } from './api-error.interceptor';
import { sessionInterceptor } from './session.interceptor';

/**
 * Cliente HTTP de la API. El frontend y la API comparten origen (proxy en desarrollo,
 * mismo dominio en producción), así las cookies HttpOnly de sesión viajan solas.
 */
export function provideApi(): EnvironmentProviders {
  return provideHttpClient(
    withInterceptors([apiErrorInterceptor, sessionInterceptor]),
    // Mismos nombres que usa Spring Security (CookieCsrfTokenRepository)
    withXsrfConfiguration({ cookieName: 'XSRF-TOKEN', headerName: 'X-XSRF-TOKEN' }),
  );
}
