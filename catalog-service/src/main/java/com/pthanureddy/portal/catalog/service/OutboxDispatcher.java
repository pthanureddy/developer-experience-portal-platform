package com.pthanureddy.portal.catalog.service;

import com.pthanureddy.portal.catalog.domain.OutboxEvent;
import com.pthanureddy.portal.catalog.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class OutboxDispatcher {
    private static final Logger log = LoggerFactory.getLogger(OutboxDispatcher.class);
    private final OutboxEventRepository events;
    private final ActivityClient activityClient;

    public OutboxDispatcher(OutboxEventRepository events, ActivityClient activityClient) {
        this.events = events;
        this.activityClient = activityClient;
    }

    @Scheduled(fixedDelayString = "${outbox.dispatch-delay-ms}")
    public void dispatch() {
        events.findTop20ByDeliveredAtIsNullAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(Instant.now())
                .forEach(this::deliver);
    }

    private void deliver(OutboxEvent event) {
        try {
            activityClient.send(event);
            event.delivered(Instant.now());
            events.save(event);
        } catch (RuntimeException exception) {
            long backoffSeconds = Math.min(60, 1L << Math.min(event.getAttempts(), 6));
            event.failed(Instant.now().plus(Duration.ofSeconds(backoffSeconds)));
            events.save(event);
            log.warn("Activity delivery failed for event {}; next attempt in {} seconds", event.getId(),
                    backoffSeconds);
        }
    }
}
