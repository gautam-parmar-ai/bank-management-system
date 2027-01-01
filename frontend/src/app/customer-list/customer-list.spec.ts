import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { CustomerList } from './customer-list';

describe('CustomerList', () => {
  let fixture: ComponentFixture<CustomerList>;
  let http: HttpTestingController;
  let page: HTMLElement;

  const url = '/api/employee/customers';
  const alice = {
    id: 1,
    firstName: 'Alice',
    lastName: 'Rossi',
    email: 'alice@example.com',
    phoneNumber: '0000000000',
    address: null,
    dateOfBirth: null,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(CustomerList);
    http = TestBed.inject(HttpTestingController);
    page = fixture.nativeElement;
  });

  const button = (text: string) =>
    Array.from(page.querySelectorAll('button')).find((b) => b.textContent?.trim() === text)!;

  it('shows the customers from the backend', async () => {
    http.expectOne(url).flush([alice]);
    await fixture.whenStable();
    expect(page.textContent).toContain('Alice Rossi');
  });

  it('says so when there are no customers', async () => {
    http.expectOne(url).flush([]);
    await fixture.whenStable();
    expect(page.textContent).toContain('No customers yet');
  });

  it('can try again after an error', async () => {
    http.expectOne(url).flush('', { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();
    expect(page.textContent).toContain('Could not load customers');

    button('Try again').click();
    http.expectOne(url).flush([alice]);
    await fixture.whenStable();
    expect(page.textContent).toContain('Alice Rossi');
    expect(page.textContent).not.toContain('Could not load customers');
  });

  describe('adding a customer', () => {
    async function submitNewCustomer() {
      http.expectOne(url).flush([]);
      await fixture.whenStable();
      button('Add customer').click();
      await fixture.whenStable();

      const values = {
        firstName: 'Alice',
        lastName: 'Rossi',
        email: 'alice@example.com',
        phoneNumber: '0000000000',
      };
      for (const [name, value] of Object.entries(values)) {
        const input = page.querySelector<HTMLInputElement>(`input[formControlName="${name}"]`)!;
        input.value = value;
        input.dispatchEvent(new Event('input'));
      }
      await fixture.whenStable();
      button('Save customer').click();
      return http.expectOne('/api/customers');
    }

    it('sends empty optional fields as null and shows the new customer', async () => {
      const request = await submitNewCustomer();
      expect(request.request.body.dateOfBirth).toBeNull();
      expect(request.request.body.address).toBeNull();

      request.flush(alice);
      await fixture.whenStable();
      expect(page.querySelector('.success')?.textContent).toContain('Alice Rossi was added');
      expect(page.querySelector('table')?.textContent).toContain('alice@example.com');
    });

    it('shows why a customer could not be added', async () => {
      const request = await submitNewCustomer();
      request.flush({ message: 'Email already exists' }, { status: 409, statusText: 'Conflict' });
      await fixture.whenStable();
      expect(page.querySelector('.error')?.textContent).toContain('Email already exists');
    });
  });
});
