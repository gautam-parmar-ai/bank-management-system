import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { findButton, typeInto } from '../testing';
import { EmployeeHome } from './employee-home';

describe('EmployeeHome', () => {
  let fixture: ComponentFixture<EmployeeHome>;
  let page: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(EmployeeHome);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  async function search(accountNumber: string) {
    typeInto(page, 'accountNumber', accountNumber);
    await fixture.whenStable();
    findButton(page, 'Open account').click();
    return TestBed.inject(HttpTestingController).expectOne(
      `/api/accounts/by-number/${accountNumber}`,
    );
  }

  it('opens the account that was found', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    (await search('1000000007')).flush({ id: 7 });
    expect(navigate).toHaveBeenCalledWith(['/employee/accounts', 7]);
  });

  it('says so when there is no such account', async () => {
    (await search('123')).flush(
      { message: 'No account exists with the number: 123' },
      { status: 404, statusText: 'Not Found' },
    );
    await fixture.whenStable();
    expect(page.querySelector('.error')?.textContent).toContain('No account exists');
  });
});
