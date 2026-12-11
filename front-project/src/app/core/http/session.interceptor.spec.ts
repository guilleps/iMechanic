import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { sessionFor } from '../../testing/fixtures';
import { sessionInterceptor } from './session.interceptor';

describe('sessionInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;
  let auth: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        // Al vencer la sesión se navega al login: aquí basta con que la ruta exista
        provideRouter([{ path: '**', children: [] }]),
        provideHttpClient(withInterceptors([sessionInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
    auth.startSession(sessionFor('RECEPTIONIST'));
  });

  afterEach(() => backend.verify());

  it('renueva la sesión ante un 401 y repite la petición', () => {
    const result = vi.fn();
    http.get('/api/workshop/orders/board').subscribe(result);

    backend
      .expectOne('/api/workshop/orders/board')
      .flush(null, { status: 401, statusText: 'Unauthorized' });
    backend.expectOne('/api/auth/refresh').flush(sessionFor('RECEPTIONIST'));
    backend.expectOne('/api/workshop/orders/board').flush({ ok: true });

    expect(result).toHaveBeenCalledWith({ ok: true });
  });

  it('comparte una sola renovación entre peticiones que fallan a la vez', () => {
    http.get('/api/a').subscribe();
    http.get('/api/b').subscribe();

    backend.expectOne('/api/a').flush(null, { status: 401, statusText: 'Unauthorized' });
    backend.expectOne('/api/b').flush(null, { status: 401, statusText: 'Unauthorized' });
    backend.expectOne('/api/auth/refresh').flush(sessionFor('RECEPTIONIST'));
    backend.expectOne('/api/a').flush({});
    backend.expectOne('/api/b').flush({});
  });

  it('cierra la sesión si no se puede renovar', () => {
    const error = vi.fn();
    http.get('/api/workshop/customers').subscribe({ error });

    backend
      .expectOne('/api/workshop/customers')
      .flush(null, { status: 401, statusText: 'Unauthorized' });
    backend.expectOne('/api/auth/refresh').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(error).toHaveBeenCalled();
    expect(auth.isAuthenticated()).toBe(false);
  });

  it('pide un token CSRF nuevo y repite la petición rechazada', () => {
    const result = vi.fn();
    http.post('/api/workshop/orders', {}).subscribe(result);

    backend
      .expectOne('/api/workshop/orders')
      .flush(
        { title: 'Solicitud rechazada', status: 403 },
        { status: 403, statusText: 'Forbidden' },
      );
    backend.expectOne('/api/auth/csrf').flush({});
    backend.expectOne('/api/workshop/orders').flush({ id: 1 });

    expect(result).toHaveBeenCalledWith({ id: 1 });
  });

  it('ante un 403 detecta que las cookies son de otra cuenta y cambia a ella', () => {
    const customer = { ...sessionFor('CUSTOMER'), userId: 2, email: 'cliente@correo.test', status: 'ACTIVE' };
    http.get('/api/workshop/a').subscribe({ error: () => undefined });
    http.get('/api/workshop/b').subscribe({ error: () => undefined });

    backend.expectOne('/api/workshop/a').flush(null, { status: 403, statusText: 'Forbidden' });
    backend.expectOne('/api/workshop/b').flush(null, { status: 403, statusText: 'Forbidden' });
    // Varias peticiones rechazadas a la vez consultan una sola vez quién es el usuario
    backend.expectOne('/api/auth/me').flush(customer);

    expect(auth.user()?.userId).toBe(2);
    expect(auth.role()).toBe('CUSTOMER');
  });

  it('ante un 403 de la misma cuenta mantiene la sesión', () => {
    const error = vi.fn();
    http.get('/api/workshop/staff').subscribe({ error });

    backend.expectOne('/api/workshop/staff').flush(null, { status: 403, statusText: 'Forbidden' });
    backend.expectOne('/api/auth/me').flush({ ...sessionFor('RECEPTIONIST'), status: 'ACTIVE' });

    expect(error).toHaveBeenCalled();
    expect(auth.role()).toBe('RECEPTIONIST');
  });
});
