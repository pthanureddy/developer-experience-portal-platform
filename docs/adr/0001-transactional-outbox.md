# ADR 0001: Transactional outbox for platform activity

Status: Accepted

## Context

A catalog write and a direct HTTP call to the activity service cannot share one database transaction. Calling the activity service before commit can publish an event for a catalog change that later rolls back. Calling it after commit can lose the event when the activity service is unavailable.

## Decision

Write the catalog state and an `outbox_events` row in the same local transaction. A scheduled dispatcher sends pending events to the activity service. Failed attempts receive exponential backoff. The activity service uses a unique external `eventId` and returns a successful duplicate result for repeated delivery.

## Consequences

- Catalog writes do not depend on activity-service availability.
- Delivery is observable through pending/delivered counters.
- Consumers must be idempotent because delivery is at least once.
- The simple dispatcher is suitable for this repository; a production multi-instance system would need locked claiming, leader election, or a broker/CDC relay.
