package com.pthanureddy.portal.catalog.repository;

import com.pthanureddy.portal.catalog.domain.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {
    List<OutboxEvent> findTop20ByDeliveredAtIsNullAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(Instant now);

    long countByDeliveredAtIsNull();

    long countByDeliveredAtIsNotNull();
}
