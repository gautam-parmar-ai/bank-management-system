import { AbstractControl, ValidationErrors } from '@angular/forms';

/** Accepts 25, 25.5, 25.50 and 25,50, but not 0, -5 or 1.005. */
export function amountValidator(control: AbstractControl<string>): ValidationErrors | null {
  const text = control.value.trim();
  const valid = /^\d{1,12}([.,]\d{1,2})?$/.test(text) && parseAmount(text) > 0;
  return valid ? null : { amount: true };
}

/** Turns what the user typed into a number. Italian keyboards often use a comma. */
export function parseAmount(text: string): number {
  return Number(text.trim().replace(',', '.'));
}
