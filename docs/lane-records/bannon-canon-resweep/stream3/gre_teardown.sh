#!/bin/bash
# STREAM 3: close the western-heart/teardown truncation gap — fetch each
# teardown subdir's subtree recursively and grep for Foley terms.
set -u
OUT="$HOME/workspace/bannon-canon-resweep/stream3"
TOKEN=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' "$HOME/workspace/mpersona-scaffold/.env" | cut -d= -f2- | tr -d '"'\''[:space:]')
AUTH="Authorization: Bearer $TOKEN"
> "$OUT/gre_teardown_hits.txt"
> "$OUT/gre_teardown_notes.txt"
# get teardown subtree sha from root tree
td_sha=$(curl -s --max-time 60 -H "$AUTH" -H "Accept: application/vnd.github+json" "https://api.github.com/repos/mhvnsnt/game-reverse-engineering/git/trees/main" | python3 -c "
import sys,json
d=json.load(sys.stdin)
for e in d.get('tree',[]):
    if e['path']=='teardown': print(e['sha'])
")
td=$(curl -s --max-time 60 -H "$AUTH" -H "Accept: application/vnd.github+json" "https://api.github.com/repos/mhvnsnt/game-reverse-engineering/git/trees/$td_sha")
echo "$td" | python3 -c "
import sys,json
d=json.load(sys.stdin)
for e in d.get('tree',[]):
    if e['type']=='tree':
        print(e['path']+' '+e['sha'])
" | while read -r dir sha; do
  echo "=== teardown/$dir ===" >> "$OUT/gre_teardown_notes.txt"
  tree=$(curl -s --max-time 90 -H "$AUTH" -H "Accept: application/vnd.github+json" "https://api.github.com/repos/mhvnsnt/game-reverse-engineering/git/trees/$sha?recursive=1")
  n=$(echo "$tree" | python3 -c "import sys,json; print(len(json.load(sys.stdin).get('tree',[])))" 2>/dev/null || echo 0)
  tr=$(echo "$tree" | python3 -c "import sys,json; print(json.load(sys.stdin).get('truncated','ERR'))" 2>/dev/null || echo ERR)
  echo "entries=$n truncated=$tr" >> "$OUT/gre_teardown_notes.txt"
  echo "$tree" | python3 -c "
import sys,json,re
try:
    d=json.load(sys.stdin)
except Exception:
    sys.exit(0)
pat=re.compile(r'foley|cactus|mankind|dude[_\- ]?love', re.I)
for e in d.get('tree',[]):
    if pat.search(e.get('path','')):
        print('teardown/$dir/', e.get('path'), '|', e.get('type'), '|', e.get('size',''))
" >> "$OUT/gre_teardown_hits.txt"
done
echo "--- NOTES ---"; cat "$OUT/gre_teardown_notes.txt"
echo "--- HITS (non-No-Mercy only shown in summary) ---"
echo "total: $(wc -l < "$OUT/gre_teardown_hits.txt")"
grep -v 'wwf-no-mercy' "$OUT/gre_teardown_hits.txt" || echo "ALL hits are under wwf-no-mercy"
grep -iE '\.(glb|gltf|fbx|obj|blend|usd|dae|zip|rar|7z)\b' "$OUT/gre_teardown_hits.txt" || echo "NO model/archive files among hits"
