# ADR 0002: Shared Contracts and Buildable UI Libraries

## Status

Accepted.

## Context

The catalog and activity services previously duplicated the activity-event payload shape, and portal components lived only inside the application. That made contract drift possible and obscured which frontend elements were intended for Angular reuse or framework-neutral reuse.

## Decision

- Build the Java services as a Java 21 Maven reactor with a `platform-contracts` module.
- Represent activity delivery with `ActivityEventV1`, including an explicit schema version. Accept the original six-field JSON shape as schema version 1 and reject unsupported versions.
- Build the Angular catalog grid and application cards in `portal-ui-kit`.
- Build the framework-neutral `px-status-badge` in the `@portal/elements` Stencil library with Shadow DOM, explicit status text, and component tests.
- Generate a standalone Angular proxy from Stencil into `portal-ui-kit`; build Stencil before the Angular library and application so Angular consumers keep normal typed imports and bindings.
- Keep both libraries repository-local. Their documented custom-property theming contracts provide safe fallbacks.

## Consequences

Both Java services compile against one event definition and compatibility behavior is executable in tests. The portal proves both frontend boundaries by consuming the built Angular library and the generated wrapper around Stencil's custom-element output. The build sequence and generated-code boundary are more complex. Neither library is published to npm; each has one in-repository consumer and does not demonstrate external adoption.
