import { TestBed } from '@angular/core/testing';
import { DASHBOARD, EMPTY_BOARD, mechanicTask, orderDetail, TIMELINE } from './testing/fixtures';
import { RouteTest, startApp } from './testing/route-testing';

/** Navegación real por las rutas (con carga diferida de módulos) para cada rol. */
describe('rutas de la app', () => {
  let app: RouteTest | undefined;

  afterEach(() => app?.backend.verify());

  it('sin sesión, un área privada lleva al login recordando la ruta', async () => {
    app = await startApp(null);
    await app.harness.navigateByUrl('/workshop/orders');
    expect(app.router.url).toBe('/auth/login?returnUrl=%2Fworkshop%2Forders');
  });

  it('el administrador entra a su panel', async () => {
    app = await startApp('WORKSHOP_ADMIN');
    await app.harness.navigateByUrl('/workshop');
    expect(app.router.url).toBe('/workshop/dashboard');

    await app.respond({ '/api/workshop/dashboard': DASHBOARD });
    expect(app.text()).toContain('Carga de mecánicos');
    expect(app.text()).toContain('Luis Rojas');
  });

  it('atención no entra a Personal: vuelve al tablero de órdenes', async () => {
    app = await startApp('RECEPTIONIST');
    await app.harness.navigateByUrl('/workshop/staff');
    expect(app.router.url).toBe('/workshop/orders');

    await app.respond({ '/api/workshop/orders/board': EMPTY_BOARD });
    expect(app.text()).toContain('En progreso');
  });

  it('el mecánico no puede terminar un servicio con pasos pendientes', async () => {
    app = await startApp('MECHANIC');
    await app.harness.navigateByUrl('/mechanic/tasks/5');
    await app.respond({ '/api/mechanic/tasks/5': mechanicTask() });

    const element = app.harness.routeNativeElement!;
    const finish = () =>
      [...element.querySelectorAll('button')].find((b) =>
        b.textContent?.includes('Terminar servicio'),
      )!;
    expect(element.textContent).toContain('Faltan 1 paso(s)');
    expect(finish().disabled).toBe(true);

    element.querySelectorAll<HTMLInputElement>('input[type=checkbox]')[1].click();
    const request = app.backend.expectOne('/api/mechanic/tasks/5/steps/2');
    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toEqual({ completed: true });
    request.flush(
      mechanicTask({ steps: mechanicTask().steps.map((step) => ({ ...step, completed: true })) }),
    );
    await app.harness.fixture.whenStable();

    expect(finish().disabled).toBe(false);
  });

  it('el cliente sigue su orden lista para recoger', async () => {
    app = await startApp('CUSTOMER');
    await app.harness.navigateByUrl('/customer/orders/7');
    await app.respond({
      '/api/customer/orders/7': orderDetail(),
      '/api/customer/orders/7/timeline': TIMELINE,
    });

    expect(app.text()).toContain('OT-000007');
    expect(app.text()).toContain('¡Tu vehículo está listo!');
    expect(app.text()).toContain('Orden creada');
  });

  it('nueva orden con una placa no registrada pide el propietario', async () => {
    app = await startApp('RECEPTIONIST');
    await app.harness.navigateByUrl('/workshop/orders/new?plate=xyz999');
    TestBed.tick();
    app.backend
      .expectOne('/api/workshop/vehicles/plate/XYZ999')
      .flush(
        { title: 'No encontrado', detail: 'No hay un vehículo registrado con esa placa' },
        { status: 404, statusText: 'Not Found' },
      );
    await app.respond({ '/api/workshop/services': [] });

    expect(app.text()).toContain('La placa XYZ999 no está registrada');
    expect(app.text()).toContain('Cliente existente');
  });

  it('una orden lista se puede entregar, pero ya no cancelar', async () => {
    app = await startApp('RECEPTIONIST');
    await app.harness.navigateByUrl('/workshop/orders/7');
    await app.respond({
      '/api/workshop/orders/7': orderDetail(),
      '/api/workshop/orders/7/timeline': TIMELINE,
    });

    const buttons = [...app.harness.routeNativeElement!.querySelectorAll('button')].map((b) =>
      b.textContent?.trim(),
    );
    expect(buttons).toContain('Entregar');
    expect(buttons).not.toContain('Cancelar orden');
    expect(app.text()).toContain('Luis Rojas');
  });
});
