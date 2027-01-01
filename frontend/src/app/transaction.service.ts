import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { switchMap } from 'rxjs';
import { AccountService } from './account.service';
import { Page } from './page';

export type TransactionType = 'DEPOSIT' | 'WITHDRAWAL' | 'TRANSFER';

export interface Transaction {
  transactionId: number;
  transactionType: TransactionType;
  amount: number;
  sourceAccountNumber: string | null;
  destinationAccountNumber: string | null;
  createdAt: string;

  // Employees receive both balances. Customers receive only their own.
  sourceBalanceAfter?: number | null;
  destinationBalanceAfter?: number | null;
  balanceAfter?: number | null;
}

/** Money operations for employees. Customers use CustomerPortalService. */
@Injectable({ providedIn: 'root' })
export class TransactionService {
  private readonly http = inject(HttpClient);
  private readonly accountService = inject(AccountService);

  getTransactions(accountId: number, page: number) {
    return this.http.get<Page<Transaction>>(`/api/transactions/account/${accountId}`, {
      params: { page, size: 10 },
    });
  }

  deposit(accountId: number, amount: number) {
    return this.http.post<Transaction>('/api/transactions/deposit', { accountId, amount });
  }

  withdraw(accountId: number, amount: number) {
    return this.http.post<Transaction>('/api/transactions/withdraw', { accountId, amount });
  }

  /** People know account numbers, but the backend needs the ID, so look it up first. */
  transfer(sourceAccountId: number, destinationAccountNumber: string, amount: number) {
    return this.accountService.findByNumber(destinationAccountNumber).pipe(
      switchMap((destination) =>
        this.http.post<Transaction>('/api/transactions/transfer', {
          sourceAccountId,
          destinationAccountId: destination.id,
          amount,
        }),
      ),
    );
  }
}
