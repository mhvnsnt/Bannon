# HANDOFF — Lane (h) ANIMAP → Lane (c) MOVES (conversion)

**Date:** 2026-11-22 · **Lane (h) workdir:** `~/workspace/bannon-full-2k26-pull/mapping/`
**Landed in:** `muse/web-upgrade` (PR — see lane report for the number)
**Tables (repo):** `assets/moves/2k26/animit-{move-map,motion-map,clip-map,move-slots,coverage}.json`
**Coverage report:** `docs/moves/ANIMIT_MAPPING_COVERAGE.md`
**Builder:** `tools/moves/build_animit_map.py` (re-run from the mapping workdir)

## Your conversion input: `animit-clip-map.json`

One row per distinct clip hash (11,372 rows). Filter on `convertible`:

| `convertible` | Count | What to do |
|---|---|---|
| `yes` | 5,263 | Decoded skeleton clips — convert/land now. `decoded_file` gives the decoded JSON filename from your own manifest. |
| `partial` | 9 | Your partial decodes — your call. |
| `pending` | 0 | (None right now — everything in hand is decoded.) |
| `no` | 6,100 | Don't convert. Read `block_reason`: `bank not extracted (VM pull needed)` 5,890 · `non-skeleton clip (facial)` 131 · `non-skeleton clip (camera)` 79. |

Key fields per row: `clip_id` (lowercase hex, no `0x`), `files` (catalog paths —
**reconstructed from archive+kind for decode-only rows**, all verified present
by basename), `kind` (MotionArea / CaeAdvanced / reversals), `motion_id`,
`move_name`, `adefs_name` (CaeAdvanced only), `frames`, `tracks`, `bytes`
(source record length where the catalog has it, else decoded JSON size),
`class`, `in_hand`, `decoded`, `landed`, `decoded_file`, `sources`.

**Do not re-derive motion identity** — the joins are done:
- MotionArea header motion ID wins; decode-report motion fills gaps; hash-twins
  resolve 221/2,432 reversals records (the rest are genuinely unidentified).
- CaeAdvanced rows carry `adefs_name` (707/707 resolve) but no motion ID by design.
- 51 decode/catalog motion disagreements were all reversals twins — the
  decode-report motion is the right one and is what the table carries.

## The move table: `animit-move-map.json` (8,321 rows)

One row per library move. What you asked for, "convert what maps": a move
**maps** when `confidence == "confirmed"` (7,394 moves). `clip_hashes` lists
the parsed clip records for the motion (1,413 moves have ≥1 in hand).
`clip_file` + `clip_caks` tell you which bank to pull for the file-known
6,556. `clip_status == "unlinked"` (927 moves, sentinel 65535 etc.) has no
MotionArea file — nothing to convert from the MA banks; their clips (if any)
are in the unparsed animbanks / reversals.

## The motion table: `animit-motion-map.json` (8,459 rows)

CAM motions (8,167) + non-move motions (292). Includes the **1,375 TBD/unnamed
CAM motions with no library entry** — real motions with real clips, no display
name. If you convert by motion ID rather than by library move, use this table.

## Slots: `animit-move-slots.json`

`motion_id → [[charId, slot], …]` — all 156,905 assignments across the 673
movesets. Signatures/finishers are slots 38–47 (+ 179–180 tag finishers); the
move/motion tables already carry a resolved `signature` list (charId + name
where the assembly knows it) and `sole_user` (move used by exactly one
wrestler).

## Numbers to use (don't re-derive; don't use the old ones)

- **8,321 = library moves, NOT clips.** 1,952 = moves with a VPW2/KoC2 *preview*
  equivalent, NOT AnimIT-mapped clips. Both old framings are corrected in
  `docs/moves/ANIMIT_MAPPING_COVERAGE.md` §0 — please use the corrected
  numbers in your report.
- Parsed/decoded in hand: **11,372 distinct clips**; motion-resolved 8,454.
- Convertible now: **5,263 skeleton** (+ 9 partial). Landed: 97.
- Full bank (estimate): **~74k–84k distinct clips** — MA ~43k (two methods
  agree within 3.4%), other animbanks ~28k–37k (rough), CAE 707 + reversals
  2,432 actuals.

## What's blocked (yours vs mine)

- **Extraction-gated (shared):** 350/393 MotionArea files + 40/41 animbank
  files unextracted — VM pull + disk headroom. Nothing either lane can do
  locally until the pull lands. **Tier 4 / DODI does NOT gate clips** — all 393
  MA files are in bf01/bf03.
- **Reversals identity (2,211 clips):** file parsed, no names (SDB outer
  encryption), no header motion IDs. Needs SDB outer decrypt or content
  matching — decode work, not a pull. Flagged in the clip table as
  `motion_id: null, kind: reversals`.
- **TBD/unnamed motions (1,375):** same SDB root cause; mapped by motion ID,
  no display name.
- **15th CAK (Patch 1.10, ~4 GiB, uncatalogued)** may add clips — the census
  covers v1.06's 14 CAKs as catalogued. If it lands, re-run the builder with
  its catalog added.

## Re-running the builder

`cd ~/workspace/bannon-full-2k26-pull/mapping && python3 build_animit_map.py`
— reads (read-only) working-game `fetch/`, lane (c) `staging/`, lane (f)
`stage/`, `preview-clips/maps/`, `moveset-creator-features/app/data/library.json`.
Takes ~60–80s (mostly the CAK catalog gunzip + FNV pass). Outputs to `out/`.
