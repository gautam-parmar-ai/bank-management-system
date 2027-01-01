import { Component, input } from '@angular/core';
import { IconName, ICONS } from './icons';

/** A small line drawing. Screen readers skip it, so always put text beside it. */
@Component({
  selector: 'app-icon',
  styleUrl: './icon.css',
  template: `
    <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
      <path [attr.d]="icons[name()]" />
    </svg>
  `,
})
export class Icon {
  readonly name = input.required<IconName>();

  protected readonly icons = ICONS;
}
