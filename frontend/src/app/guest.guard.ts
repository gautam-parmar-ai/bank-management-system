import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

/** Keeps logged-in users away from the login and sign-up pages. */
export const guestGuard: CanActivateFn = () => {
  const user = inject(AuthService).currentUser();
  return user ? inject(Router).parseUrl(`/${user.role.toLowerCase()}`) : true;
};
