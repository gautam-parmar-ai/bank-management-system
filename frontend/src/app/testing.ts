/** Small helpers shared by the page tests. */

export function findButton(page: HTMLElement, text: string): HTMLButtonElement {
  const button = Array.from(page.querySelectorAll('button')).find(
    (candidate) => candidate.textContent?.trim() === text,
  );
  if (!button) {
    throw new Error(`There is no "${text}" button on the page`);
  }
  return button;
}

export function typeInto(page: HTMLElement, formControlName: string, value: string) {
  const input = page.querySelector<HTMLInputElement>(`input[formControlName="${formControlName}"]`);
  if (!input) {
    throw new Error(`There is no "${formControlName}" field on the page`);
  }
  input.value = value;
  input.dispatchEvent(new Event('input'));
}

export const emptyPage = { content: [], number: 0, totalPages: 0, totalElements: 0 };
