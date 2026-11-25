# KoC2 move → MVS-motion map — report

Built 2026-11-21 by the preview-clips mapping lane. Outputs in this dir:
`koc2-map.json`, `koc2-name-index.json`, `build_koc2_map.py` (reproducible
builder), `analyze_unreferenced.py`, `koc2-map-analysis.json`,
`koc2-map-unref-analysis.json`, this report.

## Headline

| | count |
|---|---|
| Library `koc2_*` moves | 2,933 |
| **Mapped** (≥1 MVS motion) | **2,929** (99.86%) |
| — with P2 (receiver) | 2,165 |
| — P1-only (solo) | 764 |
| **Unmapped** (no motions in MoveBase) | **4** |
| Need chaining (multi-phase) | 1,041 |
| Single clip (1–2 motions, no chain) | 1,888 |
| Placeholder-flagged (generic phase 1) | 28 |
| Partial-generic (generic final phase only) | 5 |
| Unique MVS files referenced | 6,632 of 8,330 |

Slot-count distribution across library moves: 0→4, 1→764, 2→1,124,
3→164, 4→94, 5→1, 6→661, 7→50, 8→52, 10→15, 12→4.

By library category, mapping is complete except grapple_front (969/971)
and strike_stand (269/271) — the 4 unmapped moves live there (see below).

## How the mapping was derived (evidence chain)

1. **Library → 2008 move id.** The library's `koc2_*` entries were built
   by the moveset-fill pipeline from the KoC2 rosterdb 2008 move list
   (`koc2-rosterdb.json`, 3,022 entries) via `mars_naming()` in
   `fill_movesets.py`. I replicated that naming exactly (exclusion of
   89 placeholders — 81× "Do Nothing", 8× "Get Up" — cross-game
   "KoC2 " prefix, numbered-originals-first, unnumbered in id order,
   slug-collision pass). **Verification: the replication reproduces all
   2,933 library ids AND display names exactly.** So every library move
   is pinned to its true 2008 id — no name-guessing.
2. **2008 id → 2011 index: +591.** Verified: 2008[2900] "German Suplex
   Hold" == 2011[3491]; parsing game file 2011 (found intact in
   `v11_mvs/kc2fire000/`) gives JP names matching the 2008 list
   2,597/3,022, the 425 mismatches being string variants — exactly the
   counts the MVS lane recorded.
3. **2011 index → motions: MoveBase file 2006** (also intact in
   `v11_mvs/kc2fire000/`). The forward map (table1/table3) equals the
   inverted `motion_to_moves.json` with **zero mismatches** over all
   4,155 moves with motions. All 10 proof-set phase structures in
   `koc2-clips/manifest.json` also match MoveBase exactly.
4. **Slots → P1/P2 + phases** (rules below).

Note: the task brief said the converter's `kc2firemvs` dir is deleted —
true, but `v11_mvs/` is the surviving MVS copy (verified: `file07641.bin`
+ `file00021.bin` exist; all 16,660 files 0–16659 present). The
`kc2fire000` subdir inside `v11_mvs/` also holds real copies of game
files 2006/2007/2008/2010/2011 (the `kc2-extracted` copies are dead
symlinks to the deleted extract).

## Slot rules (proven, not assumed)

