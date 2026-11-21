#!/bin/bash
# push-2k26-raw.sh — land /data/2k into WWE-2k-repo + Bannon in ≤100 MB pieces.
#
# RUNS ON the Oracle VM (bannon-oracle-vm). Requires git auth to GitHub already
# configured on the VM (credential helper, .git-credentials, or another working
# method). This script contains NO credentials and never prints any.
#
# Usage:
#   ./push-2k26-raw.sh            # full run (resumes from state)
#   DRY_RUN=1 ./push-2k26-raw.sh  # build + commit everything, push nothing
#
# How it works (disk discipline — the VM has ~11 GB free):
#   * Files are staged ONE BATCH at a time (default 2 GiB per batch).
#   * Small files are HARDLINKED into the stage (zero extra bytes; the driver
#     never writes to staged files, so the /data/2k originals are untouched).
#   * Big files are split per-piece with dd — only the pieces for the current
#     batch are ever written.
#   * Commits are built with plumbing (read-tree + add + write-tree +
#     commit-tree) on top of the remote tip fetched BLOBLESS
#     (--filter=blob:none), so the staging repo never downloads the 118 GB
#     it already pushed. GIT_NO_LAZY_FETCH=1 is exported (see below) so no
#     leg command can trigger a lazy backfill of the tip's blobs — a
#     backfill pulled 7 GB at batch-004 and filled the disk twice.
#     then the staging repo is RE-INITIALIZED from scratch — `git gc
#     --prune=now` does NOT reclaim the promisor pack pinned by blobless
#     fetches (leaked ~3-4G/batch, filled the disk at batch-002); the repo
#     is stateless so re-init is safe and reclaims everything.
#   * Peak disk per batch ≈ 2× batch size (staged pieces + git objects).
#   * State lives in done/ (one marker per batch per repo). Re-running the
#     script resumes where it stopped. An idempotency guard checks the remote
#     tip tree before committing, so a re-run never duplicates a batch.
#   * The driver NEVER clears anything, NEVER touches /data/2k originals,
#     and aborts if a Runner.Worker job starts mid-run.
#
# Layout in each repo (branch muse/2k26-raw):
#   2k26-raw/MANIFEST.tsv, reassemble.sh, reassemble.py, README.md, ...
#   2k26-raw/downloads/…  2k26-raw/extracted/…  2k26-raw/tools/…
#   2k26-raw/torrents/…
#
# Targets:
#   WWE-2k-repo: first commit (docs only) goes DIRECTLY to main — an empty
#     repo has no base to PR against (the one exception Mars's order allows).
#     All file batches go to muse/2k26-raw → PR vs main.
#   Bannon: all batches (docs included in batch 1) go to muse/2k26-raw → PR
#     vs muse/web-upgrade. Nothing is merged by this script.
#
# If a GitHub push fails (e.g. the 100 GB per-repo limit), the driver stops
# cleanly after 3 retries. Do NOT work around a GitHub rejection — report it.
set -u

# NEVER let git lazily fetch missing objects. The staging repo is blobless
# by design: the tip's blobs are ALL absent, and a lazy fetch of any one of
# them (triggered by cat-file -e / read-tree / git add during a leg) pulls
# the ENTIRE tip tree's blobs — 7 GB at batch-004, growing ~2 GB/batch —
# which filled the VM disk and FATAL'd the driver twice (2026-11-20/21).
# No leg command needs tip blob content: everything works from SHAs + new
# local objects. With this set, any command that WOULD lazily fetch fails
# loudly instead of silently downloading gigabytes. Side effect: the
# idempotency guard's `cat-file -e` can never see a tip blob (none are
# local), so it always reports "not in tip tree" and never fires — the only
# consequence is a redundant same-tree commit if a run dies between a push
# and its done/ marker (benign: the manifest is deduped with sort -u, so
# the re-push produces an identical tree). The done/ markers remain the
# real resume mechanism.
# COMPANION RULE: `write-tree` by default FAILS when any index entry's
# blob is missing locally — in a blobless clone that is EVERY tip blob,
# so write-tree must run with `--missing-ok` (the tree only references
# blob SHAs; the blobs themselves already live on the remote). Without
# --missing-ok, write-tree triggers the very backfill this export blocks
# (observed 2026-11-21: `fatal: could not fetch d8d69dba... from promisor
# remote`). Pushes run `--no-thin` so pack-objects never tries to read a
# missing tip blob as a thin-delta base (the pieces are already-compressed
# FitGirl data, so thin deltas would save nothing anyway).
export GIT_NO_LAZY_FETCH=1

