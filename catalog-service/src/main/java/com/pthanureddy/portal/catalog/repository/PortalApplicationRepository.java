package com.pthanureddy.portal.catalog.repository;

import com.pthanureddy.portal.catalog.domain.PortalApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PortalApplicationRepository extends JpaRepository<PortalApplication, UUID> {
    boolean existsBySlug(String slug);

    List<PortalApplication> findAllByOrderByCategoryAscDisplayNameAsc();
}
