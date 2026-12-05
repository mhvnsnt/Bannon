#!/bin/bash
# DRIVE-COMPLETION lane, step 1 (synchronous): re-copy the 28 files the
# phase-1 check flagged as missing, then hash-verify exactly those 28.
# NOTE: the phase-1 "missing" flags are suspect — every one is paired with a
# 403 quota error listing its parent dir, so they may already be on Drive.
# rclone copy skips files already present with matching size/hash, so this
# is safe either way. All logs in /dev/shm (VM disk is 100% full).
set -u
export TMPDIR=/dev/shm/tmp
mkdir -p "$TMPDIR" /dev/shm/tbtools/drive-complete
cd /dev/shm/tbtools || exit 1

RCLONE=/dev/shm/tbtools/rclone
CONF=/dev/shm/tbtools/rclone.conf
SRC=/data/2k
DST=drive:Bannon/2K26-source
WORK=/dev/shm/tbtools/drive-complete
LOG="$WORK/recopy-28.log"
CHK="$WORK/recopy-28.check.log"

cat > "$WORK/missing28.txt" <<'LIST'
extracted/2k26-subsets/bakedfile01/Arena/Common/Main/00579/ibl/Global_Illumination.jsfb
extracted/2k26-subsets/bakedfile01/Arena/Common/Main/00579/ibl/illumination.gi.jsfb
extracted/2k26-subsets/bakedfile01/Arena/Commonness/Barricade/Steel_Silver/Barricade.jsfb
extracted/2k26-subsets/bakedfile01/Arena/Commonness/Barricade/Steel_Silver/groups.jsfb
extracted/2k26-subsets/bakedfile01/Arena/Commonness/Floor/00015_WrestleMania17/Floor.jsfb
extracted/2k26-subsets/bakedfile01/Arena/Commonness/Floor/00015_WrestleMania17/groups.jsfb
extracted/2k26-subsets/bakedfile01/Arena/Main/00133/00133.jsfb
extracted/2k26-subsets/bakedfile01/Arena/Stadium/Fleet_Center_Double_Banner/Fleet_Center_Double_Banner.mcd
extracted/2k26-subsets/bakedfile01/Arena/Stadium/Fleet_Center_Double_Banner/Fleet_Center_Double_Banner.mtls
extracted/2k26-subsets/bakedfile01/Arena/Stadium/Fleet_Center_Double_Banner/groups.jsfb
extracted/2k26-subsets/bakedfile01/Props/2953_HonkyT_Guitar/havok/HonkyT_Guitar.hkt
extracted/2k26-subsets/bakedfile01/Props/2953_HonkyT_Guitar/havok/HonkyT_Guitar_b.hkt
extracted/2k26-subsets/bakedfile01/Props/2953_HonkyT_Guitar/havok/HonkyT_Guitar_d.hkt
extracted/2k26-subsets/bakedfile02/Gameplay/GameplayGroup.jsfb
extracted/2k26-subsets/bakedfile03/Arena/Commonness/Barricade/CAA_Mat_NXT/Barricade.jsfb
extracted/2k26-subsets/bakedfile03/Arena/Commonness/Barricade/Modern_Black/Barricade.jsfb
extracted/2k26-subsets/bakedfile03/Arena/Commonness/Barricade/Modern_Black/Barricade_Modern_Black_CrowdFight.jsfb
extracted/2k26-subsets/bakedfile03/Arena/Commonness/Barricade/Modern_Black/Barricade_NoCrowdFighting.jsfb
extracted/2k26-subsets/bakedfile03/Arena/Commonness/Ceiling_Lighting/WM29/Ceiling_Lighting.jsfb
extracted/2k26-subsets/bakedfile03/Arena/Commonness/Wall_R/00000_Raw2014/Wall_R.jsfb
extracted/2k26-subsets/bakedfile03/Arena/Commonness/Wall_R/00000_Raw2014/groups.jsfb
extracted/2k26-subsets/bakedfile03/Features/MyCAREER/CurrentYear/Female/1651000/1651002_M.jsfb
extracted/2k26-subsets/bakedfile03/Features/MyCAREER/CurrentYear/Female/1651000/1651007_M.jsfb
extracted/2k26-subsets/bakedfile03/Props/4210_JackHammer/4210_JackHammer.mcd
extracted/2k26-subsets/bakedfile03/Props/4210_JackHammer/4210_JackHammer.mtls
extracted/2k26-subsets/bakedfile03/Props/4219_Engine_Hammer/Textures/Engine_Hammer_color.dds
extracted/2k26-subsets/bakedfile03/Props/4219_Engine_Hammer/Textures/Engine_Hammer_nrm.dds
tools/animation-converter-src/animation-converter/umbrella-app/app/animation-converter.html
LIST

echo "=== step1 start $(date -u +%FT%TZ) ===" | tee -a "$LOG"
echo "--- local existence of the 28 ---" | tee -a "$LOG"
MISSING_LOCAL=0
TOTAL=0
while IFS= read -r f; do
  if [ -f "$SRC/$f" ]; then
    SZ=$(stat -c%s "$SRC/$f")
    TOTAL=$((TOTAL + SZ))
    echo "OK $SZ $f" >> "$LOG"
  else
    echo "MISSING-LOCALLY $f" | tee -a "$LOG"
    MISSING_LOCAL=$((MISSING_LOCAL + 1))
  fi
done < "$WORK/missing28.txt"
echo "local: $((28 - MISSING_LOCAL))/28 present, total ${TOTAL} B" | tee -a "$LOG"

echo "--- rclone copy --files-from (quota-friendly) ---" | tee -a "$LOG"
"$RCLONE" --config "$CONF" copy "$SRC" "$DST" \
  --files-from "$WORK/missing28.txt" --no-traverse \
  --checkers 2 --transfers 2 --tpslimit 5 --drive-pacer-min-sleep 100ms \
  --retries 5 --retries-sleep 30s \
  --log-file "$LOG" --log-level INFO
COPY_EXIT=$?
echo "RECOPY EXIT: $COPY_EXIT" | tee -a "$LOG"

echo "--- rclone check --files-from (hash-verify the 28) ---" | tee -a "$CHK"
"$RCLONE" --config "$CONF" check "$SRC" "$DST" \
  --files-from "$WORK/missing28.txt" --no-traverse \
  --checkers 2 --tpslimit 5 --drive-pacer-min-sleep 100ms \
  --retries 3 --retries-sleep 30s \
  --log-file "$CHK" --log-level INFO
CHECK_EXIT=$?
echo "RECHECK-28 EXIT: $CHECK_EXIT" | tee -a "$CHK"

echo "=== step1 done $(date -u +%FT%TZ) copy=$COPY_EXIT check=$CHECK_EXIT ===" | tee -a "$LOG"
grep -E "NOTICE: .* (missing|differences|matching|errors)" "$CHK" || true
grep -E "Transferred:|Checks:|Errors:" "$CHK" | tail -3 || true
grep -E "Transferred:|Checks:|Errors:" "$LOG" | tail -3 || true
