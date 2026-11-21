# assets/moves/ik/wmxix — WrestleMania XIX IK data (K3): ALL GAP

There are **no per-move files** in this directory, and that is the honest
result: **0 of 1,900 WMXIX gameplay clips is identified to a move**, so no
per-move IK / positioning / reaction file can exist. See `manifest.json`
for the full gap record.

## Why (two independent blockers)

1. **No clip→move identification.** `move.mpc` has no name strings. The
   `wprm` tables are keyed by 4-character motion IDs (`0101`, `B210`, …),
   not move names. The 99 specials names live in `menu.mpq` per-wrestler
   profile blocks with **no motion-ID link**. The wrestler→motion assignment
   table + 99 specials identification is the **W7 lane's Dolphin/GDB job**
   (in progress). K3 does not duplicate it. Unidentifiable clips stay
   unassigned — no guessed move names, ever.
2. **YANM track→joint anatomy mostly unresolved.** Even clip-level IK is
   blocked: the 29-track YANM anatomy is UNRESOLVED for most tracks
   (sibling map: 45 LOW / 24 no-confidence / 6 LOW-MED / 6 HIGH (LEG) /
   6 MED-HIGH (ARM) of 87 tracks over 3 ringmotion clips). Only the arm/leg
   chains are confident. A full-skeleton IK pass needs the torso/spine/head
   tracks resolved first.

## Duration calibration — SOLVED (brief caveat superseded)

The K3 brief said durations were uncalibrated (median ~94 s wrong) and to
use raw ticks as relative timing only. **W7 solved this while M4 ran:**
ticks advance at 60 Hz, so `duration_seconds = duration_ticks / 60`,
verified against win-clip ground truth (10/10 plausible, 6.2–15.4 s) and
cross-checked by M4 (1,898/1,898). Never use W6 `est_seconds`. Full story
in `manifest.json` and `lanes/moves-m4/M4_WMXIX.md`.

## What exists elsewhere (not duplicated here)

- **Clip registry (M4):** branch `muse/m4-wmxix-moves` (PR #126),
  `assets/moves/wmxix/clips.json` — 1,905 entries, all unassigned, with
  `duration_ticks`, `in_wprm`, and the W7 seam documented.
- **Clip data:** western-heart branch `w6/wmxix-clips-arenas-hhh`,
  `teardown/wmxix/animations/mpc/<id>.json` (PR #1774).
- **Ringmotion index (sibling):** `assets/moves/wmxix-clip-index.json` on
  `muse/web-upgrade` — 170 named entrance/taunt/win clips. Not gameplay
  moves; out of scope here.

## The future pass (after W7)

When W7 lands identifications and the YANM anatomy is resolved, re-run the
K3 analysis for identified moves into this directory. WMXIX is the source
most likely to yield FULL coverage: its two-man moves have P1/P2 clip pairs
in the `move.mpc` data, so attacker AND receiver motion exists — unlike
Tekken's single-fighter clips.

## Naming (pre-computed for the future pass)

Mars's rule (2026-11-19): pulled moves keep their original names; same name
in multiple games gets the game in parentheses. The 99 specials' 83 unique
names were checked against M1 VPW2, M2 2K, and the Tekken registry:
**29 collide** and must take "(WMXIX)" when identified (e.g. "Ankle Lock
(WMXIX)", "Spear (WMXIX)"); 54 stay bare; none collide with Tekken. Full
table in `manifest.json` (`naming`). The older note in
`wmxix-specials-99.json` about Bannon-canon renames predates the rule and is
superseded by it.
