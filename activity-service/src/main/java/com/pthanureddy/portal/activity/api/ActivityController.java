package com.pthanureddy.portal.activity.api;

import com.pthanureddy.portal.activity.service.ActivityService;
import com.pthanureddy.portal.contracts.ActivityEventV1;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/events")
public class ActivityController {
    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PostMapping
    public ResponseEntity<IngestResponse> ingest(@Valid @RequestBody ActivityEventV1 request) {
        IngestResponse response = activityService.ingest(request);
        HttpStatus status = response.result().equals("created") ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(response);
    }

    @GetMapping
    public List<ActivityEventResponse> latest() {
        return activityService.latest();
    }

    @GetMapping("/count")
    public Map<String, Long> count() {
        return Map.of("count", activityService.count());
    }
}
