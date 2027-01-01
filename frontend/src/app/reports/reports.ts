import { DatePipe, DecimalPipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { forkJoin } from 'rxjs';
import { toErrorMessage } from '../api-error';
import { Icon } from '../icon/icon';
import { IconName } from '../icon/icons';
import { Page } from '../page';
import { PageStatus } from '../page-status/page-status';
import { Pager } from '../pager/pager';
import { BalanceReport, ReportService, Statistics } from '../report.service';
import { StatusBadge } from '../status-badge/status-badge';
import { Transaction, TransactionType } from '../transaction.service';

interface Report {
  from: string;
  to: string;
  statistics: Statistics;
  transactions: Page<Transaction>;
  balances: BalanceReport;
}

@Component({
  imports: [
    Icon,
    StatusBadge,
    PageStatus,
    Pager,
    ReactiveFormsModule,
    DatePipe,
    DecimalPipe,
    TitleCasePipe,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  selector: 'app-reports',
  styleUrls: ['../table.css', '../form-page.css', '../figures.css', './reports.css'],
  templateUrl: './reports.html',
})
export class Reports {
  private readonly reportService = inject(ReportService);

  protected readonly transactionIcons: Record<TransactionType, IconName> = {
    DEPOSIT: 'money-in',
    WITHDRAWAL: 'money-out',
    TRANSFER: 'transfer',
  };

  protected readonly report = signal<Report | null>(null);
  protected readonly loading = signal(false);
  protected readonly error = signal('');

  // Starts with this month so far.
  protected readonly form = inject(FormBuilder).nonNullable.group({
    from: [toIsoDate(firstDayOfMonth()), Validators.required],
    to: [toIsoDate(new Date()), Validators.required],
  });

  constructor() {
    this.load();
  }

  protected load() {
    const { from, to } = this.form.getRawValue();
    this.loading.set(true);
    this.error.set('');

    forkJoin({
      statistics: this.reportService.getStatistics(from, to),
      transactions: this.reportService.getTransactions(from, to, 0),
      balances: this.reportService.getBalances(),
    }).subscribe({
      next: (data) => {
        this.report.set({ from, to, ...data });
        this.loading.set(false);
      },
      error: (error: HttpErrorResponse) => this.fail(error),
    });
  }

  /** Uses the dates of the report on screen, even if the form has changed since. */
  protected loadPage(report: Report, page: number) {
    this.reportService.getTransactions(report.from, report.to, page).subscribe({
      next: (transactions) => this.report.set({ ...report, transactions }),
      error: (error: HttpErrorResponse) => this.fail(error),
    });
  }

  private fail(error: HttpErrorResponse) {
    this.report.set(null);
    this.error.set(toErrorMessage(error));
    this.loading.set(false);
  }
}

function firstDayOfMonth(): Date {
  const today = new Date();
  return new Date(today.getFullYear(), today.getMonth(), 1);
}

/** For example 2027-01-31, using the user's own time zone. */
function toIsoDate(date: Date): string {
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${date.getFullYear()}-${month}-${day}`;
}
