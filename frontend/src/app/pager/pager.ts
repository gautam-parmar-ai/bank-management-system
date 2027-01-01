import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { Icon } from '../icon/icon';
import { Page } from '../page';

/** "Previous" and "Next" buttons. Hidden when everything fits on one page. */
@Component({
  imports: [Icon, MatButtonModule],
  selector: 'app-pager',
  styleUrl: './pager.css',
  templateUrl: './pager.html',
})
export class Pager {
  readonly page = input.required<Page<unknown>>();
  readonly pageChange = output<number>();
}