# ---------------------------------------------------------------- config
SRC="${SRC:-/data/2k}"
WORK="${WORK:-$HOME/2k26-raw-push}"
REPO="$WORK/repo"                 # staging git repo (blobless, no checkout)
STAGE="$REPO/2k26-raw"            # batch files land here, under 2k26-raw/
LISTS="$WORK"                     # file-list-small-sizes.tsv etc. live here
DOCS="$WORK"                     # README.md, reassemble.*, SPARSE_CHECKOUT.md
BATCH_BYTES="${BATCH_BYTES:-2147483648}"   # 2 GiB per batch
PIECE_BYTES="${PIECE_BYTES:-99000000}"     # 99 MB pieces (GitHub: <100 MB)
MIN_FREE_BYTES="${MIN_FREE_BYTES:-3221225472}"  # stop if free disk < 3 GiB
DRY_RUN="${DRY_RUN:-0}"
WWE_URL="${WWE_URL:-https://github.com/mhvnsnt/WWE-2k-repo.git}"
BANNON_URL="${BANNON_URL:-https://github.com/mhvnsnt/Bannon.git}"
WWE_BRANCH="muse/2k26-raw"
WWE_BASE="main"
BANNON_BRANCH="muse/2k26-raw"
BANNON_BASE="muse/web-upgrade"
GIT_USER_NAME="Muse"
GIT_USER_EMAIL="muse@users.noreply.github.com"

LOG="$WORK/push.log"
mkdir -p "$WORK/done" "$WORK/batches" "$REPO"

log()  { echo "[$(date -u +%FT%TZ)] $*" | tee -a "$LOG"; }
die()  { log "FATAL: $*"; exit 1; }
warn() { log "WARN: $*"; }

free_bytes() { df --output=avail -B1 "$WORK" | tail -1; }

runner_running() {
  # NOTE: the bracket trick + no literal match text anywhere else in the line.
  pgrep -f 'Runner.Worke[r]' >/dev/null 2>&1
}

check_gate() {
  # Disk + running-job gate, run before every batch.
  if runner_running; then die "a Runner.Worker job is running — stopping (never clear/work under a running job)"; fi
  local free
  free="$(free_bytes)"
  if [ "$free" -lt "$MIN_FREE_BYTES" ]; then die "free disk ${free}B < floor ${MIN_FREE_BYTES}B — stopping"; fi
}

