#!/bin/bash
# Round-3 Drive-uploads lane: stage slices in Oracle VM /dev/shm, rclone to the 5TB Drive, verify, clean.
# Idempotent: rclone copy skips what's there; re-running resumes. NEVER writes to VM disk (only /dev/shm).
set -u
WD="$HOME/workspace/landing-round2-2026-11-23/lane-drive-round3"
WS="$HOME/workspace"
LOG="$WD/upload.log"
VM="ubuntu@132.145.194.139"
SSH="ssh -o ProxyCommand=\"nc -X connect -x 198.19.0.1:3128 %h %p\" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519 -o BatchMode=yes -o StrictHostKeyChecking=accept-new"
RSYNC_E="ssh -o ProxyCommand=\"nc -X connect -x 198.19.0.1:3128 %h %p\" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519 -o BatchMode=yes -o StrictHostKeyChecking=accept-new"
STAGE="/dev/shm/drive-stage"
RCLONE="RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf /dev/shm/tbtools/rclone"
# Quota-friendly settings, proven by the 2K26 drive lane (0 quota errors).
RC_BIG="--checkers 2 --transfers 2 --tpslimit 5 --drive-pacer-min-sleep 100ms"
RC_SMALL="--checkers 4 --transfers 4 --tpslimit 8 --drive-pacer-min-sleep 100ms"

ts() { date -u "+%Y-%m-%d %H:%M:%S UTC"; }
say() { echo "[$(ts)] $*" | tee -a "$LOG"; }
fail() { say "FATAL: $*"; echo "FAILED: $*" >> "$WD/STATUS.txt"; exit 1; }

remote() { # run a command on the VM; $1 = command string
  eval "$SSH $VM '$1'" >> "$LOG" 2>&1
}

check_shm() { # $1 = bytes needed; abort if not enough headroom (need + 500MB spare)
  local need=$1
  local avail
  avail=$(eval "$SSH $VM 'df --output=avail -B1 /dev/shm | tail -1'" 2>/dev/null | tr -d '[:space:]')
  say "  /dev/shm avail: $avail B (need $need + 500MB spare)"
  [ -n "$avail" ] || fail "could not read /dev/shm on VM"
  [ "$avail" -gt $((need + 524288000)) ] || fail "/dev/shm too small: avail $avail need $need"
}

# upload_job <label> <stage_subdir> <drive_dest> <rc_opts> <expected_files> <expected_bytes>
# Assumes the stage subdir is already populated on the VM.
upload_job() {
  local label=$1 sub=$2 dest=$3 opts=$4 exp_files=$5 exp_bytes=$6
  say "=== $label: rclone copy $sub -> drive:$dest ==="
  remote "export RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf; /dev/shm/tbtools/rclone copy $STAGE/$sub drive:$dest $opts --stats-one-line --stats 60s" \
    || fail "$label rclone copy failed"
  say "=== $label: rclone check (hash verify) ==="
  remote "export RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf; /dev/shm/tbtools/rclone check $STAGE/$sub drive:$dest $opts --one-way" \
    || fail "$label rclone check FAILED (hash mismatch or missing)"
  say "=== $label: rclone size ==="
  remote "export RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf; /dev/shm/tbtools/rclone size drive:$dest"
  say "=== $label: cleanup stage ==="
  remote "rm -rf $STAGE/$sub; df -h /dev/shm | tail -1"
  say "=== $label DONE (expect $exp_files files / $exp_bytes B on Drive) ==="
}

# upload_direct <label> <vm_src_path> <drive_dest> <rc_opts> <expected_files> <expected_bytes>
# No staging (source already on VM, e.g. U5 roms).
upload_direct() {
  local label=$1 src=$2 dest=$3 opts=$4 exp_files=$5 exp_bytes=$6
  say "=== $label: rclone copy $src -> drive:$dest (direct, no staging) ==="
  remote "export RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf; /dev/shm/tbtools/rclone copy $src drive:$dest $opts --stats-one-line --stats 60s" \
    || fail "$label rclone copy failed"
  say "=== $label: rclone check (hash verify) ==="
  remote "export RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf; /dev/shm/tbtools/rclone check $src drive:$dest $opts --one-way" \
    || fail "$label rclone check FAILED"
  say "=== $label: rclone size ==="
  remote "export RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf; /dev/shm/tbtools/rclone size drive:$dest"
  say "=== $label DONE (expect $exp_files files / $exp_bytes B on Drive) ==="
}

