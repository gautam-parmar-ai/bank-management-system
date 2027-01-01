import { DecimalPipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Account } from '../account.service';
import { CustomerPortalService } from '../customer-portal.service';
import { Icon } from '../icon/icon';
import { PageStatus } from '../page-status/page-status';
import { StatusBadge } from '../status-badge/status-badge';

@Component({
  imports: [Icon, StatusBadge, PageStatus, RouterLink, DecimalPipe, TitleCasePipe],
  selector: 'app-customer-home',
  styleUrls: ['../bank-card.css', './customer-home.css'],
  templateUrl: './customer-home.html',
})
export class CustomerHome {
  private readonly portal = inject(CustomerPortalService);

  protected readonly accounts = signal<Account[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal('');
  /** True when staff haven't linked this login to a customer yet. */
  protected readonly notLinked = signal(false);

  constructor() {
    this.load();
  }

  protected load() {
    this.loading.set(true);
    this.error.set('');
    this.notLinked.set(false);

    this.portal.getAccounts().subscribe({
      next: (accounts) => {
        this.accounts.set(accounts);
        this.loading.set(false);
      },
      error: (error: HttpErrorResponse) => {
        if (error.status === 404) {
          this.notLinked.set(true);
        } else {
          this.error.set('Could not load your accounts.');
        }
        this.loading.set(false);
      },
    });
  }
}
