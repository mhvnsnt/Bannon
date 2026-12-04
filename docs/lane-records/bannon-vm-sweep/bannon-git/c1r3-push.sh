#!/bin/bash
# Plumbing commit + push + verify for the C1 landing set. No worktree checkout.
exec > /home/ubuntu/sweep-work/c1r3-push.txt 2>&1
cd /home/ubuntu/sweep-c2r-bannon || exit 1
STAGE=/home/ubuntu/c1r3-stage
BRANCH=muse/vm-sweep-c1-evidence-2026-11-21
BASE=$(git rev-parse origin/muse/web-upgrade)
echo "== base: $BASE"
echo "== .gitattributes on base?:"; git ls-tree origin/muse/web-upgrade -- .gitattributes || echo "(none)"
echo "== identity from C2 commit:"; git log -1 --format='%an <%ae> | %cn <%ce>' d87457c6
AN=$(git log -1 --format='%an' d87457c6); AE=$(git log -1 --format='%ae' d87457c6)
export GIT_AUTHOR_NAME="$AN" GIT_AUTHOR_EMAIL="$AE" GIT_COMMITTER_NAME="$AN" GIT_COMMITTER_EMAIL="$AE"
echo "== create branch ref at base:"
git update-ref refs/heads/$BRANCH $BASE
export GIT_INDEX_FILE=/tmp/c1r3-index
rm -f "$GIT_INDEX_FILE"
git read-tree $BRANCH
echo "== index entries after read-tree: $(git ls-files --cached | wc -l)"
n=0
while IFS=$'\t' read -r rp src size; do
  h=$(git hash-object -w "$STAGE/$rp")
  git update-index --add --cacheinfo "100644,$h,$rp"
  n=$((n+1))
done < /home/ubuntu/sweep-work/c1r3-manifest.tsv
echo "== staged $n files"
TREE=$(git write-tree)
COMMIT=$(git commit-tree $TREE -p $BASE -m "VM sweep C1: land easymoves handoff + gamefeel/playtest evidence (2026-11-21)

From Oracle VM dirs before deletion (round 3 triage, blob-verified unlanded):
- docs/handoff/web-upgrade-easymoves.md (easy-moves v2 handoff)
- docs/evidence/vm-sweep-c1-2026-11-21/gamefeel/ (9 gate/diag reports + frames)
- docs/evidence/vm-sweep-c1-2026-11-21/playtest-ropefix/logs/ (58 probe logs/JSONs)
- docs/evidence/vm-sweep-c1-2026-11-21/playtest-hosting/ (96 PNGs + 10 run JSONs, 9 runs)
- tools/harness/probe_*.cjs (8 rope/rapier probe scripts)
Gitleaks clean (0 findings). WebM captures intentionally not landed (see README).")
git update-ref refs/heads/$BRANCH $COMMIT
echo "== commit: $COMMIT"
echo "== diff file count: $(git diff-tree --no-commit-id --name-only -r $COMMIT | wc -l)"
echo "== diff stat:"; git show --stat --oneline $COMMIT | tail -5
echo "== pushing..."
git push origin $BRANCH 2>&1 | tail -5
echo "== verify on origin (ls-remote):"
REMOTE=$(git ls-remote origin refs/heads/$BRANCH | awk '{print $1}')
echo "remote tip: $REMOTE"
[ "$REMOTE" = "$COMMIT" ] && echo "VERIFY PASS: remote tip == local commit" || echo "VERIFY FAIL"
echo "== fetch back + spot-check blobs:"
git fetch --no-tags origin $BRANCH:refs/remotes/origin/$BRANCH 2>&1 | tail -1
git ls-tree -r origin/$BRANCH -- docs/evidence/vm-sweep-c1-2026-11-21/ | wc -l
git ls-tree origin/$BRANCH -- docs/handoff/web-upgrade-easymoves.md tools/harness/probe_rope_settle.cjs
echo "== disk:"; df -h / | tail -1
echo "== done"
