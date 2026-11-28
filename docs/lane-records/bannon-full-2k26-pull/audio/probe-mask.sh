#!/bin/bash
# probe-mask.sh — find which FreeArc mask form matches fg-03's stored paths
# (stored as "sound\crowds.pck"). Tries, in order:
#   1. sound/crowds.pck   (forward slash)
#   2. crowds.pck          (bare basename)
#   3. sound\crowds.pck   (backslash, exact)
# A non-matching "x" exits in ~seconds with only a "total" line (proven).
# A matching "x" walks the whole 27 GB block (~25 min) but writes the target
# (file #3, 563 KB) within ~2 min — so we kill unarc once the file verifies
# (exact size + AKPK magic), per the bf02 precedent (file complete early,
# unarc kept walking). Stops at the first matching form and records it.
set -u
umask 022
BIN_WIN="Z:\\\\data\\\\2k\\\\downloads\\\\2k26fg\\\\WWE 2K26 [FitGirl HV Repack]\\\\fg-03.bin"
BIN_LINUX="/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-03.bin"
PCK_DIR="/data/2k/extracted/2k26/sound"
LOG_DIR="/data/2k/extracted"
WINE_TEMP="$HOME/.wine/drive_c/users/ubuntu/Temp"
SHM_TEMP="/dev/shm/wine-temp-audioprobe"
TARGET="crowds.pck"
WANT=563300
log() { echo "[$(date -u +%H:%M:%S)] $*"; }
free_bytes() { df --output=avail -B1 / | tail -1; }
restore_temp() {
  if [ -L "$WINE_TEMP" ]; then
    rm -f "$WINE_TEMP"
    if [ -d "${WINE_TEMP}.real-audioprobe" ]; then mv "${WINE_TEMP}.real-audioprobe" "$WINE_TEMP"; else mkdir -p "$WINE_TEMP"; fi
  fi
  rm -rf "$SHM_TEMP"
}
trap restore_temp EXIT

FREE=$(free_bytes)
[ "$FREE" -ge 5000000000 ] || { log "FATAL: disk ${FREE} < 5G"; exit 1; }
if pgrep -f "unarc_cmd.ex[e]" >/dev/null; then log "FATAL: another unarc running"; exit 1; fi
mkdir -p "$PCK_DIR"
mkdir -p "$SHM_TEMP"
if [ -d "$WINE_TEMP" ] && [ ! -L "$WINE_TEMP" ]; then
  mv "$WINE_TEMP" "${WINE_TEMP}.real-audioprobe"; ln -s "$SHM_TEMP" "$WINE_TEMP"
fi
export WINEDEBUG=-all WINEPREFIX=/home/ubuntu/.wine
cd /home/ubuntu/.wine/drive_c || exit 1

try_form() {
  local FORM="$1"
  local TAG="$2"
  local LOG="${LOG_DIR}/probe-mask-${TAG}.log"
  rm -f "${PCK_DIR}/${TARGET}"
  log "PROBE ${TAG}: mask=[${FORM}]"
  timeout 1800 wine unarc_cmd.exe x "$BIN_WIN" -o+ "-dpZ:\\\\data\\\\2k\\\\extracted\\\\2k26" "$FORM" > "$LOG" 2>&1 &
  local UPID=$!
  local waited=0
  while kill -0 $UPID 2>/dev/null; do
    sleep 5; waited=$((waited+5))
    if [ -f "${PCK_DIR}/${TARGET}" ]; then
      local GOT=$(stat -c %s "${PCK_DIR}/${TARGET}" 2>/dev/null || echo 0)
      if [ "$GOT" = "$WANT" ] && [ "$(head -c 4 "${PCK_DIR}/${TARGET}")" = "AKPK" ]; then
        log "PROBE ${TAG}: MATCH — ${TARGET} complete (${GOT} B, AKPK) after ${waited}s; killing unarc"
        kill $UPID 2>/dev/null; sleep 2; kill -9 $UPID 2>/dev/null
        pkill -9 -f "unarc_cmd.ex[e]" 2>/dev/null; sleep 1
        wait $UPID 2>/dev/null
        echo "$FORM" > "${LOG_DIR}/probe-mask-WINNER.txt"
        log "WINNER: [${FORM}]"
        return 0
      fi
    fi
    if [ $waited -ge 300 ]; then
      log "PROBE ${TAG}: still running at 300s with no complete file — treating as no-match, killing"
      kill $UPID 2>/dev/null; sleep 2; kill -9 $UPID 2>/dev/null
      pkill -9 -f "unarc_cmd.ex[e]" 2>/dev/null; sleep 1
      wait $UPID 2>/dev/null
      return 1
    fi
  done
  wait $UPID 2>/dev/null
  if [ -f "${PCK_DIR}/${TARGET}" ] && [ "$(stat -c %s "${PCK_DIR}/${TARGET}")" = "$WANT" ]; then
    log "PROBE ${TAG}: MATCH (exited, file complete)"
    echo "$FORM" > "${LOG_DIR}/probe-mask-WINNER.txt"
    return 0
  fi
  log "PROBE ${TAG}: NO MATCH (exited in ${waited}s, no file; log tail: $(tail -2 "$LOG" | tr '\n' ' '))"
  return 1
}

try_form 'sound/crowds.pck' fwd && exit 0
try_form 'crowds.pck' bare && exit 0
try_form 'sound\crowds.pck' back && exit 0
log "PROBE: all three forms failed — no winner"
exit 1
