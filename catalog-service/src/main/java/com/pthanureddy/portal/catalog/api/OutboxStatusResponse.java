package com.pthanureddy.portal.catalog.api;

public record OutboxStatusResponse(long pending, long delivered) {
}
