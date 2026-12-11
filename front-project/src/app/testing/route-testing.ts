import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import localeEsPe from '@angular/common/locales/es-PE';
import { LOCALE_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { routes } from '../app.routes';
import { AuthService } from '../core/auth/auth.service';
import { Role } from '../core/auth/session.models';
import { sessionFor } from './fixtures';

registerLocaleData(localeEsPe);

export interface RouteTest {
  harness: RouterTestingHarness;
  router: Router;
  backend: HttpTestingController;
  /** Ejecuta los efectos (los resource piden sus datos), responde por URL y espera a la vista. */
  respond(responses: Record<string, object>): Promise<void>;
  text(): string;
}

/** App con las rutas reales y un backend simulado, con la sesión del rol indicado. */
export async function startApp(role: Role | null): Promise<RouteTest> {
  TestBed.configureTestingModule({
    providers: [
      provideRouter(routes, withComponentInputBinding()),
      provideHttpClient(),
      provideHttpClientTesting(),
      { provide: LOCALE_ID, useValue: 'es-PE' },
    ],
  });
  if (role) {
    TestBed.inject(AuthService).startSession(sessionFor(role));
  }
  const backend = TestBed.inject(HttpTestingController);
  const harness = await RouterTestingHarness.create();
  return {
    harness,
    backend,
    router: TestBed.inject(Router),
    async respond(responses) {
      TestBed.tick();
      for (const [url, body] of Object.entries(responses)) {
        backend.expectOne((request) => request.url === url, url).flush(body);
      }
      await harness.fixture.whenStable();
    },
    text: () => harness.routeNativeElement?.textContent ?? '',
  };
}
