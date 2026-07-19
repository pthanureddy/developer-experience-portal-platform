package com.pthanureddy.portal.catalog.api;

import java.util.List;

public record NavigationResponse(List<NavigationGroup> groups, int totalApplications) {
    public record NavigationGroup(String category, List<ApplicationResponse> applications) {
    }
}
