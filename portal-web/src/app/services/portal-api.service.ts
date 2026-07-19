import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ActivityEvent, NavigationResponse, OutboxStatus, PortalApplication } from '../models/portal.models';

@Injectable({ providedIn: 'root' })
export class PortalApiService {
  private readonly http = inject(HttpClient);
  private readonly catalogBase = '/api/v1';
  private readonly activityBase = '/activity-api/v1';

  catalog(query = ''): Observable<PortalApplication[]> {
    const params = query ? new HttpParams().set('query', query) : undefined;
    return this.http.get<PortalApplication[]>(`${this.catalogBase}/catalog`, { params });
  }

  navigation(scopes: string[]): Observable<NavigationResponse> {
    const params = new HttpParams().set('scopes', scopes.join(','));
    return this.http.get<NavigationResponse>(`${this.catalogBase}/navigation`, { params });
  }

  activities(): Observable<ActivityEvent[]> {
    return this.http.get<ActivityEvent[]>(`${this.activityBase}/events`);
  }

  outboxStatus(): Observable<OutboxStatus> {
    return this.http.get<OutboxStatus>(`${this.catalogBase}/outbox/status`);
  }
}