say "DRIVE UPLOAD DRIVER START"
remote "mkdir -p $STAGE; hostname; df -h /dev/shm | tail -1" || fail "VM unreachable / cannot mkdir stage"
remote "export RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf; /dev/shm/tbtools/rclone size drive:Bannon/2K26-source" || fail "rclone sanity check failed"

PHASE="${1:-all}"

if [ "$PHASE" = "all" ] || [ "$PHASE" = "small" ]; then
  # ---- SMALL JOBS: U2 + U3 + U4 + U6 + U7 = 1,902,636,861 B staged together ----
  say "== PHASE small: staging U2/U3/U4/U6/U7 (1.90 GB) =="
  check_shm 1902636861
  say "-- rsync U2 (gallery-anim, 3697 files) --"
  rsync -a --files-from="$WD/u2-files.lst" -e "$RSYNC_E" "$WS/" "$VM:$STAGE/u2/" >> "$LOG" 2>&1 || fail "rsync U2 failed"
  say "-- rsync U3 (koc2-renders, 973 files) --"
  rsync -a -e "$RSYNC_E" "$WS/creator-koc2-renders/renders/" "$VM:$STAGE/u3/renders/" >> "$LOG" 2>&1 || fail "rsync U3 renders failed"
  rsync -a -e "$RSYNC_E" "$WS/creator-koc2-renders/obj/" "$VM:$STAGE/u3/obj/" >> "$LOG" 2>&1 || fail "rsync U3 obj failed"
  rsync -a -e "$RSYNC_E" "$WS/creator-koc2-renders/elf/" "$VM:$STAGE/u3/elf/" >> "$LOG" 2>&1 || fail "rsync U3 elf failed"
  say "-- rsync U4 (games, 9 files) --"
  rsync -a --files-from="$WD/u4-files.lst" -e "$RSYNC_E" "$WS/" "$VM:$STAGE/u4/" >> "$LOG" 2>&1 || fail "rsync U4 failed"
  say "-- rsync U6 (aki-n64 intermediates, 10153 files) --"
  rsync -a -e "$RSYNC_E" "$WS/preview-clips/aki-n64/intermediates/" "$VM:$STAGE/u6/" >> "$LOG" 2>&1 || fail "rsync U6 failed"
  say "-- rsync U7 (urban-reign intermediates, 832 files) --"
  rsync -a -e "$RSYNC_E" "$WS/preview-clips/urban-reign/intermediates/" "$VM:$STAGE/u7/" >> "$LOG" 2>&1 || fail "rsync U7 failed"
  remote "du -sb $STAGE/u2 $STAGE/u3 $STAGE/u4 $STAGE/u6 $STAGE/u7; find $STAGE/u2 $STAGE/u3 $STAGE/u4 $STAGE/u6 $STAGE/u7 -type f | wc -l"
  upload_job "U2-gallery-anim" "u2" "Bannon/gallery-anim-drive" "$RC_SMALL" 3697 460559149
  upload_job "U3-koc2-renders" "u3" "Bannon/creator-koc2-renders-drive" "$RC_SMALL" 973 304560923
  upload_job "U4-games" "u4" "Bannon/games-drive" "$RC_BIG" 9 607121634
  upload_job "U6-aki-n64-intermediates" "u6" "Bannon/aki-n64-intermediates" "$RC_SMALL" 10153 480599346
  upload_job "U7-urban-reign-intermediates" "u7" "Bannon/urban-reign-intermediates" "$RC_SMALL" 832 85738343
  say "== PHASE small DONE =="
