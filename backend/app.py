"""Optional MVP threat-intelligence proxy skeleton (SRS §8).

Run locally for development when integrating a real provider in Phase 4:
    python app.py
"""

from http.server import BaseHTTPRequestHandler, HTTPServer
import json
import time


class ThreatProxyHandler(BaseHTTPRequestHandler):
    def do_POST(self) -> None:
        if self.path != "/v1/threat-lookup":
            self.send_error(404, "Not Found")
            return

        content_length = int(self.headers.get("Content-Length", 0))
        raw_body = self.rfile.read(content_length) if content_length > 0 else b"{}"
        try:
            payload = json.loads(raw_body.decode("utf-8"))
        except json.JSONDecodeError:
            self.send_error(400, "Invalid JSON")
            return

        # Only minimized identifiers are accepted (NFR-01).
        _package_name = payload.get("packageName")
        _apk_sha256 = payload.get("apkSha256")

        response = {
            "status": "unavailable",
            "isThreat": False,
            "sourceName": "unconfigured-proxy",
            "matchType": "none",
            "confidence": "UNAVAILABLE",
            "details": "No upstream threat-intelligence provider configured.",
            "checkedAtMs": int(time.time() * 1000),
        }

        body = json.dumps(response).encode("utf-8")
        self.send_response(503)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)


if __name__ == "__main__":
    server = HTTPServer(("127.0.0.1", 8080), ThreatProxyHandler)
    print("PermissionGuard threat proxy listening on http://127.0.0.1:8080")
    server.serve_forever()
