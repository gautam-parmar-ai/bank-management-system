import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { emptyPage, findButton, typeInto } from '../testing';
import { EmployeeAccount } from './employee-account';

describe('EmployeeAccount', () => {
  let fixture: ComponentFixture<EmployeeAccount>;
  let http: HttpTestingController;
  let page: HTMLElement;

  const account = {
    id: 7,
    accountNumber: '1000000007',
    accountType: 'SAVINGS',
    balance: 100,
    status: 'ACTIVE',
    createdAt: '2027-01-01T12:00:00',
    customer: { id: 5, firstName: 'Maria', lastName: 'Rossi' },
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
    fixture = TestBed.createComponent(EmployeeAccount);
    http = TestBed.inject(HttpTestingController);
    page = fixture.nativeElement;
    await answerLoad(account);
  });

  afterEach(() => http.verify());

  async function answerLoad(currentAccount: object) {
    http.expectOne('/api/accounts/7').flush(currentAccount);
    http.expectOne('/api/transactions/account/7?page=0&size=10').flush(emptyPage);
    await fixture.whenStable();
  }

  async function click(text: string) {
    findButton(page, text).click();
    await fixture.whenStable();
  }

  it('deposits money only after it is confirmed', async () => {
    typeInto(page, 'amount', '25,50');
    await fixture.whenStable();
    page.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    await fixture.whenStable();
    http.expectNone('/api/transactions/deposit');
    expect(page.querySelector('.confirm')?.textContent).toContain('25.50');

    await click('Confirm');
    const request = http.expectOne('/api/transactions/deposit');
    expect(request.request.body).toEqual({ accountId: 7, amount: 25.5 });
    request.flush({});
    await answerLoad({ ...account, balance: 125.5 });
    expect(page.textContent).toContain('125.50');
  });

  it('looks up the destination before a transfer', async () => {
    await click('Transfer');
    typeInto(page, 'destinationAccountNumber', '1000000008');
    typeInto(page, 'amount', '10');
    await fixture.whenStable();
    page.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    await fixture.whenStable();
    await click('Confirm');

    http.expectOne('/api/accounts/by-number/1000000008').flush({ ...account, id: 8 });
    const request = http.expectOne('/api/transactions/transfer');
    expect(request.request.body).toEqual({
      sourceAccountId: 7,
      destinationAccountId: 8,
      amount: 10,
    });
    request.flush({});
    await answerLoad(account);
  });

  it('asks before closing, and shows why an account cannot be closed', async () => {
    await click('Close account');
    http.expectNone('/api/accounts/7/close');

    await click('Yes, close it');
    http
      .expectOne('/api/accounts/7/close')
      .flush(
        { message: 'Withdraw the remaining balance before closing the account' },
        { status: 400, statusText: 'Bad Request' },
      );
    await fixture.whenStable();
    expect(page.querySelector('.error')?.textContent).toContain('Withdraw the remaining balance');
  });

  it('hides the money form while the account is frozen', async () => {
    await click('Freeze');
    http.expectOne('/api/accounts/7/freeze').flush({ ...account, status: 'FROZEN' });
    await fixture.whenStable();

    expect(page.querySelector('app-money-form')).toBeNull();
    expect(findButton(page, 'Reactivate')).toBeTruthy();
  });
});
