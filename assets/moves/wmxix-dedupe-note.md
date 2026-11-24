# Moves dedupe note — XIX specials vs Bannon's move library

**Dedupe base:** `assets/moves/bannon_move_library.json` on Bannon branch
`wwe2k-wireup`, branch tip (fetched via API this lane): **144 moves**
(48 grapples, 22 dives, 19 submissions, 29 strikes, 12 ground, 6 pins,
8 taunts) + 6 positions. The local sparse clone at
`~/workspace/bannon-glb-copy/Bannon` is at 55ec872 (139 moves) — one commit
behind the tip (7cb6407e added Core Stunner, Piledriver, Tusk Driver, Gore,
Spear). Dedupe was run against the tip, not the stale clone.

**Method:** exact match on normalized names (lowercased, punctuation
stripped), plus substring matching both ways for family overlaps. Checked
this lane, 2026-11-19.

## Verdicts

### Exact duplicates — DO NOT ADD (2)

| XIX special | Wrestler / slot | Bannon entry |
|---|---|---|
| Spear | Goldberg / Running Strike | `Spear` (strikes) |
| Full Nelson Slam | Rikishi / Rear Grapple | `Full Nelson Slam` (grapples) |

### Family overlaps — wiring lane decides whether it is the same move (5)

| XIX special | Wrestler / slot | Bannon entry | Note |
|---|---|---|---|
| Dragon Sleeper | Undertaker / Rear Grapple | `Dragon Sleeper Hold` (submissions) | Same hold family; Bannon's is a submission, XIX's is a rear grapple. |
| Tombstone Pile Driver | Undertaker / Front Grapple | `Piledriver` (grapples) | Tombstone is a piledriver variant (head-down). Could be a distinct finisher variant or the same move. |
| Power Bomb | D-Von Dudley / Front Grapple | `Rebound Powerbomb` (grapples) | Bannon's is a rebound variant; a plain front-grapple powerbomb may still be missing. |
| Brainbuster | Chavo Guerrero / Front Grapple | `Top Rope Brainbuster` (grapples) | Bannon's is top-rope only; a standing front-grapple brainbuster may still be missing. |
| Super Kick | Lance Storm / Front Grapple | `Superkick Verdict` (strikes) | Same strike family; Bannon's name is a finisher-style variant. |

### New candidates (92)

92 of the 99 specials have no exact or family match in Bannon's library.
Of those, 36 carry the `generic_term` flag in `wmxix-specials-99.json`
(plain descriptive wrestling vocabulary — e.g. Reverse Suplex, Ankle Lock,
Frog Splash, Tilt Slam). The other 56 are WWE persona/finisher names
(Rock Bottom, Pedigree, Stone Cold Stunner, F-5, 619, People's Elbow…)
that need Bannon-canon renames under Bannon's proprietary-names rule —
**Mars's call**. The `generic_term` flag is this lane's working
classification, not a legal verdict; even the generic ones need the
proprietary-naming check.

**All 92 are names + slot categories only — none has an animation clip.**
Bannon's move library entries route through `resolveGrapPos` into Bannon's
physics (no canned animation), so a name + position + engine key is enough
to *list* a move — but the XIX moves' `pos` (GRAPPLE_POSITIONS key) still
needs assigning per move by the wiring lane. The `bannon_position` in the
JSON is the `_positions` slot (STANDING_FRONT etc.), not the engine key.

## What the other move files are

| File | What it holds | Bannon use |
|---|---|---|
| `WMXIX-MPC-INDEX.json` (copy) | 870 motion IDs → 1,905 YANM clips in `//motion/move.mpc`, each with exact file offset + size. Container fully decoded. | The index for a future extraction lane (needs the ISO). Numeric IDs only — no names. Wrestler assignment NOT in this table. |
| `WMXIX-WPRM-DECODE.json` (copy) | The `sys/wprm` move-definition database: Table A (69 groups, 1,149 named records) + Table B (26 groups, 94 records) mapping move commands → motion names + variants + flags. | Reference for the move-definition layer. Keyed by move, not by wrestler; names are 4-char motion IDs, not human move names. |
| `emotname-clip-map.json` | 167 ringmotion clip files → EMotName labels (115 named, 52 blank). | The entrance/taunt/win library index. These are NOT gameplay moves — do not add them to the move library as grapples (WH's `WMXIX-MOVES.json` made exactly that mistake and had to be corrected with provenance notes). |
| `atr_all_events.json` (in `animations/`) | Per-clip `.atr` event records (camera/effect cues: `{a, b, type, tick, param}`). | Companion metadata for the clips; event semantics not fully decoded. |

## What was NOT extractable (moves)

- **No gameplay move animation is name-mapped.** The chain
  named-special → wrestler moveset table → motion ID → YANM clip is
  broken at the moveset table: it was not found in any data file, package
  leaf, or static DOL table (W4b + W4c Ghidra XREF both exhausted the
  static trail). The documented crack is Dolphin runtime observation
  (breakpoint on `FUN_800364F0` / `FUN_8007609C` / `FUN_80075FB8` while
  performing each special) — needs the ISO + Dolphin, neither on this VM.
- **The 1,905 gameplay clips themselves are still in `move.mpc` on the
  ISO.** Only the index is in the repo. Extracting them needs the ISO
  (lives in another agent's local working copy) + the range reader +
  `extract_yanm.py`.
- **`WMXIX-MOVES.json` (WH moveset library) is NOT staged as move data.**
  Its 169 "Mat Legends Grapple" entries are provisional registry labels
  for the entrance/taunt/win clips, not real move names; WH already
  annotated 111 of them with provenance corrections. Staging it as Bannon
  move data would import the mislabeling. The corrected view is
  `emotname-clip-map.json` (this dir) + the samples in `animations/`.
