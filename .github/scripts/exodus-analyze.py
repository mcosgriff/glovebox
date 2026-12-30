# /// script
# requires-python = "==3.11.*"
# dependencies = ["exodus-core==1.3.14"]
# ///
"""
Exodus Privacy's tracker scanner without Docker, for exodus-scan.sh on a runner that has no Docker (thelio's).

    uv run --locked .github/scripts/exodus-analyze.py <apk> <report.json>

It runs the same scanner library, at the same version, as the exodus-standalone v1.5.0 image exodus-scan.sh pins,
and writes the same report. Upgrade both together, then `uv lock --script .github/scripts/exodus-analyze.py`.
It needs `dexdump` (Android build-tools) on the PATH.
"""

import json
import sys

from exodus_core.analysis.static_analysis import StaticAnalysis

apk, out = sys.argv[1:]
scan = StaticAnalysis(apk)
scan.load_trackers_signatures()

# Without these, a scan that couldn't read the APK or fetch the list would report no trackers.
if not scan.signatures:
    sys.exit("The tracker list is empty.")
if not scan.get_embedded_classes():
    sys.exit("No classes were read from the APK.")

report = {
    "application": {
        "handle": scan.get_package(),
        "version_name": scan.get_version(),
        "version_code": scan.get_version_code(),
        "uaid": scan.get_application_universal_id(),
        "name": scan.get_app_name(),
        "permissions": scan.get_permissions(),
        "libraries": list(scan.get_libraries()),
    },
    "apk": {"path": apk, "checksum": scan.get_sha256()},
    "trackers": [{"name": t.name, "id": t.id} for t in scan.detect_trackers()],
}
with open(out, "w") as f:
    json.dump(report, f, indent=2)
