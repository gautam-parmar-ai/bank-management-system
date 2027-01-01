import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { CustomerDetail } from './customer-detail';

describe('CustomerDetail', () => {
  let fixture: ComponentFixture<CustomerDetail>;
  let http: HttpTestingController;
  let page: HTMLElement;

  const customerUrl = '/api/employee/customers/5';
  const loginUrl = `${customerUrl}/login`;
  const maria = {
    id: 5,
    firstName: 'Maria',
    lastName: 'Rossi',
    email: 'maria@example.com',
    phoneNumber: '0000000000',
    address: null,
    dateOfBirth: null,
  };

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        // Pretend the address is /employee/customers/5
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: '5' }) } },
        },
      ],
    });
    fixture = TestBed.createComponent(CustomerDetail);
    http = TestBed.inject(HttpTestingController);
    page = fixture.nativeElement;

    http.expectOne(customerUrl).flush(maria);
    http.expectOne('/api/customers/5/accounts').flush([]);
    http.expectOne(loginUrl).flush({ username: null });
    await fixture.whenStable();
  });

  const button = (text: string) =>
    Array.from(page.querySelectorAll('button')).find((b) => b.textContent?.trim() === text)!;

  async function linkLogin(username: string) {
    const input = page.querySelector<HTMLInputElement>('input[formControlName="username"]')!;
    input.value = username;
    input.dispatchEvent(new Event('input'));
    await fixture.whenStable();
    button('Link login').click();
    return http.expectOne({ method: 'PUT', url: loginUrl });
  }

  it('shows the customer', () => {
    expect(page.textContent).toContain('Maria Rossi');
    expect(page.textContent).toContain('No accounts yet');
  });

  it('edits the details, starting from the current ones', async () => {
    button('Edit details').click();
    await fixture.whenStable();
    const phone = page.querySelector<HTMLInputElement>('input[formControlName="phoneNumber"]')!;
    expect(phone.value).toBe('0000000000');

    phone.value = '1111111111';
    phone.dispatchEvent(new Event('input'));
    await fixture.whenStable();
    button('Save customer').click();

    const request = http.expectOne({ method: 'PUT', url: customerUrl });
    expect(request.request.body.phoneNumber).toBe('1111111111');
    request.flush({ ...maria, phoneNumber: '1111111111' });
    await fixture.whenStable();
    expect(page.textContent).toContain('1111111111');
  });

  it('opens an account for this customer', async () => {
    button('Open savings account').click();
    const request = http.expectOne('/api/accounts');
    expect(request.request.body).toEqual({ customerId: 5, accountType: 'SAVINGS' });

    request.flush({
      id: 1,
      accountNumber: '1234567890',
      accountType: 'SAVINGS',
      balance: 0,
      status: 'ACTIVE',
      createdAt: '2027-01-01T12:00:00',
    });
    await fixture.whenStable();
    expect(page.querySelector('table')?.textContent).toContain('1234567890');
  });

  it('links and unlinks a login', async () => {
    (await linkLogin('maria')).flush(null);
    await fixture.whenStable();
    expect(page.textContent).toContain('Linked to maria');

    button('Unlink').click();
    http.expectOne({ method: 'DELETE', url: loginUrl }).flush(null);
    await fixture.whenStable();
    expect(page.textContent).toContain('No login is linked');
  });

  it('shows why a login could not be linked', async () => {
    (await linkLogin('nobody')).flush(
      { message: 'User not found: nobody' },
      { status: 404, statusText: 'Not Found' },
    );
    await fixture.whenStable();
    expect(page.querySelector('.error')?.textContent).toContain('User not found: nobody');
  });
});
