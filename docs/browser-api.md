# Maintaining the browser API

The Angular portal needs four reads: catalog search, scoped navigation, outstanding delivery counts, and recent activity. Its HTTP client and Nginx gateway use the paths in [the OpenAPI 3.1 contract](../contracts/openapi/portal-v1.json). In particular, Angular requests `/activity-api/v1/events`; Nginx forwards that path to `/api/v1/events` on the activity service. A direct service test alone cannot catch a broken proxy mapping.

The specification covers the four public reads, their success responses, and the catalog's HTTP 400 for an unknown status filter. The error body has no stability guarantee. Management writes have separate [HTTP examples](api-examples.http). The per-record version used for concurrent catalog edits is independent of the API version.

## Change a v1 route

Update the Java behavior, affected Angular models or callers, and the specification in one change. To propose a new response field, make it optional if older responders may omit it. To replace a required field or remove a route, keep v1 working and add a separate version until clients have migrated.

CI runs oasdiff 1.42.0 against the specification tagged `portal-read-api-v1.0.0` and, when present, the version in the base commit of the change. A definite breaking change fails the build. The original tag preserves the first published interface; the base comparison also protects changes introduced since that tag. The gate catches changes visible in the specification. The live checks exercise behavior such as filtering results and matching an activity to its catalog entry.

Four automated examples exercise the policy. Adding an optional timestamp to the outbox response passes. Removing the activity route, requiring the previously optional search query, or removing the outbox's pending count each fails.

To run the policy locally with Git, Python 3.11+ and the [oasdiff 1.42.0 executable](https://github.com/oasdiff/oasdiff/releases/tag/v1.42.0) on the path, use a POSIX shell from the repository root:

```sh
git fetch --tags
spec=contracts/openapi/portal-v1.json
baseline=$(mktemp)
git show "portal-read-api-v1.0.0:$spec" > "$baseline"
oasdiff breaking --fail-on ERR "$baseline" "$spec"
python contract-tests/test_compatibility.py -v
```

## Exercise the running application

The test adds a uniquely named catalog entry, checks its visibility with and without its scope, tests catalog filtering, and waits for the matching registration event. It validates the returned JSON against the specification and checks that each documented GET response was exercised. Run it against a disposable database. Each run leaves the test entry and its event in that database.

```sh
docker compose up --build -d --wait --wait-timeout 180
python -m pip install -r contract-tests/requirements.txt
python contract-tests/check_live_portal.py --gateway-url http://localhost:8088
docker compose down
```

For diagnosis, an HTTP 400 on a catalog request can be reproduced with `curl -i 'http://localhost:8088/api/v1/catalog?status=UNKNOWN_STATUS'`. If the activity check times out, inspect the catalog dispatcher and activity logs with `docker compose logs catalog-service activity-service`. The direct-service mode of the checker accepts `--catalog-url` and `--activity-url` when troubleshooting outside Compose.
