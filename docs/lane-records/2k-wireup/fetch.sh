#!/bin/bash
# fetch.sh — fetch one file from mhvnsnt/Bannon (main) to a local path.
# Usage: ./fetch.sh <repo-path> <local-path>
# Uses the GitHub connector's get_file_contents (read-only).
set -e
REPO_PATH="$1"
LOCAL_PATH="$2"
mkdir -p "$(dirname "$LOCAL_PATH")"
/opt/hatch/bin/github call-read-tool --name get_file_contents --arguments-json "{\"owner\":\"mhvnsnt\",\"repo\":\"Bannon\",\"path\":\"$REPO_PATH\"}" | python3 -c "
import json,sys
raw=sys.stdin.read()
d=json.loads(raw)
for c in d['result']['content']:
    if c.get('type')=='resource':
        sys.stdout.write(c['resource']['text'])
        sys.exit(0)
sys.stderr.write('FETCH FAILED: no resource in result\n')
sys.exit(1)
" > "$LOCAL_PATH"
echo "fetched $REPO_PATH -> $LOCAL_PATH ($(wc -c < "$LOCAL_PATH") bytes)"
