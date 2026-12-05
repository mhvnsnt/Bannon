#!/bin/bash
# Classify the files the full re-check flags as missing on Drive.
# Usage: classify-flagged.sh <check-log> — reads "file not in Google" lines.
set -u
LOG="$1"
grep "file not in Google" "$LOG" | sed -E 's/^.*ERROR : //; s/: file not in Google.*//' > /tmp/flagged-now.txt
echo "=== count ==="
wc -l < /tmp/flagged-now.txt
echo "=== largest flagged ==="
while read -r f; do stat -c "%s %n" "/data/2k/$f" 2>/dev/null; done < /tmp/flagged-now.txt | sort -rn | head -15
echo "=== by top dir ==="
cut -d/ -f1 /tmp/flagged-now.txt | sort | uniq -c
# CTIME is authoritative for arrival: extracted archives preserve old (even
# future) mtimes, so mtime cannot date a file's arrival on this filesystem.
# Run-end 2026-11-22 00:58Z = epoch 1795309080; copy-start 2026-11-21 15:03Z = 1795270980.
echo "=== ctime split vs run-end 2026-11-22 00:58Z (epoch 1795309080) ==="
PRE=0; POST=0; MID=0
while read -r f; do
  CT=$(stat -c "%Z" "/data/2k/$f" 2>/dev/null || echo 0)
  if [ "$CT" -lt 1795270980 ]; then PRE=$((PRE+1));
  elif [ "$CT" -lt 1795309080 ]; then MID=$((MID+1));
  else POST=$((POST+1)); fi
done < /tmp/flagged-now.txt
echo "ctime before copy-start (genuine transfer gaps): $PRE"
echo "ctime during copy window (arrived mid-copy, possibly missed): $MID"
echo "ctime after run-end (created after the transfer): $POST"
echo "=== total bytes ==="
while read -r f; do stat -c%s "/data/2k/$f" 2>/dev/null; done < /tmp/flagged-now.txt | awk '{s+=$1} END {print s" B"}'
echo "=== secret scan (flagged text files <2MB) ==="
while read -r f; do
  s=$(stat -c%s "/data/2k/$f" 2>/dev/null || echo 0)
  if [ "$s" -lt 2000000 ]; then
    grep -l -iE 'ghp_|github_pat_|token\s*=\s*.[A-Za-z0-9]{20}|password\s*=\s*.{8}|api[_-]?key\s*=\s*.[A-Za-z0-9]{16}' "/data/2k/$f" 2>/dev/null
  fi
done < /tmp/flagged-now.txt | head -20
echo "(scan done)"
