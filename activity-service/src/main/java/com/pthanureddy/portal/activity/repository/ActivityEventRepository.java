package com.pthanureddy.portal.activity.repository;

import com.pthanureddy.portal.activity.domain.ActivityEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ActivityEventRepository extends JpaRepository<ActivityEvent, UUID> {
    Optional<ActivityEvent> findByEventId(String eventId);

    List<ActivityEvent> findTop100ByOrderByOccurredAtDesc();
}
