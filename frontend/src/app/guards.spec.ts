import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { routes } from './app.routes';
import { AuthService } from './auth.service';

describe('guards', () => {
  let router: Router;

  beforeEach(async () => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideRouter(routes), provideHttpClient(), provideHttpClientTesting()],
    });
    router = TestBed.inject(Router);
    await RouterTestingHarness.create();
  });

  const logInAs = (role: 'ADMIN' | 'EMPLOYEE' | 'CUSTOMER') =>
    TestBed.inject(AuthService).currentUser.set({ token: 't', username: 'u', role });

  it.each(['/admin', '/employee/customers', '/customer', '/reports'])(
    'sends visitors from %s to the login page',
    async (url) => {
      await router.navigateByUrl(url);
      expect(router.url).toBe('/login');
    },
  );

  it.each([
    '/admin',
    '/admin/audit-log',
    '/employee/customers',
    '/employee/accounts/1',
    '/reports',
  ])('sends customers from %s to their own page', async (url) => {
    logInAs('CUSTOMER');
    await router.navigateByUrl(url);
    expect(router.url).toBe('/customer');
  });

  it.each(['ADMIN', 'EMPLOYEE'] as const)('lets %s open the reports', async (role) => {
    logInAs(role);
    await router.navigateByUrl('/reports');
    expect(router.url).toBe('/reports');
  });

  it.each(['/login', '/register', '/no-such-page'])(
    'sends logged-in users from %s to their own page',
    async (url) => {
      logInAs('EMPLOYEE');
      await router.navigateByUrl(url);
      expect(router.url).toBe('/employee');
    },
  );
});
