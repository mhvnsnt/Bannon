#!/bin/bash
# N1 commit: plumbing-only (no checkout, no hooks, no filters).
# Creates one follow-up commit on muse/m1-vpw2-movesets and one on
# muse/m2-datatable-anim, then pushes both. No commit on m4 (0 names).
set -e
L=$HOME/workspace/bannon-verify-and-complete/lanes/naming-n1
R=$L/bannon-clone
E=$L/data/edited
cd $R
git config http.postBuffer 268435456

commit_branch() {
  # $1 = branch, $2 = parent sha, $3 = message file, $4.. = "path:file" pairs
  local branch=$1 parent=$2 msgfile=$3; shift 3
  local safe=${branch//\//_}
  export GIT_INDEX_FILE=$L/scratch-index-$safe
  rm -f "$GIT_INDEX_FILE"
  git read-tree "$parent"
  for pair in "$@"; do
    local path="${pair%%:*}"
    local file="${pair#*:}"
    local sha
    sha=$(git hash-object -w --no-filters "$file")
    git update-index --add --cacheinfo "100644,$sha,$path"
    echo "  staged $path -> $sha"
  done
  local tree commit
  tree=$(git write-tree)
  commit=$(git commit-tree "$tree" -p "$parent" -F "$msgfile")
  echo "BRANCH $branch: parent $parent -> commit $commit"
  git update-ref "refs/heads/$branch" "$commit"
  echo "$commit" > "$L/new-head-$safe.txt"
  unset GIT_INDEX_FILE
}

# ---------- M1: VPW2 ----------
cat > $L/msg-m1.txt <<'EOF'
N1: VPW2 display names — "(VPW2)" parentheticals on 126 colliding names + cross-source index

Mars's rule (2026-11-19): pulled moves keep their original names; when
the same name exists in 2+ source games, the display name gains the
source in parentheses. Base names untouched: move_name / move fields
are byte-identical; the parenthetical lives in a new display_name
field on the 2,574 colliding move records (126 distinct names, all 98
wrestlers), in the per-wrestler files and the registry alike.

Also adds assets/moves/move_name_index.json: the cross-source index
(2,876 names across VPW2 / 2K / No Mercy / Tekken + sibling sets;
143 colliding names with per-source display names; within-source
multi-clip flags; near-misses). Future lanes check new names there
before wiring them in. README documents the display_name field.

Verified: all JSON parses; diffs are only added display_name lines;
collision recount across wired + future display names = 0.
EOF
M1_FILES=()
for f in $E/vpw2/assets/moves/vpw2/*.json; do
  M1_FILES+=("assets/moves/vpw2/$(basename $f):$f")
done
M1_FILES+=("assets/moves/vpw2/README.md:$E/vpw2/assets/moves/vpw2/README.md")
M1_FILES+=("assets/moves/move_name_index.json:$E/index/move_name_index.json")
echo "M1 files: ${#M1_FILES[@]}"
commit_branch muse/m1-vpw2-movesets ff6f34b674bbb12dbedfa887d22a717c6f6a9a0f $L/msg-m1.txt "${M1_FILES[@]}"

# ---------- M2: 2K DataTable ----------
cat > $L/msg-m2.txt <<'EOF'
N1: 2K DataTable display names — "(2K)" parentheticals on 37 colliding rows

Mars's rule (2026-11-19): pulled moves keep their original names; when
the same name exists in 2+ source games, the display name gains the
source in parentheses. The DataTable has no move_name field: MoveID is
the untouched identity (byte-identical), DisplayName is already the
display field, so the parenthetical goes there on the 37 rows whose
names also appear in No Mercy, VPW2, and/or Tekken. Label is "2K":
every row's SourceGame is TwoKLibrary and no specific 2K title is
recorded in the file. The 6 Position rows do not collide and stay bare.

Cross-source index: assets/moves/move_name_index.json on
muse/m1-vpw2-movesets (PR #128).

Verified: JSON parses; diff is only the 37 DisplayName lines; all
other fields on all rows byte-identical; collision recount = 0.
EOF
commit_branch muse/m2-datatable-anim 6f6931298af248ac71e46a05af4ba62614e76993 $L/msg-m2.txt \
  "unreal/Content/Bannon/Data/DT_BannonMoves_2K.json:$E/m2/DT_BannonMoves_2K.json"

echo "Commits created. Pushing..."
git push origin "refs/heads/muse/m1-vpw2-movesets:refs/heads/muse/m1-vpw2-movesets" 2>&1 | tail -3
git push origin "refs/heads/muse/m2-datatable-anim:refs/heads/muse/m2-datatable-anim" 2>&1 | tail -3
echo "PUSHED"
cat $L/new-head-muse_m1-vpw2-movesets.txt $L/new-head-muse_m2-datatable-anim.txt
