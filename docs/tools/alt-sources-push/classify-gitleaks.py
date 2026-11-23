#!/usr/bin/env python3
"""classify-gitleaks.py — decide whether a gitleaks report holds ONLY known
false positives, so the Lane A driver can proceed safely.

Exit 0: every finding is RuleID generic-api-key in a Unity/Mono framework
machine.config (MonoBleedingEdge/etc/mono/*/machine.config in newer Unity,
Mono/etc/mono/*/machine.config in older Unity e.g. FirePro). These files ship
in every Unity game and contain .NET placeholder machineKey values and
strong-name public-key mappings (Token/PublicKey — PUBLIC keys, not secrets;
gitleaks' generic-api-key rule false-positives on the long hex token). The
same 3 findings the wrestling-empire pilot (2026-11-21) reviewed and pushed
past; firepro's 2 findings (2026-11-21, Mono 1.0/2.0 machine.config, <map
Token=... PublicKey=00240000.../> lines) verified the same class.
Exit 1: any other finding (or an empty/unreadable report) — the game must be
skipped and the findings reviewed by a human.
Usage: classify-gitleaks.py <gitleaks.json>
Prints a one-line summary either way; never prints secret values.
"""
import json
import re
import sys

PAT = re.compile(r"(MonoBleedingEdge|Mono)/etc/mono/[^/]+/machine\.config$")


def main():
    try:
        with open(sys.argv[1]) as f:
            findings = json.load(f)
    except Exception as exc:
        print("classify: cannot read report: %s" % exc)
        return 1
    if not findings:
        print("classify: empty report (gitleaks exit was nonzero?) — treat as real")
        return 1
    bad = [
        f
        for f in findings
        if not (
            f.get("RuleID") == "generic-api-key"
            and PAT.search(f.get("File", ""))
        )
    ]
    if bad:
        print(
            "classify: %d/%d findings are NOT known false positives:"
            % (len(bad), len(findings))
        )
        for f in bad[:10]:
            print("  %s | %s" % (f.get("RuleID"), f.get("File")))
        return 1
    print(
        "classify: all %d findings are Mono machine.config generic-api-key "
        "false positives" % len(findings)
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
