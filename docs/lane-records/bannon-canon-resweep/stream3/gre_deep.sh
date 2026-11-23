#!/bin/bash
# STREAM 3: close the game-reverse-engineering truncation gap — fetch each top-level
# directory's subtree recursively and grep for Foley terms.
set -u
OUT="$HOME/workspace/bannon-canon-resweep/stream3"
TOKEN=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' "$HOME/workspace/mpersona-scaffold/.env" | cut -d= -f2- | tr -d '"'\''[:space:]')
AUTH="Authorization: Bearer $TOKEN"
> "$OUT/gre_deep_hits.txt"
> "$OUT/gre_deep_notes.txt"
root=$(curl -s --max-time 60 -H "$AUTH" -H "Accept: application/vnd.github+json" "https://api.github.com/repos/mhvnsnt/game-reverse-engineering/git/trees/main")
echo "$root" | python3 -c "
import sys,json
d=json.load(sys.stdin)
for e in d.get('tree',[]):
    if e['type']=='tree':
        print(e['path']+' '+e['sha'])
" | while read -r dir sha; do
  echo "=== $dir ===" >> "$OUT/gre_deep_notes.txt"
  tree=$(curl -s --max-time 90 -H "$AUTH" -H "Accept: application/vnd.github+json" "https://api.github.com/repos/mhvnsnt/game-reverse-engineering/git/trees/$sha?recursive=1")
  n=$(echo "$tree" | python3 -c "import sys,json; print(len(json.load(sys.stdin).get('tree',[])))" 2>/dev/null || echo 0)
  tr=$(echo "$tree" | python3 -c "import sys,json; print(json.load(sys.stdin).get('truncated','ERR'))" 2>/dev/null || echo ERR)
  echo "entries=$n truncated=$tr" >> "$OUT/gre_deep_notes.txt"
  echo "$tree" | python3 -c "
import sys,json,re
try:
    d=json.load(sys.stdin)
except Exception:
    sys.exit(0)
pat=re.compile(r'foley|cactus|mankind|dude[_\- ]?love', re.I)
for e in d.get('tree',[]):
    if pat.search(e.get('path','')):
        print('$dir/', e.get('path'), '|', e.get('type'), '|', e.get('size',''))
" >> "$OUT/gre_deep_hits.txt"
done
echo "--- NOTES ---"; cat "$OUT/gre_deep_notes.txt"
echo "--- DEEP HITS ---"; cat "$OUT/gre_deep_hits.txt"
