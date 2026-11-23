# Move Variants — Pinning Pass (2026-11-21)

Mars's order (2026-11-21 ~09:42): all move variants to 100%. This pass diffs
the 209 wrestlers' run #4 movesets against the real WWE 2K26 movesets
(673 charIds) and pins the real 2K26 moves into the wrestlers who have a
2K26 counterpart.

## Headline

- **Library additions: 0.** Every missing variant was already in the pooled
  library (13,499 moves). The gap was 100% assignment, not coverage.
- **193 real 2K26 moves pinned** into 7 wrestlers' movesets
  (28 into empty slots, 41 into finisher blocks, 124 replacing generic
  2K26 fill).
- **Fill totals: 55,410 → 55,438 slots** (mean 265.1 → 265.3, max 276 → 279);
  moves in movesets 68,113 → 68,306; clip-linked slots 34,929 → 34,924
  (5 displaced clip-linked moves moved to unslotted; pinned 2K26 moves
  carry no clips — G4 still open).
- **Gates: all enforced criteria PASS** (see below). One number moved:
  dives variant A 0 → 8, all 8 being real 2K26 placements (see Dives note).

## Why no re-run of the fill

The task's premise — variants missing from the library — was refuted by the
diff: **0 of the 1,147 missing real mids (across the 7 mapped wrestlers)
are absent from the library.** The pipeline's pooled assignment is by
style/weight/situation, NOT per-wrestler 2K26 identity, and it is
deterministic — a plain re-run with unchanged inputs would produce
byte-identical outputs and would NOT put Kinshasa on Nakamura. The targeted
pinning pass below is the change that actually gets the variants in.

## The 48 library-level missing mids: 0 addable

Distinct mids used across the 673 real 2K26 movesets: 5,441. Mids NOT in
our library: 48. **All 48 are UNNAMED** in every decoded source
(`2k26-moves.json` display_name and `cam_moves.json` both blank) — no
display name exists anywhere to build an entry from. None are used by our
7 mapped wrestlers. Creating entries would require inventing names, which
violates "no invented moves." Most are used by 1 charId; the busiest are
60115 (84 users, slots 189-190), 45559 (38 users, slot 166), 51328
(12 users, slot 88). If names surface from a future decode, they can be
added then.

## Mapping: only 7 of 209 are in WWE 2K26

Method: direct name match against the 2K26 charId inventory (936 charIds)
**plus** signature-move verification — the candidate charId's real finisher
block (slots 38-47) must contain the wrestler's known signature/finisher
moves. A 21-name overlap found by name-only matching was rejected as
system-move noise (ring in/out, reversals, tag moves every wrestler shares).

| Wrestler | 2K26 charId | Signature evidence |
|---|---|---|
| shinsuke-nakamura | 630 | Kinshasa 1/2/3, Middle Rope Kinshasa, Kinshasa '72 in real slots 40-47; Landslide at 39 |
| akira (Tozawa) | 707 | Shining Wizard 2 + Trouble In Paradise in finisher block |
| vader | 337 | Vader Bomb + Tidal Wave in finisher block |
| jamal | 1301 | Samoan Splash + Samoan Drop 1/9 + Samoan Driver in finisher block |
| d-lo-brown | 1328 | Lo Down 1/2 + Sky High 1/2 in finisher block |
| great-muta | 1117 | Shining Wizard 2 + Muta Lock in finisher block |
| keiji-mutoh | 1117 | Same person as Great Muta |

**Johnny Ace → char 1281 REFUTED:** 1281's finisher block is Dominator 1/2,
The Last Ride 1, Spinning Powerbomb 2 — The Last Ride is Undertaker's
finisher, not Johnny Ace's. Ace Crusher doesn't exist in 2K26. Johnny Ace
has no 2K26 counterpart.

40 other wrestlers checked and confirmed NOT in 2K26 (see
`2k26-mapping.json`). The roster is mostly Japanese (KoC2/VPW2) wrestlers
not in WWE 2K26 — the other 202 keep their own-game movesets.

## Pinning rules

