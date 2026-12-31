import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const user = inject(AuthService).currentUser();

  if (!user || !request.url.startsWith('/api')) {
    return next(request);
  }

  const requestwithToken = request.clone({
    setHeaders: { Authorization: `Bearer ${user.token}` },
  });

  return next(requestwithToken);
};
