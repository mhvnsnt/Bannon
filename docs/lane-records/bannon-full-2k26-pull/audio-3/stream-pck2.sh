# stream-pck2.sh — lane (d2) selective fg-03 pulls (batches A/B/C/D),
# extended by lane (d3) with batches E/F/G/H/I/J/K (same gates/method).
# Adapted from lane (d)'s stream-pck.sh (same gates, Wine Temp handling,
# one-unarc-at-a-time rule, output to a FILE never through SSH).
# MASK RULE (probe-proven): BARE BASENAMES match; sound/... paths do NOT.
# unarc_cmd.exe passes max 12 args: x + bin + -o+ + -dp + 8 masks max.
#
# Run on the VM in tmux: tmux new-session -d -s audio2-fg03 \
#   'bash /data/2k/extracted/stream-pck2.sh batchE > /data/2k/extracted/audio2-fg03-batchE.log 2>&1'
set -u
umask 022

BATCH="${1:?usage: stream-pck2.sh <batchA|batchB|batchC|batchD|batchE|batchF|batchG|batchH|batchI|batchJ|batchK>}"
BIN="fg-03"
STAGE_DIR="/data/2k/extracted/2k26"
PCK_DIR="${STAGE_DIR}/sound"
BIN_WIN="Z:\\\\data\\\\2k\\\\downloads\\\\2k26fg\\\\WWE 2K26 [FitGirl HV Repack]\\\\${BIN}.bin"
BIN_LINUX="/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/${BIN}.bin"
LOG_DIR="/data/2k/extracted"
UNARC_LOG="${LOG_DIR}/unarc-fg03-audio2-${BATCH}.log"
STAGE_LOG="${LOG_DIR}/audio-staged.log"
WINE_TEMP="$HOME/.wine/drive_c/users/ubuntu/Temp"
SHM_TEMP="/dev/shm/wine-temp-audio2"

# masks = BARE BASENAMES. expected: "leaf:size" from fg03-full-inventory.json
if [ "$BATCH" = "batchA" ]; then
  # ~390 MB: chants + superstar VO + small commentary probe + ps bank header
  # + more themes + bell-hunt game_mode pack
  MASKS=(crowdchants_lines_1.pck ssvo_lines_1.pck lines_tsms.pck lines_ps.pck music_3.pck game_mode_2.pck)
  EXPECTED=(
    "crowdchants_lines_1.pck:86554661" "ssvo_lines_1.pck:95903506" "lines_tsms.pck:9918688"
    "lines_ps.pck:6487747" "music_3.pck:129645554" "game_mode_2.pck:61302649"
  )
elif [ "$BATCH" = "batchB" ]; then
  # ~459 MB: first English commentary stream pack + smallest psms pack
  MASKS=(lines_1.pck lines_psms_1.pck)
  EXPECTED=(
    "lines_1.pck:335858985" "lines_psms_1.pck:123072350"
  )
elif [ "$BATCH" = "batchC" ]; then
  # ~477 MB: second commentary pack + more themes
  MASKS=(lines_2.pck music_5.pck)
  EXPECTED=(
    "lines_2.pck:290883084" "music_5.pck:186072475"
  )
elif [ "$BATCH" = "batchD" ]; then
  # ~404 MB: standalone commentary packs (bank+streams in one file, no _1)
  MASKS=(lines_bs.pck lines_ts.pck)
  EXPECTED=(
    "lines_bs.pck:254807206" "lines_ts.pck:148810206"
  )
elif [ "$BATCH" = "batchE" ]; then
  # d3 ~463 MB: commentary pack 3 + themes pack 6
  MASKS=(lines_3.pck music_6.pck)
  EXPECTED=(
    "lines_3.pck:285150014" "music_6.pck:177752065"
  )
elif [ "$BATCH" = "batchF" ]; then
  # d3 ~412 MB: themes pack 4
  MASKS=(music_4.pck)
  EXPECTED=(
    "music_4.pck:411753214"
  )
elif [ "$BATCH" = "batchG" ]; then
  # d3 ~504 MB: themes packs 7 + 8
  MASKS=(music_7.pck music_8.pck)
  EXPECTED=(
    "music_7.pck:290781153" "music_8.pck:212724034"
  )
elif [ "$BATCH" = "batchH" ]; then
  # d3 ~482 MB: game_mode 1 + 3 + 4 (bell variants + mode audio)
  MASKS=(game_mode_1.pck game_mode_3.pck game_mode_4.pck)
  EXPECTED=(
    "game_mode_1.pck:359029822" "game_mode_3.pck:63299552" "game_mode_4.pck:59959241"
  )
elif [ "$BATCH" = "batchI" ]; then
  # d3 ~258 MB: game_mode 5 + 6 + 7 + 8 (bell variants + mode audio)
  MASKS=(game_mode_5.pck game_mode_6.pck game_mode_7.pck game_mode_8.pck)
  EXPECTED=(
    "game_mode_5.pck:62826314" "game_mode_6.pck:61489677" "game_mode_7.pck:64558722" "game_mode_8.pck:68674313"
  )
elif [ "$BATCH" = "batchJ" ]; then
  # d3 ~516 MB: play-by-play commentary pack 1
  MASKS=(lines_ps_1.pck)
  EXPECTED=(
    "lines_ps_1.pck:516306453"
  )
elif [ "$BATCH" = "batchK" ]; then
  # d3 ~232 MB: standalone commentary pack (tses)
  MASKS=(lines_tses.pck)
  EXPECTED=(
    "lines_tses.pck:231506681"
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
    if [ -d "${WINE_TEMP}.real-audio2" ]; then mv "${WINE_TEMP}.real-audio2" "$WINE_TEMP"; else mkdir -p "$WINE_TEMP"; fi
    log "Wine Temp restored to real dir"
  fi
  rm -rf "$SHM_TEMP"
}
trap restore_temp EXIT

# ---------------- phase 0: gates ----------------
log "=== PHASE 0: gates (fg-03 audio2 ${BATCH}, ${#MASKS[@]} files) ==="
# d8 2026-11-23: NEED lowered 5 GB -> 3 GB for the v7 run (J/K are small
# packs, 516/232 MB; VM disk sits at ~4 GB free). The 5 GB gate was for
# big CAK-scale pulls. Do NOT raise it back without a disk check.
NEED=3000000000
FREE=$(free_bytes)
log "free disk: ${FREE} B (need >= ${NEED} B)"
[ "$FREE" -ge "$NEED" ] || die "disk gate failed: ${FREE} < ${NEED}. Do not run until disk relief lands."
[ -f "$BIN_LINUX" ] || die "bin not found: $BIN_LINUX"
for f in "$HOME/.wine/drive_c/unarc_cmd.exe" "$HOME/.wine/drive_c/arc.ini"; do
  [ -f "$f" ] || die "missing required file: $f"
done
command -v wine >/dev/null || die "wine not found"
if pgrep -f "unarc_cmd.ex[e]" >/dev/null; then
  die "another unarc job is running — one at a time (queue behind it and retry)"
fi
mkdir -p "$PCK_DIR"
log "gates OK"

# ---------------- phase 1: Temp -> /dev/shm ----------------
log "=== PHASE 1: redirect Wine Temp to /dev/shm ==="
mkdir -p "$SHM_TEMP"
if [ -d "$WINE_TEMP" ] && [ ! -L "$WINE_TEMP" ]; then
  mv "$WINE_TEMP" "${WINE_TEMP}.real-audio2"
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
log "DONE: fg-03 audio2 ${BATCH} extracted to $PCK_DIR (KEPT — lane staging)"
