#!/bin/bash
# HUNT-OLDER download lane — 2026-11-22
# Downloads 33 verified PWM 2K19 mods into pwm-free/, verifies each, writes manifest.
# Usage: hunt-older-download.sh [worklist.tsv]   (default: hunt-older-worklist.tsv)
set -u
PWM="$HOME/workspace/joemashups-pull/sources/pwm-free"
BASE="$HOME/workspace/joemashups-pull"
LOG="$BASE/hunt-older-2026-11-22.log"
RESULTS="$BASE/hunt-older-2026-11-22.results.tsv"
MANIFEST="$BASE/HUNT-OLDER-2026-11-22.sha256"
WORKLIST="${1:-$BASE/hunt-older-worklist.tsv}"
TMPDL="/tmp/hunt_dl.bin"
EXTRACT="/tmp/hunt_extract"
FALLBACK_EXTRACT="$BASE/.verify-tmp"
VENVPY="$HOME/workspace/.mega-venv/bin/python"

log() { echo "[$(date '+%Y-%m-%d %H:%M:%S')] $*" | tee -a "$LOG"; }
: > "$LOG"
: > "$RESULTS"
: > "$MANIFEST"
rm -rf "$FALLBACK_EXTRACT"
mkdir -p "$FALLBACK_EXTRACT"

# --- MEGA helper (mega.py, anonymous) ---
mega_dl() { # $1=url $2=destfile
  "$VENVPY" - "$1" "$2" <<'PYEOF'
import sys
from mega import Mega
url, dest = sys.argv[1], sys.argv[2]
import os
d = os.path.dirname(dest); n = os.path.basename(dest)
m = Mega()
info = m.get_public_url_info(url)
print(f"MEGA: {info.get('name')} size={info.get('size')}", flush=True)
m.download_url(url, dest_path=d, dest_filename=n)
print("MEGA download done", flush=True)
PYEOF
}

# --- verify one landed archive; echoes VERIFY result line ---
verify_archive() { # $1=full path $2=ext
  local f="$1" ext="$2"
  case "$ext" in
    zip)
      if unzip -t -q "$f" >/tmp/hunt_unzip.log 2>&1; then echo "unzip -t clean"; return 0;
      else echo "unzip -t FAILED: $(tail -2 /tmp/hunt_unzip.log | tr '\n' ' ')"; return 1; fi ;;
    rar|7z)
      rm -rf "$EXTRACT"; mkdir -p "$EXTRACT"
      if unar -o "$EXTRACT" -q "$f" >/tmp/hunt_unar.log 2>&1; then
        local n; n=$(find "$EXTRACT" -type f | wc -l)
        rm -rf "$EXTRACT"
        echo "unar extract clean ($n files)"; return 0
      fi
      # /tmp is a 512M tmpfs — retry in workspace scratch if space was the cause
      local free_kb; free_kb=$(df --output=avail -k /tmp | tail -1)
      if [ "$free_kb" -lt 102400 ]; then
        log "  /tmp low ($free_kb KB free) — retrying extraction in workspace scratch"
        rm -rf "$FALLBACK_EXTRACT"; mkdir -p "$FALLBACK_EXTRACT"
        if unar -o "$FALLBACK_EXTRACT" -q "$f" >/tmp/hunt_unar.log 2>&1; then
          local n; n=$(find "$FALLBACK_EXTRACT" -type f | wc -l)
          rm -rf "$FALLBACK_EXTRACT"; mkdir -p "$FALLBACK_EXTRACT"
          echo "unar extract clean ($n files, workspace scratch)"; return 0
        fi
      fi
      echo "unar FAILED: $(tail -2 /tmp/hunt_unar.log | tr '\n' ' ')"; return 1 ;;
    *) echo "no verifier for .$ext"; return 1 ;;
  esac
}