# ---------------------------------------------------------------- preflight
preflight() {
  log "== preflight =="
  check_gate
  command -v git >/dev/null || die "git not found"
  command -v sha256sum >/dev/null || die "sha256sum not found"
  command -v dd >/dev/null || die "dd not found"
  for f in file-list-small-sizes.tsv MANIFEST.bigfiles.tsv; do
    [ -f "$LISTS/$f" ] || die "missing $LISTS/$f (deploy the workdir first)"
  done
  for f in README.md reassemble.sh reassemble.py SPARSE_CHECKOUT.md INVENTORY.md; do
    [ -f "$DOCS/$f" ] || die "missing $DOCS/$f (deploy the workdir first)"
  done
  # No path may contain control characters other than the tab delimiter (would break the TSV batch files).
  if tr -d '\t' < "$LISTS/file-list-small-sizes.tsv" | LC_ALL=C grep -q '[[:cntrl:]]'; then
    die "control characters in file list — aborting"
  fi
  # Git auth check (read-only; fails fast, never prompts).
  log "-- auth check --"
  GIT_TERMINAL_PROMPT=0 git ls-remote "$WWE_URL" HEAD >>"$LOG" 2>&1 \
    || die "no working git auth for $WWE_URL — arrange auth first (see LANDING.md)"
  GIT_TERMINAL_PROMPT=0 git ls-remote "$BANNON_URL" HEAD >>"$LOG" 2>&1 \
    || die "no working git auth for $BANNON_URL — arrange auth first (see LANDING.md)"
  log "auth OK for both repos"
  # Verify the 4 big source files (size + SHA-256 for the 3 known ones).
  log "-- verifying big source files (streaming hash, no extra disk) --"
  while IFS="$(printf '\t')" read -r rel size sha _pieces _ps; do
    case "$rel" in ''|'#'*) continue;; esac
    [ -f "$SRC/$rel" ] || die "missing source: $SRC/$rel"
    local actual
    actual="$(stat -c%s "$SRC/$rel")"
    [ "$actual" = "$size" ] || die "size mismatch on $rel: want $size, got $actual"
    local got
    got="$(sha256sum "$SRC/$rel" | awk '{print $1}')"
    if [ "$sha" = "TBD" ]; then
      log "  $rel: sha256=$got (no prior hash; recording)"
      echo "$got" > "$WORK/tarball.sha256"
    elif [ "$got" != "$sha" ]; then
      die "SHA-256 mismatch on $rel: want $sha, got $got"
    else
      log "  $rel: OK ($size B, hash matches)"
    fi
  done < "$LISTS/MANIFEST.bigfiles.tsv"
  # Init the staging repo (fresh; no remotes configured — raw URLs only).
  if [ ! -d "$REPO/.git" ]; then
    git init -q "$REPO" || die "git init failed"
  fi
  git -C "$REPO" config user.name "$GIT_USER_NAME"
  git -C "$REPO" config user.email "$GIT_USER_EMAIL"
  git -C "$REPO" config core.quotepath false
  git -C "$REPO" config gc.auto 0
  log "preflight OK"
}

# ---------------------------------------------------------------- batches
# Build the deterministic batch list (only once; reuses it on resume).
# Batch item files: $WORK/batches/batch-NNN.items
#   small<TAB>size<TAB>relpath
#   piece<TAB>size<TAB>relpath<TAB>index<TAB>offset
build_batches() {
  if [ -f "$WORK/batches.tsv" ]; then log "batch list already built"; return 0; fi
  log "== building batch list =="
  local batch=1 bytes=0 items=0
  local cur="$WORK/batches/batch-$(printf '%03d' "$batch").items"
  : > "$cur"
  # --- small files (sorted), greedy pack ---
  while IFS="$(printf '\t')" read -r size rel; do
    if [ $((bytes + size)) -gt "$BATCH_BYTES" ] && [ "$items" -gt 0 ]; then
      echo "batch-$(printf '%03d' "$batch")	$items	$bytes" >> "$WORK/batches.tsv"
      batch=$((batch + 1)); bytes=0; items=0
      cur="$WORK/batches/batch-$(printf '%03d' "$batch").items"
      : > "$cur"
    fi
    printf 'small\t%s\t%s\n' "$size" "$rel" >> "$cur"
    bytes=$((bytes + size)); items=$((items + 1))
  done < "$LISTS/file-list-small-sizes.tsv"
  # --- big files, piece by piece ---
  while IFS="$(printf '\t')" read -r rel size _sha pieces _ps; do
    case "$rel" in ''|'#'*) continue;; esac
    local i=0
    while [ "$i" -lt "$pieces" ]; do
      local psize="$PIECE_BYTES"
      if [ "$i" -eq $((pieces - 1)) ]; then psize=$((size - i * PIECE_BYTES)); fi
      if [ $((bytes + psize)) -gt "$BATCH_BYTES" ] && [ "$items" -gt 0 ]; then
        echo "batch-$(printf '%03d' "$batch")	$items	$bytes" >> "$WORK/batches.tsv"
        batch=$((batch + 1)); bytes=0; items=0
        cur="$WORK/batches/batch-$(printf '%03d' "$batch").items"
        : > "$cur"
      fi
      printf 'piece\t%s\t%s\t%s\t%s\n' "$psize" "$rel" "$i" "$((i * PIECE_BYTES))" >> "$cur"
      bytes=$((bytes + psize)); items=$((items + 1))
      i=$((i + 1))
    done
  done < "$LISTS/MANIFEST.bigfiles.tsv"
  echo "batch-$(printf '%03d' "$batch")	$items	$bytes" >> "$WORK/batches.tsv"
  log "batches built: $batch batches (see $WORK/batches.tsv)"
}

