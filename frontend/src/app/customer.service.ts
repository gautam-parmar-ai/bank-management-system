import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

export interface Customer {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  address: string | null;
  dateOfBirth: string | null;
}

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private readonly http = inject(HttpClient);

  getCustomers() {
    return this.http.get<Customer[]>('/api/employee/customers');
  }
}
