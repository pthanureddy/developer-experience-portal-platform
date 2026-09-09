# ADR 0002: Shared Contracts and a Buildable UI Library

## Status

Accepted.

## Context

The catalog and activity services previously duplicated the activity-event payload shape, and portal components lived only inside the application. That made contract drift possible and obscured which frontend elements were intended for reuse.

## Decision

- Build the Java services as a Java 21 Maven reactor with a `platform-contracts` module.
- Represent activity delivery with `ActivityEventV1`, including an explicit schema version. Accept the original six-field JSON shape as schema version 1 and reject unsupported versions.
- Build catalog-grid and status-badge components in `portal-ui-kit` and expose them through one public API. Build the library before testing, serving, or building the portal application.
- Keep the library repository-local. Its host theming contract uses `--line`, `--muted`, and `--ink` custom properties with safe fallbacks.

## Consequences

Both Java services compile against one event definition and compatibility behavior is executable in tests. The portal proves the library package boundary by consuming its built output. The reactor and frontend build sequence are slightly more complex. The library is not published to npm, has one in-repository consumer, and does not demonstrate external adoption.
