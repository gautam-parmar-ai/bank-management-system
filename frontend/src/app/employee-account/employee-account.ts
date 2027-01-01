import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal, viewChild } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AccountSummary } from '../account-summary/account-summary';
import { AccountService, AccountWithCustomer, StatusAction } from '../account.service';
import { toErrorMessage } from '../api-error';
import { Icon } from '../icon/icon';
import { IconName } from '../icon/icons';
import { MoneyAction, MoneyForm, MoneyOrder } from '../money-form/money-form';
import { Page } from '../page';
import { PageStatus } from '../page-status/page-status';
import { Pager } from '../pager/pager';
import { TransactionTable } from '../transaction-table/transaction-table';
import { Transaction, TransactionService } from '../transaction.service';

@Component({
  imports: [
    Icon,
    AccountSummary,
    MoneyForm,
    PageStatus,
    Pager,
    TransactionTable,
    RouterLink,
    MatButtonModule,
  ],
  selector: 'app-employee-account',
  styleUrl: '../form-page.css',
  templateUrl: './employee-account.html',
})
export class EmployeeAccount {
  private readonly accountService = inject(AccountService);
  private readonly transactionService = inject(TransactionService);
  private readonly accountId = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
  private readonly moneyForm = viewChild(MoneyForm);

  protected readonly account = signal<AccountWithCustomer | null>(null);
  protected readonly history = signal<Page<Transaction> | null>(null);
  protected readonly loading = signal(false);
  protected readonly error = signal('');

  protected readonly moneyActions: { action: MoneyAction; label: string; icon: IconName }[] = [
    { action: 'DEPOSIT', label: 'Deposit', icon: 'money-in' },
    { action: 'WITHDRAWAL', label: 'Withdraw', icon: 'money-out' },
    { action: 'TRANSFER', label: 'Transfer', icon: 'transfer' },
  ];
  protected readonly moneyAction = signal<MoneyAction>('DEPOSIT');
  /** Closing can't be undone, so it needs a second click. */
  protected readonly confirmingClose = signal(false);

  protected readonly saving = signal(false);
  protected readonly message = signal('');
  protected readonly actionError = signal('');

  constructor() {
    this.load();
  }

  protected load(page = 0) {
    this.loading.set(true);
    this.error.set('');

    forkJoin({
      account: this.accountService.getAccount(this.accountId),
      history: this.transactionService.getTransactions(this.accountId, page),
    }).subscribe({
      next: ({ account, history }) => {
        this.account.set(account);
        this.history.set(history);
        this.loading.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.error.set(toErrorMessage(error));
        this.loading.set(false);
      },
    });
  }

  protected chooseAction(action: MoneyAction) {
    this.clearMessages();
    this.moneyAction.set(action);
  }

  protected moveMoney(order: MoneyOrder) {
    this.clearMessages();
    this.saving.set(true);

    this.send(order).subscribe({
      next: () => {
        this.saving.set(false);
        this.moneyForm()?.reset();
        this.message.set('Done. The new balance is shown above.');
        this.load();
      },
      error: (error: HttpErrorResponse) => this.fail(error),
    });
  }

  protected changeStatus(action: StatusAction) {
    this.clearMessages();
    this.confirmingClose.set(false);
    this.saving.set(true);

    this.accountService.changeStatus(this.accountId, action).subscribe({
      next: (account) => {
        this.saving.set(false);
        this.account.set(account);
        this.message.set(`The account is now ${account.status.toLowerCase()}.`);
      },
      error: (error: HttpErrorResponse) => this.fail(error),
    });
  }

  protected print() {
    window.print();
  }

  private send(order: MoneyOrder) {
    switch (order.action) {
      case 'DEPOSIT':
        return this.transactionService.deposit(this.accountId, order.amount);
      case 'WITHDRAWAL':
        return this.transactionService.withdraw(this.accountId, order.amount);
      case 'TRANSFER':
        return this.transactionService.transfer(
          this.accountId,
          order.destinationAccountNumber,
          order.amount,
        );
    }
  }

  private fail(error: HttpErrorResponse) {
    this.actionError.set(toErrorMessage(error));
    this.saving.set(false);
  }

  private clearMessages() {
    this.message.set('');
    this.actionError.set('');
  }
}
