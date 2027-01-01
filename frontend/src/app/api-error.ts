import { HttpErrorResponse } from '@angular/common/http';

/** Turns a failed request into a message we can show to the user. */
export function toErrorMessage(error: HttpErrorResponse): string {
  // 400 = invalid input, 404 = not found, 409 = already taken, 429 = too many attempts.
  // The backend explains these in its "message" field (see ApiError.java).
  if ([400, 404, 409, 429].includes(error.status)) {
    // Requests that expect plain text receive the JSON as a string.
    const body = typeof error.error === 'string' ? JSON.parse(error.error) : error.error;
    return body.message;
  }
  return 'Something went wrong. Is the bank server running?';
}
