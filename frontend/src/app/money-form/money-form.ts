import { DecimalPipe } from '@angular/common';
import { Component, effect, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { amountValidator, parseAmount } from '../amount';
import { Icon } from '../icon/icon';

export type MoneyAction = 'DEPOSIT' | 'WITHDRAWAL' | 'TRANSFER';

export interface MoneyOrder {
  action: MoneyAction;
  amount: number;
  destinationAccountNumber: string; // empty unless it's a transfer
}

const LABELS: Record<MoneyAction, string> = {
  DEPOSIT: 'Deposit',
  WITHDRAWAL: 'Withdraw',
  TRANSFER: 'Transfer',
};

/**
 * Asks for an amount, shows it back for confirmation, and only then sends it
 * to the page. Money that has moved can't simply be undone.
 */
@Component({
  imports: [
    Icon,
    DecimalPipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  selector: 'app-money-form',
  styleUrls: ['../form-page.css', './money-form.css'],
  templateUrl: './money-form.html',
})
export class MoneyForm {
  readonly action = input.required<MoneyAction>();
  readonly saving = input(false);
  readonly confirmed = output<MoneyOrder>();

  protected readonly labels = LABELS;
  /** The order waiting for a "yes", or null while the user is still typing. */
  protected readonly order = signal<MoneyOrder | null>(null);

  protected readonly form = inject(FormBuilder).nonNullable.group({
    destinationAccountNumber: [''],
    amount: ['', amountValidator],
  });

  constructor() {
    // Only transfers need a destination. Start again when the action changes.
    effect(() => {
      const destination = this.form.controls.destinationAccountNumber;
      destination.setValidators(this.action() === 'TRANSFER' ? Validators.required : null);
      this.reset();
    });
  }

  protected review() {
    const { destinationAccountNumber, amount } = this.form.getRawValue();
    this.order.set({
      action: this.action(),
      amount: parseAmount(amount),
      destinationAccountNumber: destinationAccountNumber.trim(),
    });
  }

  protected confirm(order: MoneyOrder) {
    this.confirmed.emit(order);
    this.order.set(null);
  }

  /** The page calls this after the money has moved. */
  reset() {
    this.form.reset();
    this.order.set(null);
  }
}
