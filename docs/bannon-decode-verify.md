# Bannon modded move-pack decode verification

**Date:** 2026-11-22/23 UTC. **Work dir:** `~/workspace/bannon-modded-move-packs/`.
**Scope:** verify the landed decoded clips in `decoded/` against `DECODE_REPORT.md` §6
(`tools/report-rows.json`, 137 rows), check duplicates, verify the manifest, flip
`MOVESET_CREATOR_MOVES.json` to decoded, check `BANNON_MOVESET_CREATOR.html`.
No git clone/push attempted.

## 1. Counts (brief said "138 JSONs, 384 MB" — actuals)

| Location | Files | Bytes (apparent size) |
|---|---|---|
| `decoded/` top level — landed clips | 135 JSONs | 146,488,116 |
| `decoded/clips-manifest.json` | 1 | 70,662 |
| `decoded/` top level total | **136 JSONs** | 146,558,778 |
| `decoded/raw/` — unrounded decoder output | 135 clips + `manifest.json` | 222,865,594 |
| `decoded/raw-staged/` — staged-24 output | 24 clips + `manifest.json` | 31,904,720 |
| `decoded/` whole tree | — | **401,302,346 B = 382.7 MiB / 401.3 MB** |

135 unique clips covering 137 registry rows across 27 moves (60 dexter + 77 golden-modders).

## 2. Per-clip verification — 135/135 PASS, 0 FAIL

Checked every landed `decoded/<hash>.json` (independent run, `/tmp/verify_landed.py`;
per-clip detail saved as `verification-report-landed.json` in the work dir):
`ok` true, `finite` true, `clip_hash` matches filename, frames/tracks/`used_bits`
match the §6 table, `motion_id` in the row set for that hash, bone count == tracks,
every bone's `t`/`q` length == frames, all `t`/`q` finite, every `q` unit-norm
(|q|−1 within 1e-6), rounding `t` ≤ 4dp / `q` ≤ 6dp, move metadata (`move_name`,
`pack`, `source_file`, `source_archive`, `rounded`) present and matching the row.

- Worst |q|−1 deviation (landed, after 6dp rounding): **9.155e-07** — within 1e-6.
  Worst clips: `7B39D412A62D5036` (Raintrigger), `8F917FCF653C48A9` (Raintrigger 2),
  `E43ECC900EDD480D` (Rainmaker), all 9.155e-07. Raw (unrounded) worst was 3.331e-16.
- Landed-vs-raw deltas sit exactly at the rounding bounds: `t` 5.00e-05, `q` 5.00e-07.
- Total frames: **49,389 unique** (823.15 s at 60 fps); **50,203 rows** (836.72 s)
  counting the two shared hashes twice. Matches DECODE_REPORT §5 (50,203).
- Cross-check: lane 1's independent `verification-report-lane1-landed.json`
  (135 checked / 135 passed, worst dev 9.15497419096134e-07, manifest OK) agrees
  with this run exactly. The raw-output report `verification-report.json`
  (135/135 pass) also agrees.

## 3. Duplicates — 2 shared hashes, both Powerbomb H-Bomb 1 ↔ 2

| Hash | Bracket | Moves | Motion ids |
|---|---|---|---|
| `1145318C3C435AC2` | `[50881a000]` | Powerbomb H-Bomb 1 / 2 | 55251 / 55252 |
| `5C87C5834969F791` | `[50881b000]` | Powerbomb H-Bomb 1 / 2 | 55251 / 55252 |

Verified on the extracted source `.clip` files: each pair is byte-identical except
**one byte at offset 8** (the motion-id header byte: 55251 vs 55252). Same frames
(407), tracks (73), used-bits and file size, so they decode to identical `t`/`q`
and one landed file serves both rows. The manifest carries 4 `shared_file: true`
entries (2 hashes × 2 moves).