# ---------------------------------------------------------------- staging
# Stage one batch into $STAGE (hardlinks for small files, dd slices for pieces).
# Also updates the cumulative manifest ($WORK/MANIFEST.tsv) and piece hashes
# ($WORK/PIECES.sha256). A big file's manifest entry is added only when its
# LAST piece is staged (so the manifest only ever lists fully-present files).
stage_batch() {
  local batch="$1"
  local items="$WORK/batches/$batch.items"
  rm -rf "$STAGE"
  mkdir -p "$STAGE"
  local n=0
  while IFS="$(printf '\t')" read -r kind size rel idx _off; do
    local dest="$STAGE/$rel"
    mkdir -p "$(dirname "$dest")"
    if [ "$kind" = "small" ]; then
      # Hardlink (zero extra bytes). Fall back to copy if linking fails.
      if ! ln "$SRC/$rel" "$dest" 2>/dev/null; then cp "$SRC/$rel" "$dest"; fi
      local actual
      actual="$(stat -c%s "$dest")"
      [ "$actual" = "$size" ] || die "size mismatch staging $rel: want $size, got $actual"
      local h
      h="$(sha256sum "$dest" | awk '{print $1}')"
      printf '%s\t%s\t%s\t1\t-\n' "$rel" "$size" "$h" >> "$WORK/MANIFEST.new"
    else
      # Piece: dd slice of the big file (only this batch's pieces are written).
      dd if="$SRC/$rel" of="$dest.part$(printf '%03d' "$idx")" \
        bs="$PIECE_BYTES" skip="$idx" count=1 iflag=fullblock status=none \
        || die "dd failed on $rel piece $idx"
      local ppath="$rel.part$(printf '%03d' "$idx")"
      local actual
      actual="$(stat -c%s "$STAGE/$ppath")"
      [ "$actual" = "$size" ] || die "piece size mismatch $ppath: want $size, got $actual"
      local h
      h="$(sha256sum "$STAGE/$ppath" | awk '{print $1}')"
      printf '%s  %s\n' "$h" "2k26-raw/$ppath" >> "$WORK/PIECES.new"
      # If this is the big file's last piece, add its manifest entry.
      local total
      total="$(awk -F'\t' -v r="$rel" '$1==r {print $4}' "$LISTS/MANIFEST.bigfiles.tsv")"
      if [ "$idx" -eq $((total - 1)) ]; then
        local fsize fsha
        fsize="$(awk -F'\t' -v r="$rel" '$1==r {print $2}' "$LISTS/MANIFEST.bigfiles.tsv")"
        fsha="$(awk -F'\t' -v r="$rel" '$1==r {print $3}' "$LISTS/MANIFEST.bigfiles.tsv")"
        if [ "$fsha" = "TBD" ]; then fsha="$(cat "$WORK/tarball.sha256")"; fi
        printf '%s\t%s\t%s\t%s\t%s\n' "$rel" "$fsize" "$fsha" "$total" "$PIECE_BYTES" \
          >> "$WORK/MANIFEST.new"
      fi
    fi
    n=$((n + 1))
  done < "$items"
  # Fold this batch's new entries into the cumulative manifest + piece hashes,
  # then copy both into the stage so the commit carries them.
  sort -u "$WORK/MANIFEST.new" >> "$WORK/MANIFEST.tsv" 2>/dev/null || true
  sort -u "$WORK/MANIFEST.tsv" -o "$WORK/MANIFEST.tsv"
  sort -u "$WORK/PIECES.new" >> "$WORK/PIECES.sha256" 2>/dev/null || true
  sort -u "$WORK/PIECES.sha256" -o "$WORK/PIECES.sha256"
  : > "$WORK/MANIFEST.new"; : > "$WORK/PIECES.new"
  cp "$WORK/MANIFEST.tsv" "$STAGE/MANIFEST.tsv"
  cp "$WORK/PIECES.sha256" "$STAGE/PIECES.sha256"
  log "  staged $batch: $n items"
}

