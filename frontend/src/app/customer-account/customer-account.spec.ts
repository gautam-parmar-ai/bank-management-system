import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { emptyPage, findButton, typeInto } from '../testing';
import { CustomerAccount } from './customer-account';

describe('CustomerAccount', () => {
  let fixture: ComponentFixture<CustomerAccount>;
  let http: HttpTestingController;
  let page: HTMLElement;

  const url = '/api/customer/accounts/7';
  const account = {
    id: 7,
    accountNumber: '1000000007',
    accountType: 'SAVINGS',
    balance: 100,
    status: 'ACTIVE',
    createdAt: '2027-01-01T12:00:00',
  };

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: '7' }) } },
        },
      ],
    });
    fixture = TestBed.createComponent(CustomerAccount);
    http = TestBed.inject(HttpTestingController);
    page = fixture.nativeElement;
    await answerLoad();
  });

  async function answerLoad(balance = 100) {
    http.expectOne(url).flush({ ...account, balance });
    http.expectOne(`${url}/transactions?page=0&size=10`).flush(emptyPage);
    await fixture.whenStable();
  }

  async function confirmTransfer() {
    typeInto(page, 'destinationAccountNumber', '1000000008');
    typeInto(page, 'amount', '30');
    await fixture.whenStable();
    page.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    await fixture.whenStable();
    findButton(page, 'Confirm').click();
    return http.expectOne(`${url}/transfers`);
  }

  it('sends a transfer and shows the new balance', async () => {
    const request = await confirmTransfer();
    expect(request.request.body).toEqual({ destinationAccountNumber: '1000000008', amount: 30 });
    request.flush({});
    await answerLoad(70);

    expect(page.querySelector('.success')?.textContent).toContain('1000000008 was sent');
    expect(page.textContent).toContain('70.00');
  });

  it('shows why a transfer failed and keeps what was typed', async () => {
    (await confirmTransfer()).flush(
      { message: 'Insufficient account balance' },
      { status: 400, statusText: 'Bad Request' },
    );
    await fixture.whenStable();

    expect(page.querySelector('.error')?.textContent).toContain('Insufficient account balance');
    expect(page.querySelector<HTMLInputElement>('input[formControlName="amount"]')?.value).toBe(
      '30',
    );
  });
});
