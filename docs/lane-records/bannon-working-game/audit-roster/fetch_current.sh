#!/bin/bash
# Fetch current-head snapshots from muse/web-upgrade via the GitHub Data API.
# Records base head + per-file blob SHAs for push-time verification.
set -e
WD=~/workspace/bannon-working-game/audit-roster
REPO=mhvnsnt/Bannon
BRANCH=muse/web-upgrade
export GH_TOKEN=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2- | tr -d '"'\'' \r\n')
cd "$WD"
HEAD=$(gh api "repos/$REPO/git/refs/heads/$BRANCH" --jq '.object.sha')
echo "HEAD=$HEAD" | tee base_head.txt
fetch() { # $1 = repo path, $2 = local name
  local sha
  sha=$(gh api "repos/$REPO/contents/$1?ref=$BRANCH" --jq '.sha')
  echo "$1 $sha" >> base_shas.txt
  gh api "repos/$REPO/git/blobs/$sha" -H "Accept: application/vnd.github.raw" > "$2"
  echo "fetched $1 -> $2 ($(stat -c%s "$2") bytes, blob $sha)"
}
: > base_shas.txt
fetch src/data/roster.json current_roster.json
fetch src/data/model_sources.json current_model_sources.json
fetch assets/moves/moveset_2k26_index.json current_moveset_2k26_index.json
fetch assets/moves/roster_movesets.json current_roster_movesets.json
fetch assets/moves/moveset_priority.json current_moveset_priority.json
fetch tools/models/gen_model_wiring.py gen_model_wiring.py
fetch tools/moves/gen_roster_movesets.cjs gen_roster_movesets.cjs
fetch tools/moves/build_moveset_priority.py build_moveset_priority.py
fetch BANNON_v150.html current_BANNON_v150.html
fetch BANNON_v150.src.html current_BANNON_v150.src.html
gh api "repos/$REPO/contents/assets/moves?ref=$BRANCH" --jq '.[].name' | tee moves_dir.txt
echo ALL_FETCHED
