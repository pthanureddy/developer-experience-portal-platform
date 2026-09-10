# Architecture

## Responsibility split

The project treats the portal as a platform boundary rather than a page-level application.

| Component | Responsibility | Does not own |
|---|---|---|
| Angular portal shell | Page composition, search, scope simulation, API orchestration and activity-feed rendering | Entitlement decisions or event delivery |
| `portal-ui-kit` | Typed catalog grid, application cards, and the generated standalone Angular proxy for Stencil elements | Page orchestration or web-component implementation |
| `@portal/elements` | Framework-neutral Stencil components; currently the accessible Shadow DOM `px-status-badge` | Angular page composition or an externally published package |
| Catalog service | Application registration, catalog filtering, entitlement-aware navigation, status changes, outbox writes | Activity-feed persistence |
| Activity service | Idempotent event ingestion and ordered activity feed | Catalog state or access rules |
| `platform-contracts` | Versioned activity-event payload shared by both Java services | Transport, persistence or business workflows |
| PostgreSQL | Local durable storage; each service owns its tables | Cross-service joins |

## Frontend component boundary

```text
Angular portal shell
  -> portal-ui-kit catalog grid
     -> generated standalone Angular proxy
        -> <px-status-badge> custom element
           -> accessible Shadow DOM markup and styles
```

Stencil's custom-elements output is the implementation consumed at runtime. Its Angular output target generates the proxy into `portal-ui-kit`, preserving Angular input binding and strict template checking without requiring `CUSTOM_ELEMENTS_SCHEMA`. The status text remains visible and includes a screen-reader-only context prefix, so color is not the only status signal. Frontend commands build Stencil before the Angular library and application; generated proxy code is not edited by hand.

## Request and event flow

1. The browser requests navigation with a comma-separated set of scopes.
2. The catalog service filters applications server-side and groups allowed applications by category.
3. An administrative catalog change updates domain state and inserts an outbox record in the same database transaction.
4. The scheduled dispatcher maps due outbox records to the shared schema-version-1 event contract and posts them to the activity service.
5. Failed delivery increments the attempt counter and applies exponential backoff capped at 60 seconds.
6. The activity service stores `eventId` under a unique constraint. Repeated delivery returns `duplicate` without inserting a second row.

This is at-least-once delivery with idempotent consumption. It avoids losing an activity event after a catalog transaction commits, but it does not promise exactly-once delivery.

## Scaling path

- Catalog GET endpoints are stateless and can scale horizontally behind a load balancer.
- The dispatcher currently runs in each catalog instance. A production deployment would use row locking, leader election, or a broker/CDC outbox relay to prevent redundant sends. The consumer remains safe because ingestion is idempotent.
- Activity reads are capped at the most recent 100 events. Cursor pagination would be added before large datasets.
- Local Compose uses one PostgreSQL instance for cost and setup simplicity; the services still own separate tables and never query each other's data. Independent databases are the preferred production boundary.
- Authentication is intentionally outside this repository. The `scopes` query parameter makes entitlement behavior testable, but a production system must derive scopes from verified identity claims.

## Failure handling

- Bean validation rejects malformed URLs, slugs, missing fields, and oversized payloads with RFC 9457-style problem details.
- Slug uniqueness and event idempotency are protected by both application checks and database constraints.
- Status changes require an expected entity version. Known stale values and database-detected update races return HTTP 409 instead of silently overwriting newer state.
- Spring Boot readiness endpoints back container health checks.
- The Angular shell shows a service-unavailable message rather than presenting an empty catalog as valid data.

## Cloud deployment boundary

The containers and Kubernetes manifests are cloud-neutral. They demonstrate configuration through environment variables, health probes, non-root runtime users, stateless service processes, and external database credentials. This repository does not claim an AWS or Azure production deployment.
