import { Component, input, output } from '@angular/core';

interface ScopeOption { value: string; label: string; }

@Component({
  selector: 'app-scope-selector',
  standalone: true,
  templateUrl: './scope-selector.component.html',
  styleUrl: './scope-selector.component.scss'
})
export class ScopeSelectorComponent {
  readonly selected = input.required<string[]>();
  readonly selectedChange = output<string[]>();
  readonly options: ScopeOption[] = [
    { value: 'analytics:read', label: 'Analytics' },
    { value: 'ai:use', label: 'AI assistant' },
    { value: 'content:read', label: 'Content' },
    { value: 'developer:admin', label: 'Developer tools' },
    { value: 'workflow:read', label: 'Workflows' }
  ];

  toggle(scope: string, checked: boolean): void {
    const next = new Set(this.selected());
    checked ? next.add(scope) : next.delete(scope);
    this.selectedChange.emit([...next]);
  }
}
