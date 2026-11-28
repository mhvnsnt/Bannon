#!/bin/bash
# run-bf03-push.sh — push the bf03 remainder landing to BOTH repos (lane k5).
# Runs ON the VM, after build-bf03-manifests.py has written bf03-manifest.tsv
# + pr-k5-bf03.md. Two-repo order: same files, same branch name, Bannon
# (base muse/web-upgrade) + WWE-2k-repo (base main). Do NOT merge either PR
# (Bannon: merge sweep owns sequencing; WWE: coordinator merges).
#
# Base SHAs are re-checked at push time by api_push_vm.py itself (it reads
# the live base tip when creating the branch — never force-pushes).
# After each push, verify-bf03-push.py checks EVERY blob on origin.
#
# Usage: bash run-bf03-push.sh [bannon|wwe|both]   (default: both)
# Run detached: setsid nohup bash run-bf03-push.sh > k5-bf03-push.log 2>&1 &
set -u
cd /data/2k/extracted || exit 1
MANIFEST=/data/2k/extracted/bf03-manifest.tsv
PRBODY=/data/2k/extracted/pr-k5-bf03.md
BRANCH=muse/k5-bf03-remainder
MSG="2K26 bf03 remainder: .jsfb raw + decoded + .mcd/.clips handoffs (lane k5)

2,796 bf03 remainder .jsfb files (raw + FlatBuffers-decoded JSONs, capped
at 25 MB per dump; over-cap files surveyed) + bf03 .mcd/.clips handoff
docs. bf03 now 7,781/7,800 on the VM (19 external refs unpullable).
Part of Mars's 100% unpack order (2026-11-22)."
TITLE="2K26 bf03 remainder: .jsfb raw + decoded + .mcd/.clips handoffs (lane k5)"
WHICH="${1:-both}"

[ -f "$MANIFEST" ] || { echo "FATAL: manifest missing: $MANIFEST (run build-bf03-manifests.py first)"; exit 1; }
[ -f "$PRBODY" ] || { echo "FATAL: PR body missing: $PRBODY"; exit 1; }
echo "manifest: $(wc -l < "$MANIFEST") files"

push_one() {
  local repo="$1" base="$2" tag="$3"
  echo "=== PUSH $tag: $repo (base $base, branch $BRANCH) ==="
  python3 api_push_vm.py --repo "$repo" --base "$base" --branch "$BRANCH" \
    --manifest "$MANIFEST" --message "$MSG" --workers 4 \
    --blob-state "/data/2k/extracted/blob-state-bf03-$tag.jsonl" \
    --state-file "/data/2k/extracted/push-state-bf03-$tag.txt" \
    --create-pr --pr-title "$TITLE" --pr-body-file "$PRBODY" \
    || { echo "FATAL: push failed for $tag"; return 1; }
  echo "=== VERIFY $tag: every blob on origin ==="
  python3 verify-bf03-push.py --repo "$repo" --branch "$BRANCH" --manifest "$MANIFEST" \
    || { echo "FATAL: blob verification failed for $tag"; return 1; }
  echo "=== $tag DONE (push + blob verification passed) ==="
}

case "$WHICH" in
  bannon) push_one mhvnsnt/Bannon muse/web-upgrade bannon ;;
  wwe)    push_one mhvnsnt/WWE-2k-repo main wwe ;;
  both)
    push_one mhvnsnt/Bannon muse/web-upgrade bannon || exit 1
    push_one mhvnsnt/WWE-2k-repo main wwe || exit 1
    ;;
  *) echo "usage: $0 [bannon|wwe|both]"; exit 2 ;;
esac
echo "ALL DONE. Do NOT merge the Bannon PR (sweep owns it); WWE PR stays open for the coordinator."
