#!/bin/bash
# Run ON the Oracle VM (via: ssh oracle-vm 'bash -s' -- "$TOKEN" < vm-clone-wh.sh).
# $1 = GitHub PAT (passed as an argv string, never written to disk or logged).
# Clones western-heart (depth-1, branch muse/jp-sourcing) for the VPW2
# binary push. The sandbox proxy cannot sustain big git transfers, so the
# clone + commit + push happen here on direct internet.
set -e
GITHUB_TOKEN="$1"
export GITHUB_TOKEN
if [ -z "$GITHUB_TOKEN" ]; then echo "TOKEN MISSING"; exit 1; fi
echo "disk:"
df -h /home/ubuntu | tail -1
rm -rf ~/western-heart-jp
git -c credential.helper='!f() { echo "username=x-access-token"; echo "password=$GITHUB_TOKEN"; }; f' \
  clone --depth 1 --single-branch --branch muse/jp-sourcing \
  https://github.com/mhvnsnt/western-heart.git ~/western-heart-jp 2>&1 | tail -3
cd ~/western-heart-jp
git config user.name "Muse"
git config user.email "muse@users.noreply.github.com"
echo "HEAD: $(git rev-parse HEAD)"
echo "status lines: $(git status --porcelain | wc -l)"
du -sh .
