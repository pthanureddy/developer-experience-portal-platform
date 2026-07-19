package com.pthanureddy.portal.catalog.api;

import com.pthanureddy.portal.catalog.domain.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateApplicationRequest(
        @NotBlank @Size(max = 80) @Pattern(regexp = "[a-z0-9-]+") String slug,
        @NotBlank @Size(max = 120) String displayName,
        @NotBlank @Size(max = 500) String description,
        @NotBlank @Size(max = 300) @Pattern(regexp = "https?://.+") String launchUrl,
        @NotBlank @Size(max = 80) String category,
        @Size(max = 120) String requiredScope,
        @NotNull ApplicationStatus status
) {
}
