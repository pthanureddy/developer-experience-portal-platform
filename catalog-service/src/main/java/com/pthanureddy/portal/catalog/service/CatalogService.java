package com.pthanureddy.portal.catalog.service;

import com.pthanureddy.portal.catalog.api.ApplicationResponse;
import com.pthanureddy.portal.catalog.api.CreateApplicationRequest;
import com.pthanureddy.portal.catalog.api.NavigationResponse;
import com.pthanureddy.portal.catalog.api.OutboxStatusResponse;
import com.pthanureddy.portal.catalog.domain.ApplicationStatus;
import com.pthanureddy.portal.catalog.domain.OutboxEvent;
import com.pthanureddy.portal.catalog.domain.PortalApplication;
import com.pthanureddy.portal.catalog.repository.OutboxEventRepository;
import com.pthanureddy.portal.catalog.repository.PortalApplicationRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class CatalogService {
    private final PortalApplicationRepository applications;
    private final OutboxEventRepository outbox;
    private final ObjectMapper objectMapper;

    public CatalogService(PortalApplicationRepository applications, OutboxEventRepository outbox,
                          ObjectMapper objectMapper) {
        this.applications = applications;
        this.outbox = outbox;
        this.objectMapper = objectMapper;
    }

    public List<ApplicationResponse> list(String query, ApplicationStatus status) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return applications.findAllByOrderByCategoryAscDisplayNameAsc().stream()
                .filter(application -> status == null || application.getStatus() == status)
                .filter(application -> normalizedQuery.isBlank()
                        || application.getDisplayName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                        || application.getDescription().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                        || application.getCategory().toLowerCase(Locale.ROOT).contains(normalizedQuery))
                .map(ApplicationResponse::from)
                .toList();
    }

    public NavigationResponse navigation(String scopes) {
        Set<String> grantedScopes = parseScopes(scopes);
        Map<String, List<ApplicationResponse>> grouped = applications.findAllByOrderByCategoryAscDisplayNameAsc()
                .stream()
                .filter(application -> application.getRequiredScope().isBlank()
                        || grantedScopes.contains(application.getRequiredScope()))
                .map(ApplicationResponse::from)
                .collect(Collectors.groupingBy(ApplicationResponse::category, LinkedHashMap::new, Collectors.toList()));

        List<NavigationResponse.NavigationGroup> groups = grouped.entrySet().stream()
                .map(entry -> new NavigationResponse.NavigationGroup(entry.getKey(), entry.getValue()))
                .toList();
        int total = groups.stream().mapToInt(group -> group.applications().size()).sum();
        return new NavigationResponse(groups, total);
    }

    @Transactional
    public ApplicationResponse create(CreateApplicationRequest request, String actor) {
        if (applications.existsBySlug(request.slug())) {
            throw new DuplicateSlugException(request.slug());
        }
        PortalApplication application = new PortalApplication(
                request.slug(), request.displayName(), request.description(), request.launchUrl(),
                request.category(), request.requiredScope(), request.status()
        );
        try {
            PortalApplication saved = applications.save(application);
            recordEvent("APPLICATION_REGISTERED", saved, actor);
            return ApplicationResponse.from(saved);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateSlugException(request.slug());
        }
    }

    @Transactional
    public ApplicationResponse updateStatus(UUID id, ApplicationStatus status, long expectedVersion, String actor) {
        PortalApplication application = applications.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException(id));
        if (application.getVersion() != expectedVersion) {
            throw new StaleApplicationVersionException(id, expectedVersion, application.getVersion());
        }
        application.changeStatus(status);
        PortalApplication updated = applications.saveAndFlush(application);
        recordEvent("APPLICATION_STATUS_CHANGED", updated, actor);
        return ApplicationResponse.from(updated);
    }

    public OutboxStatusResponse outboxStatus() {
        return new OutboxStatusResponse(outbox.countByDeliveredAtIsNull(), outbox.countByDeliveredAtIsNotNull());
    }

    private Set<String> parseScopes(String scopes) {
        if (scopes == null || scopes.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(scopes.split(","))
                .map(String::trim)
                .filter(scope -> !scope.isBlank())
                .collect(Collectors.toSet());
    }

    private void recordEvent(String eventType, PortalApplication application, String actor) {
        Map<String, Object> payload = Map.of(
                "applicationId", application.getId(),
                "slug", application.getSlug(),
                "displayName", application.getDisplayName(),
                "status", application.getStatus()
        );
        try {
            outbox.save(new OutboxEvent(eventType, application.getId().toString(), normalizeActor(actor),
                    objectMapper.writeValueAsString(payload)));
        } catch (JacksonException exception) {
            throw new IllegalStateException("Could not serialize catalog event", exception);
        }
    }

    private String normalizeActor(String actor) {
        return actor == null || actor.isBlank() ? "portal-admin" : actor.trim();
    }

    public static class DuplicateSlugException extends RuntimeException {
        public DuplicateSlugException(String slug) {
            super("Application slug already exists: " + slug);
        }
    }

    public static class ApplicationNotFoundException extends RuntimeException {
        public ApplicationNotFoundException(UUID id) {
            super("Application not found: " + id);
        }
    }

    public static class StaleApplicationVersionException extends RuntimeException {
        private final long expectedVersion;
        private final long currentVersion;

        public StaleApplicationVersionException(UUID id, long expectedVersion, long currentVersion) {
            super("Application version is stale: " + id);
            this.expectedVersion = expectedVersion;
            this.currentVersion = currentVersion;
        }

        public long getExpectedVersion() {
            return expectedVersion;
        }

        public long getCurrentVersion() {
            return currentVersion;
        }
    }
}
