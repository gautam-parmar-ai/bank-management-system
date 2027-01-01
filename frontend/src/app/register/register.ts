import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../auth.service';
import { FrontPage } from '../front-page/front-page';

@Component({
  imports: [
    FrontPage,
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  selector: 'app-register',
  styleUrl: '../front-page/front-page-form.css',
  templateUrl: './register.html',
})
export class Register {
  private readonly formBuilder = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly errorMessage = signal('');
  protected readonly loading = signal(false);
  protected readonly showPassword = signal(false);

  // The same rules as RegisterRequest.java
  protected readonly form = this.formBuilder.nonNullable.group({
    username: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  protected togglePassword() {
    this.showPassword.set(!this.showPassword());
  }

  protected register() {
    const { username, email, password } = this.form.getRawValue();
    this.errorMessage.set('');
    this.loading.set(true);

    this.authService.register(username, email, password).subscribe({
      next: () => this.router.navigate(['/login'], { queryParams: { registered: true } }),
      error: (error: HttpErrorResponse) => {
        this.loading.set(false);
        this.errorMessage.set(this.toMessage(error));
      },
    });
  }

  private toMessage(error: HttpErrorResponse): string {
    // 400 = invalid input, 409 = username or email already taken.
    // The backend explains both in its JSON "message" field.
    if (error.status === 400 || error.status === 409) {
      return JSON.parse(error.error).message;
    }
    return 'Something went wrong. Is the bank server running?';
  }
}
