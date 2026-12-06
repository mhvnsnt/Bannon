#!/bin/bash
# wave1-check.sh — check bf100 wave-1 PR merged status for BOTH repos.
# Logs to wave1-watch.log. Prints WAVE1-LANDED when both PRs are merged=true,
# WAVE1-TIMEOUT when the deadline passes without landing. Quiet otherwise.
# Usage: run by cron bf51-wave1-watch every 30 min, or manually.
set -u
LOG="$HOME/workspace/bf51-torrent/wave1-watch.log"
MARKER="$HOME/workspace/bf51-torrent/WAVE1-LANDED"
TIMEOUT_MARKER="$HOME/workspace/bf51-torrent/WAVE1-TIMEOUT"
DEADLINE_EPOCH=1796540290   # 2026-12-06 ~07:00 UTC (lane start + 6h)
GH="$HOME/workspace/bannon-merge-coordinator/gh.sh"
BRANCH="muse/lane1-bf100-wave1"
NOW=$(date +%s)
TS=$(date -u '+%Y-%m-%d %H:%M UTC')

log() { echo "[$TS] $*" >> "$LOG"; }

if [ -f "$MARKER" ]; then
  echo "WAVE1-LANDED (already recorded)"
  exit 0
fi

if [ "$NOW" -gt "$DEADLINE_EPOCH" ]; then
  if [ ! -f "$TIMEOUT_MARKER" ]; then
    echo "wave-1 did not land within 6h (deadline 2026-12-06 07:00 UTC)" > "$TIMEOUT_MARKER"
    log "TIMEOUT: wave-1 not landed by deadline; stopping wait, deleting nothing."
    echo "WAVE1-TIMEOUT"
  else
    echo "WAVE1-TIMEOUT (already recorded)"
  fi
  exit 0
fi

# Find the wave-1 PR in a repo (by head branch), then read its merged flag.
# Prints: "<number>|<merged>|<title>" or "NONE" or "RATELIMIT".
pr_status() {
  local repo="$1"
  local list
  list=$(cd "$HOME/workspace/bannon-merge-coordinator" && ./gh.sh api "repos/$repo/pulls?state=all&head=mhvnsnt:$BRANCH&per_page=5" 2>&1)
  if echo "$list" | grep -qi 'rate limit exceeded'; then echo "RATELIMIT"; return; fi
  local num
  num=$(echo "$list" | python3 -c "import json,sys
try:
    d=json.load(sys.stdin)
    print(d[0]['number'] if isinstance(d,list) and d else '')
except Exception:
    print('')" 2>/dev/null)
  if [ -z "$num" ]; then echo "NONE"; return; fi
  local pr
  pr=$(cd "$HOME/workspace/bannon-merge-coordinator" && ./gh.sh api "repos/$repo/pulls/$num" 2>&1)
  if echo "$pr" | grep -qi 'rate limit exceeded'; then echo "RATELIMIT"; return; fi
  local merged title
  merged=$(echo "$pr" | python3 -c "import json,sys; print(json.load(sys.stdin).get('merged'))" 2>/dev/null)
  title=$(echo "$pr" | python3 -c "import json,sys; print(json.load(sys.stdin).get('title',''))" 2>/dev/null)
  echo "$num|$merged|$title"
}

B=$(pr_status "mhvnsnt/Bannon")
W=$(pr_status "mhvnsnt/WWE-2k-repo")

if [ "$B" = "RATELIMIT" ] || [ "$W" = "RATELIMIT" ]; then
  log "rate-limited by GitHub API; will retry next run. bannon=$B wwe=$W"
  echo "RATE-LIMITED"
  exit 0
fi

log "bannon=$B wwe=$W"

b_merged=$(echo "$B" | cut -d'|' -f2)
w_merged=$(echo "$W" | cut -d'|' -f2)
if [ "$b_merged" = "True" ] && [ "$w_merged" = "True" ]; then
  b_num=$(echo "$B" | cut -d'|' -f1)
  w_num=$(echo "$W" | cut -d'|' -f1)
  printf 'bannon PR #%s merged\nwwe-2k-repo PR #%s merged\nchecked %s\n' "$b_num" "$w_num" "$TS" > "$MARKER"
  log "LANDED: both wave-1 PRs merged (Bannon #$b_num, WWE-2k-repo #$w_num)."
  echo "WAVE1-LANDED"
  exit 0
fi

echo "NOT-YET bannon=$B wwe=$W"
exit 0
