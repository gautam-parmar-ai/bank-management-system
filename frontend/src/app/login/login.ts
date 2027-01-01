import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { retry } from 'rxjs';
import { toErrorMessage } from '../api-error';
import { AuthService } from '../auth.service';
import { FrontPage } from '../front-page/front-page';
import { HealthService } from '../health.service';
import { Icon } from '../icon/icon';

@Component({
  imports: [
    Icon,
    FrontPage,
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  selector: 'app-login',
  styleUrl: '../front-page/front-page-form.css',
  templateUrl: './login.html',
})
export class Login {
  private readonly formBuilder = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly healthService = inject(HealthService);
  private readonly router = inject(Router);

  // True when the sign-up page sent us here with ?registered=true
  protected readonly justRegistered =
    inject(ActivatedRoute).snapshot.queryParamMap.has('registered');

  protected readonly errorMessage = signal('');
  protected readonly loading = signal(false);
  protected readonly showPassword = signal(false);
  protected readonly serverStatus = signal<'checking' | 'online' | 'offline'>('checking');

  protected readonly form = this.formBuilder.nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  constructor() {
    // The hosted server sleeps when nobody uses it. Asking for its health wakes it up.
    this.healthService
      .getHealth()
      .pipe(retry({ count: 3, delay: 3000 }))
      .subscribe({
        next: () => this.serverStatus.set('online'),
        error: () => this.serverStatus.set('offline'),
      });
  }

  protected togglePassword() {
    this.showPassword.set(!this.showPassword());
  }

  protected login() {
    const { username, password } = this.form.getRawValue();
    this.errorMessage.set('');
    this.loading.set(true);

    this.authService.login(username, password).subscribe({
      next: (user) => this.router.navigateByUrl(`/${user.role.toLowerCase()}`),
      error: (error: HttpErrorResponse) => {
        this.loading.set(false);
        if (error.status === 401) {
          this.errorMessage.set('Invalid username or password');
        } else {
          this.errorMessage.set(toErrorMessage(error));
        }
      },
    });
  }
}
