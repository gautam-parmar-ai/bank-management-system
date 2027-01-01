import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Router } from '@angular/router';
import { AccountService } from '../account.service';
import { toErrorMessage } from '../api-error';
import { BankOverview } from '../bank-overview/bank-overview';
import { Icon } from '../icon/icon';

@Component({
  imports: [
    Icon,
    BankOverview,
    ReactiveFormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  selector: 'app-employee-home',
  styleUrl: '../form-page.css',
  templateUrl: './employee-home.html',
})
export class EmployeeHome {
  private readonly accountService = inject(AccountService);
  private readonly router = inject(Router);

  protected readonly searching = signal(false);
  protected readonly searchError = signal('');

  protected readonly form = inject(FormBuilder).nonNullable.group({
    accountNumber: ['', Validators.required],
  });

  protected findAccount() {
    this.searchError.set('');
    this.searching.set(true);

    this.accountService.findByNumber(this.form.getRawValue().accountNumber.trim()).subscribe({
      next: (account) => this.router.navigate(['/employee/accounts', account.id]),
      error: (error: HttpErrorResponse) => {
        this.searching.set(false);
        this.searchError.set(toErrorMessage(error));
      },
    });
  }
}
