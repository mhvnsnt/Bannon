#!/usr/bin/env python3
"""Build the sweep manifest: exact source -> destination file mapping.

Tier 1 = complete, push-ready. Tier 2 = running-lane snapshots (re-verify at
push time; the lanes are still writing). Also stages a text-only copy of every
to-be-pushed file under /tmp/sweep-scan/ for the gitleaks pre-scan.
"""
import os
import shutil

WS = os.path.expanduser("~/workspace")
SCAN = "/tmp/sweep-scan"
BIN_EXTS = {".png", ".jpg", ".jpeg", ".webm", ".mp4", ".glb", ".zip", ".gz"}

# (source dir, dest dir, tier, exclude_names, exclude_dirs)
RULES = [
    # --- Tier 1: research (Bannon-relevant only) ---
    ("research_notes/human-voices-2026-11-18", "docs/research/human-voices-2026-11-18", 1, {"AGENTS.md"}, set()),
    ("research_notes/google-one-ai-pro-2026-11-19", "docs/research/google-one-ai-pro-2026-11-19", 1, {"AGENTS.md"}, set()),
    ("research_notes/closest-games-neckbreaker-ultraviolence-20261119-1601", "docs/research/closest-games-neckbreaker-ultraviolence-20261119-1601", 1, {"AGENTS.md"}, set()),
    ("research_notes/neckbreaker-ultraviolence-deep-dive-20261119-1609", "docs/research/neckbreaker-ultraviolence-deep-dive-20261119-1609", 1, {"AGENTS.md"}, set()),
    ("research_notes/complete-3d-characters-20261118-1642", "docs/research/complete-3d-characters-20261118-1642", 1, {"AGENTS.md"}, set()),
    ("research_notes/digital-human-avatar-sweep-20261118-1650", "docs/research/digital-human-avatar-sweep-20261118-1650", 1, {"AGENTS.md"}, set()),
    ("research_notes/forge3d-evaluation-2026-11-18", "docs/research/forge3d-evaluation-2026-11-18", 1, {"AGENTS.md"}, set()),
    ("research_notes/wwe2k-moveset-ui-teardown-2026-11-18", "docs/research/wwe2k-moveset-ui-teardown-2026-11-18", 1, {"AGENTS.md"}, set()),
    ("research_notes/oracle-300-credit-uses-20261118-1527", "docs/research/oracle-300-credit-uses-20261118-1527", 1, {"AGENTS.md"}, set()),
    # --- Tier 1: rule rollouts ---
    ("predone-rule-repos", "docs/meta/rule-rollouts/pre-made-parts-first", 1, set(), set()),
    ("sourcing-rule-repos", "docs/meta/rule-rollouts/sourcing-rule", 1, set(), set()),
    ("predecoded-rule-rollout", "docs/meta/rule-rollouts/pre-decoded-first", 1, set(), {"staging", "orig"}),
    # --- Tier 1: gpu inventory ---
    ("gpu-inventory", "docs/meta/gpu-inventory", 1, set(), set()),
    # --- Tier 1: unreal (PROGRESS + scripts + captures + small dryrun only) ---
    ("unreal-engine", "docs/meta/unreal-engine-build", 1, set(), {"Bannon", "UnrealEngine", "Lyra", "logs"}),
    # --- Tier 1: ingest script ---
    ("bannon-allmoves", "tools/ingest/vpw2-koc2", 1, {"pr-body.md", "pr-payload.json"}, {"bannon", "out"}),
    # --- Tier 2: running lanes ---
    ("bannon-rigfix/analysis", "docs/evidence/rigfix-2026-11-20/analysis", 2, set(), set()),
    ("bannon-rigfix/before", "docs/evidence/rigfix-2026-11-20/before", 2, set(), set()),
    ("bannon-rigfix/repro", "docs/evidence/rigfix-2026-11-20/repro", 2, set(), set()),
    ("bannon-rigfix/scripts", "docs/evidence/rigfix-2026-11-20/scripts", 2, set(), set()),
    ("bannon-playability", "docs/evidence/playability-2026-11-20", 2, set(), {"fix"}),
]

# Extra single-file includes (src rel path, dest path, tier)
SINGLES = [
    ("unreal-engine/logs/gitdeps-dryrun2.txt", "docs/meta/unreal-engine-build/logs/gitdeps-dryrun2.txt", 1),
]

# Exclusions inside the broad bannon-playability rule (repro/live is a vendor
# copy of the repo's own live build; fix/ is in-progress work).
PLAY_EXCLUDE_DIRS = {"live"}

