import { Component, effect, inject, input, output } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Customer, CustomerRequest } from '../customer.service';
import { Icon } from '../icon/icon';

/** Used to add a customer, and to edit one when `customer` is given. */
@Component({
  imports: [Icon, ReactiveFormsModule, MatButtonModule, MatFormFieldModule, MatInputModule],
  selector: 'app-customer-form',
  styleUrl: '../form-page.css',
  templateUrl: './customer-form.html',
})
export class CustomerForm {
  readonly customer = input<Customer | null>(null);
  readonly saving = input(false);
  readonly saved = output<CustomerRequest>();

  // The same rules as CustomerRequest.java
  protected readonly form = inject(FormBuilder).nonNullable.group({
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    phoneNumber: ['', Validators.required],
    address: [''],
    dateOfBirth: [''],
  });

  constructor() {
    effect(() => {
      const customer = this.customer();
      if (customer) {
        this.form.patchValue({
          ...customer,
          address: customer.address ?? '',
          dateOfBirth: customer.dateOfBirth ?? '',
        });
      }
    });
  }

  protected save() {
    const values = this.form.getRawValue();

    // The optional fields are sent as null when they are empty.
    this.saved.emit({
      ...values,
      address: values.address || null,
      dateOfBirth: values.dateOfBirth || null,
    });
  }
}
