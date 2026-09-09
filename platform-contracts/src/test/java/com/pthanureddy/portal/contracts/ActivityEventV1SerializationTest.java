package com.pthanureddy.portal.contracts;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ActivityEventV1SerializationTest {
    private final ObjectMapper objectMapper = JsonMapper.builder().findAndAddModules().build();

    @Test
    void serializesAndDeserializesTheVersionOneWireShape() throws Exception {
        ActivityEventV1 event = new ActivityEventV1(
                "event-1", "APPLICATION_REGISTERED", "app-1", "platform-team",
                Instant.parse("2026-07-19T12:00:00Z"), "{\"slug\":\"analytics\"}"
        );

        String json = objectMapper.writeValueAsString(event);
        JsonNode tree = objectMapper.readTree(json);

        assertEquals(ActivityEventV1.SCHEMA_VERSION, tree.get("schemaVersion").asInt());
        assertEquals("APPLICATION_REGISTERED", tree.get("eventType").asString());
        assertEquals(event, objectMapper.readValue(json, ActivityEventV1.class));
    }

    @Test
    void treatsTheOriginalUnversionedPayloadAsVersionOne() throws Exception {
        String legacyJson = """
                {
                  "eventId": "event-legacy",
                  "eventType": "APPLICATION_REGISTERED",
                  "aggregateId": "app-1",
                  "actor": "platform-team",
                  "occurredAt": "2026-07-19T12:00:00Z",
                  "payload": "{\\\"slug\\\":\\\"analytics\\\"}"
                }
                """;

        ActivityEventV1 event = objectMapper.readValue(legacyJson, ActivityEventV1.class);

        assertNull(event.schemaVersion());
        assertEquals(ActivityEventV1.SCHEMA_VERSION, event.resolvedSchemaVersion());
    }
}
