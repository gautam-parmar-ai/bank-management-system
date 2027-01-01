import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { typeInto } from '../testing';
import { Login } from './login';

describe('Login', () => {
  let fixture: ComponentFixture<Login>;
  let http: HttpTestingController;
  let page: HTMLElement;

  beforeEach(async () => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(Login);
    http = TestBed.inject(HttpTestingController);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  async function submit() {
    typeInto(page, 'username', 'maria');
    typeInto(page, 'password', 'secret');
    await fixture.whenStable();
    page.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    return http.expectOne('/api/auth/login');
  }

  it('explains the wait until the server answers', async () => {
    expect(page.textContent).toContain('up to 30 seconds');
    http.expectOne('/api/health').flush({ status: 'up', message: 'ok' });
    await fixture.whenStable();
    expect(page.textContent).toContain('Bank server: online');
  });

  it("opens the user's own page after login", async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    (await submit()).flush({ token: 't', username: 'maria', role: 'CUSTOMER' });
    expect(navigate).toHaveBeenCalledWith('/customer');
  });

  it.each([
    [401, 'Invalid username or password'],
    [429, 'Please wait a minute'],
    [503, 'Something went wrong'],
  ])('explains a login that failed with status %i', async (status, message) => {
    (await submit()).flush(
      { message: 'Too many failed logins. Please wait a minute and try again' },
      { status, statusText: 'Error' },
    );
    await fixture.whenStable();
    expect(page.querySelector('.error')?.textContent).toContain(message);
  });
});
