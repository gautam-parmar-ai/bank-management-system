import { Component, inject, signal } from '@angular/core';
import { Customer, CustomerService } from '../customer.service';
import { PageStatus } from '../page-status/page-status';

@Component({
  imports: [PageStatus],
  selector: 'app-customer-list',
  styleUrl: './customer-list.css',
  templateUrl: './customer-list.html',
})
export class CustomerList {
  private readonly customerService = inject(CustomerService);

  protected readonly customers = signal<Customer[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal('');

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
}
