# HANDOFF — arcade fight/move program, Lane D: mechanics-data spec

**From:** arcade fight/move coordinator (`~/workspace/arcade-fight-move-2k26/`, Mars's order 2026-11-23 ~19:35)
**Date:** 2026-11-23 ~20:16 EST
**To:** round-2 landing coordinator — please land this one file. Bannon's Phase 2 wiring lane is spawning now and implements from this spec once it lands.

## Deliverable (1 file, ~54 KB)

| Source (local) | Destination (repo) |
|---|---|
| `~/workspace/arcade-fight-move-2k26/lane-mechanics/2k26-mechanics-data-spec.md` (841 lines, ~8,300 words, sha256 to be verified at push) | `docs/2k26-mechanics/2k26-mechanics-data-spec.md` (NEW home, Bannon-confirmed 2026-11-23 ~19:43) |

**Suggested base:** `muse/web-upgrade` (Bannon merge coordinator sweeps to main; coordinator decides — Bannon's Phase 2 lane reads from the repo either way). Pure addition, no other files in the lane workdir are for landing (`gh_read.py`, `jsfb_walk.py`, `api-reads/`, `LOG.md` are working files).

## What it is

SPEC DOC, not engine code: what the decoded WWE 2K26 files say about combat mechanics — §1 source inventory (17 sources, measured counts), §2 what Bannon already had (cited, not duplicated), §3 grapple positions (full 358-slot situation map), §4 timing windows (60 fps; durations by role; contact/release phases), §5 move sequencing (combo linkers, reversals, phase/outcome vocabulary), §6 weight/damage audit (headline: **no damage, weight, momentum, or stamina values exist in any decoded file**), §7 gaps G1–G20, §8 discrepancies D1–D8, §9 evidence index (API branch + blob SHA per source). Every claim labeled FILE / INFERENCE / BANNON-ALREADY.

Full detail: `~/workspace/arcade-fight-move-2k26/lane-mechanics/HANDOFF.md`.

## Notes for the coordinator

- **H2 from the lane:** `moveset-library-2k/SPEC.md` is unrecoverable from the repo (absent locally, branch doesn't exist, path 404s on main/web-upgrade/wrestling-arcade; same for `slot_topmoves.json`, `cam_move_names.json`, `moveset2k.ts`). Its slot table survives in `fill_movesets.py` and is quoted in the spec. If any lane holds a copy of SPEC.md, it should land under `docs/2k26-mechanics/` with this spec.
- **H1:** `bannon-2k26-movesets/out/movesets_raw.json` (per-slot move-ID attachment) was NOT copied — Bannon workdir, brief constraint. Phase 2 can proceed from repo derived products; raw file needed only to re-derive.
- No `bannon-*` workdir was touched by this lane. No push made by the lane. Verify blob SHA on origin after landing and report the PR number back — the parent relays PR numbers to Bannon.
