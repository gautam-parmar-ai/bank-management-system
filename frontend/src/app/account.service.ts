import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

export type AccountType = 'SAVINGS' | 'CURRENT';

export interface Account {
  id: number;
  accountNumber: string;
  accountType: AccountType;
  balance: number;
  status: 'ACTIVE' | 'FROZEN' | 'CLOSED';
  createdAt: string;
}

@Injectable({ providedIn: 'root' })
export class AccountService {
  private readonly http = inject(HttpClient);

  getAccountsOfCustomer(customerId: number) {
    return this.http.get<Account[]>(`/api/customers/${customerId}/accounts`);
  }

  openAccount(customerId: number, accountType: AccountType) {
    return this.http.post<Account>('/api/accounts', { customerId, accountType });
  }
}
