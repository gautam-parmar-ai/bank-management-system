import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { CustomerHome } from './customer-home';

describe('CustomerHome', () => {
  let fixture: ComponentFixture<CustomerHome>;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(CustomerHome);
    http = TestBed.inject(HttpTestingController);
  });

  it("shows the customer's accounts", async () => {
    http
      .expectOne('/api/customer/accounts')
      .flush([
        {
          id: 7,
          accountNumber: '1000000007',
          accountType: 'SAVINGS',
          balance: 1234.5,
          status: 'ACTIVE',
        },
      ]);
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('1,234.50');
  });

  it('explains what to do when the login is not linked yet', async () => {
    http
      .expectOne('/api/customer/accounts')
      .flush({ message: 'not linked' }, { status: 404, statusText: 'Not Found' });
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('Visit a branch');
  });
});
