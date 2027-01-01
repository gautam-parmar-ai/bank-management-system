import { TitleCasePipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { Icon } from '../icon/icon';
import { IconName } from '../icon/icons';

/** A small label with an icon for the status of an account or a login. */
@Component({
  imports: [Icon, TitleCasePipe],
  selector: 'app-status-badge',
  styleUrl: './status-badge.css',
  template: `<app-icon [name]="icon()" />{{ status() | titlecase }}`,
  host: { '[class]': 'status().toLowerCase()' },
})
export class StatusBadge {
  readonly status = input.required<'ACTIVE' | 'FROZEN' | 'CLOSED' | 'DEACTIVATED'>();

  protected readonly icon = computed<IconName>(() => {
    switch (this.status()) {
      case 'ACTIVE':
        return 'check';
      case 'FROZEN':
        return 'freeze';
      case 'CLOSED':
        return 'lock';
      case 'DEACTIVATED':
        return 'user-off';
    }
  });
}
