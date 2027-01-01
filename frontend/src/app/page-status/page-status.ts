import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Icon } from '../icon/icon';

/** Shows a loading bar, or an error message with a "Try again" button. */
@Component({
  imports: [Icon, MatButtonModule, MatProgressBarModule],
  selector: 'app-page-status',
  styleUrl: './page-status.css',
  templateUrl: './page-status.html',
})
export class PageStatus {
  readonly loading = input(false);
  readonly error = input('');
  readonly retry = output();
}
