import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CatalogGridComponent } from './catalog-grid.component';

describe('CatalogGridComponent', () => {
  let fixture: ComponentFixture<CatalogGridComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [CatalogGridComponent] }).compileComponents();
    fixture = TestBed.createComponent(CatalogGridComponent);
  });

  it('renders application metadata and required scope', () => {
    fixture.componentRef.setInput('applications', [{
      id: 'app-1', slug: 'analytics', displayName: 'Analytics Workspace',
      description: 'Operational dashboards', launchUrl: 'https://portal.example.com/apps/analytics',
      category: 'Data', requiredScope: 'analytics:read', status: 'AVAILABLE', version: 0
    }]);
    fixture.detectChanges();
    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(text).toContain('Analytics Workspace');
    expect(text).toContain('analytics:read');
    expect(fixture.nativeElement.querySelectorAll('.app-card').length).toBe(1);
  });

  it('binds application status through the generated Stencil wrapper', async () => {
    fixture.componentRef.setInput('applications', [{
      id: 'app-2', slug: 'billing', displayName: 'Billing Operations',
      description: 'Payment operations', launchUrl: 'https://portal.example.com/apps/billing',
      category: 'Finance', requiredScope: 'billing:read', status: 'DEGRADED', version: 2
    }]);
    fixture.detectChanges();

    await customElements.whenDefined('px-status-badge');
    await new Promise<void>(resolve => requestAnimationFrame(() => resolve()));

    const badge = fixture.nativeElement.querySelector('px-status-badge') as HTMLElement & { status: string };
    expect(badge.status).toBe('DEGRADED');
    expect(badge.shadowRoot?.textContent).toContain('Application status: Degraded');
  });

  it('renders an empty state when no application is visible', () => {
    fixture.componentRef.setInput('applications', []);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('No applications match');
  });
});
