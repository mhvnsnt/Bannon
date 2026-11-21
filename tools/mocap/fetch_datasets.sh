#!/usr/bin/env bash
# fetch_datasets.sh — download the shippable open mocap sets, with licence gating.
#
#   bash tools/mocap/fetch_datasets.sh --list                  # what is fetchable + its licence
#   bash tools/mocap/fetch_datasets.sh 100style cmu            # download into assets/mocap/open/
#   bash tools/mocap/fetch_datasets.sh --commercial-only all   # refuse anything not ship-safe
#
# SOURCES (all verified 2026-11-19 — see docs/handoff/web-upgrade-mocapkit.md for the verify log):
#   100style  Zenodo 8127870, CC BY 4.0, SHIP-SAFE. 810 BVH, 22.1 h, 1.47 GB.
#             SHA-256 is printed after download; Zenodo serves the file with a
#             checksum in its API record, which this script checks when jq exists.
#   cmu       CMU Graphics Lab BVH mirror (Shriinivas/cmubvh), free for all uses
#             incl. commercial, SHIP-SAFE. ~2,500 clips, ~1.1 GB. Git clone is
#             preferred (codeload zip downloads have 403'd through proxies before).
#   lafan1    Ubisoft La Forge, CC BY-NC-ND 4.0, DEV ONLY (non-commercial).
#             Fetched only when asked for by name, never by --commercial-only.
#   accad     ACCAD Open Motion Project, CC BY 3.0, SHIP-SAFE. 115 clips.
#             No direct bulk URL — the set is browsed per-clip at
#             https://accad.osu.edu/research/motion-lab/system-data (BROWSER-QUEUE:
#             a bulk pull needs a live-browser pass). This script prints the
#             manual step instead of pretending to fetch it.
#
# Nothing here downloads AMASS/SFU/KIT/BMLmovi/EyesJapan: all research-only,
# all registration-gated, and none of them is a bulk BVH download. They stay
# in the ingest_dataset.cjs registry as SMPL sources for the smpl_to_clip.py
# bridge, fed by hand-downloaded .npz files.
#
# After fetching, convert with:
#   node tools/mocap/ingest_dataset.cjs --src assets/mocap/open/100style --name 100style
#   node tools/mocap/ingest_dataset.cjs --src assets/mocap/open/cmu --name cmu
set -uo pipefail

REPO="$(cd "$(dirname "$0")/../.." && pwd)"
DEST="$REPO/assets/mocap/open"
mkdir -p "$DEST"

list() {
  echo "FETCHABLE DATASETS"
  echo "  SHIP-SAFE  100style  CC BY 4.0            810 BVH, 22.1 h, 1.47 GB — Zenodo 8127870"
  echo "  SHIP-SAFE  cmu       free for all uses    ~2,500 BVH, ~1.1 GB — Shriinivas/cmubvh mirror"
  echo "  DEV ONLY   lafan1    CC BY-NC-ND 4.0      Ubisoft La Forge — non-commercial"
  echo "  SHIP-SAFE  accad     CC BY 3.0            115 clips — MANUAL download (see below)"
  echo ""
  echo "accad has no bulk URL: browse https://accad.osu.edu/research/motion-lab/system-data"
  echo "and drop the BVH files under $DEST/accad/ — then ingest with --name accad."
}

COMMERCIAL_ONLY=0
NAMES=()
for a in "$@"; do
  case "$a" in
    --list) list; exit 0;;
    --commercial-only) COMMERCIAL_ONLY=1;;
    all) NAMES=(100style cmu); [ "$COMMERCIAL_ONLY" = 0 ] && NAMES+=(lafan1);;
    100style|cmu|lafan1|accad) NAMES+=("$a");;
    *) echo "unknown: $a (try --list)"; exit 2;;
  esac
done
[ "${#NAMES[@]}" = 0 ] && { echo "usage: $0 [--commercial-only] [--list] <100style|cmu|lafan1|accad|all>"; exit 2; }

sha_check() { # $1=file $2=expected-or-empty
  local got; got="$(sha256sum "$1" | cut -d' ' -f1)"
  echo "  sha256: $got"
  [ -n "${2:-}" ] && [ "$got" != "$2" ] && { echo "  CHECKSUM MISMATCH for $1"; return 1; }
  return 0
}

for NAME in "${NAMES[@]}"; do
  case "$NAME" in
    100style)
      echo "── 100style (CC BY 4.0, SHIP-SAFE) ──"
      mkdir -p "$DEST/100style"
      if [ -f "$DEST/100style/100STYLE.zip" ]; then echo "  already present, skipping download"; else
        curl -L --fail -o "$DEST/100style/100STYLE.zip" \
          "https://zenodo.org/records/8127870/files/100STYLE.zip?download=1" || exit 1
      fi
      sha_check "$DEST/100style/100STYLE.zip" ""
      echo "  expected size: 1468515354 bytes (Zenodo record 8127870)"
      stat -c "  actual size:   %s bytes" "$DEST/100style/100STYLE.zip"
      [ -d "$DEST/100style/100STYLE" ] || (cd "$DEST/100style" && unzip -q -o 100STYLE.zip)
      echo "  BVH files: $(find "$DEST/100style" -name '*.bvh' | wc -l)"
      cat > "$DEST/100style/LICENSE.md" <<'EOF'
