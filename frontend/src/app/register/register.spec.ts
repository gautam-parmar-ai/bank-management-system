import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { routes } from '../app.routes';
import { Register } from './register';

describe('Register', () => {
  let fixture: ComponentFixture<Register>;
  let page: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter(routes), provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(Register);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  async function fillIn(password: string) {
    const values = { username: 'maria', email: 'maria@example.com', password };
    for (const [name, value] of Object.entries(values)) {
      const input = page.querySelector<HTMLInputElement>(`input[formControlName="${name}"]`)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    }
    await fixture.whenStable();
  }

  const submitButton = () => page.querySelector<HTMLButtonElement>('button[type="submit"]')!;
  const registerRequest = () =>
    TestBed.inject(HttpTestingController).expectOne('/api/auth/register');

  it('does not accept a short password', async () => {
    await fillIn('short');
    expect(submitButton().disabled).toBe(true);
  });

  it('goes to the login page after signing up', async () => {
    await fillIn('long-enough');
    submitButton().click();
    registerRequest().flush('User registered successfully', { status: 201, statusText: 'Created' });

    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/login?registered=true'));
  });

  it('shows the message from the backend when the username is taken', async () => {
    await fillIn('long-enough');
    submitButton().click();
    registerRequest().flush(JSON.stringify({ message: 'Username already exists' }), {
      status: 409,
      statusText: 'Conflict',
    });
    await fixture.whenStable();

    expect(page.querySelector('.error')?.textContent).toContain('Username already exists');
  });
});
