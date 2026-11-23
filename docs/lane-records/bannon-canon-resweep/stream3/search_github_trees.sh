#!/bin/bash
# STREAM 3: search mhvnsnt repos' file trees for Foley-related paths.
# Token is read from the .env and never printed.
set -u
OUT="$HOME/workspace/bannon-canon-resweep/stream3"
TOKEN=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' "$HOME/workspace/mpersona-scaffold/.env" | cut -d= -f2- | tr -d '"'\''[:space:]')
if [ -z "$TOKEN" ]; then echo "NO TOKEN"; exit 1; fi
AUTH="Authorization: Bearer $TOKEN"

# 1. List all repos (paginated)
> "$OUT/repos.jsonl"
page=1
while :; do
  body=$(curl -s -H "$AUTH" -H "Accept: application/vnd.github+json" "https://api.github.com/user/repos?per_page=100&page=$page&affiliation=owner")
  count=$(echo "$body" | python3 -c "import sys,json; d=json.load(sys.stdin); print(len(d) if isinstance(d,list) else 0)" 2>/dev/null || echo 0)
  if [ "$count" = "0" ]; then break; fi
  echo "$body" | python3 -c "import sys,json; [print(json.dumps({'name':r['name'],'full_name':r['full_name'],'private':r['private'],'default_branch':r['default_branch'],'size_kb':r['size'],'updated_at':r['updated_at'],'description':r.get('description') or ''})) for r in json.load(sys.stdin)]" >> "$OUT/repos.jsonl"
  page=$((page+1))
  [ "$page" -gt 10 ] && break
done
echo "REPOS LISTED: $(wc -l < "$OUT/repos.jsonl")"
cat "$OUT/repos.jsonl" | python3 -c "import sys,json; [print(json.loads(l)['full_name'], '|', json.loads(l)['default_branch'], '|', json.loads(l)['size_kb'], 'KB') for l in sys.stdin]"

# 2. For each repo, fetch recursive tree of default branch, grep Foley terms
> "$OUT/tree_hits.txt"
> "$OUT/tree_notes.txt"
while IFS= read -r line; do
  full=$(echo "$line" | python3 -c "import sys,json; print(json.load(sys.stdin)['full_name'])")
  branch=$(echo "$line" | python3 -c "import sys,json; print(json.load(sys.stdin)['default_branch'])")
  echo "=== $full @ $branch ===" >> "$OUT/tree_notes.txt"
  tree=$(curl -s -H "$AUTH" -H "Accept: application/vnd.github+json" "https://api.github.com/repos/$full/git/trees/$branch?recursive=1")
  truncated=$(echo "$tree" | python3 -c "import sys,json; print(json.load(sys.stdin).get('truncated', 'ERR'))" 2>/dev/null || echo ERR)
  n=$(echo "$tree" | python3 -c "import sys,json; print(len(json.load(sys.stdin).get('tree',[])))" 2>/dev/null || echo 0)
  echo "entries=$n truncated=$truncated" >> "$OUT/tree_notes.txt"
  echo "$tree" | python3 -c "
import sys,json,re
try:
    d=json.load(sys.stdin)
except Exception:
    sys.exit(0)
pat=re.compile(r'foley|cactus|mankind|dude[_\- ]?love|mick', re.I)
for e in d.get('tree',[]):
    if pat.search(e.get('path','')):
        print('$full', '|', e.get('type'), '|', e.get('path'), '|', e.get('size',''))
" >> "$OUT/tree_hits.txt"
done < "$OUT/repos.jsonl"
echo "--- TREE NOTES ---"; cat "$OUT/tree_notes.txt"
echo "--- HITS ---"; cat "$OUT/tree_hits.txt"
echo "HIT COUNT: $(wc -l < "$OUT/tree_hits.txt")"
