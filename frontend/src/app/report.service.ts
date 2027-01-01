import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { AccountStatus, AccountType } from './account.service';
import { Page } from './page';
import { Transaction } from './transaction.service';

export interface Statistics {
  totalTransactions: number;
  depositCount: number;
  totalDeposits: number;
  withdrawalCount: number;
  totalWithdrawals: number;
  transferCount: number;
  totalTransfers: number;
}

export interface BalanceReport {
  totalAccounts: number;
  activeAccounts: number;
  frozenAccounts: number;
  closedAccounts: number;
  totalBalance: number;
  accounts: {
    accountId: number;
    accountNumber: string;
    accountType: AccountType;
    balance: number;
    status: AccountStatus;
  }[];
}

@Injectable({ providedIn: 'root' })
export class ReportService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/employee/reports';

  getBalances() {
    return this.http.get<BalanceReport>(`${this.url}/account-balances`);
  }

  getStatistics(from: string, to: string) {
    return this.http.get<Statistics>(`${this.url}/statistics`, { params: this.period(from, to) });
  }

  getTransactions(from: string, to: string, page: number) {
    return this.http.get<Page<Transaction>>(`${this.url}/transactions`, {
      params: { ...this.period(from, to), page, size: 10 },
    });
  }

  /** From the first moment of one day to the last moment of the other. */
  private period(from: string, to: string) {
    return { startDate: `${from}T00:00:00`, endDate: `${to}T23:59:59.999999` };
  }
}
