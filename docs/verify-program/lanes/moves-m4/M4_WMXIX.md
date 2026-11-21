# Lane M4 — WrestleMania XIX clips → Bannon moves

**Status: DONE 2026-11-19. PR open, unmerged, awaiting Mars's review.**
**Branch:** `muse/m4-wmxix-moves` (off Bannon `main` @ `e3f2d4b0`, commit `936abe18`)
**PR:** **#126** — https://github.com/mhvnsnt/Bannon/pull/126

Mars's directive (2026-11-19 ~18:02): "let's start getting the actual moves
from the actual games wired up and then adding our physics on top of them."
The moves are the choreography; Bannon's physics goes ON TOP. This lane
wires the choreography as data.

## Counts

| | |
|---|---|
| Clips total | **1,905** (870 motions) |
| Decoded ok | 1,900 |
| Stubs | 5 (`1500_00C`, `1501_00C`, `1502_00C`, `1504_00C`, `1506_00C` — valid YANM headers too small for the 29-track directory) |
| Failed | 0 |
| **Clips assigned a move name** | **0** |
| **Clips unassigned** | **1,905** |
| Clips with a duration | 1,900 (all ok clips) |
| Clips without a duration | 5 (the stubs only) |
| Motions appearing in the wprm tables | 854 / 870 (16 not in wprm — listed in `manifest.json`) |

## The honest zero: why no clip has a move name

No human-readable move name exists for **any** gameplay clip, and none was
guessed. Verified from the data itself:

- `move.mpc` has no name strings (YANM/POF0/DATA markers only).
- The `wprm` tables are move-keyed, but their "names" are 4-character
  **motion IDs** (`0101`, `B210`, … — 854 numeric + 161 alphanumeric
  codes across Tables A/B), not move names. They identify *which* motion
  a descriptor points at, not *what the move is called*.
- The 99 specials names live in `menu.mpq` per-wrestler profile blocks
  with **no motion-ID link** — names only, still no clip identification.
- The only name-mapped WMXIX clips are the loose `ringmotion/*.yag`
  entrance/taunt/win motions (e.g. `a002` = The Rock's entrance) — a
  different set from these 1,900 gameplay clips, already indexed by the
  sibling lane in `assets/moves/wmxix-clip-index.json` (170 clips, on
  `muse/web-upgrade`).

Every registry entry is therefore recorded unassigned, with the reason
in `clip_status` — following the sibling `moveset_sources.json`
convention (never silently dropped).

## Duration calibration — status: SOLVED by W7, caveat recorded

The task brief said durations were uncalibrated. That was true when W6
landed; **W7 solved calibration while this lane ran** (W7 lane doc
§(c), 2026-11-19). The registry uses W7's result and records the full
story on every entry:

- **Authoritative field: `duration_ticks`** — raw YANM tick count.
  Verified by this lane: `round(est_seconds / sec_per_tick)` from the W6
  manifest equals the max track ticks in the decoded clip files,
  1,898/1,898 checked, and matches W7's `tick_total` exactly (0
  mismatches).
- **`duration_seconds` = ticks / 60.** YANM ticks advance at the game
  frame rate (60 Hz). W7 verified against ground truth: across 10
  win-motion clips (9101–9110) ticks/60 gives 6.2–15.4 s (plausible,
  clustering at ~8.9 s and ~15 s) while the 0x3C `sec_per_tick` field
  gives 45–372 s (impossible). Stats over the 1,900 dated clips:
  min 3.68 s, p10 4.83 s, median 7.32 s, p90 9.88 s, max 20.75 s.
- **W6 `est_seconds` is NOT calibrated** (median ~94 s) and is
  deliberately **not** carried into the registry. Do not reintroduce it.
- Two ok clips (`6803_00B`, `6806_00B`) have `sec_per_tick == 0` in the
  manifest; this lane read their ticks from the max track ticks in their
  decoded clip files on the W6 branch (252 / 309 ticks), flagged
  `tick_source: "clip-track-max"`.
- The 5 stubs have no tick data and no duration.
- Ringmotion `.yag` files use a different scale — out of scope; ticks/60
  is verified for `.mpc`-embedded YANM only.

## File layout (Bannon, branch `muse/m4-wmxix-moves`)