Quirk to know: the two shared landed files carry `motion_id` **55252** (the
H-Bomb 2 copy won the raw bank decode, last-write-wins) but `move_name`
"Powerbomb H-Bomb 1" (first registry row) plus `shared_with_moves:
["Powerbomb H-Bomb 2"]`. The manifest entries themselves carry the correct
per-row `motion_id`. No action taken — one file cannot hold both motion ids.

## 4. Manifest — verified OK

`decoded/clips-manifest.json`: 137 entries, 135 unique files, `rows: 137`,
`total_bytes: 146,488,116` (equals the on-disk sum of the 135 clip files).
Every entry checked: `clip_hash`, `motion_id`, `move_name`, `pack`, `frames`,
`tracks`, `source_file`, `source_archive`, `file`, `bytes` (matches disk),
`shared_file` flag, `finite`/`reduced` — all match its registry row.
(This run first flagged spurious "errors" that turned out to be a field-name
bug in my checker, not the manifest; re-checked with the correct mapping: clean.)

## 5. Moveset creator — 27 decoded, 8 defs-only, 0 undecoded

`MOVESET_CREATOR_MOVES.json` counts now: `decoded: 27`, `defs-only: 8`,
`staged_undecoded: 0`, `in_hand_undecoded: 0` (35 moves total).
All 27 decoded moves have `decoded_clip_count == clip_count`,
a `primary_clip` (Adef slot-0 basis), and an existing `decoded_clip_json`.
The 8 defs-only moves (Middle Rope Bomaye, Military Press GTS, Project Angle,
Sacred Silence, Saiba Express, Sandie Driver 3, Standing Lawn Dart,
Switchblade Combo) correctly stay `defs-only` — no clips exist to decode.

Concurrency note: this lane first rebuilt the JSON with
`build_moveset_creator_moves.py --decoded=<id>=decoded/<first-row-hash>.json`
for all 27 moves. A parallel lane (lane 1) then rewrote the builder to support
`--decoded-manifest` + Adef-slot-0 primaries (via `adef-clip-map.json`) and
rebuilt with `--decoded-manifest decoded/clips-manifest.json`, adding enriched
fields (`decoded_clip_hashes`, `decoded_clip_count`, `primary_clip`,
`missing_segments` 45, `orphan_clips` 20). The lane-1 version is the one on
disk and is the better-grounded one (primary = the Adef's main clip, e.g.
Coup De Grace 2 → `decoded/3F4D42E950B75DE4.json` `[45139a000]`, not this
lane's first-row pick). This lane verified the final state rather than
overwriting it. The `missing_segments`/`orphan_clips` are Adef-vs-shipped
comparisons (clips the Adefs reference but the packs didn't ship, and vice
versa) — not decode failures.

`BANNON_MOVESET_CREATOR.html`: embedded `MOVES_DATA` snapshot re-synced to the
current JSON (verified `embedded == disk JSON`) and the stale "0 of 35 moves
decoded" status text updated to 27/35. Extracted `<script>` is
**`node --check` clean**. Headless runtime check (stubbed DOM) passes all 7
cases: empty-finisher refusal, defs-only refusal ("Middle Rope Bomaye needs
decode… status: defs-only"), category-mismatch refusal, decoded finisher
assigns (Coup De Grace 2 → `decoded/3F4D42E950B75DE4.json`), finisher resolves
at the right spot (`top_rope`), refuses the wrong spot (`middle_rope`),
`exportMoveset().finisher_assigned == true`.

## 6. Notes / follow-ups (not done here)

- `DECODE_REPORT.md` §6 was already updated by lane 1 (`Decode: OK` for every
  clip, "NOT RUN" count 0) — no edit needed from this lane.
- The task brief's "138 JSONs" count is not reproduced anywhere on disk
  (136 top-level JSONs; 135 clips + manifest). The "384 MB" figure is close
  to the 382.7 MiB tree total.
- Nothing was pushed anywhere; repo landing (git) is still to be done by a
  lane with auth.
