"""Regression cases for the policy applied to the browser-facing v1 contract."""

import json
import os
from pathlib import Path
import subprocess
import tempfile
import unittest


SPEC = Path(__file__).resolve().parents[1] / "contracts/openapi/portal-v1.json"


class BrowserCompatibilityTest(unittest.TestCase):
    def setUp(self):
        self.candidate = json.loads(SPEC.read_text(encoding="utf-8"))

    def compare(self):
        with tempfile.TemporaryDirectory() as directory:
            proposed = Path(directory) / "proposed.json"
            proposed.write_text(json.dumps(self.candidate), encoding="utf-8")
            return subprocess.run(
                [os.environ.get("OASDIFF", "oasdiff"), "breaking",
                 "--fail-on", "ERR", str(SPEC), str(proposed)],
                capture_output=True, encoding="utf-8", check=False,
            )

    def assert_breaks(self, evidence):
        result = self.compare()
        self.assertEqual(result.returncode, 1, result.stdout + result.stderr)
        self.assertIn(evidence, result.stdout + result.stderr)

    def test_optional_response_field_keeps_old_client_working(self):
        outbox = self.candidate["components"]["schemas"]["OutboxStatus"]
        outbox["properties"]["updatedAt"] = {"type": "string", "format": "date-time"}
        result = self.compare()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)

    def test_removing_activity_feed_breaks_existing_route(self):
        del self.candidate["paths"]["/activity-api/v1/events"]
        self.assert_breaks("/activity-api/v1/events")

    def test_required_catalog_filter_breaks_unfiltered_requests(self):
        parameters = self.candidate["paths"]["/api/v1/catalog"]["get"]["parameters"]
        query = next(p for p in parameters if p["name"] == "query")
        query["required"] = True
        self.assert_breaks("query")

    def test_removing_counter_breaks_outbox_display(self):
        outbox = self.candidate["components"]["schemas"]["OutboxStatus"]
        del outbox["properties"]["pending"]
        outbox["required"].remove("pending")
        self.assert_breaks("pending")


if __name__ == "__main__":
    unittest.main()
