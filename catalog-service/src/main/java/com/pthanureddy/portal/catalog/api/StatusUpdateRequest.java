package com.pthanureddy.portal.catalog.api;

import com.pthanureddy.portal.catalog.domain.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record StatusUpdateRequest(
        @NotNull ApplicationStatus status,
        @NotNull @PositiveOrZero Long expectedVersion
) {
}
