"""Faults the HTTP contract checker must detect before a browser receives a bad payload."""

import json
import unittest
from unittest.mock import patch

from check_live_portal import CATALOG, OUTBOX, SPEC, ContractMismatch, LivePortal


class ResponseValidationTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.portal = LivePortal(json.loads(SPEC.read_text(encoding="utf-8")), None, "", "")

    def test_rejects_missing_catalog_fields_via_shared_schema_reference(self):
        with patch.object(self.portal, "request", return_value=(200, "application/json", b"[{}]")):
            with self.assertRaisesRegex(ContractMismatch, "required property"):
                self.portal.read(CATALOG)

    def test_rejects_counter_returned_as_text(self):
        body = b'{"pending":0,"delivered":"3"}'
        with patch.object(self.portal, "request", return_value=(200, "application/json", body)):
            with self.assertRaisesRegex(ContractMismatch, "delivered.*integer"):
                self.portal.read(OUTBOX)

    def test_rejects_html_from_misrouted_request(self):
        with patch.object(self.portal, "request", return_value=(200, "text/html", b"<html></html>")):
            with self.assertRaisesRegex(ContractMismatch, "undocumented text/html"):
                self.portal.read(OUTBOX)

    def test_accepts_new_optional_response_field(self):
        body = b'{"pending":0,"delivered":3,"lastDeliveredAt":null}'
        with patch.object(self.portal, "request", return_value=(200, "application/json", body)):
            self.assertEqual(3, self.portal.read(OUTBOX)["delivered"])


if __name__ == "__main__":
    unittest.main()
