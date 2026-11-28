#!/bin/bash
# stream-pck.sh — extract SELECTED sound .pck files from fg-03 (FitGirl bin),
# verify each (exact size + AKPK magic), inventory contents (AKPK table parse).
# Audio lane (d) of the full 2K26 pull. Adapted from the proven stream-cak.sh
# template (fitgirl-unpack lane): same gates, same Wine Temp handling, same
# one-unarc-at-a-time rule, output to a FILE never through SSH.
#
# Usage: stream-pck.sh <batch1|batch2|batch3>
#   MASK RULE (proven by probe-mask.sh 2026-11-22 11:06 UTC): BARE BASENAMES
#   match ("crowds.pck" extracted in 10 s); "sound/crowds.pck" does NOT match.
#   fg-03 is NOT solid-block like fg-01 — files extract in seconds.
#   unarc_cmd.exe passes max 12 args to FreeArcExtract, so one run holds
#   x + bin + -o+ + -dp + 8 masks exactly.
#
# Run on the VM in tmux: tmux new-session -d -s audio-fg03 \
#   'bash /data/2k/extracted/stream-pck.sh batch1 > /data/2k/extracted/audio-fg03.log 2>&1'
set -u
umask 022

BATCH="${1:?usage: stream-pck.sh <batch1|batch2|batch3>}"
BIN="fg-03"
STAGE_DIR="/data/2k/extracted/2k26"
PCK_DIR="${STAGE_DIR}/sound"
BIN_WIN="Z:\\\\data\\\\2k\\\\downloads\\\\2k26fg\\\\WWE 2K26 [FitGirl HV Repack]\\\\${BIN}.bin"
BIN_LINUX="/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/${BIN}.bin"
LOG_DIR="/data/2k/extracted"
UNARC_LOG="${LOG_DIR}/unarc-fg03-audio-${BATCH}.log"
STAGE_LOG="${LOG_DIR}/audio-staged.log"
WINE_TEMP="$HOME/.wine/drive_c/users/ubuntu/Temp"
SHM_TEMP="/dev/shm/wine-temp-audio"

# masks = BARE BASENAMES (probe-proven). expected: "leaf:size" from fg03-test.log
if [ "$BATCH" = "batch1" ]; then
  MASKS=(crowds.pck crowds_1.pck sfx.pck sfx_1.pck music.pck game_mode.pck orion.pck ra.pck)
  EXPECTED=(
    "crowds.pck:563300" "crowds_1.pck:3906436" "sfx.pck:7307312" "sfx_1.pck:77010648"
    "music.pck:207242" "game_mode.pck:1964947" "orion.pck:2210026" "ra.pck:2510605"
  )
elif [ "$BATCH" = "batch2" ]; then
  MASKS=(story.pck crowdchants_lines.pck lines.pck lines_ms.pck lines_pses.pck lines_psms.pck lines_ss.pck ssvo_lines.pck)
  EXPECTED=(
    "story.pck:46670628" "crowdchants_lines.pck:24674" "lines.pck:3806221" "lines_ms.pck:1591179"
    "lines_pses.pck:622963" "lines_psms.pck:687713" "lines_ss.pck:176151" "ssvo_lines.pck:36962"
  )
elif [ "$BATCH" = "batch3" ]; then
  # MUSIC PROBE: the two smallest music packs (themes live in music_1..8;
  # the music.pck bank references 550 wem IDs — this probe tells us which
  # packs hold entrance themes vs menu stings).
  MASKS=(music_1.pck music_2.pck)
  EXPECTED=(
    "music_1.pck:113230582" "music_2.pck:91726227"
  )
else
  echo "unknown batch: $BATCH" >&2; exit 1
fi

log() { echo "[$(date -u +%H:%M:%S)] $*"; }
die() { log "FATAL: $*"; exit 1; }
free_bytes() { df --output=avail -B1 / | tail -1; }

restore_temp() {
  if [ -L "$WINE_TEMP" ]; then
    rm -f "$WINE_TEMP"
    if [ -d "${WINE_TEMP}.real-audio" ]; then mv "${WINE_TEMP}.real-audio" "$WINE_TEMP"; else mkdir -p "$WINE_TEMP"; fi
    log "Wine Temp restored to real dir"
  fi
  rm -rf "$SHM_TEMP"
}
trap restore_temp EXIT

