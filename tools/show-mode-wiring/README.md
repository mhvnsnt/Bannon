# Bannon show/mode wiring — workspace drafts (2026-11-23)

Prepared-for-VM lane. **Nothing here is merged or live.** The blocker is
exact: no local Bannon checkout in this sandbox (`gh` not logged in,
private repo not clonable), so the append cannot run here. A VM/git-authed
lane executes `RUN_SHEET.md`.

## What this directory is

| File | What it is |
|---|---|
| `README.md` | This index. |
| `DIFF_SUMMARY.md` | What changed in each file and why; test results; what is NOT delivered. |
| `RUN_SHEET.md` | Exact VM run sheet: checkout → branch → patches → --check → run → grep verify → harness gates → PR → sync → redeploy → `phone_play` census. |
| `append_bricks.py` | PATCHED: exact-marker table (marker-bug fix) + Tier 0 + Sdb added. |
| `append_bricks_modes.py` | UNCHANGED verbatim copy (already exact markers — verified). |
| `append_bricks_creation.py` | PATCHED: CREATION prefix-collision fix (`—` suffix). |
| `append_bricks_showmode.py` | NEW 4th script: wiring brick + hidden-assets + ring (conditional). |
| `build_deploy_tree.py` | PATCHED: 13 dirs added to WHOLE_DIRS. |
| `bundle_apk_assets.cjs` | PATCHED: same 13 dirs added to the APK list. |
| `patches/*.patch` | Unified diffs (repo-relative paths, apply cleanly with `patch -p1`). |
| `BANNON_SHOW_MODE_WIRING.html` | NEW wiring brick (append fragment, 42,566 B). |
| `BANNON_HIDDEN_ASSETS.html` | Hidden-assets brick as an append fragment. |
| `test_show_mode_wiring.cjs` | Headless harness — **119/119 passed**. |
| `test_append_simulation.py` | Simulated append run — **15/15 passed** (proves both bugs). |
| `fixtures/` | Real Tier 0 + registry JSONs fetched from `muse/web-upgrade` 2026-11-23 (test data). |
| `orig/` | Unpatched originals fetched from `muse/web-upgrade` (reference). |

## The two bugs (both proven in simulation, not just asserted)

1. **Marker bug** (`append_bricks.py`): markers built from filenames
   (`2K26_MODES`) match nothing — the bricks use spaces (`2K26 MODES`).
   The ORIGINAL script double-appends all five live bricks. Fixed with an
   exact-marker table + a guard that aborts if a marker is not inside its
   own brick file.
2. **Prefix collision** (`append_bricks_creation.py`): marker
   `<!-- BANNON · 2K26 CREATION` is a prefix of the already-appended
   CREATION_EXT header, so the CREATION brick would be skipped forever.
   Fixed with the em-dash marker `<!-- BANNON · 2K26 CREATION —`.

## The brick's rule (refuse, never invent)

`BANNON_SHOW_MODE_WIRING.html` wires the decoded Tier 0 values into the
show/mode systems and builds Wizard/Draft/Watch Show as Bannon-original
systems. Any 2K26 value not in hand returns `status: 'MISSING'` + a
console error: team/belt names, config→match-type mapping, MyRISE
chapters, Showcase subject (owner decision), Island quest stories,
Jukebox list, GhostWriter tables. `loadTier0()` count-validates the five
Tier 0 JSONs (479 stars, 63 phrases, 156 configs, 40 teams, 31 tag
finishers, 29 shows) and refuses on any 404 or mismatch.

## Corrected baseline (do not repeat the stale lines)

- A0 append HAS landed on main's live build (five bricks + show/arena/
  island). "0% appended" is stale; what remains is modes ×4, creation ×1,
  Tier 0, ring, hidden-assets.
- Tier 0 IS decoded and in the repo; its JSONs still 404 live. Sdb IS
  decoded, wired, live.
- `muse/web-upgrade` head at preparation: `2ce41ce0` (PR #390). Main:
  `eb352e4`. Verify at run time.
- RING_NSIDED marker is TBD (brick only on PR #391's branch); hidden-assets
  glbDir conflict flagged in `DIFF_SUMMARY.md` §5/§9.

## Run the tests

```bash
node test_show_mode_wiring.cjs     # 119 checks
python3 test_append_simulation.py  # 15 checks
```
