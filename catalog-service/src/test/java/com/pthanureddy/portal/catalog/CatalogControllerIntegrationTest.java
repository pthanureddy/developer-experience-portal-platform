package com.pthanureddy.portal.catalog;

import com.pthanureddy.portal.catalog.api.CreateApplicationRequest;
import com.pthanureddy.portal.catalog.api.StatusUpdateRequest;
import com.pthanureddy.portal.catalog.domain.ApplicationStatus;
import com.pthanureddy.portal.catalog.domain.PortalApplication;
import com.pthanureddy.portal.catalog.repository.OutboxEventRepository;
import com.pthanureddy.portal.catalog.repository.PortalApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "outbox.dispatch-delay-ms=600000",
        "spring.datasource.url=jdbc:h2:mem:catalog-api;DB_CLOSE_DELAY=-1;MODE=PostgreSQL"
})
@AutoConfigureMockMvc
class CatalogControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PortalApplicationRepository applications;

    @Autowired
    private OutboxEventRepository outbox;

    @BeforeEach
    void resetDatabase() {
        outbox.deleteAll();
        applications.deleteAll();
    }

    @Test
    void createsApplicationAndOutboxEvent() throws Exception {
        CreateApplicationRequest request = request("release-center", "Release Center", "developer:admin");

        mockMvc.perform(post("/api/v1/catalog")
                        .header("X-Actor", "platform-team")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug", is("release-center")))
                .andExpect(jsonPath("$.requiredScope", is("developer:admin")));

        mockMvc.perform(get("/api/v1/outbox/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pending", is(1)))
                .andExpect(jsonPath("$.delivered", is(0)));
    }

    @Test
    void rejectsDuplicateSlug() throws Exception {
        CreateApplicationRequest request = request("release-center", "Release Center", "developer:admin");
        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/v1/catalog").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/catalog").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type", is("urn:problem:duplicate-slug")));
    }

    @Test
    void returnsOnlyApplicationsAllowedByScopes() throws Exception {
        create(request("service-status", "Service Status", ""));
        create(request("analytics", "Analytics", "analytics:read"));
        create(request("developer-console", "Developer Console", "developer:admin"));

        mockMvc.perform(get("/api/v1/navigation").param("scopes", "analytics:read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications", is(2)))
                .andExpect(jsonPath("$.groups[*].applications[*].slug", hasSize(2)));
    }

    @Test
    void filtersCatalogByQueryAndStatus() throws Exception {
        create(request("service-status", "Service Status", ""));
        create(new CreateApplicationRequest("billing", "Billing Workspace", "Invoice workflows",
                "https://portal.example.com/apps/billing", "Finance", "billing:read",
                ApplicationStatus.MAINTENANCE));

        mockMvc.perform(get("/api/v1/catalog")
                        .param("query", "billing")
                        .param("status", "MAINTENANCE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].slug", is("billing")));
    }

    @Test
    void returnsStructuredValidationErrors() throws Exception {
        CreateApplicationRequest invalid = new CreateApplicationRequest("Bad Slug", "", "Description",
                "not-a-url", "", "", null);

        mockMvc.perform(post("/api/v1/catalog")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type", is("urn:problem:validation")))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void updatesStatusWhenExpectedVersionMatches() throws Exception {
        create(request("release-center", "Release Center", "developer:admin"));
        PortalApplication application = applications.findAll().getFirst();

        mockMvc.perform(patch("/api/v1/catalog/{id}/status", application.getId())
                        .header("X-Actor", "platform-team")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new StatusUpdateRequest(ApplicationStatus.DEGRADED, application.getVersion()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DEGRADED")))
                .andExpect(jsonPath("$.version", is((int) application.getVersion() + 1)));

        mockMvc.perform(get("/api/v1/outbox/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pending", is(2)));
    }

    @Test
    void rejectsStatusUpdateWhenExpectedVersionIsStale() throws Exception {
        create(request("release-center", "Release Center", "developer:admin"));
        PortalApplication application = applications.findAll().getFirst();
        long originalVersion = application.getVersion();

        mockMvc.perform(patch("/api/v1/catalog/{id}/status", application.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new StatusUpdateRequest(ApplicationStatus.DEGRADED, originalVersion))))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/catalog/{id}/status", application.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new StatusUpdateRequest(ApplicationStatus.MAINTENANCE, originalVersion))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type", is("urn:problem:stale-application-version")))
                .andExpect(jsonPath("$.expectedVersion", is((int) originalVersion)))
                .andExpect(jsonPath("$.currentVersion", is((int) originalVersion + 1)));

        mockMvc.perform(get("/api/v1/catalog").param("query", "Release Center"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status", is("DEGRADED")));
    }

    @Test
    void returnsNotFoundForUnknownStatusTarget() throws Exception {
        mockMvc.perform(patch("/api/v1/catalog/{id}/status", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new StatusUpdateRequest(ApplicationStatus.DEGRADED, 0L))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type", is("urn:problem:application-not-found")));
    }

    private void create(CreateApplicationRequest request) throws Exception {
        mockMvc.perform(post("/api/v1/catalog")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    private CreateApplicationRequest request(String slug, String name, String scope) {
        return new CreateApplicationRequest(slug, name, "Shared portal capability",
                "https://portal.example.com/apps/" + slug, "Platform Tools", scope,
                ApplicationStatus.AVAILABLE);
    }
}
