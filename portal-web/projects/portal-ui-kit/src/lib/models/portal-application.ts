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
