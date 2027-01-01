import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { toErrorMessage } from '../api-error';
import { Employee, EmployeeService } from '../employee.service';
import { PageStatus } from '../page-status/page-status';

@Component({
  imports: [PageStatus, ReactiveFormsModule, MatButtonModule, MatFormFieldModule, MatInputModule],
  selector: 'app-employee-list',
  styleUrls: ['../table.css', './employee-list.css'],
  templateUrl: './employee-list.html',
})
export class EmployeeList {
  private readonly formBuilder = inject(FormBuilder);
  private readonly employeeService = inject(EmployeeService);

  protected readonly employees = signal<Employee[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal('');

  protected readonly showForm = signal(false);
  protected readonly saving = signal(false);
  protected readonly message = signal('');
  protected readonly actionError = signal('');

  // The same rules as RegisterRequest.java
  protected readonly form = this.formBuilder.nonNullable.group({
    username: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  constructor() {
    this.loadEmployees();
  }

  protected loadEmployees() {
    this.loading.set(true);
    this.error.set('');

    this.employeeService.getEmployees().subscribe({
      next: (employees) => {
        this.employees.set(employees);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load employees.');
        this.loading.set(false);
      },
    });
  }

  protected toggleForm() {
    this.form.reset();
    this.clearMessages();
    this.showForm.set(!this.showForm());
  }

  protected createEmployee() {
    const { username, email, password } = this.form.getRawValue();
    this.clearMessages();
    this.saving.set(true);

    this.employeeService.createEmployee(username, email, password).subscribe({
      next: () => {
        this.saving.set(false);
        this.toggleForm();
        this.message.set(`${username} can now log in as an employee.`);
        this.loadEmployees();
      },
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        this.actionError.set(toErrorMessage(error));
      },
    });
  }

  protected setEnabled(employee: Employee, enabled: boolean) {
    this.clearMessages();

    this.employeeService.setEnabled(employee.id, enabled).subscribe({
      // Swap the changed employee into the list, and keep the others.
      next: (updated) =>
        this.employees.update((list) => list.map((e) => (e.id === updated.id ? updated : e))),
      error: (error: HttpErrorResponse) => this.actionError.set(toErrorMessage(error)),
    });
  }

  private clearMessages() {
    this.message.set('');
    this.actionError.set('');
  }
}
