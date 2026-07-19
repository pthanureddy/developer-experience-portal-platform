package com.pthanureddy.portal.catalog.config;

import com.pthanureddy.portal.catalog.domain.ApplicationStatus;
import com.pthanureddy.portal.catalog.domain.PortalApplication;
import com.pthanureddy.portal.catalog.repository.PortalApplicationRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CatalogDataSeeder implements ApplicationRunner {
    private final PortalApplicationRepository applications;

    public CatalogDataSeeder(PortalApplicationRepository applications) {
        this.applications = applications;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (applications.count() > 0) {
            return;
        }
        applications.saveAll(List.of(
                application("analytics", "Analytics Workspace", "Operational dashboards and governed reports.",
                        "Data", "analytics:read", ApplicationStatus.AVAILABLE),
                application("ai-assistant", "AI Assistant", "Traceable assistance for supported business workflows.",
                        "AI and Automation", "ai:use", ApplicationStatus.AVAILABLE),
                application("content-hub", "Content Hub", "Search and manage shared enterprise content.",
                        "Collaboration", "content:read", ApplicationStatus.DEGRADED),
                application("developer-console", "Developer Console", "Inspect APIs, subscriptions, and integration keys.",
                        "Platform Tools", "developer:admin", ApplicationStatus.AVAILABLE),
                application("service-status", "Service Status", "Review platform availability and planned maintenance.",
                        "Platform Tools", "", ApplicationStatus.AVAILABLE),
                application("workflow-center", "Workflow Center", "Track and action assigned business processes.",
                        "Collaboration", "workflow:read", ApplicationStatus.MAINTENANCE)
        ));
    }

    private PortalApplication application(String slug, String name, String description, String category,
                                          String scope, ApplicationStatus status) {
        return new PortalApplication(slug, name, description, "https://portal.example.com/apps/" + slug,
                category, scope, status);
    }
}