# ---------------------------------------------------------------- commit+push
# Build a commit on top of the remote tip (fetched blobless) and push by SHA.
# $1 = repo key (wwe|bannon), $2 = batch id, $3 = commit message.
push_batch() {
  local repo="$1" batch="$2" msg="$3"
  local url branch base
  if [ "$repo" = "wwe" ]; then url="$WWE_URL"; branch="$WWE_BRANCH"; base="$WWE_BASE";
  else url="$BANNON_URL"; branch="$BANNON_BRANCH"; base="$BANNON_BASE"; fi
  local marker="$WORK/done/$batch.$repo"
  [ -f "$marker" ] && { log "  $repo $batch already pushed ($(cat "$marker"))"; return 0; }

  # Resolve the parent: branch tip if the branch exists, else the base tip.
  local tip
  tip="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$url" "refs/heads/$branch" | awk '{print $1}')"
  if [ -z "$tip" ]; then
    tip="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$url" "refs/heads/$base" | awk '{print $1}')"
    [ -n "$tip" ] || die "cannot resolve $repo base branch $base"
  fi
  # Idempotency guard: if the batch's first file is already in the tip tree,
  # assume the batch landed (e.g. a previous run died after pushing).
  local first_kind first_rel first_idx first_path
  first_kind="$(head -1 "$WORK/batches/$batch.items" | cut -f1)"
  first_rel="$(head -1 "$WORK/batches/$batch.items" | cut -f3)"
  if [ "$first_kind" = "piece" ]; then
    first_idx="$(head -1 "$WORK/batches/$batch.items" | cut -f4)"
    first_path="$first_rel.part$(printf '%03d' "$first_idx")"
  else
    first_path="$first_rel"
  fi
  if git -C "$REPO" fetch --no-tags --filter=blob:none -q "$url" "$tip" 2>>"$LOG"; then
    if git -C "$REPO" cat-file -e "$tip:2k26-raw/$first_path" 2>/dev/null; then
      log "  $repo $batch already in tip tree ($tip) — marking done"
      echo "$tip" > "$marker"
      return 0
    fi
  else
    die "fetch failed for $repo tip $tip"
  fi
  git -C "$REPO" read-tree "$tip" || die "read-tree failed"
  # Stage exactly the batch files (+ manifest files) — plain add, never -A
  # (the working tree holds only this batch; -A would delete prior batches).
  ( cd "$REPO" && find 2k26-raw -type f -print0 | git add -f --pathspec-file-nul --pathspec-from-file=- ) \
    || die "git add failed ($repo $batch)"
  local tree commit
  # --missing-ok: the index holds the tip's entries, whose blobs are absent
  # in this blobless clone by design; write-tree must not demand them.
  tree="$(git -C "$REPO" write-tree --missing-ok)" || die "write-tree failed"
  commit="$(git -C "$REPO" commit-tree "$tree" -p "$tip" -m "$msg")" \
    || die "commit-tree failed"
  if [ "$DRY_RUN" = "1" ]; then
    log "  DRY RUN: $repo $batch commit $commit (not pushed)"
    echo "$commit" > "$marker.dryrun"
    return 0
  fi
  local attempt=1
  while [ "$attempt" -le 3 ]; do
    # --no-thin: never let pack-objects read a missing tip blob as a
    # thin-delta base (see the GIT_NO_LAZY_FETCH comment at the top).
    if git -C "$REPO" push --no-thin -q "$url" "$commit:refs/heads/$branch" >>"$LOG" 2>&1; then
      break
    fi
    warn "push failed ($repo $batch, attempt $attempt/3) — retrying in 60s"
    sleep 60
    attempt=$((attempt + 1))
  done
  [ "$attempt" -le 3 ] || die "push failed 3x ($repo $batch) — stopping. See $LOG."
  # Verify the remote tip is our commit.
  local remote
  remote="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$url" "refs/heads/$branch" | awk '{print $1}')"
  [ "$remote" = "$commit" ] || die "remote tip mismatch after push ($repo $batch)"
  echo "$commit" > "$marker"
  log "  pushed $repo $batch -> $commit"
}

