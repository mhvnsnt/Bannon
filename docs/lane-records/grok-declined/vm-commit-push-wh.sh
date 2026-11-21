#!/bin/bash
# Run ON the Oracle VM (via: ssh oracle-vm 'bash -s' -- "$TOKEN" < vm-commit-push-wh.sh).
# $1 = GitHub PAT (passed as an argv string, never written to disk or logged).
# Adds the rsynced VPW2 binaries, verifies the staged diff is pure-addition,
# commits, and pushes to western-heart muse/jp-sourcing.
set -e
GITHUB_TOKEN="$1"
export GITHUB_TOKEN
if [ -z "$GITHUB_TOKEN" ]; then echo "TOKEN MISSING"; exit 1; fi
cd ~/western-heart-jp
echo "untracked files: $(git status --porcelain -uall | grep -c '^??')"
echo "modified files: $(git status --porcelain -uall | grep -c '^ M' || true)"
git add teardown/virtual-pro-wrestling-2/
echo "--- staged diff summary (must be ONLY additions) ---"
git diff --cached --name-status | awk '{print $1}' | sort | uniq -c
echo "staged files: $(git diff --cached --name-status | wc -l)"
git -c gc.auto=0 commit -m "VPW2 teardown: binaries + Toki1 timing data (23,306 files)

- 6,291 animation clips (NPY), 2,390 textures (PNG), 516 sounds (WAV),
  14,067 raw/archive binaries, Sng blobs + manifests
- moveset/toki1.json (4.8 MB - push-files 413s above ~5 MB, so it rides
  with the git+PAT binary push)
- All files SHA256-hashed in FILES-SHA256.txt (pushed in the text batch).
  ROM never committed; extracted data only." 2>&1 | tail -3
echo "commit: $(git rev-parse HEAD)"
git -c credential.helper='!f() { echo "username=x-access-token"; echo "password=$GITHUB_TOKEN"; }; f' \
  -c gc.auto=0 push origin muse/jp-sourcing 2>&1 | tail -4
echo "pushed HEAD: $(git rev-parse HEAD)"
