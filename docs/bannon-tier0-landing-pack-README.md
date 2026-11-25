# Tier 0 / append-marker landing pack — 2026-11-23

ONE batched landing pack for the FIX ALL BLOCKERS coordinator. Workspace-only
in this turn: **nothing was pushed, no branch/PR created, no merge happened.**
Reason (exact): GitHub is connected as `mhvnsnt`, but every `call-tool`
write asks for fresh approval and preapproval is NOT supported for
push/merge — there is no approval available inside this subagent turn.
The VM lane (or an agent with the user present) must do the branch → PR →
merge. Never push to main directly.

## What was fixed in this turn

### Bug 1 — append_bricks.py filename-derived marker (double-append)
Old `marker()` built the idempotency marker from the FILENAME
(`<!-- BANNON · 2K26_MODES`, underscore). The bricks' real headers use
spaces (`<!-- BANNON · 2K26 MODES`), and MATCHTYPES / CREATION_EXT differ
further. The old check matched NOTHING, so re-running double-appended all
5 live bricks. Fixed in `scripts/append_bricks.py` (exact-marker table +
guard that aborts if a marker is not a substring of its own brick file +
`--check` dry run + TIER0/SDB added).

### Bug 2 — Creation brick prefix collision (skip-forever)
Old marker `<!-- BANNON · 2K26 CREATION` is a PREFIX of the already-appended
CREATION_EXT header (`<!-- BANNON · 2K26 CREATION SUITE EXTENDED`), so the
old check always matched and the CREATION brick would be skipped forever
(live: `window.BANNON_2K26_CREATION =` 0 hits). Fixed in
`scripts/append_bricks_creation.py` — marker is now
`<!-- BANNON · 2K26 CREATION —` (trailing em-dash). Already fixed by the
show-mode lane; verified, not changed, in this turn.

### Bug 3 (found by the marker-fix lane, fixed in THIS turn) — ENTRANCE "v2"
The show-mode lane's patched `append_bricks.py` used marker
`<!-- BANNON · 2K26 ENTRANCE v2` (the repo brick file's first line). The
LIVE engine's ENTRANCE header has NO "v2" (fresh check 2026-11-23:
`ENTRANCE v2` 0 hits, `ENTRANCE` x1, live line 78794). Running it unedited
would have DOUBLE-APPENDED ENTRANCE on main. Fixed in this turn in
`scripts/append_bricks.py` AND in the workspace original
`bannon-show-mode-wiring/append_bricks.py` (+ regenerated
`patches/append_bricks.py.patch`). Marker is now the bare prefix
`<!-- BANNON · 2K26 ENTRANCE`, a substring of BOTH the live header and
the repo brick's first line, so the guard still passes either way.

## Proof — simulation against the REAL live engine (not a fake)
`simulation/sim_real_engine.py` runs all scripts against a copy of the
fresh live download (5,614,597 B, sha256 `cb20104b…`, 2026-11-23 00:39 UTC).
Full output in `simulation/sim_output.txt`. Result: **58 passed, 0 failed.**
- ORIGINAL `append_bricks.py` (control): appends 5 bricks, engine grows,
  MODES and ENTRANCE markers go x1 → x2. Bug demonstrated on real engine.
- PATCHED `append_bricks.py`: `--check` already-has x6 (5 live + SDB),
  WOULD append ONLY TIER0; real run appends TIER0 x1, every live marker
  stays x1 (ENTRANCE x1 — the v2 fix works); second run appends nothing.
- ORIGINAL creation script: "already has" (skip-forever); PATCHED:
  WOULD append, real run appends CREATION x1
  (`window.BANNON_2K26_CREATION =` x1), second run appends nothing.
- Modes script: appends its 4 bricks x1 each.
- Unified `scripts/append_bricks_FIXED.py` (16 bricks): `--check`
  already-has x6, WOULD append 9, moveset-creator refused as standalone
  doc; real run appends 9 x1, all live markers stay x1; second run
  appends nothing.
- Prior harnesses re-run in this turn: marker-fix `test_marker_fix.py`
  28/28, show-mode `test_append_simulation.py` 17/17 (both exit 0).