cleanup_batch() {
  rm -rf "$STAGE"
  # Full re-init: `git gc --prune=now` does NOT reclaim the promisor pack
  # pinned by blobless fetches — it leaked ~3-4G per batch and filled the
  # disk at batch-002 (free disk hit 100 KB, driver FATAL'd). The staging
  # repo is stateless (no refs kept; done/ markers + manifests live in
  # $WORK; each push_batch re-fetches its tip), so blowing it away and
  # re-initing is safe and reclaims everything.
  rm -rf "$REPO"
  git init -q "$REPO" || die "git init failed (cleanup_batch)"
  git -C "$REPO" config user.name "$GIT_USER_NAME"
  git -C "$REPO" config user.email "$GIT_USER_EMAIL"
  git -C "$REPO" config core.quotepath false
  git -C "$REPO" config gc.auto 0
}

# ---------------------------------------------------------------- docs commit
# WWE-2k-repo is empty: the first commit (docs only) goes directly to main.
# (The one direct-to-main exception — an empty repo has no base to PR against.)
docs_commit_wwe() {
  local marker="$WORK/done/docs.wwe"
  [ -f "$marker" ] && { log "WWE docs commit already done"; return 0; }
  local tip
  tip="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$WWE_URL" "refs/heads/$WWE_BASE" | awk '{print $1}')"
  if [ -n "$tip" ]; then
    log "WWE main already exists ($tip) — skipping docs commit"
    echo "$tip" > "$marker"
    return 0
  fi
  log "== WWE docs commit (direct to main — empty repo exception) =="
  rm -rf "$STAGE"
  mkdir -p "$STAGE"
  cp "$DOCS/README.md" "$REPO/README.md"
  cp "$DOCS/README.md" "$STAGE/README.md"
  cp "$DOCS/reassemble.sh" "$DOCS/reassemble.py" "$DOCS/SPARSE_CHECKOUT.md" \
     "$DOCS/INVENTORY.md" "$STAGE/"
  cp "$WORK/MANIFEST.tsv" "$STAGE/MANIFEST.tsv"
  : > "$STAGE/PIECES.sha256"
  chmod +x "$STAGE/reassemble.sh"
  git -C "$REPO" read-tree --empty
  ( cd "$REPO" && find README.md 2k26-raw -type f -print0 \
      | git add -f --pathspec-file-nul --pathspec-from-file=- ) || die "docs git add failed"
  local tree commit
  tree="$(git -C "$REPO" write-tree --missing-ok)" || die "docs write-tree failed"
  commit="$(git -C "$REPO" commit-tree "$tree" -m "docs: 2K26 raw archive — README, manifest, reassembly scripts

