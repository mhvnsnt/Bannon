Retro AJ Styles — the hunt list's true default, finally landed. Mars's order
2026-11-21 ~19:38 (DLC/persona lane): retro AJ Styles + retro Jeff Hardy
(~2000) + every other persona. Jeff is PR #262; this is AJ.

**Source:** Chep's AJ STYLES '02-'23 (2K23, PWM id 11012, free public file).
4 TNA-era attires converted with the FIXED converter only (PR #264: ZYX +
pal guard + top-4 parent-redistribution + BONE-variant detection), 199 joints
each. Gates 4/4 PASS on both harnesses (A0/A1/A7/A2/A3/A4 + A5/A6);
front + posed renders look-checked PASS against the modder's in-game
reference JPGs.

**Wiring:** June '02 is the NEW DEFAULT for The Phenom (AJ_STYLES) — the
placeholder Sept 2025 look drops to the legacy later attire (kept, never
deleted). Nov '02 / Unbreakable '05 / Bound For Glory '05 as alts.
target_height 1.988 → 1.960 (measured from the June '02 GLB).

**Two judgment calls, both documented in docs/models/retro-aj-styles.md:**
1. The Chep .mdl names six meshes Object3–Object9; mapped to textures by
   bbox region + reference JPGs (elbow pads, wristbands, necklace, boots +
   shin guards sharing the shoes atlas, hood → jacket, tops → body).
2. June '02's elbow-pad + necklace meshes were REMOVED from the GLB — the
   game hides them for that attire (modder's screenshot shows bare arms, no
   necklace). Recorded in the conversion index; the gate honors it.

**Diff verified:** 0 dropped library URLs, 4 new AJ URLs, CHAR_TARGET_HEIGHT
change is AJ_STYLES only. Engine files regenerated with the repo's
gen_model_wiring.py (local run adaptation for the bonemap J_Chest drift —
flagged separately, not in this PR).

**Not in this PR:** the S6 "AJ Styles Retro" persona is post-v1.06 (not in
any file in hand); the Chep download truncated at Lockdown '08, so the
2007–2023 attires aren't in hand — 16 more 2002–2006 attires are, and can
follow as later attires.
