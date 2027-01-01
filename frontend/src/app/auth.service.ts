import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { tap } from 'rxjs';
import { Router } from '@angular/router';

const STORAGE_KEY = 'bank-user';

export interface LoginResponse {
  token: string;
  username: string;
  role: 'ADMIN' | 'EMPLOYEE' | 'CUSTOMER';
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly currentUser = signal<LoginResponse | null>(this.loadUser());

  login(username: string, password: string) {
    return this.http
      .post<LoginResponse>('/api/auth/login', { username, password })
      .pipe(tap((user) => this.saveUser(user)));
  }

  register(username: string, email: string, password: string) {
    return this.http.post(
      '/api/auth/register',
      { username, email, password },
      { responseType: 'text' }, // the backend answers with plain text, not JSON
    );
  }

  logout() {
    sessionStorage.removeItem(STORAGE_KEY);
    this.currentUser.set(null);
    this.router.navigateByUrl('/login');
  }

  private saveUser(user: LoginResponse) {
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(user));
    this.currentUser.set(user);
  }

  private loadUser(): LoginResponse | null {
    const saved = sessionStorage.getItem(STORAGE_KEY);
    return saved ? JSON.parse(saved) : null;
  }
}
