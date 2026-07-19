import { Component, input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivityEvent } from '../../models/portal.models';

@Component({
  selector: 'app-activity-feed',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './activity-feed.component.html',
  styleUrl: './activity-feed.component.scss'
})
export class ActivityFeedComponent {
  readonly events = input.required<ActivityEvent[]>();

  label(eventType: string): string {
    return eventType.toLowerCase().replaceAll('_', ' ');
  }
}
