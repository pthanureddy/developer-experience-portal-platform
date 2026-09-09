import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StatusBadgeComponent } from './status-badge.component';

describe('StatusBadgeComponent', () => {
  let fixture: ComponentFixture<StatusBadgeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [StatusBadgeComponent] }).compileComponents();
    fixture = TestBed.createComponent(StatusBadgeComponent);
  });

  it('renders an accessible human-readable status', () => {
    fixture.componentRef.setInput('status', 'MAINTENANCE');
    fixture.detectChanges();
    const badge = fixture.nativeElement.querySelector('.status') as HTMLElement;
    expect(badge.textContent).toContain('maintenance');
    expect(badge.getAttribute('aria-label')).toBe('Application status: maintenance');
  });
});
