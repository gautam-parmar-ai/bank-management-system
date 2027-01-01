import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

/** Lets in only the roles listed in the route's data, e.g. { roles: ['ADMIN'] }. */
export const roleGuard: CanActivateFn = (route) => {
  const user = inject(AuthService).currentUser();
  const router = inject(Router);

  if (!user) {
    return router.parseUrl('/login');
  }

  if (!route.data['roles'].includes(user.role)) {
    return router.parseUrl(`/${user.role.toLowerCase()}`);
  }

  return true;
};
