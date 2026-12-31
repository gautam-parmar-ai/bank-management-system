import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';

describe('authInterceptor', () => {
  let authService: AuthService;

  // Sends a request as a logged-in admin, and answers it with this status.
  function requestAnsweredWith(status: number) {
    TestBed.inject(HttpClient)
      .get('/api/admin/audit-logs')
      .subscribe({ error: () => {} });

    const request = TestBed.inject(HttpTestingController).expectOne('/api/admin/audit-logs');
    expect(request.request.headers.get('Authorization')).toBe('Bearer test-token');
    request.flush('', { status, statusText: 'Error' });
  }

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    authService = TestBed.inject(AuthService);
    authService.currentUser.set({ token: 'test-token', username: 'admin', role: 'ADMIN' });
  });

  it('logs the user out when the token has expired', () => {
    requestAnsweredWith(401);
    expect(authService.currentUser()).toBeNull();
  });

  it('keeps the user logged in when access is forbidden', () => {
    requestAnsweredWith(403);
    expect(authService.currentUser()).not.toBeNull();
  });
});
