package com.pthanureddy.portal.catalog.api;

import com.pthanureddy.portal.catalog.domain.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull ApplicationStatus status) {
}
