import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { Icon } from '../icon/icon';
import { Transaction } from '../transaction.service';

/** The history of one account, with money in and out seen from that account. */
@Component({
  imports: [Icon, DatePipe, DecimalPipe],
  selector: 'app-transaction-table',
  styleUrl: '../table.css',
  templateUrl: './transaction-table.html',
})
export class TransactionTable {
  readonly transactions = input.required<Transaction[]>();
  readonly accountNumber = input.required<string>();

  protected readonly rows = computed(() =>
    this.transactions().map((transaction) => {
      const moneyOut = transaction.sourceAccountNumber === this.accountNumber();
      return {
        id: transaction.transactionId,
        date: transaction.createdAt,
        description: this.describe(transaction, moneyOut),
        moneyOut,
        amount: transaction.amount,
        balance:
          transaction.balanceAfter ??
          (moneyOut ? transaction.sourceBalanceAfter : transaction.destinationBalanceAfter),
      };
    }),
  );

  private describe(transaction: Transaction, moneyOut: boolean): string {
    switch (transaction.transactionType) {
      case 'DEPOSIT':
        return 'Deposit';
      case 'WITHDRAWAL':
        return 'Withdrawal';
      case 'TRANSFER':
        return moneyOut
          ? `Transfer to ${transaction.destinationAccountNumber}`
          : `Transfer from ${transaction.sourceAccountNumber}`;
    }
  }
}
