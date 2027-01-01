import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Transaction } from '../transaction.service';
import { TransactionTable } from './transaction-table';

describe('TransactionTable', () => {
  let fixture: ComponentFixture<TransactionTable>;

  const transfer: Transaction = {
    transactionId: 1,
    transactionType: 'TRANSFER',
    amount: 30,
    sourceAccountNumber: '111',
    destinationAccountNumber: '222',
    sourceBalanceAfter: 70,
    destinationBalanceAfter: 5030,
    createdAt: '2027-01-01T12:00:00',
  };

  async function rowSeenFrom(accountNumber: string, transaction = transfer) {
    fixture = TestBed.createComponent(TransactionTable);
    fixture.componentRef.setInput('accountNumber', accountNumber);
    fixture.componentRef.setInput('transactions', [transaction]);
    await fixture.whenStable();
    return fixture.nativeElement.querySelector('tbody').textContent;
  }

  it('shows a transfer as money out for the sender', async () => {
    const row = await rowSeenFrom('111');
    expect(row).toContain('Transfer to 222');
    expect(row).toContain('−30.00');
    expect(row).toContain('70.00');
  });

  it('shows the same transfer as money in for the receiver', async () => {
    const row = await rowSeenFrom('222');
    expect(row).toContain('Transfer from 111');
    expect(row).toContain('+30.00');
    expect(row).toContain('5,030.00');
  });

  it('uses the single balance that customers receive', async () => {
    const row = await rowSeenFrom('111', {
      ...transfer,
      sourceBalanceAfter: undefined,
      destinationBalanceAfter: undefined,
      balanceAfter: 42,
    });
    expect(row).toContain('42.00');
  });
});
