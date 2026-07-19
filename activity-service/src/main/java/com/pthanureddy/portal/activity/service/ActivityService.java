package com.pthanureddy.portal.activity.service;

import com.pthanureddy.portal.activity.api.ActivityEventRequest;
import com.pthanureddy.portal.activity.api.ActivityEventResponse;
import com.pthanureddy.portal.activity.api.IngestResponse;
import com.pthanureddy.portal.activity.domain.ActivityEvent;
import com.pthanureddy.portal.activity.repository.ActivityEventRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivityService {
    private final ActivityEventRepository events;

    public ActivityService(ActivityEventRepository events) {
        this.events = events;
    }

    @Transactional
    public IngestResponse ingest(ActivityEventRequest request) {
        return events.findByEventId(request.eventId())
                .map(event -> new IngestResponse("duplicate", ActivityEventResponse.from(event)))
                .orElseGet(() -> save(request));
    }

    public List<ActivityEventResponse> latest() {
        return events.findTop100ByOrderByOccurredAtDesc().stream()
                .map(ActivityEventResponse::from)
                .toList();
    }

    public long count() {
        return events.count();
    }

    private IngestResponse save(ActivityEventRequest request) {
        ActivityEvent event = new ActivityEvent(request.eventId(), request.eventType(), request.aggregateId(),
                request.actor(), request.occurredAt(), request.payload());
        try {
            return new IngestResponse("created", ActivityEventResponse.from(events.save(event)));
        } catch (DataIntegrityViolationException exception) {
            ActivityEvent existing = events.findByEventId(request.eventId()).orElseThrow(() -> exception);
            return new IngestResponse("duplicate", ActivityEventResponse.from(existing));
        }
    }
}
