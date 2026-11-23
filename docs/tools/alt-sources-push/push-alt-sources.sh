#!/bin/bash
# push-alt-sources.sh — land one /data/alt-sources/<game> into Bannon in ≤100 MB pieces.
#
# RUNS ON the Oracle VM (bannon-oracle-vm). Adapted from the 2K26 raw push
# driver (/home/ubuntu/2k26-raw-push/push-2k26-raw.sh) — same proven pattern:
# hardlinked staging, dd-split big files, plumbing commits on a blobless
# tip, push by SHA, full staging-repo re-init between batches.
#
# Usage (one game per invocation, biggest first):
#   GAME=wwe2k22 ./push-alt-sources.sh
#   GAME=overgrowth DRY_RUN=1 ./push-alt-sources.sh   # build + commit, push nothing
#
# Differences from the raw push driver:
#   * Single repo (Bannon only), branch muse/alt-sources vs muse/web-upgrade.
#   * 1 GiB batches (raw push used 2 GiB; VM disk is tight at ~7.8G free —
#     peak transient per batch ≈ 2x batch size, so 1 GiB batches peak ~2G).
#   * Floor check runs AFTER cleanup too: if free disk is still under the
#     floor after the staging repo is re-inited, something ELSE is eating
#     disk — stop with a distinct message instead of looping.
#   * Per-game workdirs ($HOME/alt-sources-push/<game>/) so each game is
#     independently resumable and deletable once verified.
#
# Layout in Bannon (branch muse/alt-sources):
#   alt-sources/<game>/...  (files whole if ≤99 MB, else .partNNN pieces)
#   alt-sources/MANIFEST.tsv, alt-sources/PIECES.sha256, alt-sources/README.md,
#   alt-sources/reassemble.sh, alt-sources/reassemble.py
#
# This script contains NO credentials and never prints any. It NEVER deletes
# source files — deletion happens separately, only after verification.
set -u

# ---------------------------------------------------------------- config
GAME="${GAME:?set GAME to the /data/alt-sources/<game> subdir (e.g. GAME=wwe2k22)}"
SRC="/data/alt-sources/$GAME"
WORK="${WORK:-$HOME/alt-sources-push/$GAME}"
REPO="$WORK/repo"
STAGE="$REPO/alt-sources"
DOCS="${DOCS:-$HOME/alt-sources-push}"   # README.md, reassemble.*, INVENTORY.md
BATCH_BYTES="${BATCH_BYTES:-1073741824}"   # 1 GiB per batch
PIECE_BYTES="${PIECE_BYTES:-99000000}"     # 99 MB pieces (GitHub: <100 MB)
MIN_FREE_BYTES="${MIN_FREE_BYTES:-3221225472}"  # stop if free disk < 3 GiB
DRY_RUN="${DRY_RUN:-0}"
BANNON_URL="${BANNON_URL:-https://github.com/mhvnsnt/Bannon.git}"
BANNON_BRANCH="muse/alt-sources"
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
  if runner_running; then die "a Runner.Worker job is running — stopping (never work under a running job)"; fi
  local free
  free="$(free_bytes)"
  if [ "$free" -lt "$MIN_FREE_BYTES" ]; then die "free disk ${free}B < floor ${MIN_FREE_BYTES}B — stopping"; fi
}

# ---------------------------------------------------------------- preflight
preflight() {
  log "== preflight ($GAME) =="
  check_gate
  command -v git >/dev/null || die "git not found"
  command -v sha256sum >/dev/null || die "sha256sum not found"
  command -v dd >/dev/null || die "dd not found"
  [ -d "$SRC" ] || die "source dir missing: $SRC"
  for f in file-list-small-sizes.tsv MANIFEST.bigfiles.tsv; do
    [ -f "$WORK/$f" ] || die "missing $WORK/$f (build the file lists first)"
  done
  for f in README.md reassemble.sh reassemble.py; do
    [ -f "$DOCS/$f" ] || die "missing $DOCS/$f (deploy the docs first)"
  done
  if tr -d '\t' < "$WORK/file-list-small-sizes.tsv" | LC_ALL=C grep -q '[[:cntrl:]]'; then
    die "control characters in file list — aborting"
  fi
  log "-- auth check --"
  GIT_TERMINAL_PROMPT=0 git ls-remote "$BANNON_URL" HEAD >>"$LOG" 2>&1 \
    || die "no working git auth for $BANNON_URL — arrange auth first"
  log "auth OK"
  # Verify the big source files (size check; hashes computed at list-build time).
  log "-- verifying big source files (sizes) --"
  while IFS="$(printf '\t')" read -r rel size sha _pieces _ps; do
    case "$rel" in ''|'#'*) continue;; esac
    [ -f "$SRC/$rel" ] || die "missing source: $SRC/$rel"
    local actual
    actual="$(stat -c%s "$SRC/$rel")"
    [ "$actual" = "$size" ] || die "size mismatch on $rel: want $size, got $actual"
    log "  $rel: OK ($size B)"
  done < "$WORK/MANIFEST.bigfiles.tsv"
  if [ ! -d "$REPO/.git" ]; then
    git init -q "$REPO" || die "git init failed"
  fi
  git -C "$REPO" config user.name "$GIT_USER_NAME"
  git -C "$REPO" config user.email "$GIT_USER_EMAIL"
  git -C "$REPO" config core.quotepath false
  git -C "$REPO" config gc.auto 0
  log "preflight OK"
}

