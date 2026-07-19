package com.pthanureddy.portal.catalog.api;

import com.pthanureddy.portal.catalog.domain.ApplicationStatus;
import com.pthanureddy.portal.catalog.domain.PortalApplication;

import java.util.UUID;

public record ApplicationResponse(
        UUID id,
        String slug,
        String displayName,
        String description,
        String launchUrl,
        String category,
        String requiredScope,
        ApplicationStatus status,
        long version
) {
    public static ApplicationResponse from(PortalApplication application) {
        return new ApplicationResponse(
                application.getId(),
                application.getSlug(),
                application.getDisplayName(),
                application.getDescription(),
                application.getLaunchUrl(),
                application.getCategory(),
                application.getRequiredScope(),
                application.getStatus(),
                application.getVersion()
        );
    }
}
