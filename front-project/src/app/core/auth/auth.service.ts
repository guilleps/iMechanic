import { HttpClient } from '@angular/common/http';
import { computed, DestroyRef, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import {
  catchError,
  finalize,
  firstValueFrom,
  map,
  Observable,
  of,
  shareReplay,
  switchMap,
  tap,
} from 'rxjs';
import { publicRequest } from '../http/http-context';
import { ToastService } from '../notifications/toast.service';
import { URLS } from '../routing/app-paths';
import { homeUrlFor } from './roles';
import {
  AuthSessionResponse,
  CurrentUserResponse,
  LoginRequest,
  Role,
  SessionUser,
} from './session.models';

const API = '/api/auth';
const SESSION_CHANNEL = 'imechanic-session';

/** Aviso entre pestañas: quién quedó con la sesión del navegador (null = nadie). */
interface SessionChangeMessage {
  userId: number | null;
}

/**
 * Estado de la sesión. Los tokens viven en cookies HttpOnly: el frontend nunca los ve,
 * solo guarda quién es el usuario para decidir qué mostrar.
 *
 * Las cookies son del navegador, no de la pestaña: si en otra pestaña se inicia sesión con otra cuenta
 * (o se activa una invitación), esta pestaña pasa a enviar las cookies de esa otra cuenta. Por eso cada
 * cambio de sesión se avisa a las demás pestañas, y un 403 inesperado vuelve a preguntar quién es el usuario.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  private readonly currentUser = signal<SessionUser | null>(null);
  private refreshInFlight: Observable<void> | null = null;
  private identityCheckInFlight = false;
  private readonly channel = createSessionChannel();

  constructor() {
    if (this.channel) {
      this.channel.onmessage = (event: MessageEvent<SessionChangeMessage>) =>
        this.onSessionChangedElsewhere(event.data?.userId ?? null);
      inject(DestroyRef).onDestroy(() => this.channel?.close());
    }
  }

  readonly user = this.currentUser.asReadonly();
  readonly isAuthenticated = computed(() => this.currentUser() !== null);
  readonly role = computed(() => this.currentUser()?.role ?? null);
  readonly isAdmin = computed(() => this.role() === 'WORKSHOP_ADMIN');
  readonly fullName = computed(() => {
    const profile = this.currentUser()?.profile;
    return profile ? `${profile.firstName} ${profile.lastName}` : '';
  });
  readonly homeUrl = computed(() => {
    const role = this.role();
    return role ? homeUrlFor(role) : URLS.login;
  });

  /** Al arrancar la app: obtiene el token CSRF y recupera la sesión si las cookies siguen vigentes. */
  restore(): Promise<void> {
    const restore$ = this.loadCsrfToken().pipe(
      switchMap(() => this.http.get<CurrentUserResponse>(`${API}/me`)),
      tap((user) => this.setUser(user)),
      map(() => undefined),
      catchError(() => of(undefined)),
    );
    return firstValueFrom(restore$);
  }

  /** Pide al backend que cree la cookie XSRF-TOKEN. */
  loadCsrfToken(): Observable<void> {
    return this.http.get<unknown>(`${API}/csrf`, publicRequest()).pipe(map(() => undefined));
  }

  login(credentials: LoginRequest): Observable<SessionUser> {
    return this.http
      .post<AuthSessionResponse>(`${API}/login`, credentials, publicRequest())
      .pipe(map((session) => this.publish(this.setUser(session))));
  }

  /** Guarda la sesión que devuelven la confirmación de correo o la activación de cuenta. */
  startSession(session: AuthSessionResponse): SessionUser {
    return this.publish(this.setUser(session));
  }

  /** Renueva la sesión; si varias peticiones fallan a la vez, comparten una sola renovación. */
  refreshSession(): Observable<void> {
    this.refreshInFlight ??= this.http
      .post<AuthSessionResponse>(`${API}/refresh`, null, publicRequest())
      .pipe(
        tap((session) => this.setUser(session)),
        map(() => undefined),
        finalize(() => (this.refreshInFlight = null)),
        shareReplay({ bufferSize: 1, refCount: false }),
      );
    return this.refreshInFlight;
  }

  logout(): void {
    this.http
      .post(`${API}/logout`, null, publicRequest())
      .pipe(catchError(() => of(null)))
      .subscribe(() => {
        this.currentUser.set(null);
        this.channel?.postMessage({ userId: null } satisfies SessionChangeMessage);
        void this.router.navigateByUrl(URLS.login);
      });
  }

  /**
   * Un 403 en una petición privada puede significar que las cookies ya son de otra cuenta
   * (se inició sesión con otra cuenta en otra pestaña o ventana). Pregunta al backend quién es el usuario
   * y, si cambió, sincroniza esta pestaña. Varias peticiones fallidas a la vez hacen una sola consulta.
   */
  verifySessionIdentity(): void {
    const current = this.currentUser();
    if (!current || this.identityCheckInFlight) {
      return;
    }
    this.identityCheckInFlight = true;
    this.http
      .get<CurrentUserResponse>(`${API}/me`)
      .pipe(
        catchError(() => of(null)),
        finalize(() => (this.identityCheckInFlight = false)),
      )
      .subscribe((user) => {
        if (user && user.userId !== this.currentUser()?.userId) {
          this.switchTo(user);
        }
      });
  }

  /** La sesión venció y no se pudo renovar: vuelve al login recordando dónde estaba. */
  handleSessionExpired(): void {
    if (!this.currentUser()) {
      return;
    }
    this.currentUser.set(null);
    this.toast.info('Tu sesión terminó. Vuelve a iniciar sesión.');
    void this.router.navigate([URLS.login], { queryParams: { returnUrl: this.router.url } });
  }

  /** Actualiza el nombre mostrado después de editar el perfil. */
  updateName(firstName: string, lastName: string): void {
    this.currentUser.update((user) =>
      user ? { ...user, profile: { ...user.profile, firstName, lastName } } : user,
    );
  }

  updateWorkshopName(workshopName: string): void {
    this.currentUser.update((user) =>
      user ? { ...user, profile: { ...user.profile, workshopName } } : user,
    );
  }

  hasRole(...roles: Role[]): boolean {
    const role = this.role();
    return role !== null && roles.includes(role);
  }

  private onSessionChangedElsewhere(userId: number | null): void {
    const current = this.currentUser();
    if (current?.userId === userId) {
      return;
    }
    if (userId === null) {
      if (current) {
        this.currentUser.set(null);
        this.toast.info('Cerraste sesión en otra pestaña.');
        void this.router.navigateByUrl(URLS.login);
      }
      return;
    }
    this.http
      .get<CurrentUserResponse>(`${API}/me`)
      .pipe(catchError(() => of(null)))
      .subscribe((user) => {
        if (user && user.userId !== this.currentUser()?.userId) {
          this.switchTo(user);
        }
      });
  }

  /** Las cookies ya son de otra cuenta: esta pestaña pasa a mostrar esa cuenta. */
  private switchTo(user: SessionUser): void {
    const hadUser = this.currentUser() !== null;
    this.setUser(user);
    if (hadUser) {
      this.toast.info(`Se inició sesión como ${user.email} en otra pestaña. Ahora ves esa cuenta.`);
    }
    void this.router.navigateByUrl(this.homeUrl(), { replaceUrl: true });
  }

  private publish(user: SessionUser): SessionUser {
    this.channel?.postMessage({ userId: user.userId } satisfies SessionChangeMessage);
    return user;
  }

  private setUser(session: SessionUser): SessionUser {
    const user: SessionUser = {
      userId: session.userId,
      email: session.email,
      role: session.role,
      profile: session.profile,
    };
    this.currentUser.set(user);
    return user;
  }
}

/** BroadcastChannel no existe en algunos entornos (SSR, pruebas): sin él, queda solo la verificación por 403. */
function createSessionChannel(): BroadcastChannel | null {
  return typeof BroadcastChannel === 'undefined' ? null : new BroadcastChannel(SESSION_CHANNEL);
}
