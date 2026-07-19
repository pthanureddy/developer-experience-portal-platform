export type ApplicationStatus = 'AVAILABLE' | 'DEGRADED' | 'MAINTENANCE';

export interface PortalApplication {
  id: string;
  slug: string;
  displayName: string;
  description: string;
  launchUrl: string;
  category: string;
  requiredScope: string;
  status: ApplicationStatus;
  version: number;
}

export interface NavigationGroup {
  category: string;
  applications: PortalApplication[];
}

export interface NavigationResponse {
  groups: NavigationGroup[];
  totalApplications: number;
}

export interface ActivityEvent {
  id: string;
  eventId: string;
  eventType: string;
  aggregateId: string;
  actor: string;
  occurredAt: string;
  receivedAt: string;
  payload: string;
}

export interface OutboxStatus {
  pending: number;
  delivered: number;
}
