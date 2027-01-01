import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { toErrorMessage } from '../api-error';
import { CustomerForm } from '../customer-form/customer-form';
import { Customer, CustomerRequest, CustomerService } from '../customer.service';
import { Icon } from '../icon/icon';
import { PageStatus } from '../page-status/page-status';

@Component({
  imports: [Icon, CustomerForm, PageStatus, RouterLink, MatButtonModule],
  selector: 'app-customer-list',
  styleUrls: ['../table.css', '../form-page.css'],
  templateUrl: './customer-list.html',
})
export class CustomerList {
  private readonly customerService = inject(CustomerService);

  protected readonly customers = signal<Customer[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal('');

  protected readonly showForm = signal(false);
  protected readonly saving = signal(false);
  protected readonly message = signal('');
  protected readonly actionError = signal('');

  constructor() {
    this.loadCustomers();
  }

  protected loadCustomers() {
    this.loading.set(true);
    this.error.set('');

    this.customerService.getCustomers().subscribe({
      next: (customers) => {
        this.customers.set(customers);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load customers.');
        this.loading.set(false);
      },
    });
  }

  protected toggleForm() {
    this.clearMessages();
    this.showForm.set(!this.showForm());
  }

  protected createCustomer(request: CustomerRequest) {
    this.clearMessages();
    this.saving.set(true);

    this.customerService.createCustomer(request).subscribe({
      next: (customer) => {
        this.saving.set(false);
        this.toggleForm();
        this.customers.update((list) => [...list, customer]);
        this.message.set(`${customer.firstName} ${customer.lastName} was added.`);
      },
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        this.actionError.set(toErrorMessage(error));
      },
    });
  }

  private clearMessages() {
    this.message.set('');
    this.actionError.set('');
  }
}
