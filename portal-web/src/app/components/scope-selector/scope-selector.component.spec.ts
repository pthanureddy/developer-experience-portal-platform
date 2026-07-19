import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ScopeSelectorComponent } from './scope-selector.component';

describe('ScopeSelectorComponent', () => {
  let fixture: ComponentFixture<ScopeSelectorComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [ScopeSelectorComponent] }).compileComponents();
    fixture = TestBed.createComponent(ScopeSelectorComponent);
    fixture.componentRef.setInput('selected', ['analytics:read']);
    fixture.detectChanges();
  });

  it('emits a newly selected scope without mutating the input', () => {
    const emitted: string[][] = [];
    fixture.componentInstance.selectedChange.subscribe(value => emitted.push(value));

    fixture.componentInstance.toggle('ai:use', true);

    expect(emitted[0]).toEqual(['analytics:read', 'ai:use']);
    expect(fixture.componentInstance.selected()).toEqual(['analytics:read']);
  });
});
