# WMXIX gameplay clips → Bannon moves (M4 lane, 2026-11-19)

WWE WrestleMania XIX (GameCube, GW9E78) gameplay animations, decoded by the
W6 lane from `//motion/move.mpc` and wired here as Bannon move data. The
clips are the choreography; Bannon's physics goes **on top** of them
(Mars, 2026-11-19).

## Files

| File | What it is |
|---|---|
| `clips.json` | Per-clip registry — 1,905 entries, one per decoded clip |
| `manifest.json` | Summary counts, provenance, calibration status |
| `README.md` | This file |

The decoded clip JSONs themselves live in western-heart, branch
`w6/wmxix-clips-arenas-hhh`, under `teardown/wmxix/animations/mpc/`
(PR #1774, W6). Each registry entry points at its clip file via
`source_file`; the clip data is **referenced, not copied** here, so this
directory stays small and the W6 branch stays the single source of truth
for the animation bytes. No ROM/ISO content is in this repo.

## Counts

| | |
|---|---|
| Clips total | **1,905** (870 motions) |
| Decoded ok | 1,900 |
| Stubs (valid YANM header, too small for the 29-track directory) | 5 (`1500_00C`, `1501_00C`, `1502_00C`, `1504_00C`, `1506_00C`) |
| Failed | 0 |
| **Clips assigned a move name** | **0** |
| **Clips unassigned** | **1,905** |
| Clips with a duration | 1,900 (all ok clips) |
| Clips without a duration | 5 (the stubs only) |

## Why zero move names (read before asking)

No human-readable move name exists for **any** gameplay clip, and none was
guessed. The evidence:

- `move.mpc` contains no name strings — YANM/POF0/DATA markers only.
- The `wprm` tables are move-keyed, but their "names" are 4-character
  **motion IDs** (`0101`, `B210`, …), not move names. 854 of the 870
  motions appear in the wprm tables; the 16 that don't are listed in
  `manifest.json` (`motions_not_in_wprm`).
- The 99 specials names live in `menu.mpq` per-wrestler profile blocks
  with **no motion-ID link** — names only, no clip identification.
- The only name-mapped WMXIX clips are the loose `ringmotion/*.yag`
  entrance/taunt/win motions (e.g. `a002` = The Rock's entrance). Those
  are a different set from these 1,900 gameplay clips and are already
  indexed by the sibling lane in `assets/moves/wmxix-clip-index.json`
  (170 clips, on `muse/web-upgrade`).

Move names and wrestler assignments come from the **W7 lane** (Dolphin
runtime observation: breakpoints + TAS input decoding the
wrestler→motion assignment table). When W7 lands, this registry takes
the identifications as an update — see the seam below.

## Durations — the calibration story

- **Authoritative field: `duration_ticks`** — the raw YANM tick count
  (max track ticks; verified: `round(est_seconds / sec_per_tick)` from
  the W6 manifest equals the max track ticks in the decoded clip files,
  1,898/1,898 checked).
- **`duration_seconds` = ticks / 60** (W7 calibration, 2026-11-19). YANM
  ticks advance at the game frame rate (60 Hz). W7 verified this against
  ground truth: across 10 win-motion clips (9101–9110) ticks/60 gives
  6.2–15.4 s (plausible, clustering at ~8.9 s and ~15 s), while the 0x3C
  `sec_per_tick` field gives 45–372 s (impossible). Stats across the
  1,900 dated clips: min 3.68 s, p10 4.83 s, median 7.32 s, p90 9.88 s,
  max 20.75 s.
- **W6 `est_seconds` is NOT calibrated** (median ~94 s) and is
  deliberately **not** carried into this registry. Do not reintroduce it.
- Two ok clips (`6803_00B`, `6806_00B`) have `sec_per_tick == 0` in the
  manifest, so their ticks were read from the max track ticks in their
  decoded clip files instead (`tick_source: "clip-track-max"`).
- The 5 stubs have no tick data and no duration (`duration_ticks: null`).
- Ringmotion `.yag` files use a different scale and are out of scope
  here; the ticks/60 rule is verified for `.mpc`-embedded YANM only.

Every entry carries its own `duration_note` with this caveat.

## Entry shape

```json
{
  "clip_id": "WMXIX_0101_00A",
  "clip": "WMXIX_0101_00A",
  "motion_id": "0101",
  "sub": "00A",
  "move_name": null,
  "assignment": "unassigned",
  "clip_status": "unassigned — no move name or wrestler linked yet; needs W7 Dolphin observation (wrestler→motion table)",
  "status": "ok",
  "size_bytes": 2560,
  "mpc_data_offset": 0,
  "mpc_file_offset": 33344,
  "source_file": "teardown/wmxix/animations/mpc/0101_00A.json",
  "source_ref": "mhvnsnt/western-heart branch w6/wmxix-clips-arenas-hhh, PR #1774 (W6)",
  "in_wprm": true,
  "duration_ticks": 257,
  "duration_seconds": 4.283,
  "duration_calibration": "ticks/60 (W7 2026-11-19)",
  "tick_source": "manifest",
  "duration_note": "Duration: raw YANM ticks are authoritative. ..."
}
```

- `clip_id` / `clip` use the engine clip namespace
  `WMXIX_<motion_id>_<sub>`, matching the sibling lane's `AKI_*` /
  `TEKKEN_*` ids. `clip` is the field name the `BANNON_MOVESET_SOURCES`
  brick reads.
- `clip_status` follows the sibling `moveset_sources.json` convention:
  an entry without a usable move link always carries the reason, never
  silently dropped.
- `mpc_file_offset` = `0x8240 + mpc_data_offset` (byte offset of the
  clip inside `//motion/move.mpc`).
- `in_wprm`: whether the motion id appears in the wprm Table A/B
  lookups — the hook W7's observation decodes through.

## The W7 seam (how identifications land)

When the W7 lane identifies a clip (wrestler + move name via Dolphin
observation), the update to this registry is:

1. Set `move_name` to the identified name, `assignment` to
   `"assigned"`, and record the wrestler + evidence in a new
   `assigned_to` / `assignment_evidence` field.
2. Add a moves entry to `assets/moves/moveset_sources.json` under
   `wrestlers[<slug>].movesets.wmxix` with `clip: "WMXIX_<id>"`,
   following the sibling schema (`slot`, `move`, `library_move`,
   `clip`, `kind`, optional `recv`).
3. Update the counts in `manifest.json` and this README.

Until then, no wrestler moveset entries exist for WMXIX — the clips are
wired as data, not yet as anyone's moveset. The `wmxix` moveset key is
reserved for that merge.

## Provenance

- Game: WWE WrestleMania XIX (USA), GameCube, GW9E78. ISO SHA1
  `4746c3b9de58f43d1a5c803ed0c3adba628ee861` (archive.org Redump,
  RVZ→ISO via Dolphin 2609b; the ISO itself is never in git).
- Extraction: W6 lane, 2026-11-19 — `teardown/wmxix/animations/mpc/`
  on western-heart branch `w6/wmxix-clips-arenas-hhh` (PR #1774).
- Calibration: W7 lane, 2026-11-19 (ticks/60, win-clip ground truth).
- Wiring: M4 lane, 2026-11-19 — this directory, branch
  `muse/m4-wmxix-moves`.
