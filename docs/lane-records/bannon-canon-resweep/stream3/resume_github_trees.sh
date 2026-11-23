#!/bin/bash
# STREAM 3 resume: search remaining mhvnsnt repo trees for Foley terms.
set -u
OUT="$HOME/workspace/bannon-canon-resweep/stream3"
TOKEN=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' "$HOME/workspace/mpersona-scaffold/.env" | cut -d= -f2- | tr -d '"'\''[:space:]')
AUTH="Authorization: Bearer $TOKEN"
DONE="$OUT/tree_notes.txt"
while IFS= read -r line; do
  full=$(echo "$line" | python3 -c "import sys,json; print(json.load(sys.stdin)['full_name'])")
  branch=$(echo "$line" | python3 -c "import sys,json; print(json.load(sys.stdin)['default_branch'])")
  if grep -qF "=== $full @ $branch ===" "$DONE" 2>/dev/null; then continue; fi
  echo "=== $full @ $branch ===" >> "$DONE"
  tree=$(curl -s --max-time 60 -H "$AUTH" -H "Accept: application/vnd.github+json" "https://api.github.com/repos/$full/git/trees/$branch?recursive=1")
  truncated=$(echo "$tree" | python3 -c "import sys,json; print(json.load(sys.stdin).get('truncated', 'ERR'))" 2>/dev/null || echo ERR)
  n=$(echo "$tree" | python3 -c "import sys,json; print(len(json.load(sys.stdin).get('tree',[])))" 2>/dev/null || echo 0)
  echo "entries=$n truncated=$truncated" >> "$DONE"
  echo "$tree" | python3 -c "
import sys,json,re
try:
    d=json.load(sys.stdin)
except Exception:
    sys.exit(0)
pat=re.compile(r'foley|cactus|mankind|dude[_\- ]?love', re.I)
for e in d.get('tree',[]):
    if pat.search(e.get('path','')):
        print('$full', '|', e.get('type'), '|', e.get('path'), '|', e.get('size',''))
" >> "$OUT/tree_hits.txt"
done < "$OUT/repos.jsonl"
echo "RESUME DONE"
echo "HITS:"; cat "$OUT/tree_hits.txt"