# ---------------------------------------------------------------- manifests
# The repo holds ONE cumulative alt-sources/MANIFEST.tsv + PIECES.sha256
# covering all games (reassemble.sh runs from alt-sources/ with GAME/-prefixed
# paths). Each game run starts from a fresh per-game WORK manifest, so seed it
# from the branch tip first - otherwise game N would wipe games 1..N-1 from
# the manifest. Idempotent (sort -u) so re-runs/resumes are safe.
seed_manifests() {
  local tip
  tip="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$BANNON_URL" "refs/heads/$BANNON_BRANCH" | awk '{print $1}')"
  if [ -z "$tip" ]; then
    log "seed: no $BANNON_BRANCH on origin yet - manifests start empty"
    return 0
  fi
  # Named remote + explicit promisor config: blobless fetch by URL does not
  # record a promisor remote, and cat-file -p below needs on-demand blob fetch.
  git -C "$REPO" remote add origin "$BANNON_URL" 2>/dev/null \
    || git -C "$REPO" remote set-url origin "$BANNON_URL"
  git -C "$REPO" config extensions.partialClone origin
  git -C "$REPO" config remote.origin.promisor true
  git -C "$REPO" config remote.origin.partialCloneFilter blob:none
  git -C "$REPO" fetch --no-tags --filter=blob:none -q origin "$tip" 2>>"$LOG" \
    || die "seed: fetch of $BANNON_BRANCH tip failed"
  if git -C "$REPO" cat-file -e "$tip:alt-sources/MANIFEST.tsv" 2>/dev/null; then
    git -C "$REPO" cat-file -p "$tip:alt-sources/MANIFEST.tsv" | grep -v '^#' >> "$WORK/MANIFEST.tsv" || true
    sort -u "$WORK/MANIFEST.tsv" -o "$WORK/MANIFEST.tsv"
    log "seed: MANIFEST.tsv seeded from tip ($tip)"
  fi
  if git -C "$REPO" cat-file -e "$tip:alt-sources/PIECES.sha256" 2>/dev/null; then
    git -C "$REPO" cat-file -p "$tip:alt-sources/PIECES.sha256" >> "$WORK/PIECES.sha256" || true
    sort -u "$WORK/PIECES.sha256" -o "$WORK/PIECES.sha256"
    log "seed: PIECES.sha256 seeded from tip ($tip)"
  fi
}

# ---------------------------------------------------------------- batches
build_batches() {
  if [ -f "$WORK/batches.tsv" ]; then log "batch list already built"; return 0; fi
  log "== building batch list =="
  local batch=1 bytes=0 items=0
  local cur="$WORK/batches/batch-$(printf '%03d' "$batch").items"
  : > "$cur"
  while IFS="$(printf '\t')" read -r size rel; do
    if [ $((bytes + size)) -gt "$BATCH_BYTES" ] && [ "$items" -gt 0 ]; then
      echo "batch-$(printf '%03d' "$batch")	$items	$bytes" >> "$WORK/batches.tsv"
      batch=$((batch + 1)); bytes=0; items=0
      cur="$WORK/batches/batch-$(printf '%03d' "$batch").items"
      : > "$cur"
    fi
    printf 'small\t%s\t%s\n' "$size" "$rel" >> "$cur"
    bytes=$((bytes + size)); items=$((items + 1))
  done < "$WORK/file-list-small-sizes.tsv"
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
  done < "$WORK/MANIFEST.bigfiles.tsv"
  echo "batch-$(printf '%03d' "$batch")	$items	$bytes" >> "$WORK/batches.tsv"
  log "batches built: $batch batches (see $WORK/batches.tsv)"
}

