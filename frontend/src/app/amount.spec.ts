import { FormControl } from '@angular/forms';
import { amountValidator, parseAmount } from './amount';

describe('amount', () => {
  const isValid = (text: string) =>
    amountValidator(new FormControl(text, { nonNullable: true })) === null;

  it.each(['25', '25.5', '25.50', '25,50', '0.01'])('accepts %s', (text) => {
    expect(isValid(text)).toBe(true);
  });

  it.each(['', '0', '0.00', '-5', '1.005', 'abc', '1e5'])('rejects "%s"', (text) => {
    expect(isValid(text)).toBe(false);
  });

  it('reads a comma as a decimal point', () => {
    expect(parseAmount('25,50')).toBe(25.5);
  });
});
