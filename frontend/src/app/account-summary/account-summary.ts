import { DecimalPipe, TitleCasePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { Account } from '../account.service';
import { Icon } from '../icon/icon';
import { StatusBadge } from '../status-badge/status-badge';

/** The balance, type and status at the top of an account page. */
@Component({
  imports: [Icon, StatusBadge, DecimalPipe, TitleCasePipe],
  selector: 'app-account-summary',
  styleUrls: ['../bank-card.css', './account-summary.css'],
  templateUrl: './account-summary.html',
})
export class AccountSummary {
  readonly account = input.required<Account>();
}
