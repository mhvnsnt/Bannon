#!/bin/bash
# fitgirl-sequence.sh — autonomous post-fg02 sequence for the FitGirl unpack lane.
# Runs in tmux on the Oracle VM. Waits for the fg-02 "t" run to finish, then:
#   1. fg-03 "t" (enumerate 91 files + integrity, no disk writes)
#   2. fg-04 "t" (enumerate fg-04's contents + integrity, no disk writes)
#   3. bf02 extract + catalog (KEEP — 5.3 MB)
#   4. bf50 extract + catalog (KEEP — 6.4 KB)
#   5. bf01 extract + catalog (DELETE after catalog — streaming)
# Each extraction gates on disk itself (stream-cak.sh); a failed gate skips
# that step and the sequence continues. bf51/bf100/fg-02 CAKs are NOT in this
# sequence — they need the disk expansion (14.89G+/24.26G free).
# Logs to /data/2k/extracted/fitgirl-sequence.log. Poll it from SSH.
set -u
umask 022
LOG="/data/2k/extracted/fitgirl-sequence.log"
BIN_DIR_WIN="Z:\\data\\2k\\downloads\\2k26fg\\WWE 2K26 [FitGirl HV Repack]"
export WINEDEBUG=-all
export WINEPREFIX=/home/ubuntu/.wine
log() { echo "[$(date -u +%FT%TZ)] $*" | tee -a "$LOG"; }
: > "$LOG"
log "sequence started — waiting for the fg-02 t run to finish"
for _ in $(seq 1 180); do
  pgrep -f "[u]narc_cmd.exe" >/dev/null || break
  sleep 60
done
if pgrep -f "[u]narc_cmd.exe" >/dev/null; then
  log "FATAL: an unarc job is still running after 3h — aborting sequence"
  exit 1
fi
log "unarc slot free — starting fg-03 t"
cd /home/ubuntu/.wine/drive_c || exit 1
timeout 7200 wine unarc_cmd.exe t "${BIN_DIR_WIN}\\fg-03.bin" > /data/2k/extracted/fg03-test.log 2>&1
log "fg-03 t exit: $? (log /data/2k/extracted/fg03-test.log)"
timeout 1800 wine unarc_cmd.exe t "${BIN_DIR_WIN}\\fg-04.bin" > /data/2k/extracted/fg04-test.log 2>&1
log "fg-04 t exit: $? (log /data/2k/extracted/fg04-test.log)"
bash /data/2k/extracted/stream-cak.sh fg-01 bakedfile02.cak 5298173 keep >> "$LOG" 2>&1
log "bf02 stream exit: $?"
bash /data/2k/extracted/stream-cak.sh fg-01 bakedfile50.cak 6408 keep >> "$LOG" 2>&1
log "bf50 stream exit: $?"
bash /data/2k/extracted/stream-cak.sh fg-01 bakedfile01.cak 4316569388 delete >> "$LOG" 2>&1
log "bf01 stream exit: $?"
log "SEQUENCE DONE"
df -h / | tail -1 >> "$LOG"
