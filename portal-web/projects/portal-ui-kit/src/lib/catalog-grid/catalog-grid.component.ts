import { Component, input } from '@angular/core';
import { PortalApplication } from '../models/portal-application';
import { PxStatusBadge } from '../stencil-generated/components';

@Component({
  selector: 'px-catalog-grid',
  standalone: true,
  imports: [PxStatusBadge],
  templateUrl: './catalog-grid.component.html',
  styleUrl: './catalog-grid.component.scss'
})
export class CatalogGridComponent {
  readonly applications = input.required<PortalApplication[]>();
}