- **PIN-EMPTY** (28): our slot is empty (fillable) and real has a move.
- **PIN-FIN** (41): slot in finisher block 38-47 — pin the real move (2K26
  is the base per the moveset rule; replaces whatever is there).
- **PIN-2K26** (124): our slot holds a 2K26-sourced move and real has a
  DIFFERENT 2K26 move there — replace generic fill with the real move.
- **SKIP-OWN** (1,118): our slot holds an own-game (KoC2/VPW2/No Mercy)
  move outside the finisher block — keep it (own-game identity preserved).
- **SKIP-PRESENT** (88): real mid already in our moveset somewhere.
- **SKIP-NOLIB** (0): real mid not in library — never happened.

Per-wrestler pins: akira 28 (5 empty / 5 fin / 18 2K26),
d-lo-brown 28 (3/6/19), great-muta 24 (3/6/15), jamal 28 (4/6/18),
keiji-mutoh 23 (3/6/14), shinsuke-nakamura 30 (6/7/17), vader 32 (4/5/23).

Library_id resolution when multiple entries share a k26 mid: prefer
display-name match, then non-reversal, then shortest id. Display-name
differences between the real data and the library (e.g. real "Eye Rake 5"
vs library "2K26 Eye Rake 6", real "Diving Moonsault 2 2" vs library
"2K26 Diving Moonsault 2") are library naming artifacts (collision prefix
+ per-game numbering); the k26 move id is the identity and matches in
every case.

## What changed per wrestler (finisher blocks)

- **Nakamura:** Landslide (39), Kinshasa 1 (40/45/47), Kinshasa 2 (41/46),
  Kinshasa 3 (42), Middle Rope Kinshasa (43), Kinshasa '72 (44) — all 5
  Kinshasa variants now in their real slots. Was: KoC2 heel holds and knee
  lifts.
- **Tozawa:** Shining Wizard 2 (38), Diving Senton Bomb 3 (40), Middle Rope
  Senton 1 (41), Trouble In Paradise (45/47).
- **Vader:** Tidal Wave 1 (38), Vader Bomb (40), Powerbomb 7 (41/45/47).
- **Jamal:** Samoan Drop 9/1 (38/39), Samoan Splash (40), Diving Body
  Splash 4 (41), Samoan Driver 1 (45).
- **D-Lo:** Sky High 2/1 (38/39), Lo Down 1/2 (40/41), Tidal Wave 1 (45),
  The Last Ride 1 (47 — real 2K26 assignment for D-Lo).
- **Muta / Mutoh:** Backbreaker 3 (38), Muta Lock 1 (39), Diving Moonsault
  2 (40), Shining Wizard 2 (41/45), Argentine Knee Strike 1 (47).

## Fin/sig designations unchanged (deliberate)

The roster `fin`/`sig` fields derive from `assigned_moves_36`
(finisher/signature designations). They are NOT updated: **no finisher
vector exists in the decoded 2K26 data** — f1/f3/f5/f6 hold no move IDs
and f2 is the 36 combo moves (Forearm Smash Combo, STO 2, ...), not
finishers. Inventing a finisher designation from slot positions would be
fabricating data. The finisher-BLOCK slots now carry the real 2K26 moves;
the designations stay as the fill built them (own-game identity).

## Gate verification (compact audit, validated against run #4)

The audit (`audit_compact.py`) is a faithful port of `audit_mismatches.py`
to the creator compact format — it reproduces the run #4 SPEC audit
(`audit_after_sys.out`) EXACTLY on every number (pins 502/0/502/0, dives
0/0/0, strikes 130/1311/8, flyer mean 5.3 with the same distribution,
taunt mean 48.0), so the before/after comparison is apples-to-apples.

