import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../auth.service';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  private readonly formBuilder = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  protected readonly message = signal('');

  protected readonly form = this.formBuilder.nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  protected login() {
    const { username, password } = this.form.getRawValue();
    this.message.set('Logging in...');

    this.authService.login(username, password).subscribe({
      next: (user) => this.message.set(`Welcome ${user.username}! Your role is ${user.role}`),
      error: (error: HttpErrorResponse) => {
        if (error.status === 401) {
          this.message.set('Invalid username or password');
        } else {
          this.message.set('Something went wrong, Is the bank server running?');
        }
      },
    });
  }
}
