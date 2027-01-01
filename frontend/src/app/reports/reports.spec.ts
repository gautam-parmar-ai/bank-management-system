import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { emptyPage, findButton, typeInto } from '../testing';
import { Reports } from './reports';

describe('Reports', () => {
  let fixture: ComponentFixture<Reports>;
  let http: HttpTestingController;
  let page: HTMLElement;

  const statistics = {
    totalTransactions: 3,
    depositCount: 2,
    totalDeposits: 1500,
    withdrawalCount: 1,
    totalWithdrawals: 200,
    transferCount: 0,
    totalTransfers: 0,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(Reports);
    http = TestBed.inject(HttpTestingController);
    page = fixture.nativeElement;
  });

  const expectStatistics = () =>
    http.expectOne((request) => request.url === '/api/employee/reports/statistics');

  async function answerReport() {
    const request = expectStatistics();
    request.flush(statistics);
    http.expectOne((r) => r.url === '/api/employee/reports/transactions').flush(emptyPage);
    http
      .expectOne('/api/employee/reports/account-balances')
      .flush({ totalAccounts: 0, totalBalance: 1300, accounts: [] });
    await fixture.whenStable();
    return request.request.params;
  }

  it('shows the totals', async () => {
    await answerReport();
    expect(page.textContent).toContain('1,500.00');
    expect(page.textContent).toContain('1,300.00');
  });

  it('includes the whole first and last day', async () => {
    await answerReport();
    typeInto(page, 'from', '2027-01-01');
    typeInto(page, 'to', '2027-01-31');
    await fixture.whenStable();
    findButton(page, 'Show report').click();

    const params = await answerReport();
    expect(params.get('startDate')).toBe('2027-01-01T00:00:00');
    expect(params.get('endDate')).toBe('2027-01-31T23:59:59.999999');
  });
});
