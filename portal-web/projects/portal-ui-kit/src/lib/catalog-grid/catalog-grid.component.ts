import { Component, input } from '@angular/core';
import { PortalApplication } from '../models/portal-application';
import { StatusBadgeComponent } from '../status-badge/status-badge.component';

@Component({
  selector: 'px-catalog-grid',
  standalone: true,
  imports: [StatusBadgeComponent],
  templateUrl: './catalog-grid.component.html',
  styleUrl: './catalog-grid.component.scss'
})
export class CatalogGridComponent {
  readonly applications = input.required<PortalApplication[]>();
}
