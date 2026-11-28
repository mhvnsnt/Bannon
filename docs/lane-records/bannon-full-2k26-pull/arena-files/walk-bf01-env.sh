#!/bin/bash
# walk-bf01-env.sh — walk the 149 bf01 Environment .jsfb files (PR #2c-2)
# into decoded/raw-ps-bf01/ (PropsSets) + decoded/raw-env-bf01/ (rest).
# Skip-if-exists: safe to re-run. Run from the workdir.
set -u
WD="$(cd "$(dirname "$0")" && pwd)"
SRC="$WD/sources/bf01/Environment"
WALK="$WD/tools/jsfb-walk.js"
PS="$WD/decoded/raw-ps-bf01"
ENV="$WD/decoded/raw-env-bf01"
mkdir -p "$PS" "$ENV"
n=0; skipped=0; failed=0
walk_one() { # $1 = src file, $2 = dest file
  if [ -f "$2" ]; then skipped=$((skipped+1)); return; fi
  if node "$WALK" "$1" "$2" >/dev/null 2>&1; then n=$((n+1));
  else echo "WALK FAILED: $1"; failed=$((failed+1)); fi
}
# PropsSets (106): PropsSet/<stem>.jsfb -> Environment_PropsSet_<stem>.json
for f in "$SRC"/PropsSet/*.jsfb; do
  [ -f "$f" ] || continue
  stem="$(basename "$f" .jsfb)"
  walk_one "$f" "$PS/Environment_PropsSet_${stem}.json"
done
for f in "$SRC"/PropsSet/Deprecated_PropSets/*.jsfb; do
  [ -f "$f" ] || continue
  stem="$(basename "$f" .jsfb)"
  walk_one "$f" "$PS/Environment_PropsSet_Deprecated_${stem}.json"
done
# CAA templates (15)
for f in "$SRC"/CAA_ArenaDefs/*.jsfb; do
  [ -f "$f" ] || continue
  stem="$(basename "$f" .jsfb)"
  walk_one "$f" "$ENV/CAA_${stem}.json"
done
# GameAreaCollisions (21)
for f in "$SRC"/GameAreaCollisions/*.jsfb; do
  [ -f "$f" ] || continue
  stem="$(basename "$f" .jsfb)"
  walk_one "$f" "$ENV/GAC_${stem}.json"
done
# EnvironmentSetup (2)
for f in "$SRC"/EnvironmentSetup/*.jsfb; do
  [ -f "$f" ] || continue
  stem="$(basename "$f" .jsfb)"
  walk_one "$f" "$ENV/EnvSetup_${stem}.json"
done
# ParticleSet (2)
for f in "$SRC"/ParticleSet/*.jsfb; do
  [ -f "$f" ] || continue
  stem="$(basename "$f" .jsfb)"
  walk_one "$f" "$ENV/${stem}.json"
done
# Arena_Common + ColorOverrides
for f in "$SRC"/ArenaDefs/Arena_Common.jsfb "$SRC"/ArenaDefs/ColorOverrides.jsfb; do
  [ -f "$f" ] || continue
  stem="$(basename "$f" .jsfb)"
  walk_one "$f" "$ENV/${stem}.json"
done
# Inferno (bf01 copy)
[ -f "$SRC/Match_Types/Inferno/Inferno_Match.jsfb" ] && \
  walk_one "$SRC/Match_Types/Inferno/Inferno_Match.jsfb" "$ENV/Inferno_Match.json"
echo "walked: $n, skipped (exists): $skipped, failed: $failed"
echo "raw-ps-bf01 files: $(ls "$PS" | wc -l) (expect 106)"
echo "raw-env-bf01 files: $(ls "$ENV" | wc -l) (expect 43)"
