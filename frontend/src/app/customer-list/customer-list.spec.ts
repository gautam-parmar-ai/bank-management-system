import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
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
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(CustomerList);
    http = TestBed.inject(HttpTestingController);
    page = fixture.nativeElement;
  });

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

    page.querySelector('button')!.click();
    http.expectOne(url).flush([alice]);
    await fixture.whenStable();
    expect(page.textContent).toContain('Alice Rossi');
    expect(page.textContent).not.toContain('Could not load customers');
  });
});