# ---------------------------------------------------------------- staging
stage_batch() {
  local batch="$1"
  local items="$WORK/batches/$batch.items"
  rm -rf "$STAGE"
  mkdir -p "$STAGE/$GAME"
  local n=0
  while IFS="$(printf '\t')" read -r kind size rel idx _off; do
    local dest="$STAGE/$GAME/$rel"
    mkdir -p "$(dirname "$dest")"
    if [ "$kind" = "small" ]; then
      if ! ln "$SRC/$rel" "$dest" 2>/dev/null; then cp "$SRC/$rel" "$dest"; fi
      local actual
      actual="$(stat -c%s "$dest")"
      [ "$actual" = "$size" ] || die "size mismatch staging $rel: want $size, got $actual"
      local h
      h="$(sha256sum "$dest" | awk '{print $1}')"
      printf '%s/%s\t%s\t%s\t1\t-\n' "$GAME" "$rel" "$size" "$h" >> "$WORK/MANIFEST.new"
    else
      dd if="$SRC/$rel" of="$dest.part$(printf '%03d' "$idx")" \
        bs="$PIECE_BYTES" skip="$idx" count=1 iflag=fullblock status=none \
        || die "dd failed on $rel piece $idx"
      local ppath="$GAME/$rel.part$(printf '%03d' "$idx")"
      local actual
      actual="$(stat -c%s "$STAGE/$ppath")"
      [ "$actual" = "$size" ] || die "piece size mismatch $ppath: want $size, got $actual"
      local h
      h="$(sha256sum "$STAGE/$ppath" | awk '{print $1}')"
      printf '%s  %s\n' "$h" "alt-sources/$ppath" >> "$WORK/PIECES.new"
      local total
      total="$(awk -F'\t' -v r="$rel" '$1==r {print $4}' "$WORK/MANIFEST.bigfiles.tsv")"
      if [ "$idx" -eq $((total - 1)) ]; then
        local fsize fsha
        fsize="$(awk -F'\t' -v r="$rel" '$1==r {print $2}' "$WORK/MANIFEST.bigfiles.tsv")"
        fsha="$(awk -F'\t' -v r="$rel" '$1==r {print $3}' "$WORK/MANIFEST.bigfiles.tsv")"
        printf '%s/%s\t%s\t%s\t%s\t%s\n' "$GAME" "$rel" "$fsize" "$fsha" "$total" "$PIECE_BYTES" \
          >> "$WORK/MANIFEST.new"
      fi
    fi
    n=$((n + 1))
  done < "$items"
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
push_batch() {
  local batch="$1" msg="$2"
  local marker="$WORK/done/$batch.bannon"
  [ -f "$marker" ] && { log "  bannon $batch already pushed ($(cat "$marker"))"; return 0; }

  local tip
  tip="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$BANNON_URL" "refs/heads/$BANNON_BRANCH" | awk '{print $1}')"
  if [ -z "$tip" ]; then
    tip="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$BANNON_URL" "refs/heads/$BANNON_BASE" | awk '{print $1}')"
    [ -n "$tip" ] || die "cannot resolve Bannon base branch $BANNON_BASE"
  fi
  local first_kind first_rel first_idx first_path
  first_kind="$(head -1 "$WORK/batches/$batch.items" | cut -f1)"
  first_rel="$(head -1 "$WORK/batches/$batch.items" | cut -f3)"
  if [ "$first_kind" = "piece" ]; then
    first_idx="$(head -1 "$WORK/batches/$batch.items" | cut -f4)"
    first_path="$GAME/$first_rel.part$(printf '%03d' "$first_idx")"
  else
    first_path="$GAME/$first_rel"
  fi
  if git -C "$REPO" fetch --no-tags --filter=blob:none -q "$BANNON_URL" "$tip" 2>>"$LOG"; then
    if git -C "$REPO" cat-file -e "$tip:alt-sources/$first_path" 2>/dev/null; then
      log "  bannon $batch already in tip tree ($tip) — marking done"
      echo "$tip" > "$marker"
      return 0
    fi
  else
    die "fetch failed for Bannon tip $tip"
  fi
  git -C "$REPO" read-tree "$tip" || die "read-tree failed"
  ( cd "$REPO" && find alt-sources -type f -print0 | git add -f --pathspec-file-nul --pathspec-from-file=- ) \
    || die "git add failed (bannon $batch)"
  local tree commit
  tree="$(git -C "$REPO" write-tree)" || die "write-tree failed"
  commit="$(git -C "$REPO" commit-tree "$tree" -p "$tip" -m "$msg")" \
    || die "commit-tree failed"
  if [ "$DRY_RUN" = "1" ]; then
    log "  DRY RUN: bannon $batch commit $commit (not pushed)"
    echo "$commit" > "$marker.dryrun"
    return 0
  fi
  local attempt=1
  while [ "$attempt" -le 3 ]; do
    # r3 2026-11-21: pack.window=0 + --no-thin (proven by the 2k26 raw-push lane,
    # batch-006): pack-objects delta search otherwise lazy-fetches EVERY prior
    # blob on the branch as a potential delta base (10-17G download per batch,
    # growing with cumulative content) -- that download filled the disk twice
    # (15:47Z, 17:17Z). With delta search off, the push ships only new objects.
    if git -c pack.window=0 -C "$REPO" push --no-thin -q "$BANNON_URL" "$commit:refs/heads/$BANNON_BRANCH" >>"$LOG" 2>&1; then
      break
    fi
    warn "push failed (bannon $batch, attempt $attempt/3) — retrying in 60s"
    sleep 60
    attempt=$((attempt + 1))
  done
  [ "$attempt" -le 3 ] || die "push failed 3x (bannon $batch) — stopping. See $LOG."
  local remote
  remote="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$BANNON_URL" "refs/heads/$BANNON_BRANCH" | awk '{print $1}')"
  [ "$remote" = "$commit" ] || die "remote tip mismatch after push (bannon $batch)"
  echo "$commit" > "$marker"
  log "  pushed bannon $batch -> $commit"
}

