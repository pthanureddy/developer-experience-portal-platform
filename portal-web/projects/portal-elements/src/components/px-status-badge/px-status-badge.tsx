import { Component, h, Prop } from '@stencil/core';

export type ApplicationStatus = 'AVAILABLE' | 'DEGRADED' | 'MAINTENANCE';

type StatusPresentation = {
  label: string;
  tone: 'available' | 'degraded' | 'maintenance' | 'unknown';
};

const STATUS_PRESENTATION: Record<ApplicationStatus, StatusPresentation> = {
  AVAILABLE: { label: 'Available', tone: 'available' },
  DEGRADED: { label: 'Degraded', tone: 'degraded' },
  MAINTENANCE: { label: 'Maintenance', tone: 'maintenance' }
};

@Component({
  tag: 'px-status-badge',
  styleUrl: 'px-status-badge.css',
  shadow: true
})
export class PxStatusBadge {
  /** Operational state shown by the badge. */
  @Prop({ reflect: true }) status!: ApplicationStatus;

  private get presentation(): StatusPresentation {
    const normalizedStatus = (this.status as string | undefined)?.trim().toUpperCase() as ApplicationStatus | undefined;
    return normalizedStatus && STATUS_PRESENTATION[normalizedStatus]
      ? STATUS_PRESENTATION[normalizedStatus]
      : { label: 'Unknown', tone: 'unknown' };
  }

  render() {
    const { label, tone } = this.presentation;

    return (
      <span class={`badge badge--${tone}`}>
        <span class="badge__indicator" aria-hidden="true"></span>
        <span class="visually-hidden">Application status: </span>
        <span>{label}</span>
      </span>
    );
  }
}
