import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { ActivityFeedComponent } from './components/activity-feed/activity-feed.component';
import { CatalogGridComponent } from './components/catalog-grid/catalog-grid.component';
import { ScopeSelectorComponent } from './components/scope-selector/scope-selector.component';
import { PortalApiService } from './services/portal-api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [ActivityFeedComponent, CatalogGridComponent, ScopeSelectorComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent implements OnInit {
  private readonly api = inject(PortalApiService);

  readonly loading = signal(true);
  readonly error = signal('');
  readonly query = signal('');
  readonly activeScopes = signal<string[]>(['analytics:read', 'content:read']);
  readonly navigationGroups = signal<import('./models/portal.models').NavigationGroup[]>([]);
  readonly activities = signal<import('./models/portal.models').ActivityEvent[]>([]);
  readonly outboxPending = signal(0);
  readonly outboxDelivered = signal(0);

  readonly visibleApplications = computed(() => {
    const normalizedQuery = this.query().trim().toLowerCase();
    return this.navigationGroups()
      .flatMap(group => group.applications)
      .filter(application => !normalizedQuery
        || application.displayName.toLowerCase().includes(normalizedQuery)
        || application.description.toLowerCase().includes(normalizedQuery)
        || application.category.toLowerCase().includes(normalizedQuery));
  });

  ngOnInit(): void {
    this.refresh();
  }

  changeScopes(scopes: string[]): void {
    this.activeScopes.set(scopes);
    this.refresh();
  }

  updateQuery(event: Event): void {
    this.query.set((event.target as HTMLInputElement).value);
  }

  refresh(): void {
    this.loading.set(true);
    this.error.set('');
    forkJoin({
      navigation: this.api.navigation(this.activeScopes()),
      activities: this.api.activities(),
      outbox: this.api.outboxStatus()
    }).subscribe({
      next: result => {
        this.navigationGroups.set(result.navigation.groups);
        this.activities.set(result.activities);
        this.outboxPending.set(result.outbox.pending);
        this.outboxDelivered.set(result.outbox.delivered);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Portal services are unavailable. Start both Java services or use Docker Compose.');
        this.loading.set(false);
      }
    });
  }
}