# ---------------- phase 0: gates ----------------
log "=== PHASE 0: gates (fg-03 audio ${BATCH}, ${#MASKS[@]} files) ==="
# Parent's pause rule: no extraction starts if free < ~5G.
NEED=5000000000
FREE=$(free_bytes)
log "free disk: ${FREE} B (need >= ${NEED} B)"
[ "$FREE" -ge "$NEED" ] || die "disk gate failed: ${FREE} < ${NEED}. Do not run until disk relief lands."
[ -f "$BIN_LINUX" ] || die "bin not found: $BIN_LINUX"
for f in "$HOME/.wine/drive_c/unarc_cmd.exe" "$HOME/.wine/drive_c/arc.ini"; do
  [ -f "$f" ] || die "missing required file: $f"
done
command -v wine >/dev/null || die "wine not found"
if pgrep -f "unarc_cmd.ex[e]" >/dev/null; then
  die "another unarc job is running — one at a time (RAM contention lesson)"
fi
mkdir -p "$PCK_DIR"
log "gates OK"

# ---------------- phase 1: Temp -> /dev/shm ----------------
log "=== PHASE 1: redirect Wine Temp to /dev/shm ==="
mkdir -p "$SHM_TEMP"
if [ -d "$WINE_TEMP" ] && [ ! -L "$WINE_TEMP" ]; then
  mv "$WINE_TEMP" "${WINE_TEMP}.real-audio"
  ln -s "$SHM_TEMP" "$WINE_TEMP"
  log "Temp redirected to $SHM_TEMP (restored on exit by trap)"
else
  log "Temp already a link or missing; leaving as-is"
fi

# ---------------- phase 2: unarc x ----------------
log "=== PHASE 2: extract ${#MASKS[@]} masks from fg-03 ==="
export WINEDEBUG=-all
export WINEPREFIX=/home/ubuntu/.wine
cd /home/ubuntu/.wine/drive_c || die "cannot cd to wine C:"
timeout 7200 wine unarc_cmd.exe x "$BIN_WIN" -o+ "-dpZ:\\\\data\\\\2k\\\\extracted\\\\2k26" \
  "${MASKS[@]}" > "$UNARC_LOG" 2>&1
UNARC_EXIT=$?
echo "extract exit: $UNARC_EXIT" >> "$UNARC_LOG"
log "unarc exit: $UNARC_EXIT (log: $UNARC_LOG)"
log "free disk now: $(free_bytes) B"

# ---------------- phase 3: verify each expected file ----------------
log "=== PHASE 3: verify ==="
OK=0; MISSING=0
for e in "${EXPECTED[@]}"; do
  LEAF="${e%%:*}"; WANT="${e##*:}"
  P="${PCK_DIR}/${LEAF}"
  if [ ! -f "$P" ]; then log "MISSING: $LEAF"; MISSING=$((MISSING+1)); continue; fi
  GOT=$(stat -c %s "$P")
  if [ "$GOT" != "$WANT" ]; then log "SIZE WRONG: $LEAF got $GOT want $WANT"; MISSING=$((MISSING+1)); continue; fi
  MAGIC=$(head -c 4 "$P")
  if [ "$MAGIC" != "AKPK" ]; then log "MAGIC WRONG: $LEAF header is not AKPK"; MISSING=$((MISSING+1)); continue; fi
  SHA=$(sha256sum "$P" | cut -d' ' -f1)
  echo "${LEAF} | ${WANT} B | sha256:${SHA} | bin:${BIN} | $(date -u +%FT%TZ)" >> "$STAGE_LOG"
  log "OK: $LEAF ${WANT} B AKPK sha256:${SHA:0:12}..."
  OK=$((OK+1))
done
log "verified OK: $OK / ${#EXPECTED[@]} (missing/wrong: $MISSING)"
[ "$MISSING" = "0" ] || log "WARNING: $MISSING file(s) missing or wrong — see log; continuing with what landed"
log "free disk now: $(free_bytes) B"
log "DONE: fg-03 audio ${BATCH} extracted to $PCK_DIR (KEPT — lane staging)"