fi

if [ "$PHASE" = "all" ] || [ "$PHASE" = "u1" ]; then
  # ---- U1: 3 slices ----
  for i in 0 1 2; do
    BYTES=$(python3 -c "import json;print(json.load(open('$WD/u1-slice$i.json'))['bytes'])")
    say "== U1 slice $i: staging ($BYTES B) =="
    check_shm "$BYTES"
    # slice list paths are dest-relative (= pwm-free-relative, except the RAR at root)
    # rsync pwm-free files from pwm-free/ root; RAR separately if in this slice.
    grep -v "^perry_saturn_2k23_tkn57.rar$" "$WD/u1-slice$i.lst" > "$WD/u1-slice$i-pwm.lst"
    rsync -a --files-from="$WD/u1-slice$i-pwm.lst" -e "$RSYNC_E" "$WS/joemashups-pull/sources/pwm-free/" "$VM:$STAGE/u1s$i/" >> "$LOG" 2>&1 || fail "rsync U1 slice $i failed"
    if grep -qx "perry_saturn_2k23_tkn57.rar" "$WD/u1-slice$i.lst"; then
      say "-- slice $i contains the perry-saturn RAR --"
      rsync -a -e "$RSYNC_E" "$WS/joemashups-pull/sources/perry-saturn-2k23-smacktalks/perry_saturn_2k23_tkn57.rar" "$VM:$STAGE/u1s$i/perry_saturn_2k23_tkn57.rar" >> "$LOG" 2>&1 || fail "rsync U1 RAR failed"
    fi
    remote "du -sb $STAGE/u1s$i; find $STAGE/u1s$i -type f | wc -l"
    # check against the slice only (dest accumulates across slices; --one-way check of slice vs dest works:
    # rclone check compares the SOURCE tree against dest — extra files in dest are ignored with --one-way)
    say "=== U1 slice $i: rclone copy -> drive:Bannon/pwm-free ==="
    remote "export RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf; /dev/shm/tbtools/rclone copy $STAGE/u1s$i drive:Bannon/pwm-free $RC_BIG --stats-one-line --stats 60s" \
      || fail "U1 slice $i rclone copy failed"
    say "=== U1 slice $i: rclone check (hash verify) ==="
    remote "export RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf; /dev/shm/tbtools/rclone check $STAGE/u1s$i drive:Bannon/pwm-free $RC_BIG --one-way" \
      || fail "U1 slice $i rclone check FAILED"
    say "=== U1 slice $i: cleanup stage ==="
    remote "rm -rf $STAGE/u1s$i; df -h /dev/shm | tail -1"
    say "=== U1 slice $i DONE ==="
  done
  say "== U1: final rclone size =="
  remote "export RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf; /dev/shm/tbtools/rclone size drive:Bannon/pwm-free"
  say "== PHASE u1 DONE (expect 615 files / 11105697383 B) =="
fi

if [ "$PHASE" = "all" ] || [ "$PHASE" = "u5" ]; then
  upload_direct "U5-arcade-roms" "/var/www/arcade/roms" "Bannon/arcade-roms" "$RC_BIG" 14 1806907389
  say "== PHASE u5 DONE =="
fi

if [ "$PHASE" = "all" ]; then
  say "== FINAL VERIFICATION: rclone size for all 7 dests =="
  for d in pwm-free gallery-anim-drive creator-koc2-renders-drive games-drive arcade-roms aki-n64-intermediates urban-reign-intermediates; do
    say "-- Bannon/$d --"
    remote "export RCLONE_CONFIG=/home/ubuntu/.config/rclone/rclone.conf; /dev/shm/tbtools/rclone size drive:Bannon/$d"
  done
  remote "ls -la $STAGE; df -h /dev/shm | tail -1; df -h / | tail -1"
  say "DRIVE UPLOAD DRIVER COMPLETE"
  echo "COMPLETE $(ts)" >> "$WD/STATUS.txt"
fi
