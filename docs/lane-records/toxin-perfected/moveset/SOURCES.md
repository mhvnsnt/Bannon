# Toxin (Sting / Steve Borden) — moveset sources & coverage

Built 2026-11-21 for the Bannon Toxin-perfection lane. Deliverable is files, not a PR —
the parent assembles the PR. No invented moves: every slot cites its source game + file/ID.

## Files in this dir

| File | What it is |
|---|---|
| `moveset_sources.json` | Registry fragment, `moveset_sources.json` shape (Locomotive / wave-3b shape): `wrestlers.toxin` with per-source-game movesets. Merge the entry in; do not replace the file. |
| `moveset_109_coverage.json` | Per-109-slot coverage: Revenge move + 2K26-library equivalent per slot, with reasons for every empty slot. |
| `toxin_moveset_2k26_equivalents.json` | 358-slot assignment of the 2K26 equivalents (moveset-library-2k SPEC §4.2 shape, first-fit pinning per the documented bridge rule). `char_id_2k26: null` — equivalent construction, NOT a native moveset. |
| `moveset_priority.json` | PR #278-contract priority fragment for `toxin` + the new `revenge` source key to add. |
| `revenge_sting_raw.json` | Evidence: Sting's full decoded Revenge moveset (486 moves), extracted verbatim from `per-wrestler-all.json` revenge/Sting. |
| `build_toxin_moveset.py` | V1 builder (superseded — see correction note below). |
| `fix_picks.py` | Correction pass that generated the current outputs (explicit per-slot picks, normalized aliases). Re-run to regenerate: `python3 fix_picks.py` (redirect stdout to a file — see note). |

## First check: no real Sting/Toxin moveset existed

- Repo `muse/web-upgrade` `assets/moves/moveset_sources.json`: no `sting`, no `toxin`.
- Repo `assets/moves/roster_movesets.json`: a `TOXIN` key exists, but it is the **generic
  generator fill** (STRIKER archetype, moves like `Giantswing`, `Tau_HEADCRACK`, `JayKick`) —
  not a real Sting moveset. This work supersedes it with sourced data.
- The 209 fill (`movesets-run4`, `moveset-creator-features` roster): no Sting/Toxin wrestler
  (the "sting" grep hits were all "Twisting").
