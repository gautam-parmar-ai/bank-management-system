import { DecimalPipe, TitleCasePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { Account } from '../account.service';

/** The balance, type and status at the top of an account page. */
@Component({
  imports: [DecimalPipe, TitleCasePipe],
  selector: 'app-account-summary',
  styleUrl: './account-summary.css',
  templateUrl: './account-summary.html',
})
export class AccountSummary {
  readonly account = input.required<Account>();
}
