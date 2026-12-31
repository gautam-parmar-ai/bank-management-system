import { RouterOutlet } from '@angular/router';
import { HealthService } from './health.service';
import { Component, inject, signal } from '@angular/core';
import { AuthService } from './auth.service';

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('Bank Management System');

  protected readonly author = signal('Gautam Parmar');
  protected readonly authService = inject(AuthService);
  private readonly healthService = inject(HealthService);
  protected readonly message = signal('Connecting...');

  constructor() {
    this.healthService.getHealth().subscribe({
      next: (health) => this.message.set(health.message),
      error: () => this.message.set('Cannot reach the bank server'),
    });
  }
}
