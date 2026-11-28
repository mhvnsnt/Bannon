#!/usr/bin/env bash
# Lane (j) BODY-PROPORTIONS push kit — Data API only, no local clone.
# Creates branch muse/body-proportions-fix from current muse/web-upgrade head,
# commits the two fixed engine files, opens a PR vs muse/web-upgrade.
# The branch moves every ~5 min (merge sweep) — the script does NOT require the
# head to match the patch base. It requires the ENGINE-FILE BLOBS to match the
# patch base, and builds the commit on the CURRENT head tree (never a stale
# tree — the #309 lesson). If the blobs moved, a lane touched my files: abort,
# re-fetch + re-patch.
# NOTE: source the .env BEFORE set -u — the .env trips nounset otherwise.
cd ~/workspace/bannon-full-2k26-pull/body-proportions
source ~/workspace/mpersona-scaffold/.env 2>/dev/null
export GH_TOKEN=$GITHUB_PERSONAL_ACCESS_TOKEN
set -euo pipefail
REPO=mhvnsnt/Bannon
BASE_HEAD=957c28e9d924fdfa9d5fd6c79890203894b5876a
BASE_DIST_SHA=9332d748b53743485a1f9017724a967680643e9d
BASE_SRC_SHA=a9c0cd8068816f9b7c1a12e423ecf3ad46e24c91
BRANCH=muse/body-proportions-fix

echo "== rate limit"; gh api rate_limit --jq '.resources.core | "\(.remaining)/\(.limit) remaining, resets \(.reset|tostring)"'
HEAD=$(gh api "repos/$REPO/branches/muse/web-upgrade" --jq '.commit.sha')
echo "== current head: $HEAD"
# The branch moves every ~5 min (merge sweep in progress) — chasing the HEAD is
# hopeless. What matters is the ENGINE FILES: if their blobs are unchanged since
# my patch base, my fixed files are current, and I build the commit on the
# CURRENT head tree (never a stale tree — the #309 lesson). If the blobs moved,
# a lane touched my files: abort, re-fetch + re-patch.
TREE=$(gh api "repos/$REPO/git/commits/$HEAD" --jq '.tree.sha')
echo "== head tree: $TREE"
D_SHA=$(gh api "repos/$REPO/contents/BANNON_v150.html?ref=$HEAD" --jq '.sha')
S_SHA=$(gh api "repos/$REPO/contents/BANNON_v150.src.html?ref=$HEAD" --jq '.sha')
echo "== current dist blob: $D_SHA (patch base $BASE_DIST_SHA)"
echo "== current src blob:  $S_SHA (patch base $BASE_SRC_SHA)"
[ "$D_SHA" = "$BASE_DIST_SHA" ] || { echo "DIST BLOB MOVED — a lane touched BANNON_v150.html; re-fetch + re-patch"; exit 1; }
[ "$S_SHA" = "$BASE_SRC_SHA" ] || { echo "SRC BLOB MOVED — a lane touched BANNON_v150.src.html; re-fetch + re-patch"; exit 1; }
echo "== engine blobs unchanged since patch base — building on current head tree"
# gitleaks on the two files (no secrets expected — engine HTML only)
if command -v gitleaks >/dev/null 2>&1; then
  gitleaks detect --no-git --source fixed_BANNON_v150.html --source fixed_BANNON_v150.src.html --redact --quiet || { echo "GITLEAKS HIT — inspect before pushing"; exit 1; }
  echo "== gitleaks clean"
else echo "== gitleaks not installed — skipping (files are engine HTML, no secrets added)"; fi
# create blobs (7.4MB + 6.8MB — under the 25MB piece limit; base64 via --input files)
python3 - <<'EOF'
import base64, json
for name in ['fixed_BANNON_v150.html', 'fixed_BANNON_v150.src.html']:
    data = open(name, 'rb').read()
    json.dump({'content': base64.b64encode(data).decode(), 'encoding': 'base64'},
              open(f'blob_{name}.json', 'w'))
    print(name, len(data), 'bytes -> blob payload ready')