- **Even slot count:** adjacent pairs (0,1), (2,3), … = (P1, P2) per
  phase. The German phase clips prove the interleaving — the brief's
  guess (7641–7643 P1, 7644–7646 P2) is **wrong**: 7641=P1-ph1,
  7642=P2-ph1, 7643=P1-hold, 7644=P2-hold, 7645=P1-release,
  7646=P2-release (from each phase clip's `_koc2.mvs_file`).
- **Odd slot count >1:** slot 0 is a P1-only lead phase (setup/run —
  Mountain Bomb 1026: shared run 3787, then pair 3848/3849); the rest
  pair up (1,2), (3,4), …. Frame-equality test over all odd moves:
  solo-first wins 79, solo-last wins 6 (ties 135); 160/220 odd moves
  share slot 0 across moves (generic lead-in). Cleanest proof is move
  980 (5 slots): pairs (920,922)=173f/173f and (921,923)=232f/232f
  under solo-first.
- **Count 1:** P1-only solo move (`p2_mvs: null`).
- **Phases:** 6-slot → `['phase1','hold','release']` (WORKLOG: throw /
  static hold / release-recovery). Proof moves keep manifest labels
  where they differ (frog splash climb/dive/hold/recovery, mountain
  bomb phase0_run/throw). Other counts get generic labels
  (`setup`+`phaseN` for odd, `phaseN` for even) — labels only; the
  conversion lane chains by list order. Caveat: the WORKLOG's "hold
  ALWAYS 55f" holds for only 378/776 six-slot moves — hold length
  varies, the 3-phase structure does not.
- 2-slot moves get `phases: null` (single phase pair, no chaining).

## German Suplex verification (required check)

`koc2_german_suplex_hold` → 2008 id 2900, 2011 idx 3491,
P1=[7641,7643,7645], P2=[7642,7644,7646],
phases=[phase1,hold,release]. Matches the v12 chained clip
(`german_suplex__full__P1.json`: `_chained_from` = phase1 /
phase2_hold / phase3_release, 161 keys) and the phase clips'
`_koc2.mvs_file` values. All other proof moves also verified:
STF 1451 [4309–4314], Tiger Driver 3098 [6991–6996], Camel Clutch
1490 [4643–4648], Frog Splash 1793 [5317–5324] (as
`koc2_koc2_frog_splash`), Mountain Bomb 1026 [3787,3848,3849],
Powerbomb 3131 [7125–7130] (as `koc2_koc2_powerbomb_4`),
Emerald Flowsion 2885 [6325–6330] (as `koc2_emerald_flowsion_pin`),
Powerbomb Pin 3124 [7101,7102], Bodyslam 2592 [5891,5892].

## Unmapped moves (4) — why

All four have **motion_count = 0 in MoveBase** (table1 count field is a
genuine 0): the game defines no motions for them. No MVS file is
missing — there is simply nothing to map to. No pairing was invented.

| library id | name | 2008 / 2011 | why |
|---|---|---|---|
| `koc2_irish_whip` | Irish Whip | 2671 / 3262 | count 0; the only Irish Whip entry — no sibling to borrow from. The whip is evidently engine-driven (generic whip/run), not a per-move motion set. |
| `koc2_diagonal_kabuki_irish_whip` | Diagonal Kabuki Irish Whip | 2672 / 3263 | count 0, same as above |
| `koc2_break_elbow_butt_7` | Break & Elbow Butt 7 | 2435 / 3026 | count 0; empty variant slot — its 11 siblings all have real 2-motion pairs |
| `koc2_break_toe_kick_7` | Break & Toe Kick 7 | 2436 / 3027 | count 0; empty variant slot — its 12 siblings all have real 2-motion pairs |

(For context: 41 named-range moves have count 0; the other 37 are all
"Do Nothing", excluded from the library. No library move is unmapped
for any other reason — no ambiguity, no missing file.)

## Placeholder moves (28 + 5 partial)

The MVS lane documented the generic grapple sequences
(215/216, 217/218 + 2294/2295/2298/2299, 2832/2833/2836/2837) as
placeholder motions with no flip ("DO NOT SHIP"). Per-phase analysis
of all 33 library moves touching them:

- **28 flagged `placeholder: true`** — phase 1 is the generic tie-up
  (215/216 = 9f, or 217/218 = 18f). Only **2 are fully generic**
  (every phase generic): `koc2_koc2_powerbomb` (1199) and
  `koc2_german` (1214) — previews would show only a generic grapple.
  The other 26 continue with the entry's own low-flip phases (P2
  excursion mostly 1–41° vs 190–232° for real throws). The fully-real
  versions are later entries (e.g. German Suplex Hold,
  KoC2 Powerbomb 4). Each entry maps to its OWN motions — nothing was
  redirected. Full list: arm_wring, body_slam, cobra, double_arm,
  front, full_nelson, german, half_nelson, head_grab,
  koc2_backdrop, koc2_brainbuster, koc2_ddt, koc2_exploder,
  koc2_powerbomb, koc2_side_backdrop, koc2_side_suplex,
  koc2_uranage, leg_grab, northern_lights, northern_lights_2,
  powerbomb_dynamic, powerbomb_norton, powerbomb_ogami_pose,
  shoulder, throat, tie_up, tiger, tiger_85 (all `koc2_` prefixed).
- **5 partial** (`generic_phases` set, no `placeholder` flag) — the
  throw phase is REAL (P2 excursion 98–121°) but the final phase
  reuses the generic recovery (2298/2299 or 2836/2837):
  `koc2_german_2`, `koc2_koc2_powerbomb_2`,
  `koc2_powerbomb_dynamic_2`, `koc2_powerbomb_norton_2`,
  `koc2_powerbomb_ogami_pose_2`.
- Every flagged entry carries a `note` + `generic_phases` (phase labels
  whose motions are all generic) in `koc2-map.json`.

## MVS files not referenced by any library move

