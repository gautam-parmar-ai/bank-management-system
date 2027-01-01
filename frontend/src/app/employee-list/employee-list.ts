import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { toErrorMessage } from '../api-error';
import { Employee, EmployeeService } from '../employee.service';
import { Icon } from '../icon/icon';
import { PageStatus } from '../page-status/page-status';
import { StatusBadge } from '../status-badge/status-badge';

@Component({
  imports: [
    Icon,
    StatusBadge,
    PageStatus,
    ReactiveFormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  selector: 'app-employee-list',
  styleUrls: ['../table.css', '../form-page.css'],
  templateUrl: './employee-list.html',
})
export class EmployeeList {
  private readonly formBuilder = inject(FormBuilder);
  private readonly employeeService = inject(EmployeeService);

  protected readonly employees = signal<Employee[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal('');

  protected readonly showForm = signal(false);
  /** The employee being edited, or null when adding a new one. */
  protected readonly editing = signal<Employee | null>(null);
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

  protected openForm(employee: Employee | null) {
    this.clearMessages();
    this.editing.set(employee);
    this.form.reset({ username: employee?.username ?? '', email: employee?.email ?? '' });

    // Passwords are only set when an employee is created.
    const password = this.form.controls.password;
    if (employee) {
      password.disable();
    } else {
      password.enable();
    }
    this.showForm.set(true);
  }

  protected closeForm() {
    this.clearMessages();
    this.showForm.set(false);
  }

  protected save() {
    const employee = this.editing();
    if (employee) {
      this.updateEmployee(employee);
    } else {
      this.createEmployee();
    }
  }

  private updateEmployee(employee: Employee) {
    const { username, email } = this.form.getRawValue();
    this.clearMessages();
    this.saving.set(true);

    this.employeeService.updateEmployee(employee.id, username, email).subscribe({
      next: (updated) => {
        this.saving.set(false);
        this.closeForm();
        this.replaceInList(updated);
        this.message.set(`${updated.username} was saved.`);
      },
      error: (error: HttpErrorResponse) => {
        this.saving.set(false);
        this.actionError.set(toErrorMessage(error));
      },
    });
  }

  private createEmployee() {
    const { username, email, password } = this.form.getRawValue();
    this.clearMessages();
    this.saving.set(true);

    this.employeeService.createEmployee(username, email, password).subscribe({
      next: () => {
        this.saving.set(false);
        this.closeForm();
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
      next: (updated) => this.replaceInList(updated),
      error: (error: HttpErrorResponse) => this.actionError.set(toErrorMessage(error)),
    });
  }

  private replaceInList(updated: Employee) {
    this.employees.update((list) => list.map((e) => (e.id === updated.id ? updated : e)));
  }

  private clearMessages() {
    this.message.set('');
    this.actionError.set('');
  }
}
