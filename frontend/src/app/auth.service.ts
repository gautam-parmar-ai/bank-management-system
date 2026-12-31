import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

export interface LoginResponse {
  token: string;
  username: string;
  role: 'ADMIN' | 'EMPLOYEE' | 'CUSTOMER';
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  login(username: string, password: string) {
    return this.http.post<LoginResponse>('/api/auth/login', { username, password });
  }
}
