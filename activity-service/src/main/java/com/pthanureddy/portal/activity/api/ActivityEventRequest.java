package com.pthanureddy.portal.activity.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record ActivityEventRequest(
        @NotBlank @Size(max = 80) String eventId,
        @NotBlank @Size(max = 80) String eventType,
        @NotBlank @Size(max = 80) String aggregateId,
        @NotBlank @Size(max = 80) String actor,
        @NotNull Instant occurredAt,
        @NotBlank @Size(max = 2000) String payload
) {
}