## Pack contents
- `scripts/` — the 5 append scripts, fixed copies: `append_bricks.py`
  (7 bricks: TIER0 → SDB → 5 live), `append_bricks_creation.py`,
  `append_bricks_modes.py`, `append_bricks_showmode.py`,
  `append_bricks_FIXED.py` (unified 16-brick run — RECOMMENDED single
  script for the landing run).
- `patches/append_bricks.py.patch` — orig → fixed diff for
  `tools/bricks-2k26/append_bricks.py`.
- `bricks/` — real workspace bricks ready to land as files:
  `BANNON_SHOW_MODE_WIRING.html` (42,566 B), `BANNON_HIDDEN_ASSETS.html`
  (2,214 B), `BANNON_RING_NSIDED.html` (36,086 B).
- `data/` — Tier 0 staging JSON copies (8 files, from
  `bannon-show-mode-wiring/fixtures/`). See `DATA_MANIFEST.md`: the
  authoritative files are ALREADY in the repo on main — the landing run
  must verify blob SHAs against the repo before deploying, not trust
  these copies blindly.
- `simulation/` — `sim_real_engine.py` + `sim_output.txt` (58/58).
- `evidence/live-check-2026-11-23.md` — fresh live-build check.

## NOT in this pack (must come from the repo checkout at landing time)
No `BANNON_2K26_*.html` brick file exists anywhere in the workspace —
they live only in the repo under `tools/bricks-2k26/` (web-upgrade).
The landing run must check out the repo branch and confirm each brick
file's first line against the script's marker table (the guard aborts
if any marker is wrong — that is the safety net). Known reference:
`tools/bricks-2k26/BANNON_2K26_TIER0.html`, blob SHA
`b3912ad9f534744d2a3b75eaf0f40282ec1e662d`, 146,239 chars (per the
verified 2026-11-22 Tier 0 report).

## Landing run (VM lane, branch → PR → merge, never main directly)
1. Check out `muse/web-upgrade` (or the landing branch), confirm the
   Tier 0 + SDB + 5 live + modes x4 + CREATION brick files exist under
   `tools/bricks-2k26/` and the wiring/hidden/ring bricks land as files.
2. Copy `scripts/append_bricks_FIXED.py` to
   `tools/bricks-2k26/append_bricks.py` (or apply
   `patches/append_bricks.py.patch` + the creation/modes/showmode scripts).
3. `python3 tools/bricks-2k26/append_bricks_FIXED.py --check` — expect
   already-has x6, WOULD append 9, moveset-creator refused.
4. Run it for real, then grep every marker exactly x1 in BOTH
   `BANNON_v150.html` and `BANNON_v150.src.html`; run the harness gates.
5. ONE branch + ONE PR with the whole batch (scripts + bricks + append),
   merge, redeploy, fresh `phone_play` census.
6. Moveset creator (`tools/moveset-creator/BANNON_MOVESET_CREATOR.html`)
   is a STANDALONE document — the script refuses it by design. Convert
   to a fragment (extract `<script>` body) before it can land. NOT in
   this batch.

## Open items for the VM lane (not guessed here)
- Tier 0 JSON deploy path: repo path is
  `assets/creation/wwe2k26-tier0-teams.json`, but the live probe
  `assets/data/wwe2k26-tier0/wwe2k26-tier0-teams.json` 404s. Confirm
  which URL path the deployed build must serve the Tier 0 JSONs at
  (the Tier 0 brick embeds data inline, so the 404 may be a different
  consumer's path). See `DATA_MANIFEST.md`.
- `BANNON_v150.src.html` 404s live (only `BANNON_v150.html` is served);
  the append still updates both files in the repo.
- RING_NSIDED marker: re-verify against the merged PR #391 brick's
  first line at landing time (guard aborts if it differs).
- TIER0 header decision is settled as-is: marker
  `<!-- BANNON_2K26_TIER0` matches the brick's current first line.
  Do NOT also apply the land-all hunk C rewrite (which would change the
  header to `<!-- BANNON · 2K26_TIER0`) — pick one, not both.