```
assets/moves/wmxix/
  clips.json      1.77 MB — per-clip registry, 1,905 entries
  manifest.json   2 KB    — summary counts, provenance, calibration, stub list
  README.md       6.5 KB  — layout, caveats, W7 seam, integration notes
```

Per-entry fields: `clip_id` / `clip` (`WMXIX_<motion>_<sub>`, the engine
clip namespace, matching the sibling's `AKI_*` ids), `motion_id`, `sub`,
`move_name` (null), `assignment` (`unassigned`), `clip_status` (reason),
`status` (ok/stub), `size_bytes`, `mpc_data_offset`,
`mpc_file_offset` (`0x8240 + data_offset`), `source_file`
(`teardown/wmxix/animations/mpc/<id>.json`), `source_ref` (western-heart
W6 branch + PR #1774), `in_wprm` (wprm Table A/B coverage — the hook W7
decodes through), `duration_ticks`, `duration_seconds`,
`duration_calibration`, `tick_source`, `duration_note` (caveat, every
entry).

Clip data is **referenced, not copied** — the W6 branch stays the single
source of truth for the animation bytes, so this directory stays small
and no 38 MB of clip JSONs is duplicated into Bannon. No ROM/ISO
content anywhere.

Schema: follows the sibling web-game lane's `moveset_sources.json`
conventions (read from `muse/web-upgrade`, read-only — that branch was
not touched): same `clip` / `clip_status` field names, same
never-silently-dropped rule, same per-source-game keying. The sibling's
`wmxix-clip-index.json` covers the 170 ringmotion clips only — no
overlap with this lane's 1,900 gameplay clips.

## The W7 seam (how identifications land)

W7's lane (running) owns the wrestler→motion assignment table + the 99
specials identification via Dolphin/GDB observation. This lane did not
duplicate any of that work — it consumed W7's already-published
calibration (ticks/60 + win-clip ground truth) and the wprm decode
tables as read-only inputs.

When W7 lands an identification, the update to this registry is:

1. Set `move_name`, `assignment: "assigned"`, and record wrestler +
   evidence in `assigned_to` / `assignment_evidence`.
2. Add a moves entry to `assets/moves/moveset_sources.json` under
   `wrestlers[<slug>].movesets.wmxix` with `clip: "WMXIX_<id>"`
   (sibling schema: `slot`, `move`, `library_move`, `clip`, `kind`,
   optional `recv`). The `wmxix` moveset key is reserved for that merge.
3. Update the counts in `manifest.json` and `README.md`.

Until then, no wrestler moveset entries exist for WMXIX — the clips are
wired as data, not yet as anyone's moveset.

## Verification performed

- W6 manifest fetched from western-heart branch
  `w6/wmxix-clips-arenas-hhh` via the API and confirmed identical to the
  local W7-lane copy (1,905 clips: 1,900 ok, 5 stubs, 0 fail).
- One decoded clip (`0101_00A.json`) + one stub (`1500_00C.json`) +
  the two zero-`sec_per_tick` clips (`6803_00B`, `6806_00B`) fetched
  from the W6 branch and inspected (29 tracks each; stub file exists).
- Tick recomputation cross-checked against W7's calibrated manifest:
  0 mismatches over 1,898 clips.
- MPC index join verified: all 1,905 clips present, 0 size mismatches.
- WPRM coverage computed from `WMXIX-WPRM-DECODE.json`: 854/870
  motions covered.
- Output JSON validated: parses, 1,905 unique clip ids, all entries
  carry a `duration_note`, all `move_name` null, 1,900 with ticks.
- PR #126 verified via API: 3 files added, 0 other changes, open,
  mergeable, base `main`. Nothing else touched — no engine HTML files,
  no bricks, no sibling branches, no Grok Bot branches.

## Boundaries kept

- No Dolphin/GDB work (W7's lane).
- `muse/web-upgrade` read-only via the API (schema reference only).
- No HTML engine files, no bricks, no Grok Bot branches.
- No merge to main — PR #126 awaits Mars's review.
- No ROMs/ISOs/whole-game binaries committed (clip data + references
  only). No invented move names or durations.

## Local working files

- Lane report: this file.
- Generator: `/tmp/m4/build_registry.py` (inputs: W6 manifest fetched
  from the W6 branch, W7 calibrated manifest + w6-docs copies in the
  W7 lane dir, all read-only). The built files live only in the PR.