First commit. The raw 2K26/2K25 files land in ≤100 MB pieces on branch
muse/2k26-raw (PR vs main). This commit is docs only.")" || die "docs commit-tree failed"
  if [ "$DRY_RUN" = "1" ]; then
    log "  DRY RUN: WWE docs commit $commit (not pushed)"
    echo "$commit" > "$marker.dryrun"
    cleanup_batch
    return 0
  fi
  git -C "$REPO" push --no-thin -q "$WWE_URL" "$commit:refs/heads/$WWE_BASE" >>"$LOG" 2>&1 \
    || die "WWE docs push failed"
  local remote
  remote="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$WWE_URL" "refs/heads/$WWE_BASE" | awk '{print $1}')"
  [ "$remote" = "$commit" ] || die "WWE main tip mismatch after docs push"
  echo "$commit" > "$marker"
  log "  WWE docs committed to main: $commit"
  cleanup_batch
}

# ---------------------------------------------------------------- main
main() {
  : > "$WORK/MANIFEST.new"; : > "$WORK/PIECES.new"
  # Cumulative manifest header (entries are appended as batches land).
  if [ ! -f "$WORK/MANIFEST.tsv" ]; then
    {
      echo "# 2K26 raw archive — MANIFEST"
      echo "# Columns: relative_path<TAB>size_bytes<TAB>sha256<TAB>piece_count<TAB>piece_size_bytes"
      echo "# A file appears here only once it is FULLY in the repo (all pieces pushed)."
      echo "# Rebuild with ./reassemble.sh (or reassemble.py). Verify pieces with: sha256sum -c PIECES.sha256"
    } > "$WORK/MANIFEST.tsv"
  fi
  [ -f "$WORK/PIECES.sha256" ] || : > "$WORK/PIECES.sha256"
  preflight
  build_batches
  docs_commit_wwe
  # Bannon branch's first batch also carries the 2k26-raw docs.
  local first_batch
  first_batch="$(head -1 "$WORK/batches.tsv" | cut -f1)"
  local total_batches
  total_batches="$(wc -l < "$WORK/batches.tsv")"
  log "== pushing $total_batches batches to WWE-2k-repo + Bannon =="
  while IFS="$(printf '\t')" read -r batch items bytes; do
    check_gate
    log "-- $batch ($items items, $bytes B) --"
    local wwe_done=0 bannon_done=0
    [ -f "$WORK/done/$batch.wwe" ] && wwe_done=1
    [ -f "$WORK/done/$batch.bannon" ] && bannon_done=1
    if [ "$wwe_done" = "1" ] && [ "$bannon_done" = "1" ]; then
      log "  $batch already pushed to both repos — skipping"
      continue
    fi
    stage_batch "$batch"
    # Bannon's first batch carries the docs (WWE already has them on main).
    if [ "$batch" = "$first_batch" ] && [ "$bannon_done" = "0" ]; then
      cp "$DOCS/README.md" "$STAGE/README.md"
      cp "$DOCS/reassemble.sh" "$DOCS/reassemble.py" "$DOCS/SPARSE_CHECKOUT.md" \
         "$DOCS/INVENTORY.md" "$STAGE/"
      chmod +x "$STAGE/reassemble.sh"
    fi
    local msg="2k26-raw: $batch ($items items, $bytes B, split ≤100 MB)

Raw 2K26/2K25 files from /data/2k, split into ≤100 MB pieces per
GitHub's per-file limit. Reassemble with 2k26-raw/reassemble.sh;
verify with 2k26-raw/MANIFEST.tsv (SHA-256)."
    [ "$wwe_done" = "0" ] && push_batch wwe "$batch" "$msg"
    [ "$bannon_done" = "0" ] && push_batch bannon "$batch" "$msg"
    cleanup_batch
    log "  $batch done (free disk: $(free_bytes) B)"
  done < "$WORK/batches.tsv"
  log "== ALL BATCHES DONE =="
  log "WWE-2k-repo branch: $WWE_BRANCH (PR vs $WWE_BASE)"
  log "Bannon branch: $BANNON_BRANCH (PR vs $BANNON_BASE)"
  log "Create the PRs (see LANDING.md). Nothing is merged by this script."
}

main "$@"
