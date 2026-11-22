#!/bin/bash
# Orchestrator: Phase 1 (small files) + Phase 2 (3 big files, split) + remote MANIFEST.md.
# Run detached on the Oracle VM from /dev/shm/tbtools:
#   nohup ./run_all.sh > run_all.log 2>&1 &
# Requires: /dev/shm/tbtools/rclone + rclone.conf (cookie set up), scripts in same dir.
set -u
cd /dev/shm/tbtools || exit 1

RCLONE=/dev/shm/tbtools/rclone
CONF=/dev/shm/tbtools/rclone.conf
SHM=/dev/shm/tbtools
ROOT=terabox:Bannon/2K26-source
FGDIR="downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]"

echo "===== run_all start $(date -u +%FT%TZ) ====="

./phase1_copy.sh
P1=$?
echo "phase1 exit: $P1"

for N in 01 02 03; do
  ./split_upload.sh "/data/2k/$FGDIR/fg-$N.bin" "$ROOT/$FGDIR"
  echo "split fg-$N.bin exit: $?"
done

# Final manifest at the remote root
cat > "$SHM/MANIFEST.md" <<EOF
# Bannon/2K26-source — upload manifest

Uploaded from the Oracle VM (/data/2k) to TeraBox on $(date -u +%F).
Remote folder: Bannon/2K26-source

## What is here
- The complete /data/2k tree (8,655 files, 3.43 GB) copied as-is — extracted/,
  tools/, torrents/, and the complete small files under downloads/.
- The 3 complete >20GB files, split into 4GB parts (30 parts total):
  - downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin (61.9 GB, 16 parts)
  - downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-02.bin (27.9 GB, 7 parts)
  - downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-03.bin (25.6 GB, 7 parts)
  Each part set has a .REASSEMBLY.txt (how to rebuild + original SHA-256) and a
  .parts.sha256 (per-part hashes). Rebuild with: cat fg-0N.bin.part* > fg-0N.bin

## What is NOT here (and why)
- 7 sparse/incomplete files (108 GB apparent, only 2.01 GB real data) — unfinished
  qBittorrent downloads (2K25 FitGirl fg-01/fg-02 at 0.4%; raw 2K26 CAKs
  bakedfile01/03/52/90 at ~11-13%). Uploading them would store broken data.
  Finish the torrents first, or re-source the files.
- qb2k-pw.txt and qb.log — contain credentials, never uploaded.

## Verification
- Phase 1: rclone check (size + hash) over the copied tree.
- Phase 2: every part verified with rclone check before its local copy was deleted;
  per-part SHA-256 recorded in the .parts.sha256 files.
- Original-file SHA-256 (from the VM, bigfiles.sha256): see each .REASSEMBLY.txt.

## DO NOT DELETE /data/2k from the VM until Mars says to.
EOF
"$RCLONE" --config "$CONF" copy "$SHM/MANIFEST.md" "$ROOT" --log-level INFO
echo "===== run_all done $(date -u +%FT%TZ) — phase1 exit $P1 ====="
echo "Remote summary:"
"$RCLONE" --config "$CONF" size "$ROOT"
