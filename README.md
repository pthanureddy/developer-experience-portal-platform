# Developer Experience Portal Platform

A Java and Angular reference platform for composing an enterprise application catalog, entitlement-aware navigation, operational status, and traceable platform activity. The project targets the engineering problem behind a shared portal: teams need reusable shell components and stable service contracts, while access rules and cross-service delivery must remain testable and observable.

## What it implements

- Java 17 / Spring Boot catalog service with application registration, search, status management, and scope-filtered navigation.
- Java 17 / Spring Boot activity service with idempotent event ingestion and a recent-activity API.
- Transactional outbox records written with catalog changes, scheduled HTTP delivery, capped exponential retry, and delivery counters.
- Angular 22 standalone components for the portal shell, application cards, status badges, scope selection, and activity feed.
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

Catalog state and an outbox record commit together. The dispatcher retries failed delivery; the activity service stores the external event id under a unique constraint so repeated delivery does not duplicate the feed. See [software requirements and verification](docs/REQUIREMENTS.md), [architecture](docs/ARCHITECTURE.md), and [ADR 0001](docs/adr/0001-transactional-outbox.md).

## Run with Docker Compose

Prerequisite: Docker Desktop or Docker Engine with Compose.

```bash
docker compose up --build
```

Open `http://localhost:8088`. Catalog API health is at `http://localhost:8080/actuator/health`.

To create an activity event, use the registration request in [API examples](docs/api-examples.http), then refresh the portal. Stop with `docker compose down`; add `-v` only when you intentionally want to delete the local database volume.

## Run services without Docker

Java 17 and Node 24.15+ are required. H2 is used when no database variables are provided.

```powershell
cd activity-service
.\mvnw.cmd spring-boot:run

cd ..\catalog-service
.\mvnw.cmd spring-boot:run

cd ..\portal-web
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
cd catalog-service; .\mvnw.cmd --batch-mode verify
cd ..\activity-service; .\mvnw.cmd --batch-mode verify
cd ..\portal-web; npm test -- --watch=false --browsers=ChromeHeadless; npm run build
cd ..; docker compose config --quiet
```

The repository includes backend context/integration/unit tests and Angular service/component tests. Requirements and acceptance criteria are mapped to their implementation and verification in [software requirements and verification](docs/REQUIREMENTS.md). GitHub Actions repeats both test suites, builds the Angular production bundle, validates Compose, and builds all three containers.

Current measured verification: 21 automated tests (9 catalog service, 4 activity service, 8 Angular), all passing. The Angular production bundle is 301.76 kB raw / 82.80 kB estimated transfer, and the production dependency audit reports zero vulnerabilities. One low-severity advisory remains in the development-only Vite/esbuild chain and is not part of the production dependency tree.

## API surface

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
- No production scale, cloud deployment, availability, or business-impact claim is made.

## AI-assisted engineering

AI assistance supported implementation and test generation, followed by compilation, automated checks, and manual architecture review. The verification policy is documented in [AI-assisted development](docs/AI_ASSISTED_DEVELOPMENT.md); no productivity metric is claimed.
