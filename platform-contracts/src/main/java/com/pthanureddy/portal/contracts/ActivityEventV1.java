package com.pthanureddy.portal.contracts;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * Version 1 of the activity event exchanged between portal services.
 *
 * <p>The schema version is optional on input so clients using the original six-field payload remain
 * compatible. Producers created from this type always include version 1 through the convenience
 * constructor. A new wire shape must use a new contract type rather than changing this record.</p>
 */
public record ActivityEventV1(
        @NotBlank @Size(max = 80) String eventId,
        @NotBlank @Size(max = 80) String eventType,
        @NotBlank @Size(max = 80) String aggregateId,
        @NotBlank @Size(max = 80) String actor,
        @NotNull Instant occurredAt,
        @NotBlank @Size(max = 2000) String payload,
        @Min(SCHEMA_VERSION) @Max(SCHEMA_VERSION) Integer schemaVersion
) {
    public static final int SCHEMA_VERSION = 1;

    public ActivityEventV1(String eventId, String eventType, String aggregateId, String actor,
                           Instant occurredAt, String payload) {
        this(eventId, eventType, aggregateId, actor, occurredAt, payload, SCHEMA_VERSION);
    }

    public int resolvedSchemaVersion() {
        return schemaVersion == null ? SCHEMA_VERSION : schemaVersion;
    }
}
