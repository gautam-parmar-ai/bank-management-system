import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

/** What we send to create a customer. Matches CustomerRequest.java. */
export interface CustomerRequest {
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  address: string | null;
  dateOfBirth: string | null;
}

/** What the backend returns: the same fields, plus the ID. */
export interface Customer extends CustomerRequest {
  id: number;
}

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private readonly http = inject(HttpClient);

  getCustomers() {
    return this.http.get<Customer[]>('/api/employee/customers');
  }

  createCustomer(customer: CustomerRequest) {
    return this.http.post<Customer>('/api/customers', customer);
  }

  getCustomer(id: number) {
    return this.http.get<Customer>(`/api/employee/customers/${id}`);
  }

  updateCustomer(id: number, customer: CustomerRequest) {
    return this.http.put<Customer>(`/api/employee/customers/${id}`, customer);
  }

  /** The username is null when no login is linked yet. */
  getLinkedLogin(id: number) {
    return this.http.get<{ username: string | null }>(`/api/employee/customers/${id}/login`);
  }

  linkLogin(id: number, username: string) {
    return this.http.put<void>(`/api/employee/customers/${id}/login`, { username });
  }

  unlinkLogin(id: number) {
    return this.http.delete<void>(`/api/employee/customers/${id}/login`);
  }
}
