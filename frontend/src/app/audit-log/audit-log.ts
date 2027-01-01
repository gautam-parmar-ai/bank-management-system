import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { AuditEntry, AuditLogService } from '../audit-log.service';
import { Icon } from '../icon/icon';
import { Page } from '../page';
import { PageStatus } from '../page-status/page-status';
import { Pager } from '../pager/pager';

@Component({
  imports: [Icon, PageStatus, Pager, DatePipe],
  selector: 'app-audit-log',
  styleUrls: ['../table.css', '../form-page.css'],
  templateUrl: './audit-log.html',
})
export class AuditLog {
  private readonly auditLogService = inject(AuditLogService);

  protected readonly entries = signal<Page<AuditEntry> | null>(null);
  protected readonly loading = signal(false);
  protected readonly error = signal('');

  constructor() {
    this.load();
  }

  protected load(page = 0) {
    this.loading.set(true);
    this.error.set('');

    this.auditLogService.getEntries(page).subscribe({
      next: (entries) => {
        this.entries.set(entries);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load the audit log.');
        this.loading.set(false);
      },
    });
  }
}