# --- download + verify one entry; returns 0 ok, 1 failed, 3 QUOTA ABORT ---
process_one() { # $1=base $2=url $3=pass
  local base="$1" url="$2" pass="$3"
  # idempotency: if already landed under any archive ext, re-verify + re-record (no re-download)
  for e in rar zip 7z; do
    if [ -f "$PWM/$base.$e" ]; then
      local dest="$PWM/$base.$e" bytes sha vresult
      bytes=$(stat -c%s "$dest"); sha=$(sha256sum "$dest" | awk '{print $1}')
      if vresult=$(verify_archive "$dest" "$e"); then
        (cd "$PWM" && sha256sum "$(basename "$dest")") >> "$MANIFEST"
        log "SKIP $base — already present as $base.$e, re-verified: $vresult"
        printf 'OK\t%s\t%s\t%s\t%s\t%s (already present)\n' "$base" "$(basename "$dest")" "$bytes" "$sha" "$vresult" >> "$RESULTS"
        return 0
      else
        log "SKIP-FAIL $base — present as $base.$e but verify failed: $vresult"
        printf 'VERIFY-FAIL\t%s\t%s\t%s\t%s\t%s (already present)\n' "$base" "$(basename "$dest")" "$bytes" "$sha" "$vresult" >> "$RESULTS"
        return 1
      fi
    fi
  done
  rm -f "$TMPDL"
  log "[$pass] $base <- $url"
  local rc=0 err=""
  if [[ "$url" == *mega.nz* ]]; then
    if ! mega_dl "$url" "$TMPDL" > /tmp/hunt_mega.log 2>&1; then
      err="MEGA download error: $(tail -3 /tmp/hunt_mega.log | tr '\n' ' ' | head -c 400)"
      log "  FAIL $base — $err"
      printf 'FAILED\t%s\t%s\n' "$base" "$err" >> "$RESULTS"
      return 1
    fi
  else
    local fid; fid=$(echo "$url" | sed -n 's|.*/d/\([^/]*\)/.*|\1|p')
    curl -sL -A "Mozilla/5.0" --max-time 900 \
      "https://drive.usercontent.google.com/download?id=${fid}&export=download&confirm=t" \
      -o "$TMPDL" 2>/tmp/hunt_curl.err
    rc=$?
    if [ $rc -eq 23 ] || grep -qi "no space left" /tmp/hunt_curl.err 2>/dev/null; then
      log "  !!! QUOTA/NO-SPACE on curl (rc=$rc) — ABORTING ALL DOWNLOADS"
      printf 'ABORT\t%s\tQUOTA/NO-SPACE curl rc=%s\n' "$base" "$rc" >> "$RESULTS"
      return 3
    fi
    if [ $rc -ne 0 ]; then
      err="curl rc=$rc: $(cat /tmp/hunt_curl.err | tr '\n' ' ' | head -c 300)"
      log "  FAIL $base — $err"
      printf 'FAILED\t%s\t%s\n' "$base" "$err" >> "$RESULTS"
      return 1
    fi
  fi
  if [ ! -s "$TMPDL" ]; then
    err="downloaded file is empty (0 bytes)"
    log "  FAIL $base — $err"
    printf 'FAILED\t%s\t%s\n' "$base" "$err" >> "$RESULTS"
    return 1
  fi
  local ftype; ftype=$(file -b "$TMPDL")
  log "  file: $ftype"
  if echo "$ftype" | grep -qi "html"; then
    local snippet
    snippet=$(grep -oiE "(not found|quota exceeded|download quota|too many users|can't download|unable to download|file has been deleted|violates[^<]{0,60})" "$TMPDL" | head -2 | tr '\n' ';' | head -c 300)
    [ -z "$snippet" ] && snippet="HTML error page, $(stat -c%s "$TMPDL") bytes"
    err="host returned HTML error page: $snippet"
    log "  FAIL $base — $err"
    printf 'FAILED\t%s\t%s\n' "$base" "$err" >> "$RESULTS"
    rm -f "$TMPDL"
    return 1
  fi
  local ext=""
  case "$ftype" in
    *"RAR archive"*) ext="rar" ;;
    *"Zip archive"*) ext="zip" ;;
    *"7-zip"*) ext="7z" ;;
    *) err="unrecognized file type, not an archive: $ftype"
       log "  FAIL $base — $err"
       printf 'FAILED\t%s\t%s\n' "$base" "$err" >> "$RESULTS"
       rm -f "$TMPDL"; return 1 ;;
  esac
  local dest="$PWM/$base.$ext"
  if ! mv "$TMPDL" "$dest"; then
    err="move into pwm-free failed (quota?)"
    log "  !!! $err — ABORTING ALL DOWNLOADS"
    printf 'ABORT\t%s\t%s\n' "$base" "$err" >> "$RESULTS"
    return 3
  fi
  local bytes sha vresult
  bytes=$(stat -c%s "$dest")
  sha=$(sha256sum "$dest" | awk '{print $1}')
  if vresult=$(verify_archive "$dest" "$ext"); then
    (cd "$PWM" && sha256sum "$(basename "$dest")") >> "$MANIFEST"
    log "  OK $base.$ext bytes=$bytes sha256=${sha:0:12} verify: $vresult"
    printf 'OK\t%s\t%s\t%s\t%s\t%s\n' "$base" "$(basename "$dest")" "$bytes" "$sha" "$vresult" >> "$RESULTS"
    return 0
  else
    log "  VERIFY-FAIL $base.$ext bytes=$bytes sha256=${sha:0:12} — $vresult (file KEPT in pwm-free, no manifest line)"
    printf 'VERIFY-FAIL\t%s\t%s\t%s\t%s\t%s\n' "$base" "$(basename "$dest")" "$bytes" "$sha" "$vresult" >> "$RESULTS"
    return 1
  fi
}

# ---------- PASS 1 ----------
log "=== PASS 1: ${WORKLIST} ==="
FAILED_LIST="/tmp/hunt_failed.tsv"
: > "$FAILED_LIST"
while IFS=$'\t' read -r base url; do
  [ -z "$base" ] && continue
  process_one "$base" "$url" "pass1"
  rc=$?
  if [ $rc -eq 3 ]; then log "=== ABORTED (quota) ==="; exit 3; fi
  if [ $rc -ne 0 ]; then printf '%s\t%s\n' "$base" "$url" >> "$FAILED_LIST"; fi
  sleep 2
done < "$WORKLIST"

# ---------- RETRY PASS (once, after 3 min) ----------
if [ -s "$FAILED_LIST" ]; then
  nfail=$(wc -l < "$FAILED_LIST")
  log "=== $nfail failed in pass 1 — waiting 180s then one retry pass ==="
  sleep 180
  while IFS=$'\t' read -r base url; do
    [ -z "$base" ] && continue
    process_one "$base" "$url" "retry"
    rc=$?
    if [ $rc -eq 3 ]; then log "=== ABORTED (quota) ==="; exit 3; fi
  done < "$FAILED_LIST"
else
  log "=== pass 1 clean, no retry needed ==="
fi

log "=== DONE ==="
ok=$(grep -c '^OK' "$RESULTS" || true)
fail=$(grep -c '^FAILED' "$RESULTS" || true)
vfail=$(grep -c '^VERIFY-FAIL' "$RESULTS" || true)
log "results: OK=$ok FAILED=$fail VERIFY-FAIL=$vfail"
rm -rf "$FALLBACK_EXTRACT"
exit 0
