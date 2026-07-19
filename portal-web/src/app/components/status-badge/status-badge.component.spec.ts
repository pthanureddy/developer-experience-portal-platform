import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StatusBadgeComponent } from './status-badge.component';

describe('StatusBadgeComponent', () => {
  let fixture: ComponentFixture<StatusBadgeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [StatusBadgeComponent] }).compileComponents();
    fixture = TestBed.createComponent(StatusBadgeComponent);
  });

  it('renders a human-readable status', () => {
    fixture.componentRef.setInput('status', 'MAINTENANCE');
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('maintenance');
  });
});
