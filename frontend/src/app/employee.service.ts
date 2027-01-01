import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

export interface Employee {
  id: number;
  username: string;
  email: string;
  enabled: boolean;
}

@Injectable({ providedIn: 'root' })
export class EmployeeService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/admin/employees';

  getEmployees() {
    return this.http.get<Employee[]>(this.url);
  }

  createEmployee(username: string, email: string, password: string) {
    return this.http.post(
      this.url,
      { username, email, password },
      { responseType: 'text' }, // the backend answers with plain text, not JSON
    );
  }

  updateEmployee(id: number, username: string, email: string) {
    return this.http.put<Employee>(`${this.url}/${id}`, { username, email });
  }

  setEnabled(id: number, enabled: boolean) {
    const action = enabled ? 'activate' : 'deactivate';
    return this.http.patch<Employee>(`${this.url}/${id}/${action}`, null);
  }
}
