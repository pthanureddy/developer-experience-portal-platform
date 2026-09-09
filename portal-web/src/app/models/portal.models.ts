import type { PortalApplication } from 'portal-ui-kit';

export type { ApplicationStatus, PortalApplication } from 'portal-ui-kit';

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
