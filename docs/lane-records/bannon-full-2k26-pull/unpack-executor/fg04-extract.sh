#!/bin/bash
# fg04-extract.sh — extract ALL of fg-04.bin (166 files, 784,665,539 B),
# verify, and catalog (name, size, sha256). Lane (k), 2026-11-22.
# Adapted from the proven stream-cak.sh template; fg-04 is NOT a CAK
# (no FDIR check, no cak catalog) and has NO bf51 corruption — its "t"
# run exited 0, so "x" should exit 0.
#
# Usage: bash fg04-extract.sh
# Output dir: /data/2k/extracted/fg04/
# Catalog:    /data/2k/extracted/fg04-catalog.tsv (path<TAB>size<TAB>sha256)
#             /data/2k/extracted/fg04-manifest.json
# Log:        run under tmux, output to /data/2k/extracted/fg04-extract.log
#
# Gates: disk >= max(0.79 GB + 2 GB, 5 GB); no other unarc running;
# fg-04.bin present; toolchain present. Launch via tmux (wineserver
# holds SSH pipes open forever).
set -u
umask 022

BIN="fg-04"
BIN_WIN='Z:\data\2k\downloads\2k26fg\WWE 2K26 [FitGirl HV Repack]\fg-04.bin'
BIN_LINUX="/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-04.bin"
OUT_DIR="/data/2k/extracted/fg04"
LOG_DIR="/data/2k/extracted"
UNARC_LOG="${LOG_DIR}/unarc-fg04.log"
CATALOG_TSV="${LOG_DIR}/fg04-catalog.tsv"
MANIFEST_JSON="${LOG_DIR}/fg04-manifest.json"
WINE_TEMP="$HOME/.wine/drive_c/users/ubuntu/Temp"
SHM_TEMP="/dev/shm/wine-temp-fg04"
EXPECTED_FILES=166
EXPECTED_BYTES=784665539
EXPECTED_EXE=708933592

log() { echo "[$(date -u +%H:%M:%S)] $*"; }
die() { log "FATAL: $*"; exit 1; }
free_bytes() { df --output=avail -B1 / | tail -1; }

restore_temp() {
  if [ -L "$WINE_TEMP" ]; then
    rm -f "$WINE_TEMP"
    if [ -d "${WINE_TEMP}.real-fg04" ]; then mv "${WINE_TEMP}.real-fg04" "$WINE_TEMP"; else mkdir -p "$WINE_TEMP"; fi
    log "Wine Temp restored to real dir"
  fi
  rm -rf "$SHM_TEMP"
}
trap restore_temp EXIT

log "=== PHASE 0: gates (fg-04, expect ${EXPECTED_FILES} files, ${EXPECTED_BYTES} B) ==="
NEED=5000000000
FREE=$(free_bytes)
log "free disk: ${FREE} B (need >= ${NEED} B)"
[ "$FREE" -ge "$NEED" ] || die "disk gate failed: ${FREE} < ${NEED}"
[ -f "$BIN_LINUX" ] || die "bin not found: $BIN_LINUX"
for f in "$HOME/.wine/drive_c/unarc_cmd.exe" "$HOME/.wine/drive_c/arc.ini"; do
  [ -f "$f" ] || die "missing required file: $f"
done
command -v wine >/dev/null || die "wine not found"
if pgrep -f "unarc_cmd.exe" >/dev/null; then
  die "another unarc job is running — one at a time (RAM contention lesson)"
fi
log "gates OK"

log "=== PHASE 1: redirect Wine Temp to /dev/shm ==="
mkdir -p "$SHM_TEMP"
if [ -d "$WINE_TEMP" ] && [ ! -L "$WINE_TEMP" ]; then
  mv "$WINE_TEMP" "${WINE_TEMP}.real-fg04"
  ln -s "$SHM_TEMP" "$WINE_TEMP"
  log "Temp redirected to $SHM_TEMP (restored on exit by trap)"
else
  log "Temp already a link or missing; leaving as-is"
fi

log "=== PHASE 2: extract fg-04 (unfiltered x) ==="
mkdir -p "$OUT_DIR"
if [ -f "$OUT_DIR/WWE2K26_x64.exe" ] && [ "$(stat -c %s "$OUT_DIR/WWE2K26_x64.exe")" = "$EXPECTED_EXE" ]; then
  log "exe already present with exact size — skipping unarc"
else
  export WINEDEBUG=-all
  export WINEPREFIX=/home/ubuntu/.wine
  cd /home/ubuntu/.wine/drive_c || die "cannot cd to wine C:"
  timeout 3600 wine unarc_cmd.exe x "$BIN_WIN" -o+ "-dpZ:\data\2k\extracted\fg04" \
    > "$UNARC_LOG" 2>&1
  UNARC_EXIT=$?
  echo "extract exit: $UNARC_EXIT" >> "$UNARC_LOG"
  log "unarc exit: $UNARC_EXIT (log: $UNARC_LOG)"
  [ "$UNARC_EXIT" = "0" ] || log "WARNING: unarc exit was $UNARC_EXIT (expected 0 for fg-04) — verifying files anyway"
fi
log "free disk now: $(free_bytes) B"

log "=== PHASE 3: verify ==="
GOT_FILES=$(find "$OUT_DIR" -type f | wc -l)
GOT_BYTES=$(find "$OUT_DIR" -type f -printf "%s\n" | awk '{s+=$1} END {print s}')
log "files: ${GOT_FILES} (expect ${EXPECTED_FILES}); bytes: ${GOT_BYTES} (expect ${EXPECTED_BYTES})"
[ "$GOT_FILES" = "$EXPECTED_FILES" ] || die "file count wrong: got $GOT_FILES, want $EXPECTED_FILES"
[ "$GOT_BYTES" = "$EXPECTED_BYTES" ] || die "byte total wrong: got $GOT_BYTES, want $EXPECTED_BYTES"
[ -f "$OUT_DIR/WWE2K26_x64.exe" ] || die "exe missing"
[ "$(stat -c %s "$OUT_DIR/WWE2K26_x64.exe")" = "$EXPECTED_EXE" ] || die "exe size wrong"
log "verified: ${EXPECTED_FILES} files, ${EXPECTED_BYTES} bytes, exe exact"

log "=== PHASE 4: catalog (sha256) ==="
cd "$OUT_DIR" || die "cannot cd to $OUT_DIR"
find . -type f | sort | while read -r f; do
  rel="${f#./}"
  sz=$(stat -c %s "$f")
  sha=$(sha256sum "$f" | cut -d' ' -f1)
  printf '%s\t%s\t%s\n' "$rel" "$sz" "$sha"
done > "$CATALOG_TSV"
log "catalog written: $CATALOG_TSV ($(wc -l < "$CATALOG_TSV") rows)"
python3 - "$CATALOG_TSV" "$MANIFEST_JSON" <<'EOF'
import json, sys
tsv, out = sys.argv[1], sys.argv[2]
files = []
for line in open(tsv):
    path, size, sha = line.rstrip("\n").split("\t")
    files.append({"path": path, "size": int(size), "sha256": sha})
man = {"source": "fg-04.bin (WWE 2K26 [FitGirl HV Repack], v1.06)",
       "files": len(files),
       "total_bytes": sum(f["size"] for f in files),
       "entries": files}
json.dump(man, open(out, "w"), indent=1)
print("manifest written:", out, len(files), "entries")
EOF
log "DONE: fg-04 extracted + catalogued at $OUT_DIR"
log "free disk now: $(free_bytes) B"
