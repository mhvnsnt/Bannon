#!/usr/bin/env python3
"""Patch the Lane A driver + README on the VM (run once; safe to re-run,
replacements that are already applied are skipped).

Fixes:
1. push-alt-sources.sh: seed WORK/MANIFEST.tsv + PIECES.sha256 from the
   branch tip before staging, so each game run keeps the previous games'
   entries (the repo holds ONE cumulative manifest at alt-sources/ level).
   Without this, game N's first batch would wipe games 1..N-1 from the
   manifest. Seeding is idempotent (sort -u) so re-runs/resumes are safe.
2. push-alt-sources.sh: generic manifest header ("all games").
3. README.md: correct sizes (measured via du), correct manifest layout
   (cumulative at alt-sources/ level, not per-game), correct reassemble
   invocation (run from alt-sources/, not the game dir).
"""
import sys

DRIVER = "/home/ubuntu/alt-sources-push/push-alt-sources.sh"
README = "/home/ubuntu/alt-sources-push/README.md"


def replace_once(text, old, new, label):
    n = text.count(old)
    if n == 0:
        print(f"SKIP (not found, maybe already applied): {label}")
        return text
    if n > 1:
        print(f"ERROR: {label} found {n}x, expected 1 - aborting")
        sys.exit(1)
    print(f"patched: {label}")
    return text.replace(old, new)


# --- driver ---
src = open(DRIVER, encoding="utf-8").read()
open(DRIVER + ".orig", "w", encoding="utf-8").write(src)

src = replace_once(
    src,
    'echo "# alt-sources archive — MANIFEST ($GAME)"',
    'echo "# alt-sources archive — MANIFEST (all games)"',
    "driver: generic manifest header",
)

seed_fn = """# ---------------------------------------------------------------- manifests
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
  git -C "$REPO" remote add origin "$BANNON_URL" 2>/dev/null \\
    || git -C "$REPO" remote set-url origin "$BANNON_URL"
  git -C "$REPO" config extensions.partialClone origin
  git -C "$REPO" config remote.origin.promisor true
  git -C "$REPO" config remote.origin.partialCloneFilter blob:none
  git -C "$REPO" fetch --no-tags --filter=blob:none -q origin "$tip" 2>>"$LOG" \\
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

"""
src = replace_once(
    src,
    "# ---------------------------------------------------------------- batches\n",
    seed_fn + "# ---------------------------------------------------------------- batches\n",
    "driver: seed_manifests function",
)

src = replace_once(
    src,
    "  preflight\n  build_batches\n",
    "  preflight\n  seed_manifests\n  build_batches\n",
    "driver: seed_manifests call",
)

open(DRIVER, "w", encoding="utf-8").write(src)

# --- README ---
rm = open(README, encoding="utf-8").read()
open(README + ".orig", "w", encoding="utf-8").write(rm)

rm = replace_once(rm, "**This directory is ~22 GB.**",
                  "**This directory is ~27.5 GB.**", "readme: total size")
rm = replace_once(
    rm,
    "| `alt-sources/wwe2k22/` | Extracted WWE 2K22 files | 5.4 GB |",
    "| `alt-sources/wwe2k22/` | Extracted WWE 2K22 files | 5.7 GB |",
    "readme: wwe2k22 size")
rm = replace_once(
    rm,
    "| `alt-sources/overgrowth/` | Overgrowth v1.4.0 (single zip, split) | 4.8 GB |",
    "| `alt-sources/overgrowth/` | Overgrowth v1.4.0 (single zip, split) | 8.1 GB |",
    "readme: overgrowth size")
rm = replace_once(
    rm,
    "| `alt-sources/firepro/` | Fire Pro Wrestling World v2.15.2 install | 4.8 GB |",
    "| `alt-sources/firepro/` | Fire Pro Wrestling World v2.15.2 install | 5.1 GB |",
    "readme: firepro size")
rm = replace_once(
    rm,
    "| `alt-sources/wwe2k19/` | WWE 2K19 extracted subset | 2.6 GB |",
    "| `alt-sources/wwe2k19/` | WWE 2K19 extracted subset | 2.7 GB |",
    "readme: wwe2k19 size")
rm = replace_once(
    rm,
    "| `alt-sources/human-fall-flat/` | Human Fall Flat archive + partial | 1.2 GB |",
    "| `alt-sources/human-fall-flat/` | Human Fall Flat archive + partial | 2.3 GB |",
    "readme: hff size")
rm = replace_once(
    rm,
    "Each game directory has its own `MANIFEST.tsv` + `PIECES.sha256` +\n"
    "`reassemble.sh` / `reassemble.py` (the scripts at this level work from any\n"
    "game directory — run them inside the game dir you want to rebuild).",
    "`MANIFEST.tsv` + `PIECES.sha256` at this level are cumulative across all\n"
    "games (paths are `<game>/...`). `reassemble.sh` / `reassemble.py` live at\n"
    "this level too — run them from here.",
    "readme: manifest layout")
rm = replace_once(
    rm,
    "```sh\ncd alt-sources/wwe2k22\n./reassemble.sh            # or: python3 reassemble.py\n```",
    "```sh\ncd alt-sources\n./reassemble.sh            # or: python3 reassemble.py\n```\n\n"
    "To rebuild a single game, filter the manifest first:\n\n"
    "```sh\ngrep '^wwe2k22/' MANIFEST.tsv > wwe2k22.tsv\n"
    "./reassemble.sh wwe2k22.tsv reassembled-wwe2k22\n```",
    "readme: reassemble invocation")
open(README, "w", encoding="utf-8").write(rm)
print("ALL PATCHES APPLIED")
