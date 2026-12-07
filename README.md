# Developer Experience Portal Platform

A Java and Angular reference platform for composing an enterprise application catalog, entitlement-aware navigation, operational status, and traceable platform activity. The project targets the engineering problem behind a shared portal: teams need reusable shell components and stable service contracts, while access rules and cross-service delivery must remain testable and observable.

## What it implements

- Java 21 / Spring Boot catalog service with application registration, search, version-safe status management, and scope-filtered navigation.
- Java 21 / Spring Boot activity service with idempotent event ingestion and a recent-activity API.
- Shared `platform-contracts` Java module with an explicitly versioned activity-event schema and compatibility tests.
- Transactional outbox records written with catalog changes, scheduled HTTP delivery, capped exponential retry, and delivery counters.
- Angular 22.3 portal plus a buildable `portal-ui-kit` library for the catalog grid and application cards.
- Repository-local Stencil 4 component library with a Shadow DOM status badge, current Vitest-based component tests, and a generated standalone Angular wrapper consumed by `portal-ui-kit`.
- PostgreSQL runtime configuration, H2 test profiles, Docker/Compose, Kubernetes manifests, health probes, non-root containers, and GitHub Actions CI.

## Architecture

```text
Browser
  |
  v
Angular portal shell (Nginx)
  | /api                         | /activity-api
  v                              v
Catalog service  ----------->  Activity service
  |  catalog + outbox            | idempotent event log
  +-------------- PostgreSQL ----+
```

Catalog state and an outbox record commit together. The dispatcher retries failed delivery; the activity service stores the external event id under a unique constraint so repeated delivery does not duplicate the feed. See [software requirements and verification](docs/REQUIREMENTS.md), [architecture](docs/ARCHITECTURE.md), [ADR 0001](docs/adr/0001-transactional-outbox.md), and [ADR 0002](docs/adr/0002-shared-contracts-and-ui-library.md).

## Run with Docker Compose

Prerequisite: Docker Desktop or Docker Engine with Compose.

```bash
docker compose up --build
```

Open `http://localhost:8088`. Catalog API health is at `http://localhost:8080/actuator/health`.

To create an activity event, use the registration request in [API examples](docs/api-examples.http), then refresh the portal. Stop with `docker compose down`; add `-v` only when you intentionally want to delete the local database volume.

## Run services without Docker

Java 21 and Node 24.15+ are recommended (Node 22.22.3+ is also supported). H2 is used when no database variables are provided. Build the reactor once so both services can resolve the shared contract module, then start each service in a separate terminal.

```powershell
.\catalog-service\mvnw.cmd --batch-mode -f .\pom.xml install -DskipTests

# terminal A
.\catalog-service\mvnw.cmd -f .\catalog-service\pom.xml spring-boot:run

# terminal B
.\catalog-service\mvnw.cmd -f .\activity-service\pom.xml spring-boot:run

# terminal C
cd .\portal-web
npm ci
npm start
```

The Angular development server runs on `http://localhost:4200`. Configure a local proxy or access the service APIs directly when developing outside Compose.

## Verification

```powershell
.\scripts\verify.ps1
```

Or run checks independently:

```powershell
.\catalog-service\mvnw.cmd --batch-mode -f .\pom.xml clean verify
cd .\portal-web
npm ci
npm audit --audit-level=low
npx playwright install chromium
npm run test:elements
npm run test:angular
npm run build
cd ..; docker compose config --quiet
```

The repository includes backend context/integration/unit tests, Stencil component tests, and Angular service/component tests. Requirements and acceptance criteria are mapped to their implementation and verification in [software requirements and verification](docs/REQUIREMENTS.md). GitHub Actions runs the Stencil and Angular suites separately, builds both frontend libraries and the Angular production bundle, validates Compose, and builds all three containers.

The component suites cover 18 Java, 3 Stencil and 8 Angular cases. Angular tests run in headless Chromium. The browser API suite adds four compatibility examples, four response-validator cases and a live check of five documented responses. See the [workflow history](https://github.com/pthanureddy/developer-experience-portal-platform/actions/workflows/ci.yml) for the results at each revision and the [November 2026 verification](docs/dependency-verification-20261122.md) for earlier bundle and audit measurements.

## API surface

The [OpenAPI 3.1 specification](contracts/openapi/portal-v1.json) describes the four read routes used by the Angular client, including the activity feed's public Nginx path. The CI suite compares proposed changes against the released browser contract and validates live Spring responses through the gateway. The [frontend API guide](docs/browser-api.md) describes versioning, compatibility checks and how to reproduce a failed request.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/catalog` | List and search catalog entries; optional status filter |
| POST | `/api/v1/catalog` | Register a validated application and outbox event |
| PATCH | `/api/v1/catalog/{id}/status` | Change status with optimistic versioning |
| GET | `/api/v1/navigation?scopes=...` | Compose navigation from granted scopes |
| GET | `/api/v1/outbox/status` | Inspect pending and delivered events |
| POST | activity `/api/v1/events` | Idempotently ingest a platform event |
| GET | activity `/api/v1/events` | Read the 100 most recent events |

## Design trade-offs and limitations

- Scope values are explicit inputs for testability; real authentication and verified claims are outside scope.
- Local Compose shares one PostgreSQL instance, while each service owns its tables. Production isolation can use separate databases.
- The dispatcher is safe for this single-instance catalog setup. Multiple replicas need locked claiming, leader election, or a broker/CDC relay; consumer idempotency already handles repeated delivery.
- Kubernetes manifests require real image names, a managed database, sealed/external secrets, TLS, and an ingress controller before deployment.
- `portal-ui-kit` and `@portal/elements` are buildable in-repository libraries consumed by this portal; neither is published to npm and no external-team adoption is claimed. Angular-library theming uses `--line`, `--muted`, and `--ink`; the Stencil badge exposes `--px-status-available`, `--px-status-degraded`, `--px-status-maintenance`, and `--px-status-unknown`, all with fallbacks.
- No production scale, cloud deployment, availability, or business-impact claim is made.

## AI-assisted engineering

AI assistance supported implementation and test generation, followed by compilation, automated checks, and manual architecture review. The verification policy is documented in [AI-assisted development](docs/AI_ASSISTED_DEVELOPMENT.md); no productivity metric is claimed.