Correction to the brief: `v11_mvs/` holds **16,660** `.bin` files
(0–16659, complete), not 16,661 — the 16,661st listing entry is the
`kc2fire000` subdirectory. Of the 8,330 unique motions, **1,698** are
not referenced by any library move:

| category | files | what they are |
|---|---|---|
| ExtraMotion mirror (8330–16659) | 8,330 | Byte-identical duplicates of 0–8329 (scan stats identical for all 8,330 pairs; byte-compared on samples 0, 21, 7641, 8329). Not independently referenced — the converter should use the 0–8329 copy. |
| Extra-range moves only (2011 idx 3613–4208) | 1,031 | Used by 495 moves beyond the 2008 rosterdb list — 311 real-named JP moves (Toe Kick, Shoulder Tackle, Bodyslam, Brainbuster, Small Package Hold, Tombstone Piledriver, …) + 184 `－`-named. Mostly 2-slot (301) / 4-slot (101) / 6-slot (73) / 8-slot (19). Concentrated in MoveBase group 86 (337 moves). These are real moves the library never pooled (the fill only used the 2008 list). |
| Group-0 system only (2011 idx 0–590) | 486 | Used by 460 system moves: 422 `－`-named (unnamed engine/system entries — stances, locomotion, bumps, get-ups; 369× 1-slot, 85× 2-slot) + 38 real-named ring-movement transitions (apron↔ring, ring↔outside, top-rope climbs, ramp walks, rolls, evasions — all 1-slot). |
| Named-range, non-library only | 58 | Used ONLY by the excluded "Do Nothing"/"Get Up" moves (44 moves, paired get-up/recovery motions, e.g. 2500/2501, 3130/3131 shared between a Do Nothing and its Get Up twin). |
| Mixed users | 15 | Shared between group-0 / extra-range / named moves. |
| Orphans (no MoveBase move at all) | 108 | Referenced by nothing in MoveBase. Frames 14–277; 20 have pelvis (j1) excursion >120° — flip-like, possibly unused alternate throws. MotionBase fields show no clean type signal (f6 values spread: 131×42, 387×31, 5×14, …). List: 68, 69, 76, 77, 80, 81, 105, 106, 401, 423, 778–781, 783, 1479, 1480, 1505–1508, 1564–1567, 1656–1661, 1664–1667, 2386, 2387, 2512–2521, 2662, 2663, 2718, 2719, 2758–2763, 2804–2809, 2918, 2919, 3034–3037, 3160, 3161, 3348, 3953–3956, 5296, 5298, 5443, 5444, 5449, 5450, 5459, 5460, 5465, 5466, 5471–5474, 5479, 5480, 5485, 5486, 5719–5722, 6207–6212, 6291–6294. |

## Name index

`koc2-name-index.json`: 3,594 keys. Normalization = lowercase, strip
punctuation, collapse spaces. Each move contributes its full normalized
name AND its base name (trailing variant number stripped); `KoC2 `-
prefixed names are indexed both with and without the prefix
(`achilles hold` → all six `koc2_koc2_achilles_hold*` ids). The three
`－` (fullwidth hyphen) moves index under `－` / `－ 2` / `－ 3`
(normalization would erase them). `german suplex` has no key — the
library has no bare "German Suplex"; the entries are `german`,
`german 2`, `german suplex hold`, etc.

## Caveats for the conversion lane

1. **Odd-count P1/P2 split is inferred, not proven per move.** The
   solo-first rule rests on Mountain Bomb (proven), the frame-equality
   aggregate (79–6), and the shared-lead-in pattern — strong, but a
   handful of odd moves (e.g. Spear 697, frames 121/117/96) don't
   confirm cleanly by frame equality. If a chained odd move looks
   wrong in render, check the pairing first.
2. **Phase labels for non-6-slot chained moves are generic**
   (`phase1..N`, `setup`/`action`) except the 10 proof moves. Chain by
   list order, not by label.
3. **28 placeholder + 5 partial moves** (above) will not preview as
   their names suggest. The 2 fully-generic ones (1199, 1214) should
   probably not ship as previews at all; the conversion lane may want
   to substitute the real later entries (German Suplex Hold,
   KoC2 Powerbomb 4) — that call is the parent's, not this map's.
4. **4 unmapped moves** have no MVS source at all (see table). Per the
   preview-clips rule, they get NO faked clip.
5. **The 8330+ mirror is byte-identical** — convert from 0–8329 only.
6. **1-slot "solo" moves include strikes and taunts** — the receiver
   reaction (if the preview wants one) is a separate generic motion,
   not part of this map.
7. `koc2-map.json` entries carry `move2008` / `move2011` /
   `motion_count` alongside the required fields, for traceability.
