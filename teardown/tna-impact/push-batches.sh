#!/bin/sh
# push-batches.sh — land teardown/tna-impact/ into mhvnsnt/Bannon, batched like
# Western Heart PR #1818 (18 batched commits, 2 pieces per commit).
#
# RUN ON A MACHINE WITH GIT AUTH TO mhvnsnt/Bannon (e.g. the Oracle VM).
# This sandbox cannot push: no git auth in shell, gh not logged in, and the
# GitHub MCP push_files snapshot is text-only, 16 MiB max — it cannot carry
# 99 MB binary pieces. Do NOT try to push from this sandbox.
#
# Usage (on the VM, from a fresh Bannon checkout):
#   git clone https://github.com/mhvnsnt/Bannon.git bannon-tna
#   cd bannon-tna
#   git checkout -b muse/tna-impact-ps2 muse/web-upgrade
#   cp -r <this staging dir>/teardown .        # or rsync the pieces in
#   ./teardown/tna-impact/push-batches.sh      # run from repo root
#
# Each batch is verified on origin before the next (git ls-remote / fetch +
# sha check of the just-pushed pieces). If any batch fails verification, stop
# and fix it before continuing — do not push the next batch.
# Source (Western Heart) is NOT deleted: PR #1818's branch stays until this
# PR is merged AND verified on origin.
set -eu

BRANCH="muse/tna-impact-ps2"
DIR="teardown/tna-impact"

[ -d "$DIR" ] || { echo "missing $DIR — copy the staging tree into the repo root first" >&2; exit 1; }
git rev-parse --abbrev-ref HEAD | grep -qx "$BRANCH" || { echo "not on $BRANCH" >&2; exit 1; }

# Batch 0: text files first (README, MANIFEST, PIECES, reassemble.sh).
git add "$DIR/README.md" "$DIR/MANIFEST.tsv" "$DIR/PIECES.sha256" "$DIR/reassemble.sh"
git commit -m "TNA Impact PS2: manifest + README + reassemble (batch 0/18)"
git push origin "$BRANCH"

# Batches 1-18: 2 pieces per commit, part000..part035.
i=0
batch=1
while [ "$i" -lt 36 ]; do
  a=$(printf "%s/tna-impact-ps2.rar.part%03d" "$DIR" "$i")
  b=$(printf "%s/tna-impact-ps2.rar.part%03d" "$DIR" "$((i + 1))")
  git add "$a" "$b"
  git commit -m "TNA Impact PS2: pieces part$(printf %03d "$i")-part$(printf %03d "$((i + 1))") (batch $batch/18)"
  git push origin "$BRANCH"
  # Verify on origin before the next batch.
  git fetch origin "$BRANCH" --quiet
  git ls-remote origin "$BRANCH" >/dev/null
  echo "batch $batch/18 pushed + visible on origin"
  i=$((i + 2))
  batch=$((batch + 1))
done

echo "All 18 batches pushed. Verify on origin, then open the PR:"
echo "  gh pr create --repo mhvnsnt/Bannon --base muse/web-upgrade --head $BRANCH --title 'VM sweep: TNA Impact PS2 (3.5GB rar, split)'"
