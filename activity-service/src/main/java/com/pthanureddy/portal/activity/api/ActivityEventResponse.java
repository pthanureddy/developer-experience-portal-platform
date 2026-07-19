package com.pthanureddy.portal.activity.api;

import com.pthanureddy.portal.activity.domain.ActivityEvent;

import java.time.Instant;
import java.util.UUID;

public record ActivityEventResponse(
        UUID id,
        String eventId,
        String eventType,
        String aggregateId,
        String actor,
        Instant occurredAt,
        Instant receivedAt,
        String payload
) {
    public static ActivityEventResponse from(ActivityEvent event) {
        return new ActivityEventResponse(event.getId(), event.getEventId(), event.getEventType(),
                event.getAggregateId(), event.getActor(), event.getOccurredAt(), event.getReceivedAt(),
                event.getPayload());
    }
}
