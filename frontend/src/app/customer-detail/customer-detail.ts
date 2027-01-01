import { DatePipe, DecimalPipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Account, AccountService, AccountType } from '../account.service';
import { toErrorMessage } from '../api-error';
import { CustomerForm } from '../customer-form/customer-form';
import { Customer, CustomerRequest, CustomerService } from '../customer.service';
import { Icon } from '../icon/icon';
import { PageStatus } from '../page-status/page-status';
import { StatusBadge } from '../status-badge/status-badge';

@Component({
  imports: [
    Icon,
    StatusBadge,
    CustomerForm,
    PageStatus,
    ReactiveFormsModule,
    RouterLink,
    DatePipe,
    DecimalPipe,
    TitleCasePipe,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  selector: 'app-customer-detail',
  styleUrls: ['../table.css', '../form-page.css', './customer-detail.css'],
  templateUrl: './customer-detail.html',
})
export class CustomerDetail {
  private readonly customerService = inject(CustomerService);
  private readonly accountService = inject(AccountService);

  // The number at the end of the address, e.g. 5 in /employee/customers/5
  private readonly customerId = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));

  protected readonly customer = signal<Customer | null>(null);
  protected readonly accounts = signal<Account[]>([]);
  protected readonly linkedUsername = signal<string | null>(null);

  protected readonly loading = signal(false);
  protected readonly error = signal('');

  protected readonly editing = signal(false);
  protected readonly saving = signal(false);
  protected readonly message = signal('');
  protected readonly actionError = signal('');

  protected readonly loginForm = inject(FormBuilder).nonNullable.group({
    username: ['', Validators.required],
  });

  constructor() {
    this.load();
  }

  protected load() {
    this.loading.set(true);
    this.error.set('');

    // Three requests at once. Continues when all of them have answered.
    forkJoin({
      customer: this.customerService.getCustomer(this.customerId),
      accounts: this.accountService.getAccountsOfCustomer(this.customerId),
      login: this.customerService.getLinkedLogin(this.customerId),
    }).subscribe({
      next: ({ customer, accounts, login }) => {
        this.customer.set(customer);
        this.accounts.set(accounts);
        this.linkedUsername.set(login.username);
        this.loading.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.error.set(toErrorMessage(error));
        this.loading.set(false);
      },
    });
  }

  protected updateCustomer(request: CustomerRequest) {
    this.startSaving();

    this.customerService.updateCustomer(this.customerId, request).subscribe({
      next: (customer) => {
        this.customer.set(customer);
        this.editing.set(false);
        this.finish('The details were saved.');
      },
      error: (error: HttpErrorResponse) => this.fail(error),
    });
  }

  protected openAccount(type: AccountType) {
    this.startSaving();

    this.accountService.openAccount(this.customerId, type).subscribe({
      next: (account) => {
        this.accounts.update((list) => [...list, account]);
        this.finish(`Account ${account.accountNumber} was opened.`);
      },
      error: (error: HttpErrorResponse) => this.fail(error),
    });
  }

  protected linkLogin() {
    const { username } = this.loginForm.getRawValue();
    this.startSaving();

    this.customerService.linkLogin(this.customerId, username).subscribe({
      next: () => {
        this.linkedUsername.set(username);
        this.loginForm.reset();
        this.finish(`${username} can now see this customer's accounts.`);
      },
      error: (error: HttpErrorResponse) => this.fail(error),
    });
  }

  protected unlinkLogin() {
    const username = this.linkedUsername();
    this.startSaving();

    this.customerService.unlinkLogin(this.customerId).subscribe({
      next: () => {
        this.linkedUsername.set(null);
        this.finish(`${username} can no longer see this customer's accounts.`);
      },
      error: (error: HttpErrorResponse) => this.fail(error),
    });
  }

  private startSaving() {
    this.message.set('');
    this.actionError.set('');
    this.saving.set(true);
  }

  private finish(message: string) {
    this.message.set(message);
    this.saving.set(false);
  }

  private fail(error: HttpErrorResponse) {
    this.actionError.set(toErrorMessage(error));
    this.saving.set(false);
  }
}
