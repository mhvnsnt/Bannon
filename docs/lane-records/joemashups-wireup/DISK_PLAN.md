# LAND + CLEANUP PLAN — joemashups-wireup (Mars's 2026-11-20 ~15:36 directive)

Get EVERYTHING into the repos and OFF local disk. This lane's footprint:
`~/workspace/joemashups-wireup/` ≈ 3.2 GB + the pull dir's `.rar` sources
(1,082 MB at `~/workspace/joemashups-pull/sources/pwm-free/` — 23 JOEMASHUPS + SES_HEAD retro Orton).

RULE: nothing is deleted until its repo copy is VERIFIED (file present in
the repo, byte count / hash matches). Delete in the order below, verifying
each step. The git step is currently BLOCKED by the execution-risk flag
(fired on `git fetch` of `muse/web-upgrade`, 2026-11-20 ~15:00) — landing
needs Mars's plain-words go-ahead on the flag itself. NOTHING below is
deleted before the landing it depends on is verified.

## What goes where

| Local | Size | Repo destination | Status |
|---|---|---|---|
| `payload/` (31 textured GLBs + index + meta + merge script + texture tool + render tool + fixed mcd.py + 2 docs) | 199 MB | **Bannon**, branch `muse/joemashups-2k26` → PR vs `muse/web-upgrade` | STAGED, blocked on flag (see LANDING.md) |
| `renders/` (31 textured front PNGs + 2 contact sheets) | ~31 MB | **Bannon**, same PR, `docs/joemashups-renders/` | Added to payload when the batch finishes |
| `joemashups-pull/sources/pwm-free/*.rar` (24 files) | 1,082 MB | **WWE-2k-repo**, `joemashups/` dir | PROPOSED (pull lane's dir — needs parent's call; largest .rar is 90 MB, no splitting needed) |
| `extracted/` (1,172 files: `.mcd`/`.mdl` + `.DDS` + `.mtls` + `.jmtl` + `.ycl`) | 2.6 GB | NOWHERE — fully regenerable from the `.rar`s via `unrar` | Delete AFTER the `.rar`s are verified in WWE-2k-repo |
| `converted/` (31 untextured GLBs) | 140 MB | NOWHERE — superseded by the textured GLBs, regenerable from `.mcd` via `tools/mcd2glb/mcd2glb.py` | Delete AFTER the Bannon PR is verified |
| `converted-textured/` | 199 MB | NOWHERE — byte-identical duplicates of the payload GLBs | Delete AFTER the Bannon PR is verified |
| `payload/` (local staging copy) | 199 MB | (Itself — the copy that lands) | Delete AFTER the Bannon PR is verified |
| `merge-test/` | 8.6 MB | NOWHERE — regenerable scratch (symlinks + copies) | Delete AFTER the Bannon PR is verified |
| `gl-libs/` (extracted Mesa/libEGL `.deb` contents) | 43 MB | NOWHERE — re-extractable from `/var/cache/apt/archives/*.deb` | Delete AFTER the render batch finishes |
| `texture-check/` (flat texture sheets + face crops) | 9.9 MB | NOWHERE — reference only; Mars's rule: never show flat sheets, never in the repo | KEEP local (tiny) or delete; no repo copy |
| `renders/untextured-quarantine/` (4 grey-clay renders) | 3.3 MB | NOWHERE — never show to Mars, never in the repo | KEEP local (tiny) as geometry proofs |
| Small files (`*.py`, `*.json`, `*.md`, `*.log`, `rar-sha256.txt`) | <1 MB | The tools + docs that matter are IN the payload; the rest are lane notes | KEEP local (tiny) |

## Cleanup order (after verification at each step)

1. **Render batch finishes** → delete `gl-libs/` (43 MB). The batch needs
   it (LD_LIBRARY_PATH); nothing else does.
2. **Bannon PR open + verified** (all 28 GLBs + index + meta + scripts +
   docs + renders present on the branch, byte counts match
   `joemashups-index.json`) → delete `converted/` (140 MB),
   `converted-textured/` (199 MB), `payload/` (199 MB), `merge-test/`
   (8.6 MB). **Frees ~547 MB.**
3. **WWE-2k-repo `.rar` push verified** (23 files, SHA-256s match
   `rar-sha256.txt`) → delete `extracted/` (2.4 GB). **Frees 2.4 GB.**
   (If Mars/the parent decides the `.rar`s DON'T go in a repo, `extracted/`
   stays — it is the only copy of the `.mcd`/`.DDS` sources. Do NOT delete
   it without a repo copy of the `.rar`s.)
4. **Total freed if all three land: ~2.95 GB** from this workdir (+ 1,002 MB
   from the pull dir if the `.rar`s are also deleted locally after their
   repo push is verified — the pull lane's call).

## What stays local permanently (tiny)

- `texture-check/` (9.9 MB) — flat-sheet reference, never in a repo.
- `renders/untextured-quarantine/` (3.3 MB) — grey-clay geometry proofs.
- Lane scripts/notes (`numerology.py`, `validate_glbs.py`,
  `batch_convert_joemashups.py`, `contact_sheet.py`, `LANDING.md`,
  `PR_BODY.md`, `CANON_MAPPING.md`, `texture-report.json`, `*.log`) — <1 MB.
- `renders/` local copies after the PR lands: the PR holds the proofs, so
  the local copies CAN go too (~27 MB) — but keep them until Mars has SEEN
  them; deleting the only copies he hasn't viewed yet would be foolish.

## Blockers

- **Execution-risk flag** (the only blocker): fired on `git fetch`
  2026-11-20 ~15:00. Per the brief + the system notice, no git work
  (clone/checkout/commit/push, no API-route workaround) until Mars gives
  the plain-words go-ahead on the flag itself. His 2026-11-20 ~15:36
  "land everything" directive does NOT name the flag, so it does not clear
  it. The parent must ask him for the go-ahead in plain words.
- **`.rar` repo decision**: needs the parent's call (WWE-2k-repo
  `joemashups/` is proposed; the raw-files lane owns that repo's push
  traffic right now).