rows = []  # (tier, src_rel, dest, size)
for src_rel, dest_dir, tier, excl_names, excl_dirs in RULES:
    src_abs = os.path.join(WS, src_rel)
    for root, dirs, files in os.walk(src_abs):
        rel_root = os.path.relpath(root, src_abs)
        dirs[:] = [d for d in dirs if d not in excl_dirs]
        if src_rel == "bannon-playability" and rel_root == "repro":
            dirs[:] = [d for d in dirs if d not in PLAY_EXCLUDE_DIRS]
        for f in sorted(files):
            if f in excl_names:
                continue
            src_path = os.path.join(root, f)
            rel = os.path.relpath(src_path, src_abs)
            # unreal-engine rule: only PROGRESS.md, *.sh, captures/* land
            if src_rel == "unreal-engine":
                if not (rel == "PROGRESS.md" or rel.endswith(".sh") or rel.startswith("captures/")):
                    continue
            # bannon-allmoves rule: only ingest.py lands
            if src_rel == "bannon-allmoves" and rel != "ingest.py":
                continue
            dest = dest_dir + "/" + rel
            rows.append((tier, os.path.join(src_rel, rel), dest, os.path.getsize(src_path)))

for src_rel, dest, tier in SINGLES:
    p = os.path.join(WS, src_rel)
    rows.append((tier, src_rel, dest, os.path.getsize(p)))

rows.sort(key=lambda r: (r[0], r[2]))

# New files written by the sweep (live in ~/workspace/sweep-meta/staging-new/).
NEW_FILES = [
    "docs/research/README.md",
    "docs/research/human-voices-2026-11-18/PROVENANCE.md",
    "docs/research/google-one-ai-pro-2026-11-19/PROVENANCE.md",
    "docs/research/closest-games-neckbreaker-ultraviolence-20261119-1601/PROVENANCE.md",
    "docs/research/neckbreaker-ultraviolence-deep-dive-20261119-1609/PROVENANCE.md",
    "docs/research/complete-3d-characters-20261118-1642/PROVENANCE.md",
    "docs/research/digital-human-avatar-sweep-20261118-1650/PROVENANCE.md",
    "docs/research/forge3d-evaluation-2026-11-18/PROVENANCE.md",
    "docs/research/wwe2k-moveset-ui-teardown-2026-11-18/PROVENANCE.md",
    "docs/research/oracle-300-credit-uses-20261118-1527/PROVENANCE.md",
    "docs/meta/README.md",
    "docs/meta/rule-rollouts/README.md",
    "docs/meta/rule-rollouts/pre-made-parts-first/README.md",
    "docs/meta/rule-rollouts/sourcing-rule/README.md",
    "docs/meta/rule-rollouts/pre-decoded-first/README.md",
    "docs/meta/gpu-inventory/README.md",
    "docs/meta/unreal-engine-build/README.md",
    "docs/meta/unreal-engine-build/logs/README.md",
    "tools/ingest/vpw2-koc2/README.md",
    "docs/evidence/rigfix-2026-11-20/README.md",
    "docs/evidence/playability-2026-11-20/README.md",
]

with open(os.path.expanduser("~/workspace/sweep-meta/file-list.txt"), "w") as fh:
    fh.write("# SWEEP MANIFEST — mhvnsnt/Bannon, branch muse/sweep-meta vs muse/web-upgrade\n")
    fh.write("# Generated 2026-11-20 ~15:05 UTC from live workdirs. Tier 2 lanes still running: re-verify before push.\n")
    fh.write("# Columns: TIER | SIZE_BYTES | SOURCE (~/workspace/...) | DEST (repo path)\n\n")
    for tier, src, dest, size in rows:
        fh.write(f"{tier} | {size} | {src} | {dest}\n")
    fh.write("\n# --- NEW files (written by the sweep; live in ~/workspace/sweep-meta/staging-new/) ---\n")
    for dest in NEW_FILES:
        fh.write(f"NEW | - | staging-new/{dest} | {dest}\n")

# Text-only staging copy for gitleaks pre-scan.
if os.path.exists(SCAN):
    shutil.rmtree(SCAN)
n_text = n_bin = 0
for tier, src, dest, size in rows:
    if os.path.splitext(src)[1].lower() in BIN_EXTS:
        n_bin += 1
        continue
    dst = os.path.join(SCAN, dest)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copy2(os.path.join(WS, src), dst)
    n_text += 1

t1 = [r for r in rows if r[0] == 1]
t2 = [r for r in rows if r[0] == 2]
print(f"Tier 1 files: {len(t1)}, bytes: {sum(r[3] for r in t1)}")
print(f"Tier 2 files: {len(t2)}, bytes: {sum(r[3] for r in t2)}")
print(f"New files: {len(NEW_FILES)}")
print(f"Total pushed files: {len(rows) + len(NEW_FILES)}")
print(f"Scan copy: {n_text} text files, {n_bin} binaries skipped")
