"""Check the browser's v1 read contract against disposable running portal services."""

import argparse
import json
import sys
import time
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.parse import urlencode
from urllib.request import Request, urlopen
from uuid import uuid4

from jsonschema import Draft202012Validator, FormatChecker
from jsonschema.exceptions import ValidationError
from openapi_spec_validator import validate


SPEC = Path(__file__).resolve().parents[1] / "contracts/openapi/portal-v1.json"
CATALOG = "/api/v1/catalog"
NAVIGATION = "/api/v1/navigation"
OUTBOX = "/api/v1/outbox/status"
ACTIVITY = "/activity-api/v1/events"


class ContractMismatch(Exception):
    """An observed HTTP result does not satisfy the browser's contract."""


def require(condition, message):
    if not condition:
        raise ContractMismatch(message)


class LivePortal:
    def __init__(self, spec, gateway_url, catalog_url, activity_url):
        validate(spec)
        self.spec = spec
        self.validator = Draft202012Validator(spec, format_checker=FormatChecker())
        self.gateway = gateway_url
        self.catalog = catalog_url
        self.activity = activity_url
        self.checked = set()

    def request(self, method, path, *, params=None, body=None):
        if self.gateway:
            url = self.gateway.rstrip("/") + path
        elif path.startswith("/activity-api/"):
            url = self.activity.rstrip("/") + path.replace("/activity-api/", "/api/", 1)
        else:
            url = self.catalog.rstrip("/") + path
        if params:
            url += "?" + urlencode(params)
        headers = {"Accept": "application/json"}
        data = None
        if body is not None:
            headers["Content-Type"] = "application/json"
            data = json.dumps(body).encode("utf-8")
        req = Request(url, method=method, headers=headers, data=data)
        try:
            response = urlopen(req, timeout=10)
        except HTTPError as error:
            response = error
        with response:
            return response.status, response.headers.get_content_type(), response.read()

    def read(self, path, params=None, *, expected=200):
        status, media, body = self.request("GET", path, params=params)
        require(status == expected, f"GET {path} returned HTTP {status}, expected {expected}")
        declaration = self.spec["paths"][path]["get"]["responses"][str(status)]
        self.checked.add((path, str(status)))
        if "content" not in declaration:
            return None
        require(media in declaration["content"], f"GET {path} returned undocumented {media}")
        instance = json.loads(body)
        schema = declaration["content"][media]["schema"]
        try:
            self.validator.evolve(schema=schema).validate(instance)
        except ValidationError as error:
            raise ContractMismatch(f"GET {path}: {error.json_path}: {error.message}") from error
        return instance


def verify(portal):
    # Create one distinct catalog record in a disposable database. Let the real outbox produce
    # its activity event so a contract check cannot pass by validating an empty list.
    token = str(uuid4())
    slug = "contract-" + token
    scope = "contract:" + token
    entry = {"slug": slug, "displayName": "Contract " + token, "description": "API verification",
             "launchUrl": "https://portal.example.com/apps/" + slug, "category": "Contract checks",
             "requiredScope": scope, "status": "DEGRADED"}
    status, _, body = portal.request("POST", CATALOG, body=entry)
    require(status == 201, f"Catalog setup returned HTTP {status}: {body[:200]!r}")
    app_id = json.loads(body)["id"]
    catalog = portal.read(CATALOG, {"query": token, "status": "DEGRADED"})
    require(len(catalog) == 1 and catalog[0]["id"] == app_id and catalog[0]["slug"] == slug,
            "Catalog query did not find the registered application")
    require(portal.read(CATALOG, {"query": token, "status": "AVAILABLE"}) == [],
            "Catalog returned an application excluded by the status filter")
    portal.read(CATALOG, {"status": "UNKNOWN_STATUS"}, expected=400)

    for scopes in ("", "unrelated," + scope):
        navigation = portal.read(NAVIGATION, {"scopes": scopes} if scopes else None)
        apps = [app for group in navigation["groups"] for app in group["applications"]]
        require(len(apps) == navigation["totalApplications"], "Navigation total differs from group counts")
        visible = any(app["id"] == app_id for app in apps)
        require(visible == bool(scopes), "Scoped navigation visibility is incorrect")

    deadline = time.monotonic() + 45
    while True:
        events = portal.read(ACTIVITY)
        matches = [event for event in events if event["aggregateId"] == app_id]
        # The activity commit precedes delivery acknowledgement by the catalog dispatcher.
        outbox = portal.read(OUTBOX)
        if matches and outbox["delivered"] >= 1:
            break
        if time.monotonic() >= deadline:
            raise ContractMismatch("Timed out waiting for the registered application event and its delivery")
        time.sleep(0.5)
    require(len(matches) == 1 and matches[0]["eventType"] == "APPLICATION_REGISTERED",
            "Expected one registration event for the new application")
    require(json.loads(matches[0]["payload"])["slug"] == slug, "Activity payload identifies the wrong entry")

    declared = {(path, status) for path, ops in portal.spec["paths"].items()
                if "get" in ops for status in ops["get"]["responses"]}
    require(portal.checked == declared, f"Unverified GET responses: {sorted(declared - portal.checked)}")
    print(f"PASS: {len(declared)} documented GET responses across {len(portal.spec['paths'])} browser routes")


def main():
    parser = argparse.ArgumentParser(description=__doc__, epilog="Run against disposable services; one catalog record is added per run.")
    parser.add_argument("--spec", type=Path, default=SPEC, help="OpenAPI document to check against the running services")
    parser.add_argument("--gateway-url", help="Use the actual Nginx origin for every request, e.g. http://localhost:8088")
    parser.add_argument("--catalog-url", default="http://localhost:8080", help="Catalog origin in direct mode")
    parser.add_argument("--activity-url", default="http://localhost:8081", help="Activity origin in direct mode")
    args = parser.parse_args()
    try:
        spec = json.loads(args.spec.read_text(encoding="utf-8"))
        verify(LivePortal(spec, args.gateway_url, args.catalog_url, args.activity_url))
    except (ContractMismatch, URLError, TimeoutError, ValueError, KeyError) as error:
        sys.exit(f"FAIL: {error}")


if __name__ == "__main__":
    main()