| Gate | Run #4 | After pinning | Verdict |
|---|---|---|---|
| Pins B (classify-pin outside 177-178 + ground grapple) | 0 | 0 | PASS |
| Pins C-noGG (pin-word, same allowances) | 0 | 0 | PASS |
| Dives A (outside dive ranges) | 0 | 8 | see note |
| Dives B (also allowing 35-37, 42-44, 116-119) | 0 | 7 | see note |
| Dives C (only slots 8-11 + 122-124 — clearly wrong) | 0 | 0 | PASS |
| Moonsaults at 122-124 | 0 | 0 | PASS |
| Strikes C (distance strikes in 12-47 — enforced rule) | 8 | 8 | PASS |
| Strikes A | 130 | 133 | +3 real finisher strikes |
| Flyer mean (150-168) | 5.3 | 5.3 | PASS |
| Taunt mean (51) | 48.0 | 48.1 | improved (all 7 at 51/51) |
| Total slotted | 55,410 | 55,438 | +28 |
| Mean slots | 265.1 | 265.3 | |
| Slots range | 249-276 | 249-279 | |

**Dives note:** all 8 dives-A are REAL 2K26 placements — 5 in the finisher
block (Muta's moonsault, Tozawa's sentons, Jamal's splash — their actual
finishers), 2 apron dives (Tope Con Hilo at 125, Rope-Assisted Senton at
126), 1 avalanche dive (Vader's moonsault at 42). The fill's dive rule
doesn't account for real 2K26 dive-finishers; variant C (the clearly-wrong
placements) stays 0. This is a rule gap to fold into the pipeline, not a
regression — removing these pins would take Muta's moonsault finisher away.

**Strikes A note:** +3 from real finisher strikes pinned into the finisher
block (Shining Wizard / Argentine Knee Strike / Trouble In Paradise are
knee-strike finishers). Variant C (distance strikes, the enforced rule) is
unchanged at 8.

## Files in this PR

- `moveset-creator/app/data/wrestlers/{akira,d-lo-brown,great-muta,jamal,keiji-mutoh,shinsuke-nakamura,vader}.json` — pinned slots + maintained unslotted lists.
- `moveset-creator/app/data/roster.json` — updated slots_n/unslotted_n for
  the 7 + recomputed meta counts (converter-identical math).
- `docs/moveset-fill/2k26-mapping.json` — the 7 confirmed mappings + Johnny
  Ace refutation + checked-not-in-2K26 list.
- `docs/moveset-fill/pin-plan.json` — the full pin plan (machine-readable,
  for the pipeline follow-up).
- `docs/moveset-fill/VARIANTS-REPORT.md` — this report.

`library.json` is UNCHANGED (0 additions). The SPEC-format movesets
(`docs/moveset-fill/movesets/`) are UNCHANGED — see the follow-up below.

## Follow-up: wire the mapping into the fill pipeline

This pass is a post-fill layer on the creator data. For durability, the
next lane should wire it into `fill_movesets.py` so a future re-run
reproduces the pins:

1. Load `2k26-mapping.json` + the real movesets (`movesets_raw.json`)
   as pipeline inputs.
2. Add a pinning stage in `build_wrestler()` (after own-game slotting +
   pooled fill, before writing) applying the PIN-EMPTY / PIN-FIN /
   PIN-2K26 rules from `pin-plan.json`.
3. Set `char_id_2k26` (currently hardcoded `None`, line 2502) from the
   mapping for the 7 wrestlers.
4. The pipeline's `make_entry()` (line 1539) builds the SPEC record for a
   pinned move — the record format is already proven for 2K26 moves.
5. Fold the dives-A finding in: real 2K26 dive-finishers in 38-47 and
   apron dives in 125-126 are valid placements, not mismatches.

Note: a full pipeline re-run is currently blocked on 3 missing local
inputs (`cam_move_names.json`, `slot_topmoves.json`, `pancrase/`) — all
recoverable from the repo's `moveset-library-2k` branch.

## Sources

- Real 2K26 movesets: `bannon-2k26-movesets/out/movesets_raw.json`
  (673 charIds).
- 2K26 move records: `bannon-2k26-movesets/out/library/2k26-moves.json`
  (14,999 CAMMoveData records).
- Run #4 creator data: `moveset-creator-v2/app/data/` (209 files,
  55,410 slots).
- Scripts: `pin_preview.py`, `apply_pins.py`, `audit_compact.py` in
  `~/workspace/moveset-variants/` (workdir; not in this PR).
