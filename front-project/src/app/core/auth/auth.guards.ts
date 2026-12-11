import { inject } from '@angular/core';
import { CanActivateFn, CanMatchFn, Router, UrlTree } from '@angular/router';
import { URLS } from '../routing/app-paths';
import { AuthService } from './auth.service';
import { Role } from './session.models';

function loginRedirect(router: Router): UrlTree {
  const navigation = router.currentNavigation();
  const target = navigation ? router.serializeUrl(navigation.extractedUrl) : null;
  return router.createUrlTree([URLS.login], {
    queryParams: target && target !== '/' ? { returnUrl: target } : {},
  });
}

/**
 * Solo deja entrar a los roles indicados. Es canMatch: si no corresponde,
 * ni siquiera se descarga el módulo de esa área.
 */
export function roleGuard(...roles: Role[]): CanMatchFn {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    const role = auth.role();
    if (!role) {
      return loginRedirect(router);
    }
    return roles.includes(role) ? true : router.parseUrl(auth.homeUrl());
  };
}

/** Páginas para visitantes (login, registro): con sesión iniciada lleva al inicio de su rol. */
export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.isAuthenticated() ? inject(Router).parseUrl(auth.homeUrl()) : true;
};
