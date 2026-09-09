package com.pthanureddy.portal.activity;

import com.pthanureddy.portal.activity.repository.ActivityEventRepository;
import com.pthanureddy.portal.contracts.ActivityEventV1;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:activity-api;DB_CLOSE_DELAY=-1;MODE=PostgreSQL")
@AutoConfigureMockMvc
class ActivityControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ActivityEventRepository events;

    @BeforeEach
    void resetDatabase() {
        events.deleteAll();
    }

    @Test
    void createsEventAndReturnsItInFeed() throws Exception {
        ActivityEventV1 request = request("event-1");

        mockMvc.perform(post("/api/v1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.result", is("created")))
                .andExpect(jsonPath("$.event.eventType", is("APPLICATION_REGISTERED")));

        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].actor", is("platform-team")));
    }

    @Test
    void treatsRepeatedEventIdAsIdempotentDuplicate() throws Exception {
        String body = objectMapper.writeValueAsString(request("event-1"));

        mockMvc.perform(post("/api/v1/events").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/events").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result", is("duplicate")));

        mockMvc.perform(get("/api/v1/events/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count", is(1)));
    }

    @Test
    void rejectsInvalidEvent() throws Exception {
        ActivityEventV1 invalid = new ActivityEventV1("", "", "", "", null, "");

        mockMvc.perform(post("/api/v1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type", is("urn:problem:validation")))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void rejectsUnsupportedSchemaVersion() throws Exception {
        ActivityEventV1 unsupported = new ActivityEventV1(
                "event-2", "APPLICATION_REGISTERED", "app-1", "platform-team",
                Instant.parse("2026-07-19T12:00:00Z"), "{\"slug\":\"analytics\"}", 2
        );

        mockMvc.perform(post("/api/v1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(unsupported)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type", is("urn:problem:validation")))
                .andExpect(jsonPath("$.errors").isArray());
    }

    private ActivityEventV1 request(String eventId) {
        return new ActivityEventV1(eventId, "APPLICATION_REGISTERED", "app-1", "platform-team",
                Instant.parse("2026-07-19T12:00:00Z"), "{\"slug\":\"analytics\"}");
    }
}
