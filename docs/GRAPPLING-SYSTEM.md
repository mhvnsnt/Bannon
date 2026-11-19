# Grappling System — design notes from Def Jam: Fight for NY

Adapted 2026-11-19 from the Def Jam teardown (`assets/moves/def-jam/
ANIMATION-FINDINGS.md`, §6) for Bannon. Def Jam: Fight for NY runs on AKI
engine lineage — the same family as WWF No Mercy — with five fighting
styles over one grappling core. These are design notes, not a build plan:
what to build is Mars's call (D7).

## The seven ideas, in Bannon terms

### 1. One grappling state machine, N style skins

FFNY proves 5 styles × 1 core works: strikes are style-specific, but
grappling is one shared system (grab → struggle → throw/hold). The style
only changes which animation set and which moves fire. Bannon already has
the pieces: 10 fighting styles in the move library, 71 style ids in the
roster generator, one physics engine (`resolveGrapPos` routes every
grapple through `GRAPPLE_POSITIONS` into Bannon's physics). The work is
making the grab/struggle/throw flow one state machine with per-style move
tables on top, instead of per-style special cases.

### 2. Two-gate finishers

FFNY gates its finishers twice: a resource (full momentum meter →
BLAZIN' mode) AND a victim state (health in the red "danger" zone — only
then do KO attacks work). That two-gate design is why FFNY fights have
drama instead of one-touch kills. Bannon's equivalent: the Finisher meter
(3 stocks, Super Finisher spends all 3) is gate one; a victim-state gate
(stunned / low-health / danger zone) would be gate two. The meters exist
in the moveset system today; the victim-state gate does not.

### 3. Finishers as a separate bank

FFNY's Blazin' moves have dedicated animation data — `BLAZIN.VIV` is a
separate bank from `WRES_ALL.VIV`. Finishers are not scaled-up normals;
they are authored as their own set. Bannon's equivalent: finisher and
Super Finisher animations should be their own clip set, not re-skinned
regular grapples. The FBX two-performer clips (`WRESTLING_*`, with
`__RECV` victim halves) are the natural seed for that bank.

### 4. Tag indirection

FFNY addresses animations by tag (`A100_EC`-style in `ANIMTAGS.DAT`),
not by filename: gameplay code says "play GRAPPLE_FRONT_STRONG" and the
tag table resolves it to data. Designers retarget without touching code.
Bannon's equivalent exists in part — `move_clip_map.json` maps move names
to clips, and the engine's `PAIRS` table maps attacker clips to victim
clips — but there is no single tag table a designer can edit to re-point
a move at a different clip without a code change.

### 5. Combos as data

FFNY's `COMBS.XML` chains moves as data: `<comb entry>` lists skill-ID
sequences with score/meter bonuses. Combos are ordered skill-ID lists
with meter rewards, not hardcoded. Bannon already has this shape: 30
combos per wrestler (light/heavy chains + ender) stored in the moveset.
The Def Jam pattern to steal is the meter-reward side — combos that pay
meter bonuses for completing a chain, defined in data.

### 6. Environmental grapples

Crowd holds, car hoods, walls as weapons — FFNY's signature. Bannon's
arenas (Backyard, Fire, Cold, Void, God Within stage) should have
grapple-interactable geometry: corners, aprons, and (for the Backyard /
brawl arenas) walls and props a grapple can use. The Urban Reign stage
data (`assets/moves/urban-reign/stages/`) is the reference for brawl
arenas; the XIX arena textures are the reference for ring arenas.

### 7. Analog-pressure grapples

FFNY's weak/strong grapples are tap-vs-hold on one button — no complex
inputs; the depth is in the struggle, not the input. Bannon's inputs
should stay simple the same way: one grapple input, pressure/timing
decides weak vs strong, and the struggle system carries the depth.

## The WAZA vocabulary

The 676 WAZA tokens (`assets/moves/def-jam/motion/waza_names.txt`, indexed
in `assets/moves/def-jam-waza-index.json`) are FFNY's grappling move-table
seed: POWERBOMB, POWERPLEX, PILEDRIVER, SIDESLAM, ARMBAR, CHOKE, CHOKEOUT,
HEADBUTT, DROPKICK, plus style moves. Two tokens already match Bannon
library moves exactly (POWERBOMB, PILEDRIVER); 80 have a relation. The
tokens are staged as data only — real names span multiple tokens and no
boundaries are recorded, so nothing here becomes a library entry without
a human naming it. Per the brief, the WAZA names stay as data; adding
missing grapples from them is a rename-lane job, not this lane's.

## Open work

- The `.orl` bone tracks are undecoded (bone map + time base open) —
  no Def Jam clip conversion until the map exists.
- D7 (Mars's call): build the data-driven combo system now, or backlog it.
