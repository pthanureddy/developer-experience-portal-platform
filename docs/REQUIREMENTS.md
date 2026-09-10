# Software Requirements And Verification

## Product context

Platform teams need one portal where users can discover internal applications, see operational status, and receive navigation appropriate to their access scope. Platform administrators need catalog changes to create a traceable activity record even when the activity service is temporarily unavailable.

The requirements below define the implemented repository boundary. Authentication, verified identity claims, organization-specific authorization policy, and production operations remain outside that boundary.

## Functional requirements

| ID | Requirement | Acceptance criteria | Implementation | Verification |
| --- | --- | --- | --- | --- |
| FR-001 | Search and filter the application catalog | A user can list applications and narrow results by query or status without modifying catalog data. | Catalog query endpoints, the `portal-ui-kit` catalog grid, and the Stencil status badge | `CatalogControllerIntegrationTest`, `CatalogGridComponent`, and `px-status-badge` tests |
| FR-002 | Register a catalog application | A valid request creates one application; malformed URLs, slugs, missing fields, and oversized values return validation details. | Catalog controller, bean validation, service and exception handler | `CatalogControllerIntegrationTest` |
| FR-003 | Change application status safely | A status update requires the expected version and rejects a stale update instead of overwriting newer state. | Status endpoint, optimistic version field and service rules | `CatalogControllerIntegrationTest` |
| FR-004 | Compose navigation from granted scopes | Navigation includes only applications whose required scope is present in the request. | Navigation endpoint and scope selector | Backend integration tests and `ScopeSelectorComponent` tests |
| FR-005 | Record catalog changes for reliable delivery | An accepted catalog change stores its outbox record in the same transaction as domain state. | Catalog service and outbox entity/repository | Catalog integration tests |
| FR-006 | Retry failed activity delivery | A failed delivery remains pending, increments its attempt count, and receives a capped retry delay. | `OutboxDispatcher` | `OutboxDispatcherTest` |
| FR-007 | Ingest activity idempotently | Repeating the same external event ID does not create a duplicate activity entry. | Activity service and unique event-ID constraint | `ActivityControllerIntegrationTest` |
| FR-008 | Show recent platform activity | The portal can request and render the most recent activity events in descending time order. | Activity API and Angular activity feed | Activity integration tests and Angular component tests |
| FR-009 | Report service failure honestly | When a portal API call fails, the UI shows an unavailable state instead of presenting an empty result as valid data. | Angular API service and shell error state | `PortalApiService` and `AppComponent` tests |

## Quality requirements

| ID | Requirement | Acceptance criteria | Verification |
| --- | --- | --- | --- |
| QR-001 | Strictly typed frontend | Angular production code and both reusable UI libraries compile from typed API, domain, component-property, and generated-wrapper contracts. | TypeScript configurations, library/application test compilation and production builds |
| QR-002 | Documented service contracts | Public endpoints, the versioned Java event contract, Angular/Stencil library boundaries, failure behavior and trade-offs are reviewable in the repository. | README, architecture documents, ADRs and API examples |
| QR-003 | Automated regression coverage | Shared contracts, catalog, activity, Stencil, and Angular behavior run in repeatable automated checks. | 29-test inventory and GitHub Actions CI |
| QR-004 | Deployable artifacts | Each service and the portal build as a container; Compose configuration is syntactically valid. | CI container-build job and `docker compose config --quiet` |
| QR-005 | Observable readiness | Backend services expose health/readiness endpoints used by local container health checks. | Spring Boot Actuator configuration and Compose health checks |
| QR-006 | Reviewable AI assistance | AI-assisted changes are accepted only after responsibility mapping, code review, compilation, tests and CI. | `AI_ASSISTED_DEVELOPMENT.md` and CI workflow |
| QR-007 | Accessible reusable status UI | Operational state is exposed as text, not color alone; the component isolates styles with Shadow DOM and integrates through generated Angular bindings. | `px-status-badge` component tests and the Angular catalog-grid integration test |

## Change process

1. Clarify the user or platform problem and identify the affected requirement IDs.
2. Update acceptance criteria before implementation when behavior changes.
3. Implement within the owning component or service boundary.
4. Add or update automated checks linked to the requirement.
5. Run backend tests, Stencil tests, Angular tests, the production build and Compose validation.
6. Update architecture or an ADR when the change alters data ownership, delivery guarantees or deployment assumptions.

## Traceability limits

The matrix records implemented software behavior, not customer approval. A real engagement would review priorities, terminology, accessibility, security, data retention, service levels and operational acceptance with the customer before release.
