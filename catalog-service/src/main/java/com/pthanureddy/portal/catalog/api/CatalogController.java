package com.pthanureddy.portal.catalog.api;

import com.pthanureddy.portal.catalog.domain.ApplicationStatus;
import com.pthanureddy.portal.catalog.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class CatalogController {
    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/catalog")
    public List<ApplicationResponse> catalog(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) ApplicationStatus status) {
        return catalogService.list(query, status);
    }

    @PostMapping("/catalog")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse create(
            @Valid @RequestBody CreateApplicationRequest request,
            @RequestHeader(value = "X-Actor", required = false) String actor) {
        return catalogService.create(request, actor);
    }

    @PatchMapping("/catalog/{id}/status")
    public ApplicationResponse updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request,
            @RequestHeader(value = "X-Actor", required = false) String actor) {
        return catalogService.updateStatus(id, request.status(), request.expectedVersion(), actor);
    }

    @GetMapping("/navigation")
    public NavigationResponse navigation(@RequestParam(required = false) String scopes) {
        return catalogService.navigation(scopes);
    }

    @GetMapping("/outbox/status")
    public OutboxStatusResponse outboxStatus() {
        return catalogService.outboxStatus();
    }
}