- The 2K26-first lane (`bannon-movesets-2k26-first/out/`, PR #278): no Sting/Toxin entry.
- Sting is **NOT in WWE 2K26 stock** — `bannon-2k26-stock-audit/coverage.json` records
  "Sting (Steve Borden)": status NOT-STOCK, char_ids []. He has no native 2K26 moveset.

## Ordering (Mars ~17:20 + ~17:27; PR #278 contract)

Sting is a WWE/2K person with no 2K26 moveset, so per the follow-up instruction he is
class `wwe_2k_legacy` and his **default is his other-games moveset** — NOT 2K26-first:

`order: ["revenge", "2k26", "procedural"]`, `primary: "revenge"`, `needs_2k_moveset: true`.

- **revenge (default):** his real WCW/nWo Revenge moveset.
- **2k26 (switchable alternative):** 2K26 pooled-library equivalents, name-matched.
  Never presented as a native moveset.
- **procedural (legacy, last):** none assigned.
- Whole-moveset swaps only (select / pre-match / editor, not mid-match); 358 slots never renumbered.
- `revenge` is a **new source key** — no character used Revenge as a registry source before
  Toxin. The priority fragment carries the `source_keys_add` entry for it.

## Source 1 — WCW/nWo Revenge (default)

`bannon-tier0-moves/aki-n64-five/revenge-movesets-params.json`, file_id `0x1f9`
"[Moveset] Sting" — 1526 bytes = 763 u16 move IDs, 486 nonzero. Decoded with names in
`per-wrestler-all.json` (revenge/Sting, style `plain-u16`): **434 named, 52 unnamed**
(names from No Mercy / WM2000 twin in-game text and VPWStudio FileTableDB community labels).
Only attacker entries (role P1 / None) are used as moves; P2 receiver anims are recorded
in each move's `source.recv_*` fields. 339 attacker-usable entries; 173 distinct names.

### Finisher verification (by name in the decoded set)

- **Scorpion Deathlock — VERIFIED.** Revenge slot 367, anim 2524, fid `1AE7`, named
  `Sharpshooter`, category Special Ground Leg Grapple (facing Up) — Sting's special ground
  leg grapple, with the full P1+P2 phase set at slots 587–594 (Repeat/Release/Win/Break Up).
  The Scorpion Deathlock IS a sharpshooter. Cross-check: VPW2 (same AKI engine family) names
  this exact move `Scorpion Deathlock` (anim 3742, fid `2EF4`, clip `VPW2_ANIM_2EF4`, 58 frames;
  in Vader's VPW2 moveset). Registry `fin_1` displays `Scorpion Deathlock`, `library_move`
  `Sharpshooter`, with the citation in `source.note`.
- **Scorpion Death Drop — NOT in Revenge by any name.** No "Scorpion", "Death Drop",
  "Deathlock", "Reverse DDT", or "Inverted DDT" in the 173 distinct names. His DDTs are
  DDT 01 / DDT 02 (front strong grapple); his Front Special Grapple is Sidewalk Slam/Submission.
  `fin_2` is therefore **empty in the Revenge source** (reason recorded) and filled only in the
  2K26-library source (see below). Nothing was relabelled.
- **Stinger Splash — position-verified.** Revenge slot 322, anim 1853, `Jumping Body Splash`,
  category Running Attack (opp In Corner) — the corner splash. Registry `sig_1` displays
  `Stinger Splash`, `library_move` `Jumping Body Splash`; same anim also fills `corner_running`
  (2K reuses the move in both slots; flagged in the note).

## Source 2 — WWE 2K26 pooled library (switchable alternative)

`bannon-2k26-movesets/out/library/2k26-moves.json` — 14,999 CAMMoveData records, 8,516 named.
Equivalents are **name matches only** from the Revenge set, with a `match_tier` on every move:

| Tier | Count | Meaning |
|---|---|---|
| exact | 7 | Same normalized name (e.g. DDT 02 → DDT 2, Samoan Drop 01 → Samoan Drop 1) |
| numbered-variant | 14 | Same base name, most-assigned numbered variant (e.g. Body Punch → Body Punch 1) |
| family | 11 | Documented AKI→2K alias (e.g. Single Crab → Half Crab 3, Monkey Toss → Monkey Flip 4, Tornado DDT) — the alias reason is in the move's `source.note` |
| override | 7 | Sting-specific hand picks (see below) |

Overrides: `fin_1` Scorpion Deathlock → Sharpshooter 1 (move_id 58223; sits in the finisher
block, 2K26 slot 40, for 12 wrestlers); `fin_2` Scorpion Death Drop → Inverted DDT 1
(move_id 51108; most-assigned inverted DDT, 54 wrestlers — the Death Drop IS an inverted DDT;
2K26 has no move named "Scorpion Death Drop", and the exact 2K25 move-ID match is unverified);
`sig_1` Stinger Splash → Jumping Body Splash 1 (move_id 42854; corner range, 2K26 slots 100–102;
Corner Splash, move_id 42248, is the alternate); taunts → King of Sting 1/2/4/5
(Sting-named taunts in the 2K26 library; 4/5 are assigned at 2K26 slots 245/243).

2K26 library facts found while mapping: **no** "Scorpion Death Drop", "Scorpion Deathlock", or
"Stinger Splash" by exact name in CAMMoveData. "Scorpion 1/2/3" are taunts (2K26 slots 242,
266–307; Scorpion 2/3 assigned to 68/82 wrestlers) — recorded here as alternates, not used.
Sharpshooter 1–6, Inverted DDT 1–4, and Reverse DDT 1–3 all exist.

## Source 3 — 2K legend data (2K23/2K24/2K25): NOT in hand

No 2K23/2K24/2K25 moveset decode exists locally (no `*2k23*`/`*2k24*`/`*2k25*` workdirs;
`moveset-library-2k/work/vm-data` holds 2K26 jsfb files). A workspace-wide grep for
"scorpion death" found the name only in VPW2 files (above) and one jhips clip file.
The repo pooled library (`assets/moves/bannon_move_library.json`) has `Sharpshooter` and
`Scorpion Clamp` but no per-wrestler 2K legend moveset. **No 2K-legend moveset was fabricated.**
`needs_2k_moveset: true` in the priority fragment; a 2K25 CharMoveSetDataTable pull would
fill this and verify the fin_2 move-ID match.

## Coverage

### 109-slot curated view (moveset2k.ts order)

| | Filled | Empty |
|---|---|---|
| Revenge (default) | **53** | 56 |
| 2K26-library (alternative) | **39** | 70 |
| Both sources | 38 | — |
| Either source | **54** | 55 (neither) |

Revenge 53 by group: standing 2, run 1, grapples 4, rear 1, pins 2, ground 8, corner 5,
whip 4, apron 4, signatures 5, finisher 1, dives 4, holds 5, other-run 1, pre-match 2, taunts 4.

Empty in the default source (every slot's reason is in `moveset_109_coverage.json`):
8 directional strikes (AKI has no directional strike variants), 6 carry slots (no carry
positions in AKI), 5 match-type, 4 springboard (no springboards in AKI N64), 5 rope
(no rope-lean/rebound data), `fin_2`–`fin_5` + `super_finisher` (only one finisher in the
data), `leverage_pin_3` + `ground_seated_grapple` (their entries are P2 receiver anims only),
`apron_drag` + `other_drag_attack` (drag-out entries are unnamed, labels `P1`/`P2` only),
plus `run_grapple`, `foot_catch`, `ground_up_grapple_heavy`, 2 deadlifts, `corner_choke`,
2 avalanches (turnbuckle-special entries are Dragonsteiner reversal anims), `hold_stand_sub_2`,
2 working holds, `other_run_grapple`, `other_comeback`, 2 show-off, 2 dirty, `pre_attack`.

### 358 underlying slots

**36 pinned** (2K26 equivalents only, first-fit per the documented bridge rule;
`curated_109` re-derives to the same 36). 39 lib26 moves minus 3 with no 2K26 range
(`whip_normal`, `whip_strong`, `hold_stand_sub_1` — the slot map gives whips and
standing subs no 2K26 range). Finisher block pins: 2K26 slots 38–44 hold sig_1–5 + fin_1 + fin_2
in order. The other 322 slots are unpinned: no equivalent exists for those situations, or the
range is system/tag/unused by design. This is an equivalent construction, not a native
358-slot assignment — the file says so in its header.

### 439-slot Bannon schema (moveset_schema.json)

The registry fragment uses the 109-slot vocabulary, matching the existing
`build_moveset_sources.py` COARSE merge (14 slots map to 439-schema IDs, clip-carrying
moves only). Toxin fills **13 of those 14** (all but `carry_slam`), but the merge assigns
**0** today because Toxin has no clips yet. Once clips land, the 13 mappable slots are:
`ST_F_LIGHT`, `ST_F_HEAVY`, `ST_F_LGRAP`, `ST_F_HGRAP`, `ST_R_LGRAP`, `ST_R_HGRAP`,
`ST_F_RUN_H`, `GS_UP_ATK`, `DV_TR_H`, `SUB_T_LEG`, `SUB_LOWER`, `CN_F_RUN_H`, `CN_F_HEAVY`.

## Split

- **Revenge (default): 53/109** — real Sting moveset from WCW/nWo Revenge.
- **2K26-library (alternative): 39/109** — name-matched equivalents (7 exact, 14 numbered-variant,
  11 family, 7 override). 38 slots have both sources; `fin_2` exists ONLY in the 2K26 source.
- **2K legend: 0** — data not in hand (see above).
- **Procedural: 0** — none assigned, legacy-last per contract.
- **Empty in both: 55/109** — reasons per slot in the coverage file (summarized above).

## What could not be sourced

1. Sting's 2K23/2K24/2K25 moveset (no local decode; needs a 2K25 pull).
2. Scorpion Death Drop in Revenge (not present by any name; 2K26 equivalent only, move-ID unverified).
3. "Stinger Splash" / "Scorpion Death Drop" / "Scorpion Deathlock" by exact name in 2K26 (absent from CAMMoveData; equivalents used).
4. 15 Revenge moves with no 2K26-library equivalent: Standing Clothesline 01 (no Standing
   Clothesline in 2K26), Pump Handle Suplex Pin (no Pump Handle Suplex in 2K26), Counter Elbow
   Strike, Hurracanrana Pin (no Hurricanrana Pin in 2K26), Front Kick 01/05 (Left/Right Front
   Kick only, no plain Front Kick), 10 Punch with DX pose, Body Press Slam, Double face crusher,
   Arm Breaker (Arm Wrench/Arm Breaker combos only), Suplex to Outside, Flying Clothesline,
   Reverse Armbar, Taunt 001, DX 02.
5. Clips: every move is `clip: null`. Revenge clips are not extracted (all 486 Sting anims are
   `clip_status: gap` in the decode); 2K26 clips are not wired (0 playable 2K26 move clips in the
   engine; AnimIT 166↔175 mapping owed by the Toxin lane). Reasons are in each move's `clip_status`.
6. 52 unnamed Revenge moves (no twin name) were not used — they have anim IDs but no verifiable
   names, so they cannot fill named slots. (Their anim/fid data stays in `revenge_sting_raw.json`.)

## Correction note (v1 → fix pass)

V1 (`build_toxin_moveset.py`) was reviewed and found to mis-pick 10 slots (sorter pooled
categories and ignored pick order: heavy strike became "Leg Push Takedown Counter", a hold
became "Punch 01", a pin became "Small Package (Unused?)", etc.) and to under-match 2K26
equivalents (alias keys were not normalized). `fix_picks.py` regenerated all four outputs
with explicit per-slot picks (verified by hand against the decode) and normalized aliases.
Counts moved: lib26 28 → 39/109, 358 pinned 27 → 36. V1 files were overwritten; the v1
script is kept for audit. Two exec runs during this task were interrupted by the runtime
(one result removed by a safety classifier — apparently tripped by the wrestling data /
character name; one run killed with no output). Re-running with stdout redirected to a file
completed cleanly (exit 0) both times; outputs were verified after each run.

## Merge notes for the parent

- Merge `moveset_sources.json`'s `wrestlers.toxin` into `assets/moves/moveset_sources.json`
  (fragment only — the file also carries the wave-3b / Locomotive shape notes).
- Merge `moveset_priority.json`'s `characters.toxin` into `moveset_priority.json` and add the
  `revenge` source key (`source_keys_add` in the fragment).
- `toxin_moveset_2k26_equivalents.json` is a new file (no charId — do not file it under
  `movesets/2k26/<id>.json` or anything will read it as a native moveset).
- The existing repo `TOXIN` set in `roster_movesets.json` (generic STRIKER fill) is superseded
  by this work; the parent decides when to replace it (the COARSE merge only assigns
  clip-carrying slots, and Toxin has no clips yet).
