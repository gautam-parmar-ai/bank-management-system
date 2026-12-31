import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const roleGuard: CanActivateFn = (route) => {
  const user = inject(AuthService).currentUser();
  const router = inject(Router);

  if (!user) {
    return router.parseUrl('/login');
  }

  if (user.role !== route.data['role']) {
    return router.parseUrl(`/${user.role.toLowerCase()}`);
  }

  return true;
};
