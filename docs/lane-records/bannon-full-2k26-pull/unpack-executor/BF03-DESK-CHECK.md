# bf03 desk check — lane (k), 2026-11-22 ~10:45 EST

Source catalog: `~/workspace/bannon-full-2k26-pull/models/bakedfile03-catalog.json.gz`
(7,800 entries; the FitGirl bf03, 2,044,979,990 B). Compared against:
lane (b) models INVENTORY.md, lane (h) animit clip-map
(`mapping/out/animit-clip-map.json`, 11,372 rows), lane (e2) arena-files
BLOCKED.md + landing-1.json, texture-pull record (models/tex/).

## Catalog totals

| Ext | Count | Notes |
|---|---|---|
| .jsfb | 5,468 | data/UI: Features 1,512, UI 1,416, Arena 973, Cutscene 828, Orion 214, Environment 163, ... |
| .tex | 969 | Logo 412, UI 209, Characters 113, Audience 71, Props 59, Movies 59, Belts 25, Arena 16 |
| .jmtl | 294 | Characters 293 + MaterialLibrary 1 |
| .clips | 290 | Animation: 219 MotionArea + 71 animbanks |
| .mcd | 227 | Characters 96, Belts 87, Props 41, Arena 3 |
| .cacd | 84 | Belts (all) |
| .adefs | 81 | Animation 80 + AnimSystem 1 |
| .mfc | 80 | Movies (all) |
| .ycl | 63 | Characters 46, Props 16, Arena 1 |
| .mtls | 53 | Props 33, Characters 10, Arena 7, Belts 3 |
| .mskinfo | 48 | Logo 29, Belts 19 |
| .hkt | 47 | Props 43, Arena 4 |
| .ysh | 45 | YukesShaders (all) |
| .adb2 | 15 | Audio |
| .slug | 13 | UI |
| .sdb | 12 | Sdb |
| .db | 6 | Network |
| .pkfx/.json/.iff | 1 each | |
| TOTAL | 7,800 | 7,781 name-resolved, 19 external-reference (data lives in another CAK) |

## What lanes already pulled from bf03 (VERIFIED against the VM subsets dir)

All counts below verified 2026-11-22 ~12:05 EST against
`/data/2k/extracted/2k26-subsets/bakedfile03/` (3,521 files): EVERY
on-disk file size-matches the catalog expandedSize (3,521/3,521, 0
wrong, 0 zero-byte). The SOURCING doc's "3,379 files / 908 MB" is
stale — more pulls landed since.

- **.mcd 120/227 on disk** — Characters 96/96 + Arena 3/3 (pulled,
  converted to GLBs in repo, lane b; all 57 stock slugs wired, PR #320)
  + Props 21/41 (staged on VM, weapons lane).
- **.clips 62/290 on disk** — exactly the 62 files in the clip-map;
  92 clips landed in repo; 5,272 clips decoded in hand; 5,258
  convertible now (lane h). 12 files hold landed clips (11 MotionArea
  + CaeAdvanced/1008407.clips).
- **.jsfb 2,670/5,468 on disk** — Features 1,512/1,512 (ALL: MyCAREER
  901, Orion 396, Universe 166, Showcase 34, PerformanceCenter 13),
  Arena 973/973 (ALL), Environment 163/163 (ALL), Props 15, Roster 4,
  Gameplay 1, Characters 1, Animation 1. (The first draft of this check
  undercounted this badly — the Features/Arena/Environment pulls were
  already complete.)
- **Textures: .dds 173 + .jmtl 292 on disk** — Characters .tex 113/113
  (ALL), Props 45, Arena 15; .jmtl 292/294. (Texture pull 2026-11-22
  ~07:35-08:35 EST took 99 .dds + 247 .jmtl; other lanes pulled more
  since.)
- **.adefs 80/81 on disk** — consumed for CaeAdvanced naming (1,040/1,040
  joined, lane h).
- **.sdb 12/12 on disk** — all languages + Orion variants.
- **.ycl 42/63, .mtls 38/53, .hkt 32/47 on disk.**

## What REMAINS in bf03 (never pulled)

- **.clips: 228/290 files never parsed/decoded** (~190 MotionArea files +
  ~38 animbanks: announce_table, chain_wrestling, commentary, crowd,
  general_purpose/* incl. reversals/referee/pin/weapons/strikes/carry/climb/
  dive/drag/facial/grabs/nav/scripted/springboard/whip, linear_combat,
  prematch, ring_announcer, rebound, trading_blows, general_purpose_acts x6,
  ingame_parts, giant_overrides). 3,310 clips blocked on "bank not
  extracted (VM pull needed)". NOT Tier-4/DODI-gated — all in bf01/bf03;
  needs a bf03 re-extract + pull (VM pull, disk-gated only).
- **.mcd: 107 unpulled** — Belts 87 (29 belts x Cutscene/Default/Ladder)
  + Props 20. Belts have NO owner yet; Props go to the weapons lane.
- **.jsfb: 2,798 unpulled** — UI 1,416 (Projects 1,335 incl. 220
  superstar nameplates), Cutscene 828 (CaeAdvanced 568, CutsceneAssembly
  239), Orion 214, Pedestrians 78, LightShow 50, Particle 45, Audience
  26, + small sets (Audio, CAS, CAA, GMMode, AI, Camera, ...).
- **.tex: 796 unpulled** — Logo 412, UI 209, Audience 71, Movies 59,
  Belts 25, Props 14, Arena 1, + MaterialLibrary/CAV/Particle.
- **.jmtl: 2 unpulled** (294 - 292). **.adefs: 1** (AnimSystem).
- **.ycl 21, .mtls 15, .hkt 15 remaining.**
- **Everything else essentially untouched**: .cacd 84 (belts), .mfc 80
  (movies), .mskinfo 48, .ysh 45, .adb2 15, .slug 13, .db 6,
  .pkfx/.json/.iff 1 each.
- **19 external-reference entries** (nameplate_10976_WES_LEE, Penta/Giulia
  mask textures, Wes Lee/Becky Lynch movie files, Chase4615, 4x .ycl,
  hair_ALPHA.jmtl, belt_mask.tex, Fleet roof texture) — their payloads
  live in other CAKs; bf03 holds references only.

## Bottom line

bf03 is ~45% pulled by file count (3,521/7,800 on disk, all
size-verified). The big remaining pulls are the 228 .clips files (the
AnimIT bank — lane (c)'s next input once extracted), the 87 belt .mcds,
2,798 .jsfb data files (UI + Cutscene + Orion), and ~796 textures.
All of it is recoverable from a bf03 re-extract (2.04 GB, fits now) —
no Tier-4/DODI gate. A bf03 re-extract + full pull is a natural
follow-up job for this lane once the VM is reachable (bf03 was
extracted + deleted twice already: animit lane, weapons lane).
