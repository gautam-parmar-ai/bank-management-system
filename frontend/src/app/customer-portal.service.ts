import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Account } from './account.service';
import { Page } from './page';
import { Transaction } from './transaction.service';

/** What customers can do. The backend only ever returns their own data. */
@Injectable({ providedIn: 'root' })
export class CustomerPortalService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/customer/accounts';

  getAccounts() {
    return this.http.get<Account[]>(this.url);
  }

  getAccount(id: number) {
    return this.http.get<Account>(`${this.url}/${id}`);
  }

  getTransactions(accountId: number, page: number) {
    return this.http.get<Page<Transaction>>(`${this.url}/${accountId}/transactions`, {
      params: { page, size: 10 },
    });
  }

  transfer(accountId: number, destinationAccountNumber: string, amount: number) {
    return this.http.post<Transaction>(`${this.url}/${accountId}/transfers`, {
      destinationAccountNumber,
      amount,
    });
  }
}
