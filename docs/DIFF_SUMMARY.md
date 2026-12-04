# Bannon show/mode wiring — diff summary (workspace drafts, 2026-11-23)

All source files below were fetched live from `muse/web-upgrade` via the
GitHub connector on 2026-11-23 (not reconstructed from memory). Originals
are kept in `orig/`; unified patches with repo-relative paths are in
`patches/` (all verified to apply cleanly with `patch -p1 --dry-run` onto
the originals). Nothing here is merged or live — these are workspace
drafts for a VM/git-authed lane (see `RUN_SHEET.md`).

## Baseline corrected (what changed since the task brief)

The brief said "0% appended/live" and "Tier 0 JSONs 404". The live state
re-verified 2026-11-22 ~22:17 EST (lane 7, `bannon-missing-append-merge.md`)
and re-checked this lane:

- The A0 append HAS landed on main's live build: the five
  `append_bricks.py` bricks (MODES, CHAMPIONSHIPS, MATCHTYPES,
  CREATION_EXT, ENTRANCE) + CREATE_SHOW + CREATE_ARENA + SHOWS +
  GODWITHIN_ISLAND are in the deployed `BANNON_v150.html` (5,614,597 B,
  SHA `70752044…`, `BANNON_VERSION` v160). "0% appended" is stale.
- Still NOT appended: modes ×4 (RENAMES, MODE_SCREENS, SETTINGS, HUDS),
  creation ×1 (2K26 CREATION), TIER0, RING_NSIDED, HIDDEN_ASSETS.
