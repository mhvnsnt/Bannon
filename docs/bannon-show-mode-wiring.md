# Bannon show/mode wiring — lane record (2026-11-23)

- **Task:** build the show/mode wiring; do NOT claim anything live/merged unless verified.
- **Where:** `~/workspace/bannon-show-mode-wiring/` (+ this record file).
- **Status: PREPARED FOR VM — nothing merged, nothing live, nothing claimed live.**

## What was built and tested (all in the workspace dir)

**Patched append scripts (sources fetched live from `muse/web-upgrade` via the GitHub connector, 2026-11-23 — not reconstructed):**
- `append_bricks.py` — marker-bug fix (exact-marker table) + Tier 0 + Sdb added to BRICKS; guard aborts if a marker is not inside its own brick; `--check` dry-run.
- `append_bricks_modes.py` — unchanged verbatim (already exact markers — verified, no patch).
- `append_bricks_creation.py` — second bug found this lane: the old marker `<!-- BANNON · 2K26 CREATION` is a prefix of the already-appended CREATION_EXT header, so the CREATION brick would be skipped forever; fixed with the em-dash marker.
- `append_bricks_showmode.py` — NEW 4th script for the new bricks (wiring REQUIRED; hidden-assets + ring CONDITIONAL/skips-if-absent; ten standalone-doc drafts listed as never-appended).
- `build_deploy_tree.py` + `bundle_apk_assets.cjs` — 13 dirs added to BOTH lists (clips-animit, wwe2k26 glb/arena + arenas, wwe2k19 glb/arenas + textures, godwithin/creation/matchtypes/modes/shows, wwe2k26-sdb, props/2k26, wwe2k26/glb/props). Patches in `patches/` apply cleanly (`patch -p1 --dry-run` verified).
- `BANNON_SHOW_MODE_WIRING.html` (42,566 B) — wiring brick: 7 Book-5 shows, 17 brands, 29-slot 2K26 PLE calendar, 167 Universe actions, 33 match types + 15 win conditions + 16 rule settings + 5 env settings + 11 minigames, 30 MyGM tables, 13 PC drills, 99 belts + 12 logo groups, Island fold-in hooks, Bannon-original Wizard/Draft/Watch Show. REFUSE contract: team/belt names, config→type mapping, MyRISE chapters, Showcase subject, Island stories, Jukebox list, GhostWriter — all return `status: 'MISSING'`, never invented. `loadTier0()` count-validates the 5 Tier 0 JSONs.
- `BANNON_HIDDEN_ASSETS.html` — hidden-assets brick as an append fragment.

**Tests (all green in this sandbox):** `test_show_mode_wiring.cjs` 119/119; `test_append_simulation.py` 15/15 (proves both bugs: original script double-appends 5 bricks; original creation script skips forever).

## Baseline corrections (verified, not carried)

- A0 append HAS landed on main's live build (5 bricks + show/arena/island in deployed `BANNON_v150.html`, 5,614,597 B). "0% appended" is stale. Remaining: modes ×4, creation ×1, Tier 0, ring, hidden-assets.
- Tier 0 decoded + in repo; Tier 0 JSONs still 404 live (re-checked: teams + universe JSONs → 404). Sdb decoded, wired, live (PR #227).
- Heads at preparation: main `eb352e4`; `muse/web-upgrade` `2ce41ce0` (PR #390). Verify at run time.
- `build_deploy_tree.py` WHOLE_DIRS already had `assets/reference/modhunt/glb/rings` (PR #391) — brief's "only two dirs" was stale.

## Exact blocker for running it

No local Bannon checkout in this sandbox (`gh` not logged in, private repo not clonable — `git clone https://github.com/mhvnsnt/Bannon.git` fails "could not read Username"). The GitHub connector CAN read the repo (used for every source file here) but cannot run the append, push, or deploy. A VM/git-authed lane must execute `RUN_SHEET.md` (checkout web-upgrade → CHECKPOINT → branch → apply patches → --check → run 4 scripts in order → grep verify → harness gates → PR vs web-upgrade → main sync → redeploy → fresh `phone_play` census).

## Open TBDs (do not block the append PR on them)

- RING_NSIDED marker TBD — brick only on PR #391's branch (0 hits in repo; branch read failed with a GitHub 500). Fill in after #391 merges; 7 ring GLBs need the VM push first.
- Hidden-assets glbDir conflict: registry says `assets/props/2k26`, brick says `assets/reference/wwe2k26/glb/props` — both dirs listed until reconciled.
- Ten standalone-doc drafts need `<script>` extraction into append fragments before any append.
- `test_show_logic.cjs` (48), `test_brick_logic.cjs`, Island BFS 127/127, `phone_play` not run here — need the real checkout + hosted build.

## Sources read first (per task)

`bannon-wired-append-a1.md` (§1 Items 1/4/5), `bannon-2k26-show-universe-island.md` (§3 bricks/registries, §4 7 shows/17 brands), `bannon-missing-tier0-sdb.md` (§4/§6 — Tier 0 decoded/Sdb live), `bannon-2k26-to-100-percent.md` (§5.2/§6), plus `bannon-missing-append-merge.md` (lane 7, 2026-11-22 ~22:17 EST — the newest record, which corrected "0% appended"). All brick headers + Tier 0 JSONs + registries were re-fetched live from `muse/web-upgrade` via the GitHub connector during this lane; counts re-validated from the files (29 PLEs, 167 actions, 479 stars, 63 phrases, 156 configs, 40 teams, 31 tag finishers, 33 types, 99 belts).
