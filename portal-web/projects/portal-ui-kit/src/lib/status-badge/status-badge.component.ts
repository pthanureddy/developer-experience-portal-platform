import { Component, input } from '@angular/core';
import { ApplicationStatus } from '../models/portal-application';

@Component({
  selector: 'px-status-badge',
  standalone: true,
  template: '<span class="status" [class]="status().toLowerCase()" [attr.aria-label]="\'Application status: \' + label()">{{ label() }}</span>',
  styles: [`
    .status { display: inline-flex; align-items: center; gap: 6px; font-size: .7rem; font-weight: 800; letter-spacing: .05em; text-transform: uppercase; }
    .status::before { content: ''; width: 7px; height: 7px; border-radius: 50%; background: currentColor; }
    .available { color: #2d7657; } .degraded { color: #b56125; } .maintenance { color: #8a3f3b; }
  `]
})
export class StatusBadgeComponent {
  readonly status = input.required<ApplicationStatus>();
  readonly label = () => this.status().toLowerCase().replace('_', ' ');
}
