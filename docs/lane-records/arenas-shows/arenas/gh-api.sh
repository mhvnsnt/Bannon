#!/bin/bash
# GitHub API helper: reads PAT from the mpersona .env, never prints it.
# Usage: gh-api.sh <method> <path> [output-file] [data-file]
set -euo pipefail
TOKEN="$(python3 -c "
import re
for line in open('/home/hatch/workspace/mpersona-scaffold/.env'):
    m = re.match(r'GITHUB_PERSONAL_ACCESS_TOKEN=(.*)', line.strip())
    if m:
        print(m.group(1).strip().strip('\"').strip(chr(39)))
        break
")"
[ -n "$TOKEN" ] || { echo "no token" >&2; exit 1; }
METHOD="${1:-GET}"; P="$2"; OUT="${3:-/dev/stdout}"; DATA="${4:-}"
ARGS=(-sS -X "$METHOD" -H "Authorization: Bearer $TOKEN" -H "Accept: application/vnd.github+json" -H "X-GitHub-Api-Version: 2022-11-28")
[ -n "$DATA" ] && ARGS+=(--data-binary "@$DATA")
curl "${ARGS[@]}" "https://api.github.com$P" -o "$OUT"