cleanup_batch() {
  rm -rf "$STAGE"
  rm -rf "$REPO"
  git init -q "$REPO" || die "git init failed (cleanup_batch)"
  git -C "$REPO" config user.name "$GIT_USER_NAME"
  git -C "$REPO" config user.email "$GIT_USER_EMAIL"
  git -C "$REPO" config core.quotepath false
  git -C "$REPO" config gc.auto 0
  # Floor check AFTER cleanup: if disk is still under the floor with a fresh
  # empty staging repo, something ELSE is eating disk — stop distinctly.
  local free
  free="$(free_bytes)"
  if [ "$free" -lt "$MIN_FREE_BYTES" ]; then
    die "free disk still ${free}B < floor ${MIN_FREE_BYTES}B AFTER cleanup — something else is eating disk, stopping"
  fi
}

# ---------------------------------------------------------------- main
main() {
  : > "$WORK/MANIFEST.new"; : > "$WORK/PIECES.new"
  if [ ! -f "$WORK/MANIFEST.tsv" ]; then
    {
      echo "# alt-sources archive — MANIFEST (all games)"
      echo "# Columns: relative_path<TAB>size_bytes<TAB>sha256<TAB>piece_count<TAB>piece_size_bytes"
      echo "# A file appears here only once it is FULLY in the repo (all pieces pushed)."
      echo "# Rebuild with ./reassemble.sh (or reassemble.py). Verify pieces with: sha256sum -c PIECES.sha256"
    } > "$WORK/MANIFEST.tsv"
  fi
  [ -f "$WORK/PIECES.sha256" ] || : > "$WORK/PIECES.sha256"
  preflight
  seed_manifests
  build_batches
  local first_batch
  first_batch="$(head -1 "$WORK/batches.tsv" | cut -f1)"
  local total_batches
  total_batches="$(wc -l < "$WORK/batches.tsv")"
  log "== pushing $total_batches batches of $GAME to Bannon ($BANNON_BRANCH) =="
  while IFS="$(printf '\t')" read -r batch items bytes; do
    check_gate
    log "-- $batch ($items items, $bytes B) --"
    if [ -f "$WORK/done/$batch.bannon" ]; then
      log "  $batch already pushed — skipping"
      continue
    fi
    stage_batch "$batch"
    # First batch of the FIRST game carries the alt-sources docs.
    if [ "$batch" = "$first_batch" ]; then
      local tip_has_docs=""
      local tip
      tip="$(GIT_TERMINAL_PROMPT=0 git ls-remote "$BANNON_URL" "refs/heads/$BANNON_BRANCH" | awk '{print $1}')"
      if [ -n "$tip" ] && git -C "$REPO" fetch --no-tags --filter=blob:none -q "$BANNON_URL" "$tip" 2>>"$LOG"; then
        if git -C "$REPO" cat-file -e "$tip:alt-sources/README.md" 2>/dev/null; then
          tip_has_docs="yes"
        fi
      fi
      if [ -z "$tip_has_docs" ]; then
        cp "$DOCS/README.md" "$STAGE/README.md"
        cp "$DOCS/reassemble.sh" "$DOCS/reassemble.py" "$STAGE/"
        chmod +x "$STAGE/reassemble.sh"
      fi
    fi
    local msg="alt-sources: $GAME $batch ($items items, $bytes B, split ≤100 MB)

Game source files from /data/alt-sources/$GAME, split into ≤100 MB pieces
per GitHub's per-file limit. Reassemble with alt-sources/reassemble.sh;
verify with alt-sources/MANIFEST.tsv (SHA-256)."
    push_batch "$batch" "$msg"
    cleanup_batch
    log "  $batch done (free disk: $(free_bytes) B)"
  done < "$WORK/batches.tsv"
  log "== ALL BATCHES DONE ($GAME) =="
  log "Bannon branch: $BANNON_BRANCH (PR vs $BANNON_BASE)"
}

main "$@"
