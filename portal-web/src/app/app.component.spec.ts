import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { AppComponent } from './app.component';
import { PortalApiService } from './services/portal-api.service';

describe('AppComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [{
        provide: PortalApiService,
        useValue: {
          navigation: () => of({ groups: [{ category: 'Data', applications: [application] }], totalApplications: 1 }),
          activities: () => of([]),
          outboxStatus: () => of({ pending: 0, delivered: 3 })
        }
      }]
    }).compileComponents();
  });

  it('renders entitlement-aware application data', () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(text).toContain('One shell for governed');
    expect(text).toContain('Analytics Workspace');
    expect(text).toContain('3 delivered');
  });
});

const application = {
  id: 'app-1', slug: 'analytics', displayName: 'Analytics Workspace',
  description: 'Operational dashboards', launchUrl: 'https://portal.example.com/apps/analytics',
  category: 'Data', requiredScope: 'analytics:read', status: 'AVAILABLE' as const, version: 0
};
