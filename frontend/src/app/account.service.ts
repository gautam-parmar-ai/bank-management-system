import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Customer } from './customer.service';

export type AccountType = 'SAVINGS' | 'CURRENT';
export type AccountStatus = 'ACTIVE' | 'FROZEN' | 'CLOSED';
export type StatusAction = 'freeze' | 'reactivate' | 'close';

export interface Account {
  id: number;
  accountNumber: string;
  accountType: AccountType;
  balance: number;
  status: AccountStatus;
  createdAt: string;
}

/** What employees see: the account together with its owner. */
export interface AccountWithCustomer extends Account {
  customer: Customer;
}

/** Account actions for employees. Customers use CustomerPortalService. */
@Injectable({ providedIn: 'root' })
export class AccountService {
  private readonly http = inject(HttpClient);

  getAccount(id: number) {
    return this.http.get<AccountWithCustomer>(`/api/accounts/${id}`);
  }

  findByNumber(accountNumber: string) {
    return this.http.get<AccountWithCustomer>(
      `/api/accounts/by-number/${encodeURIComponent(accountNumber)}`,
    );
  }

  getAccountsOfCustomer(customerId: number) {
    return this.http.get<Account[]>(`/api/customers/${customerId}/accounts`);
  }

  openAccount(customerId: number, accountType: AccountType) {
    return this.http.post<Account>('/api/accounts', { customerId, accountType });
  }

  changeStatus(id: number, action: StatusAction) {
    return this.http.put<AccountWithCustomer>(`/api/accounts/${id}/${action}`, null);
  }
}
