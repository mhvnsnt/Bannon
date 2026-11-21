#!/bin/bash
# 2K22 CAK chain bf01..bf07 — list -> subset extract -> oodle -> delete CAK.
# Launched by library-picks continuation agent 2026-11-19 ~23:25 UTC.
# Log: /data/alt-sources/wwe2k22/chain22.log
# Disk guards: waits up to 2h for space (in case the 2K26/2K25 lane frees
# /data/2k/downloads) before aborting. On any failure the CAK is KEPT.
BASE=/data/alt-sources/wwe2k22
LOG=$BASE/chain22.log
DLL=/data/2k/tools/wine-tools/oo2core_9_win64.dll
log() { echo "[$(date -u '+%Y-%m-%d %H:%M:%S UTC')] $*" | tee -a "$LOG"; }
free_gb() { df -BG / | awk 'NR==2 {print $4+0}'; }

wait_disk() { # $1 needed GB, $2 label
  local need=$1 label=$2 i=0
  while [ "$(free_gb)" -lt "$need" ]; do
    i=$((i+1))
    if [ "$i" -gt 8 ]; then log "DISK-ABORT: need ${need}G free for $label, have $(free_gb)G after 2h of waiting"; return 1; fi
    log "disk-wait $label: have $(free_gb)G, need ${need}G (retry $i/8, sleeping 15m)"
    sleep 900
  done
  return 0
}

log "=== chain22 start: free=$(free_gb)G ==="

for N in 01 02 03 04 05 06 07; do
  CAK="$BASE/steamapps/common/WWE 2K22/bakedfile${N}.cak"
  OUT="$BASE/bf${N}"
  LISTING="$BASE/bf${N}-listing.json"
  FILELIST="$BASE/bf${N}-filelist.txt"
  MANIFEST="$BASE/bf${N}-manifest.txt"
  DLLOG="$BASE/csf-bf${N}.log"
  log "--- bf${N}: start (free=$(free_gb)G) ---"

  # 1. download (or wait for the already-running bf01 download)
  if [ "$N" = "01" ] && pgrep -f "bakedfile01.cak" >/dev/null; then
    log "bf01: download already running, waiting for it"
    while pgrep -f "bakedfile01.cak" >/dev/null; do sleep 60; done
    log "bf01: download process exited"
  fi
  if [ ! -f "$CAK" ] || ! grep -q "DONE" "$DLLOG" 2>/dev/null; then
    if [ -f "$CAK" ]; then
      log "bf${N}: partial CAK without DONE marker — re-downloading from scratch"
      rm -f "$CAK"
    fi
    wait_disk 6 "bf${N} download" || exit 1
    log "bf${N}: downloading via csf_extract2"
    python3 /tmp/csf_extract2.py WWE_2K22_CSF "steamapps/common/WWE 2K22/bakedfile${N}.cak" "$BASE" >> "$DLLOG" 2>&1
    if [ $? -ne 0 ] || ! grep -q "DONE" "$DLLOG"; then log "bf${N}: DOWNLOAD FAILED — aborting chain"; exit 1; fi
  fi
  SIZE=$(stat -c%s "$CAK")
  log "bf${N}: CAK on disk: $((SIZE/1024/1024)) MB (free=$(free_gb)G)"
  if [ "$SIZE" -lt 4000000000 ]; then log "bf${N}: CAK suspiciously small — aborting"; exit 1; fi

  # 2. list
  node /tmp/cak83_list.js "$CAK" "$LISTING" >> "$LOG" 2>&1
  if [ $? -ne 0 ]; then log "bf${N}: LIST FAILED — aborting chain (CAK kept for inspection)"; exit 1; fi
  FC=$(python3 -c "import json;print(json.load(open('$LISTING'))['fileCount'])")
  log "bf${N}: listed $FC files"

  # 3. subset
  SUB=$(python3 /tmp/subset22.py "$LISTING" "$FILELIST")
  log "bf${N}: $SUB"
  EST=$(echo "$SUB" | sed -n 's/.*est_expanded=\([0-9.]*\) GB.*/\1/p')
  NEED=$(python3 -c "import math;print(math.ceil(float('$EST')+2))")
  wait_disk "$NEED" "bf${N} extract (est ${EST}G)" || exit 1

  # 4. extract
  node /tmp/cak83_extract.js "$CAK" "$FILELIST" "$OUT" "$MANIFEST" >> "$LOG" 2>&1
  if [ $? -ne 0 ]; then log "bf${N}: EXTRACT FAILED — aborting chain (CAK kept)"; exit 1; fi
  DONE_LINE=$(grep "^DONE in" "$LOG" | tail -1)
  log "bf${N}: $DONE_LINE"
  if echo "$DONE_LINE" | grep -qE "crcfail=[1-9]|missing=[1-9]"; then log "bf${N}: CRC failures or missing files — aborting chain (CAK kept)"; exit 1; fi

  # 5. oodle
  if [ -s "$MANIFEST" ]; then
    wine /tmp/oodle_batch.exe "$MANIFEST" "$DLL" >> "$LOG" 2>&1
    if [ $? -ne 0 ]; then log "bf${N}: OODLE FAILED — aborting chain (CAK kept)"; exit 1; fi
    log "bf${N}: $(grep '^DONE:' "$LOG" | tail -1)"
  else
    log "bf${N}: no oodle entries"
  fi

  # 6. verify + delete CAK
  LEFTOODLE=$(find "$OUT" -name '*.oodle' 2>/dev/null | wc -l)
  GOT=$(find "$OUT" -type f 2>/dev/null | wc -l)
  WANT=$(wc -l < "$FILELIST")
  log "bf${N}: extracted files on disk=$GOT wanted=$WANT leftover-oodle=$LEFTOODLE size=$(du -sh "$OUT" | cut -f1)"
  if [ "$LEFTOODLE" -ne 0 ] || [ "$GOT" -ne "$WANT" ]; then log "bf${N}: VERIFY FAILED — aborting chain (CAK kept)"; exit 1; fi
  rm -f "$CAK"
  log "bf${N}: COMPLETE, CAK deleted (free=$(free_gb)G)"
done

log "=== chain22 ALL DONE: bf01-bf07 complete (free=$(free_gb)G) ==="
