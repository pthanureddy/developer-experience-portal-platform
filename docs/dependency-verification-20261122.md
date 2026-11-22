# Dependency verification - 22 November 2026

The previous frontend lockfile reported 20 vulnerable package entries: three
critical, ten high and seven moderate. This is an audit of the dependency tree,
including development tools; it does not establish 20 exploitable application
paths. Refreshed Angular framework, compiler, CLI, build and library packages
together to 22.3.0, patched the Stencil test workspace to Vitest 4.1.12, and
regenerated the compatible transitive dependency lockfile without forced peer
resolution. No application behavior or public service contract was changed.

Local verification used Node 24.22.3, npm 11.21.3, Chrome Headless 157 and JDK
24.0.1. Maven retains the Java 21 compilation target; CI uses JDK 21.

- Clean `npm ci`: passed.
- `npm audit --audit-level=low`: zero reported vulnerabilities.
- Java Maven reactor: 18 passing tests (2 contracts, 11 catalog, 5 activity).
- Stencil: 3 passing component tests.
- Angular: 8 passing tests (3 UI-library, 5 web application).
- Stencil, Angular library and production application builds: passed.
- Production application bundle: 317.36 kB raw; 88.31 kB estimated transfer.

The build reports a deprecated ng-packagr builder alias and an ignored bare RxJS
import from generated library output. Both are non-fatal; migration of that
builder alias is separate from this dependency repair.

GitHub Actions repeats the Java, frontend and audit checks, validates Compose,
and builds the catalog, activity and web containers. Kubernetes manifests remain
deployment descriptors; this update does not claim a live cluster or production
deployment. Audit results are time-sensitive and should be rerun for later
revisions.