- Tier 0 IS decoded and in the repo on main (8 files, 2026-11-20); the
  Tier 0 JSONs still 404 live (re-checked this lane: teams + universe
  JSONs → 404). Sdb IS decoded, wired and live-served (PR #227).
- Heads: main `eb352e4` (unchanged); `muse/web-upgrade` `2ce41ce0`
  (PR #390 merged 2026-11-22 21:52 UTC). Verify again at run time.
- `build_deploy_tree.py` WHOLE_DIRS at this head already includes
  `assets/reference/modhunt/glb/rings` (PR #391's touch) — the brief's
  "only two dirs" is stale; it is now three.

## 1. `tools/bricks-2k26/append_bricks.py` — PATCHED (71 +/- lines)

Source SHA on web-upgrade: `c85dbac5a993626b76a987554e9c4dc6781a1b41`.

| Change | Why |
|---|---|
| `marker()` (filename-derived) replaced by an explicit `(path, exact marker)` table | **The marker bug.** Old markers (`<!-- BANNON · 2K26_MODES`, underscore) match NOTHING in the bricks or the live engine; re-running would double-append all five live bricks. Proven in simulation (`test_append_simulation.py`: original appends 5 bricks to an engine that already has them). |
| Exact markers verified against real brick first lines | MODES `<!-- BANNON · 2K26 MODES`; CHAMPIONSHIPS same pattern; MATCHTYPES is `MATCH TYPES` (space); CREATION_EXT is `CREATION SUITE EXTENDED`; ENTRANCE is `ENTRANCE v2`; TIER0 is `<!-- BANNON_2K26_TIER0` (underscore, no `·` — the old filename derivation would ALSO have missed it). |
| `BANNON_2K26_TIER0.html` added, FIRST in BRICKS | It was in NO append script list (verified 2026-11-22). Data before its consumers. |
| `BANNON_SDB2K26.html` added | Single source of truth for the append run; already live, so it reports "already has" and skips. Marker `<!-- BANNON · 2K26 SDB STRINGS`. |
| Guard: abort if any marker is not a substring of its own brick file | Makes the script self-checking — the original bug class can no longer run silently. |
| `--check` dry-run + up-front existence check | A missing REQUIRED brick aborts before touching either engine file. |

Expected `--check` output on the web-upgrade checkout (after the modes/
creation scripts have run, or before — order-independent for these):
`already has` ×6 per engine file (5 live + SDB), `WOULD append` ×1
(TIER0 only). If `--check` shows WOULD append for any of the five, STOP:
the web-upgrade engine differs from main's live engine — do not proceed.

## 2. `tools/bricks-2k26/append_bricks_modes.py` — UNCHANGED (verified)

No patch file (empty diff). This script ALREADY uses exact markers
(RENAMES, MODE_SCREENS, SETTINGS, HUDS) and is correct as-is. Included in
this directory as a verbatim copy so the VM lane runs one set. Its four
bricks are the remaining A3 work (0 hits live, verified 2026-11-22).

## 3. `tools/bricks-2k26/append_bricks_creation.py` — PATCHED (47 +/- lines)

| Change | Why |
|---|---|
| Marker `<!-- BANNON · 2K26 CREATION` → `<!-- BANNON · 2K26 CREATION —` (trailing em-dash) | **Second bug, found this lane.** The old marker is a PREFIX of the already-appended CREATION_EXT header (`<!-- BANNON · 2K26 CREATION SUITE EXTENDED`), so the old script would ALWAYS match and the CREATION brick would be SKIPPED FOREVER (live engine: CREATION_EXT header ×1, no `window.BANNON_2K26_CREATION` assignment). Proven in simulation. |
| Same guard + `--check` + existence check as (1) | Same self-checking discipline. |

## 4. `tools/bricks-2k26/append_bricks_showmode.py` — NEW (4th script)

Runs AFTER the three above. Appends this lane's new bricks:

- `BANNON_SHOW_MODE_WIRING.html` (REQUIRED — this lane's wiring brick).
- `BANNON_HIDDEN_ASSETS.html` (CONDITIONAL — skips loudly if the file is
  not in the checkout; lands via the hidden-assets PR).
- `BANNON_RING_NSIDED.html` (CONDITIONAL — skips if absent; needs PR #391
  merged first. **Marker TBD**: the brick lives only on #391's branch
  (0 hits in the repo, verified 2026-11-23; branch read failed with a
  GitHub 500, so the marker could not be verified from here). The VM lane
  fills the marker in from the brick's first line after #391 merges —
  the script's guard aborts if the marker is wrong, so a wrong guess
  cannot double-append.
- Ten standalone-doc workspace drafts (weapons, cages, MITB, match
  engines, comebacks/multiman, diving finishers, fill-gaps, hidden-props
  picker) are listed as SKIP with the conversion owed: they start with
  `<!DOCTYPE html>` and a full `<html>` wrapper, so appending them
  byte-identically would inject a nested document into the engine file.
  This script NEVER appends them; each needs its `<script>` body extracted
  into an append fragment first.

## 5. `tools/hosting/build_deploy_tree.py` — PATCHED (49 +/- lines)

WHOLE_DIRS was `["assets/moves/clips", "assets/mocap",
"assets/reference/modhunt/glb/rings"]`. Added (same PR as the append):

- `assets/moves/2k26/clips-animit` (97 + 150 clips load by hash at runtime)
- `assets/reference/wwe2k26/glb/arena` (17 ring-kit GLBs)
- `assets/reference/wwe2k26/arenas` (37 profiles + 88 PropsSets)
- `assets/reference/wwe2k19/glb/arenas`, `assets/reference/wwe2k19/textures`
- `assets/data/godwithin`, `assets/creation`, `assets/matchtypes`,
  `assets/modes`, `assets/shows` (parity — already in the APK list)
- `assets/data/wwe2k26-sdb` (ENG already covered by the SDB brick's literal
  ref; the dir covers the other 5 languages' by-name loads)
- `assets/props/2k26` (hidden-assets registry target) AND
  `assets/reference/wwe2k26/glb/props` (hidden-assets brick's glbDir) —
  BOTH listed until the lane reconciles the conflict (registry says the
  former, brick says the latter). Listing a not-yet-existing dir is
  harmless (recorded as missing, build still exits 0).

Docstring updated: the "2K26 kit still NOT in either list" note is now
resolved by this patch.

## 6. `scripts/bundle_apk_assets.cjs` — PATCHED (19 +/- lines)

Same 13 dirs added to the whole-dir list (parity with WHOLE_DIRS), plus an
APK SIZE NOTE: the 2K19 arena dirs are the biggest unknown — if the APK
size budget breaks, switch them to wired-only instead of dropping them
silently; the gzip-everything pass only covers `assets/moves/clips`, so a
follow-up should extend it to `clips-animit` if size demands. The stale
"2K26 kit dir still NOT in either list" comment is corrected.

Coordination: PR #391 also touches BOTH lists (adds
`assets/reference/modhunt/glb/rings`, already in). If #391 merges first,
rebase this deploy diff onto it; if this lands first, #391 rebases. Do not
land two conflicting edits silently.

## 7. New bricks (workspace drafts, not in the repo)

| File | What it is |
|---|---|
| `BANNON_SHOW_MODE_WIRING.html` (42,566 B) | Append-fragment wiring brick. 7 Book-5 shows, 17 brands, 29-slot 2K26 PLE calendar, 167 Universe actions, 33 match types + 15 win conditions + 16 rule settings + 5 env settings + 11 minigames, 30 MyGM tables, 13 PC drills, 99 belts + 12 logo groups, Island fold-in hooks, Bannon-original Wizard/Draft/Watch Show. `loadTier0()` fetches + count-validates the 5 Tier 0 JSONs. REFUSE contract throughout (see below). |
| `BANNON_HIDDEN_ASSETS.html` (2,214 B) | Fragment version of the workspace hidden-assets draft (DOCTYPE/html wrapper stripped, loader script verbatim). Marker `<!-- BANNON · HIDDEN ASSETS`. |

### Refuse contract (the brick's core rule)

Any 2K26 value not in hand returns `{ status: 'MISSING', system, what,
why }` + a console error — never an invented value, never a silent
default. Refused in this brick: team names + belt display names (hash
joins open), config-index → match-type mapping (needs `GameTypeData.jsfb`,
bf01, not extracted), match slot NAMES (hashes, 0/36 FNV-1a-32), MyRISE
chapter contents, Showcase canon subject (OWNER decision), Island quest
Story_* names + ranks/towers/events/badges (NO SOURCE), GhostWriter tables
(22 files missing), Jukebox track list (`MusicList.jsfb` missing), MyGM
dramas (358 KB table). `loadTier0()` refuses on any 404 or count mismatch
(479 stars, 63 phrases, 156 configs, 40 teams, 31 tag finishers, 29 shows).

## 8. Tests (all green in this sandbox, 2026-11-23)

- `test_show_mode_wiring.cjs` — **119/119 passed.** `node --check` on the
  brick script + all 5 Python scripts + the APK script; vm-loads the brick
  with the REAL Tier 0 fixture JSONs; asserts every embedded count, the
  loadTier0 validation (real + 404 + tampered-count cases), every refuse
  accessor, Wizard/Draft/Watch rules (draft max 8), run/sim delegation,
  Bannon-canon integrity (no WWE names in the 7 shows, BUC slots
  20011/20111/20211), marker guards on real brick headers, deploy-list
  parity in both files, hidden-assets fragment shape.
- `test_append_simulation.py` — **15/15 passed.** Builds a fake repo with
  the real live markers and proves: patched script WOULD append TIER0 only;
  ORIGINAL script double-appends 5 bricks (bug demonstrated); patched
  creation script appends CREATION despite the EXT header; ORIGINAL
  creation script skips forever; showmode script appends wiring only and
  skips hidden/ring; modes script appends its 4 bricks.

## 9. What is NOT in this delivery (stated plainly)

- No repo writes, no branches, no PRs, no merges — nothing here is live.
- The RING_NSIDED marker is TBD (see §4); the ring brick + 7 GLBs still
  need PR #391 merged + the VM GLB push first.
- The ten standalone-doc drafts are NOT converted to append fragments.
- The hidden-assets glbDir conflict (`assets/props/2k26` vs
  `assets/reference/wwe2k26/glb/props`) is flagged, not resolved.
- `test_show_logic.cjs` (48 checks), `test_brick_logic.cjs`, Island BFS
  127/127 and `phone_play` were NOT run here — they need the real checkout
  + hosted build (VM run sheet).
- The Tier 0 `_meta` notes saying "Sdb encrypted" are STALE (Sdb decoded
  2026-11-21, PR #227); the brick does not repeat that claim.
