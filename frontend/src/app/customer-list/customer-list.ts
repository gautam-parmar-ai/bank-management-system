import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { RouterLink } from '@angular/router';
import { toErrorMessage } from '../api-error';
import { Customer, CustomerService } from '../customer.service';
import { PageStatus } from '../page-status/page-status';

@Component({
  imports: [
    PageStatus,
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  selector: 'app-customer-list',
  styleUrls: ['../table.css', '../form-page.css'],
  templateUrl: './customer-list.html',
})
export class CustomerList {
  private readonly formBuilder = inject(FormBuilder);
  private readonly customerService = inject(CustomerService);

  protected readonly customers = signal<Customer[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal('');

  protected readonly showForm = signal(false);
  protected readonly saving = signal(false);
  protected readonly message = signal('');
  protected readonly actionError = signal('');

  // The same rules as CustomerRequest.java
  protected readonly form = this.formBuilder.nonNullable.group({
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    phoneNumber: ['', Validators.required],
    address: [''],
    dateOfBirth: [''],
  });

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
    this.form.reset();
    this.clearMessages();
    this.showForm.set(!this.showForm());
  }

  protected createCustomer() {
    const values = this.form.getRawValue();
    this.clearMessages();
    this.saving.set(true);

    // The optional fields are sent as null when they are empty.
    const request = {
      ...values,
      address: values.address || null,
      dateOfBirth: values.dateOfBirth || null,
    };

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