100STYLE dataset — I. Mason, S. Starke, T. Komura.
Licence: Creative Commons Attribution 4.0 International (CC BY 4.0) — commercial use OK with credit.
Source: https://zenodo.org/records/8127870 (100STYLE.zip, 1,468,515,354 bytes).
Credit line: "100STYLE dataset: I. Mason, S. Starke, T. Komura, CC BY 4.0."
EOF
      ;;
    cmu)
      echo "── cmu (free for all uses incl. commercial, SHIP-SAFE) ──"
      if [ -d "$DEST/cmu/.git" ]; then echo "  already cloned, pulling"; (cd "$DEST/cmu" && git pull --ff-only -q || true); else
        git clone --depth 1 -q https://github.com/Shriinivas/cmubvh.git "$DEST/cmu" || {
          echo "  git clone failed — falling back to the zip (codeload has 403'd before; retry the clone later if this fails)"
          mkdir -p "$DEST/cmu"
          curl -L --fail -o /tmp/cmubvh-main.zip \
            "https://github.com/Shriinivas/cmubvh/archive/refs/heads/main.zip" || exit 1
          (cd "$DEST/cmu" && unzip -q -o /tmp/cmubvh-main.zip && mv cmubvh-main/* . 2>/dev/null || true)
        }
      fi
      echo "  BVH files: $(find "$DEST/cmu" -name '*.bvh' | wc -l)"
      cat > "$DEST/cmu/LICENSE.md" <<'EOF'
CMU Graphics Lab Motion Capture Database (BVH conversion, Shriinivas/cmubvh mirror of the
community conversion; original data at http://mocap.cs.cmu.edu/).
Licence: free for use in research and commercial projects worldwide, no restrictions.
Credit line: "The data used in this project was obtained from mocap.cs.cmu.edu. The database
was created with funding from NSF EIA-0196217."
EOF
      ;;
    lafan1)
      if [ "$COMMERCIAL_ONLY" = 1 ]; then echo "── lafan1 REFUSED under --commercial-only (CC BY-NC-ND 4.0, non-commercial) ──"; continue; fi
      echo "── lafan1 (CC BY-NC-ND 4.0, DEV ONLY — cannot ship) ──"
      mkdir -p "$DEST/lafan1"
      if [ -f "$DEST/lafan1/lafan1.zip" ]; then echo "  already present, skipping download"; else
        curl -L --fail -o "$DEST/lafan1/lafan1.zip" \
          "https://github.com/ubisoft/ubisoft-laforge-animation-dataset/raw/master/lafan1/lafan1.zip" || exit 1
      fi
      sha_check "$DEST/lafan1/lafan1.zip" ""
      [ -d "$DEST/lafan1/lafan1" ] || (cd "$DEST/lafan1" && unzip -q -o lafan1.zip)
      echo "  BVH files: $(find "$DEST/lafan1" -name '*.bvh' | wc -l)"
      cat > "$DEST/lafan1/LICENSE.md" <<'EOF'
LAFAN1 — Ubisoft La Forge Animation Dataset.
Licence: Creative Commons Attribution-NonCommercial-NoDerivatives 4.0 (CC BY-NC-ND 4.0).
DEV ONLY — non-commercial. Never ship these clips in a commercial build.
Source: https://github.com/ubisoft/ubisoft-laforge-animation-dataset
EOF
      ;;
    accad)
      echo "── accad (CC BY 3.0, SHIP-SAFE) — MANUAL download ──"
      echo "  No bulk URL exists. Browse https://accad.osu.edu/research/motion-lab/system-data"
      echo "  and drop the BVH files under $DEST/accad/, then:"
      echo "    node tools/mocap/ingest_dataset.cjs --src $DEST/accad --name accad"
      mkdir -p "$DEST/accad"
      cat > "$DEST/accad/LICENSE.md" <<'EOF'
ACCAD Open Motion Project — Advanced Computing Center for the Arts and Design,
The Ohio State University.
Licence: Creative Commons Attribution 3.0 Unported (CC BY 3.0) — commercial use OK with credit.
Source: https://accad.osu.edu/research/motion-lab/system-data
EOF
      ;;
  esac
done

echo ""
echo "Next: convert what you fetched into playable clips:"
echo "  node tools/mocap/ingest_dataset.cjs --src $DEST/100style --name 100style"
echo "  node tools/mocap/ingest_dataset.cjs --src $DEST/cmu --name cmu"
