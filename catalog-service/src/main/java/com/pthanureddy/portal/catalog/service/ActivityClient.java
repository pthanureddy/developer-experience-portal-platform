package com.pthanureddy.portal.catalog.service;

import com.pthanureddy.portal.contracts.ActivityEventV1;
import com.pthanureddy.portal.catalog.domain.OutboxEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ActivityClient {
    private final RestClient client;

    public ActivityClient(@Value("${activity.base-url}") String activityBaseUrl) {
        this.client = RestClient.builder().baseUrl(activityBaseUrl).build();
    }

    public void send(OutboxEvent event) {
        client.post()
                .uri("/api/v1/events")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ActivityEventV1(
                        event.getId().toString(), event.getEventType(), event.getAggregateId(), event.getActor(),
                        event.getCreatedAt(), event.getPayload()))
                .retrieve()
                .toBodilessEntity();
    }
}
