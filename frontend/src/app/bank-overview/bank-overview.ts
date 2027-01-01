import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Icon } from '../icon/icon';
import { PageStatus } from '../page-status/page-status';
import { BalanceReport, ReportService } from '../report.service';

/** The bank's main figures, shown on the employee and admin dashboards. */
@Component({
  imports: [Icon, PageStatus, DecimalPipe],
  selector: 'app-bank-overview',
  styleUrl: '../figures.css',
  templateUrl: './bank-overview.html',
})
export class BankOverview {
  private readonly reportService = inject(ReportService);

  protected readonly report = signal<BalanceReport | null>(null);
  protected readonly loading = signal(false);
  protected readonly error = signal('');

  constructor() {
    this.load();
  }

  protected load() {
    this.loading.set(true);
    this.error.set('');

    this.reportService.getBalances().subscribe({
      next: (report) => {
        this.report.set(report);
        this.loading.set(false);
      },
      error: () => {
        this.error.set("Could not load the bank's figures.");
        this.loading.set(false);
      },
    });
  }
}
