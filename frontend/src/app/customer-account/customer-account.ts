import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal, viewChild } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AccountSummary } from '../account-summary/account-summary';
import { Account } from '../account.service';
import { toErrorMessage } from '../api-error';
import { CustomerPortalService } from '../customer-portal.service';
import { Icon } from '../icon/icon';
import { MoneyForm, MoneyOrder } from '../money-form/money-form';
import { Page } from '../page';
import { PageStatus } from '../page-status/page-status';
import { Pager } from '../pager/pager';
import { TransactionTable } from '../transaction-table/transaction-table';
import { Transaction } from '../transaction.service';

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
  selector: 'app-customer-account',
  styleUrl: '../form-page.css',
  templateUrl: './customer-account.html',
})
export class CustomerAccount {
  private readonly portal = inject(CustomerPortalService);
  private readonly accountId = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
  private readonly moneyForm = viewChild(MoneyForm);

  protected readonly account = signal<Account | null>(null);
  protected readonly history = signal<Page<Transaction> | null>(null);
  protected readonly loading = signal(false);
  protected readonly error = signal('');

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
      account: this.portal.getAccount(this.accountId),
      history: this.portal.getTransactions(this.accountId, page),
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

  protected transfer(order: MoneyOrder) {
    this.message.set('');
    this.actionError.set('');
    this.saving.set(true);

    this.portal.transfer(this.accountId, order.destinationAccountNumber, order.amount).subscribe({
      next: () => {
        this.saving.set(false);
        this.moneyForm()?.reset();
        this.message.set(`Your transfer to ${order.destinationAccountNumber} was sent.`);
        this.load();
      },
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        this.actionError.set(toErrorMessage(error));
      },
    });
  }

  protected print() {
    window.print();
  }
}
