package com.pthanureddy.portal.catalog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.UUID;

@Entity
@Table(name = "portal_applications")
public class PortalApplication {
    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(nullable = false, length = 120)
    private String displayName;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, length = 300)
    private String launchUrl;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false, length = 120)
    private String requiredScope;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApplicationStatus status;

    @Version
    private long version;

    protected PortalApplication() {
    }

    public PortalApplication(String slug, String displayName, String description, String launchUrl,
                             String category, String requiredScope, ApplicationStatus status) {
        this.id = UUID.randomUUID();
        this.slug = slug;
        this.displayName = displayName;
        this.description = description;
        this.launchUrl = launchUrl;
        this.category = category;
        this.requiredScope = requiredScope == null ? "" : requiredScope;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public String getLaunchUrl() {
        return launchUrl;
    }

    public String getCategory() {
        return category;
    }

    public String getRequiredScope() {
        return requiredScope;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public long getVersion() {
        return version;
    }

    public void changeStatus(ApplicationStatus newStatus) {
        this.status = newStatus;
    }
}
