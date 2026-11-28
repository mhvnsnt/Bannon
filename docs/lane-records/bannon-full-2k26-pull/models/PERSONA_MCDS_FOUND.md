# PERSONA .mcds FOUND — for lane (i) personas

Lane (b) MODELS survey, 2026-11-22 ~15:00 UTC. Scope note from the
coordinator: the 40 persona groups / 102 charIds (stock audit PR #234,
Appendix B) are lane (i)'s scope. This file records every persona-group
.mcd found in lane (b)'s survey of bf01 + bf03.

## Bottom line

**No unconverted persona .mcds exist in bf01/bf03.** The only
persona-charId .mcds in these two CAKs are CM Punk (312) and Booker T
Announcer (1455) — 11 files, ALL already converted, wired (PR #320) and
textured by lane (b) as base stock (312 is the base CM Punk slot; 1455 is
the announcer role). The other 100 persona charIds have NO .mcd in
bf01/bf03 (verified against both CAK catalogs). Lane (i) will find its
material in the Tier 4 CAKs (bf51/52/56/57/60/61/80/90/100) and DLC
CAKs — same blocker as lane (b)'s Tier 4 (see BLOCKED.md).

## Persona .mcds in bf01/bf03 (11 files, all handled by lane b)

### CM Punk — charId 312 (persona group "cm punk", 10 charIds)

All 9 .mcd paths below exist in BOTH bf01 and bf03 (same paths; the
bf03 copies are the ones converted). Converted to 13 GLBs in the repo
(`assets/models/2k26/cm_punk/`: 8 attires + 5 `__bakedfile01` twins):

- `Characters/312_CM_Punk/312_Default_Attire/312_Attire.mcd`
- `Characters/312_CM_Punk/312_Mutiny_Faction/312_Attire.mcd`
- `Characters/312_CM_Punk/AJ_Lee_Husband/Attire.mcd`
- `Characters/312_CM_Punk/Bad_Blood_2024/Attire.mcd`
- `Characters/312_CM_Punk/BaseModel/baseModel.mcd`
- `Characters/312_CM_Punk/Raw_2026/Attire.mcd`
- `Characters/312_CM_Punk/Raw_Netflix_2025/Attire.mcd`
- `Characters/312_CM_Punk/WM41_2025/Attire.mcd`
- `Characters/312_CM_Punk/WarGames_2025/Attire.mcd`

On disk: `~/workspace/bannon-2k26-models/mcd-pull/all/bakedfile{01,03}/Characters/312_CM_Punk/`
(+ VM `/data/2k/extracted/2k26-subsets/`).

The OTHER 9 charIds in Punk's persona group (1371, 1405, 1406, 1407,
1408, 1409, 1424, 1459, 1481 — Cm Punk 08, Cm Punk 13, etc.) have NO
.mcd in bf01/bf03. Lane (i) scope, location TBD (Tier 4 / DLC CAKs).

### Booker T Announcer — charId 1455 (persona group "booker t", 2 charIds)

- `Characters/1455_Booker_T_Announcer/Announcer_Attire/Attire.mcd`
- `Characters/1455_Booker_T_Announcer/BaseModel/baseModel.mcd`

Converted to `assets/models/2k26/booker_t_announcer/announcer_attire.glb`,
wired in PR #320. The wrestler Booker T (charId 108) has NO .mcd in
bf01/bf03 — lane (i) scope, location TBD.

## What is NOT persona (for the avoidance of doubt)

- The 16 unconverted character .mcds in bf01+bf03 are ALL BaseModel
  files for female referees — NOT persona charIds:
  - 14 female-ref BaseModels: `260_Referee_F_{00,20,30,40,50,60,70,80,90}`
    + `261_Referee_F_2_{00,10,20,30,40}` (staged in `models/tex/` +
    VM subsets; follow-up scope for the coordinator — these are the
    base bodies the 3 female named refs' attire-only GLBs need).
  - `649_Referee_Victoria_DEricco/BaseModel/baseModel.mcd` +
    `665_Referee_Aja_Smith/BaseModel/baseModel.mcd` (their GLBs use
    the shared female-ref base instead; see INVENTORY.md).
- The `_2019`-suffixed slugs (Alexa 620, Nia 629, Liv 734, Bianca 753,
  Rhea 816, Jey 333) are era labels on the BASE charIds, not persona
  groups — none of these charIds appear in the PR #234 persona list.
- The referee variants (255/259/260/261 series, ECW OldSchool,
  ScratchLogo, BlockLogo) are generic-ref outfit variants, not personas.

## Method

Cross-referenced the 102 persona charIds (PR #234, Appendix B) against
every `Characters/*.mcd` entry in `bakedfile01-catalog.json.gz`
(109 character .mcds) + `bakedfile03-catalog.json.gz` (96 character
.mcds) = 116 unique paths. Hits: 11 (312 x9, 1455 x2). Full analysis
saved in `mcd-coverage-analysis.json`.
