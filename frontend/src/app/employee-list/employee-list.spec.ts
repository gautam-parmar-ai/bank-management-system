import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { EmployeeList } from './employee-list';

describe('EmployeeList', () => {
  let fixture: ComponentFixture<EmployeeList>;
  let http: HttpTestingController;
  let page: HTMLElement;

  const url = '/api/admin/employees';
  const luca = { id: 7, username: 'luca', email: 'luca@example.com', enabled: true };

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(EmployeeList);
    http = TestBed.inject(HttpTestingController);
    page = fixture.nativeElement;

    http.expectOne(url).flush([luca]);
    await fixture.whenStable();
  });

  const button = (text: string) =>
    Array.from(page.querySelectorAll('button')).find((b) => b.textContent?.trim() === text)!;

  async function submitNewEmployee() {
    button('Add employee').click();
    await fixture.whenStable();

    const values = { username: 'sara', email: 'sara@example.com', password: 'long-enough' };
    for (const [name, value] of Object.entries(values)) {
      const input = page.querySelector<HTMLInputElement>(`input[formControlName="${name}"]`)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    }
    await fixture.whenStable();
    button('Save employee').click();
    return http.expectOne({ method: 'POST', url });
  }

  it('deactivates an employee', async () => {
    button('Deactivate').click();
    http
      .expectOne({ method: 'PATCH', url: `${url}/7/deactivate` })
      .flush({ ...luca, enabled: false });
    await fixture.whenStable();

    expect(page.textContent).toContain('Deactivated');
    expect(button('Activate')).toBeDefined();
  });

  it('edits an employee without asking for a password', async () => {
    button('Edit').click();
    await fixture.whenStable();
    expect(page.querySelector('input[formControlName="password"]')).toBeNull();

    const input = page.querySelector<HTMLInputElement>('input[formControlName="email"]')!;
    input.value = 'new@example.com';
    input.dispatchEvent(new Event('input'));
    await fixture.whenStable();
    button('Save employee').click();

    const request = http.expectOne({ method: 'PUT', url: `${url}/7` });
    expect(request.request.body).toEqual({ username: 'luca', email: 'new@example.com' });
    request.flush({ ...luca, email: 'new@example.com' });
    await fixture.whenStable();
    expect(page.querySelector('table')?.textContent).toContain('new@example.com');
  });

  it('creates an employee and reloads the list', async () => {
    const request = await submitNewEmployee();
    request.flush('Employee registered successfully');
    http.expectOne({ method: 'GET', url }).flush([luca, { ...luca, id: 8, username: 'sara' }]);
    await fixture.whenStable();

    expect(page.querySelector('.success')?.textContent).toContain('sara can now log in');
    expect(page.querySelector('table')?.textContent).toContain('sara');
  });

  it('shows why an employee could not be created', async () => {
    const request = await submitNewEmployee();
    request.flush(JSON.stringify({ message: 'Email already exists' }), {
      status: 409,
      statusText: 'Conflict',
    });
    await fixture.whenStable();

    expect(page.querySelector('.error')?.textContent).toContain('Email already exists');
  });
});