EOF
D_BLOB=$(gh api -X POST "repos/$REPO/git/blobs" --input blob_fixed_BANNON_v150.html.json --jq '.sha')
S_BLOB=$(gh api -X POST "repos/$REPO/git/blobs" --input blob_fixed_BANNON_v150.src.html.json --jq '.sha')
echo "== dist blob: $D_BLOB"; echo "== src blob:  $S_BLOB"
# verify blob contents round-trip (git blob sha of the local files must match)
echo "== local git blob shas:"; git hash-object fixed_BANNON_v150.html fixed_BANNON_v150.src.html
# build tree (root paths — engine files live at repo root)
gh api -X POST "repos/$REPO/git/trees" -f base_tree="$TREE" \
  -f "tree[][path]=BANNON_v150.html" -f "tree[][mode]=100644" -f "tree[][type]=blob" -f "tree[][sha]=$D_BLOB" \
  -f "tree[][path]=BANNON_v150.src.html" -f "tree[][mode]=100644" -f "tree[][type]=blob" -f "tree[][sha]=$S_BLOB" \
  --jq '.sha' > /tmp/bp_newtree.txt
NEW_TREE=$(cat /tmp/bp_newtree.txt); echo "== new tree: $NEW_TREE"
# verify the tree actually contains BOTH new blobs before committing
gh api "repos/$REPO/git/trees/$NEW_TREE" --jq '.tree[] | select(.path | test("BANNON_v150")) | "\(.path) \(.sha)"' | tee /tmp/bp_tree_check.txt
grep -q "$D_BLOB" /tmp/bp_tree_check.txt || { echo "DIST BLOB MISSING FROM TREE — aborting"; exit 1; }
grep -q "$S_BLOB" /tmp/bp_tree_check.txt || { echo "SRC BLOB MISSING FROM TREE — aborting"; exit 1; }
echo "== tree verified: both blobs present"
# commit
MSG='Body proportions: continuous pose drive (parallel-transport aim, _cj re-apply, H_ helper exclusion)

Lane (j) — the real fix grounded in WWE 2K26'"'"'s own mechanism, superseding the
PR #333 interim. 2K26 drives poses as rotations on one universal canonical
skeleton (proven: Liv 5'"'"'3" vs Goldust 6'"'"'6" .mcds byte-identical core; AnimIT
clips rotation-only, zero scale/H_ tracks) — bone lengths never change under
movement. This fix enforces the same invariants:
 (A) _aimLocalPT parallel-transport aim (shipped-code max jump 0.25 deg vs
     120 deg old on the limb cone sweep; fixed rest frame — the shared-up
     design flipped 180 deg on an arm raise and was replaced) + _aimLocal
     rest-fallback fix (blind (1,0,0) was degenerate for rest fwd near +-X);
 (B) _cj model-length rescale re-applied LAST in applyShape (was corrupted to
     haL=0.676 by effect blocks running after the #333 correction);
 (C) 2K26 H_* RBF helper bones excluded from the soft-bone spring (H_Pec_L_3
     max skin weight 0.42 — the spring invented rotations 2K26 never authored).
Kill switches: PT_LIMB_AIM=false, MODEL_SEG_LAST=false, GLB_SOFT_HELPERS=true.
Spliced identically into BANNON_v150.html + BANNON_v150.src.html (no dist rebuild).'
COMMIT=$(gh api -X POST "repos/$REPO/git/commits" -f message="$MSG" -f tree="$NEW_TREE" -f "parents[]=$HEAD" --jq '.sha')
echo "== commit: $COMMIT"
# branch (create or fast-forward if it already exists from a prior attempt)
if gh api "repos/$REPO/branches/$BRANCH" --silent 2>/dev/null; then
  gh api -X PATCH "repos/$REPO/git/refs/heads/$BRANCH" -f sha="$COMMIT" --jq '.object.sha' && echo "== branch updated"
else
  gh api -X POST "repos/$REPO/git/refs" -f ref="refs/heads/$BRANCH" -f sha="$COMMIT" --jq '.object.sha' && echo "== branch created"
fi
# PR (fill numbers in PR_BODY.md first!)
PR=$(gh api -X POST "repos/$REPO/pulls" -f title="Body proportions: continuous pose drive (2K26-grounded fix, supersedes #333)" -f head="$BRANCH" -f base="muse/web-upgrade" -f body="$(cat PR_BODY.md)" --jq '.number')
echo "== PR #$PR opened"
rm -f blob_fixed_BANNON_v150.html.json blob_fixed_BANNON_v150.src.html.json
echo "DONE — verify blobs on origin, then merge via endpoint PUT /pulls/$PR/merge"
