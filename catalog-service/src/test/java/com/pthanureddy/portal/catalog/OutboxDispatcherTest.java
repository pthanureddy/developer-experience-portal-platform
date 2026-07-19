package com.pthanureddy.portal.catalog;

import com.pthanureddy.portal.catalog.domain.OutboxEvent;
import com.pthanureddy.portal.catalog.repository.OutboxEventRepository;
import com.pthanureddy.portal.catalog.service.ActivityClient;
import com.pthanureddy.portal.catalog.service.OutboxDispatcher;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxDispatcherTest {
    @Test
    void marksSuccessfulDelivery() {
        OutboxEventRepository repository = mock(OutboxEventRepository.class);
        ActivityClient client = mock(ActivityClient.class);
        OutboxEvent event = event();
        when(repository.findTop20ByDeliveredAtIsNullAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(any(Instant.class)))
                .thenReturn(List.of(event));

        new OutboxDispatcher(repository, client).dispatch();

        verify(client).send(event);
        verify(repository).save(event);
        assertNotNull(event.getDeliveredAt());
    }

    @Test
    void schedulesRetryAfterFailedDelivery() {
        OutboxEventRepository repository = mock(OutboxEventRepository.class);
        ActivityClient client = mock(ActivityClient.class);
        OutboxEvent event = event();
        when(repository.findTop20ByDeliveredAtIsNullAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(any(Instant.class)))
                .thenReturn(List.of(event));
        doThrow(new RuntimeException("activity unavailable")).when(client).send(event);

        new OutboxDispatcher(repository, client).dispatch();

        verify(repository).save(event);
        assertEquals(1, event.getAttempts());
        assertNull(event.getDeliveredAt());
    }

    private OutboxEvent event() {
        return new OutboxEvent("APPLICATION_REGISTERED", "app-1", "test", "{}");
    }
}
