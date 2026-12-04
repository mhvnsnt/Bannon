#!/bin/bash
# k5 functional test for the stream-cak.sh TEMP_REDIRECTED guard (Job #0).
# Runs ENTIRELY in /tmp/k5-temp-test — NEVER touches the live Wine Temp
# symlink (owned by the running k4 bf03 pull) or /dev/shm/wine-temp-k4bf03.
# Extracts restore_temp() + log() verbatim from the VM's stream-cak.sh and
# exercises both guard branches.
set -u
T=/tmp/k5-temp-test
rm -rf "$T"; mkdir -p "$T"

# Extract log() (single line) + restore_temp() ONCE, verbatim, from the live script.
# (v1 bug: the /^log() {/,/^}/ range swallowed restore_temp too, doubling it.)
grep -E '^log\(\) ' /data/2k/extracted/stream-cak.sh > "$T/funcs.sh"
sed -n '/^restore_temp() {/,/^}/p' /data/2k/extracted/stream-cak.sh >> "$T/funcs.sh"
[ "$(grep -c 'restore_temp() {' "$T/funcs.sh")" = "1" ] || { echo "FAIL: restore_temp extracted != 1x"; exit 1; }
grep -q 'TEMP_REDIRECTED' "$T/funcs.sh" || { echo "FAIL: no guard in extracted funcs"; exit 1; }
# shellcheck disable=SC1090
source "$T/funcs.sh"

PASS=0; FAIL=0
ok()   { echo "PASS: $1"; PASS=$((PASS+1)); }
bad()  { echo "FAIL: $1"; FAIL=$((FAIL+1)); }

# ---- Test A: TEMP_REDIRECTED=0 (another lane owns the symlink) ----
# Simulate a second lane's live Temp symlink + its shm dir.
WINE_TEMP="$T/TempA"; SHM_TEMP="$T/shmA"; TEMP_REDIRECTED=0
mkdir -p "$T/realA" "$SHM_TEMP"; touch "$SHM_TEMP/spill.bin"
ln -s "$SHM_TEMP" "$WINE_TEMP"
restore_temp
[ -L "$WINE_TEMP" ] && [ "$(readlink "$WINE_TEMP")" = "$SHM_TEMP" ] \
  && ok "A1: second lane's Temp symlink SURVIVED restore_temp (flag=0)" \
  || bad "A1: symlink removed/changed with flag=0"
[ -f "$SHM_TEMP/spill.bin" ] \
  && ok "A2: second lane's shm spill SURVIVED restore_temp (flag=0)" \
  || bad "A2: shm dir removed with flag=0"

# ---- Test B: TEMP_REDIRECTED=1 (this script owns the redirect) ----
WINE_TEMP="$T/TempB"; SHM_TEMP="$T/shmB"; TEMP_REDIRECTED=1
mkdir -p "${WINE_TEMP}.real-fitgirl" "$SHM_TEMP"
echo real > "${WINE_TEMP}.real-fitgirl/keep.txt"; touch "$SHM_TEMP/spill.bin"
ln -s "$SHM_TEMP" "$WINE_TEMP"
restore_temp
[ ! -L "$WINE_TEMP" ] && [ -f "$WINE_TEMP/keep.txt" ] \
  && ok "B1: own redirect restored to real dir (flag=1)" \
  || bad "B1: own redirect NOT restored with flag=1"
[ ! -e "$SHM_TEMP" ] \
  && ok "B2: own shm dir cleaned up (flag=1)" \
  || bad "B2: own shm dir NOT cleaned with flag=1"

# ---- Test C: live Temp symlink untouched by this test ----
[ "$(readlink "$HOME/.wine/drive_c/users/ubuntu/Temp")" = "/dev/shm/wine-temp-k4bf03" ] \
  && ok "C: live k4 Temp symlink untouched" \
  || bad "C: live k4 Temp symlink CHANGED — investigate immediately"

echo "RESULT: $PASS pass, $FAIL fail"
rm -rf "$T"
[ "$FAIL" = "0" ]
