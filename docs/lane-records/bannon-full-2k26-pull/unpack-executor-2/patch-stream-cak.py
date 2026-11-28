#!/usr/bin/env python3
"""Patch /data/2k/extracted/stream-cak.sh with the TEMP_REDIRECTED guard
(same fix as pull-bf01-only.sh, lane (k)). Run ON the VM.

Changes:
  1. Add TEMP_REDIRECTED=0 next to SHM_TEMP.
  2. restore_temp(): only touch the Temp symlink / shm dir if THIS script
     created the redirect (TEMP_REDIRECTED=1). Another lane's live Temp
     symlink must survive this script's exit.
  3. Phase 1: set TEMP_REDIRECTED=1 when we create the redirect.
"""
import sys

PATH = "/data/2k/extracted/stream-cak.sh"

with open(PATH) as f:
    src = f.read()

orig = src

# 1. flag declaration
old1 = 'SHM_TEMP="/dev/shm/wine-temp-fitgirl"\n'
new1 = 'SHM_TEMP="/dev/shm/wine-temp-fitgirl"\nTEMP_REDIRECTED=0\n'
assert src.count(old1) == 1, "flag anchor not found exactly once"
src = src.replace(old1, new1)

# 2. guarded restore_temp
old2 = """restore_temp() {
  if [ -L "$WINE_TEMP" ]; then
    rm -f "$WINE_TEMP"
    if [ -d "${WINE_TEMP}.real-fitgirl" ]; then mv "${WINE_TEMP}.real-fitgirl" "$WINE_TEMP"; else mkdir -p "$WINE_TEMP"; fi
    log "Wine Temp restored to real dir"
  fi
  rm -rf "$SHM_TEMP"
}"""
new2 = """restore_temp() {
  # ONLY restore if THIS script created the redirect. Another lane's
  # run may own the Temp symlink concurrently (2026-11-22 18:00: lane
  # (k)'s pull2 exit trap removed lane (d2)'s live Temp symlink).
  # (k2 fix 2026-11-22, same TEMP_REDIRECTED guard as pull-bf01-only.sh.)
  if [ "$TEMP_REDIRECTED" = "1" ] && [ -L "$WINE_TEMP" ]; then
    rm -f "$WINE_TEMP"
    if [ -d "${WINE_TEMP}.real-fitgirl" ]; then mv "${WINE_TEMP}.real-fitgirl" "$WINE_TEMP"; else mkdir -p "$WINE_TEMP"; fi
    log "Wine Temp restored to real dir"
  fi
  if [ "$TEMP_REDIRECTED" = "1" ]; then
    rm -rf "$SHM_TEMP"
  fi
}"""
assert src.count(old2) == 1, "restore_temp anchor not found exactly once"
src = src.replace(old2, new2)

# 3. set the flag when we create the redirect
old3 = """  mv "$WINE_TEMP" "${WINE_TEMP}.real-fitgirl"
  ln -s "$SHM_TEMP" "$WINE_TEMP"
  log "Temp redirected to $SHM_TEMP (restored on exit by trap)\""""
new3 = """  mv "$WINE_TEMP" "${WINE_TEMP}.real-fitgirl"
  ln -s "$SHM_TEMP" "$WINE_TEMP"
  TEMP_REDIRECTED=1
  log "Temp redirected to $SHM_TEMP (restored on exit by trap)\""""
assert src.count(old3) == 1, "phase-1 anchor not found exactly once"
src = src.replace(old3, new3)

assert src != orig, "no changes made"
with open(PATH, "w") as f:
    f.write(src)
print("patched OK")
