# Gap Audit — synthesis notes (coordinator's own reading, 2026-11-21 ~17:15)

Mars's order 2026-11-21 ~17:05: find everything else missing that needs
pulling in + wiring up from the official/commercial game files.
Research lane: report first, no PR unless something small can be wired
directly.

## Lanes (spawned ~17:10, results pending)
- 2K26 data gaps (d5a6651b) -> 2k26-gaps.md
- Engine + merge state / re-measure (2a8d8c90) -> engine-state.md
- Other games (e2e81506) -> other-games-gaps.md
Final deliverable: GAP_AUDIT.md (prioritized master list) + top 10.

## Baseline (Nov 20 audit, PR #195) — now STALE, re-measure pending
- ~8% wired overall (mean of 45 per-game content-surface scores).
- Strict floor: 522 source-game files literally loaded by the engine
  out of ~195,000 in hand (~0.3%).
- Biggest finding then: the MERGE gap (~40 open PRs held the work).
- Since then (Nov 21): merge coordinator merged ~25 PRs, resumed at
  #222 after Mars's go-ahead; waves 3a-3h; decrypted-first program
  (#224/#226/#227/#231/#255/#257); arena program (#225 merged, #260,
  #266); GTA conversions; creator v9/v9.1. Engine lane re-measures.

## 2K26 coverage ladder (Nov 20, COVERAGE.md — v1.06)
- Mapped: 52,119 files / 60.71 GB expanded = 38.5% of bytes (upper bound)
- Extracted: 7,100 files / 2.90 GB = <=1.8%
- Decoded + verified: ~0.36 GB = <=0.2%
- Merged into muse/web-upgrade: 0% (then; re-measure now)
- Denominator floor >=157.53 GB expanded; realistic ~320-415 GB.
- 7 CAKs unknown (bf51/56/57/60/61/80/100 = 95.94 GB stored, 87.6% of
  CAK bytes). bf51 GENUINELY CORRUPT in the FitGirl repack as authored
  (md5 matches fitgirl-bins.md5) — recovery = DODI repack (needs the
  +200GB expansion) or Steam (needs Mars's ruling). bf52/60/61/80
  unreachable behind bf51. bf56/57/90 test CLEAN, extraction queued
  post-expansion (one unfiltered "x", ~2h). bf100 aborted on disk,
  re-queued post-expansion. fg-03 (90 sound .pck, 27.36 GB) + fg-04
  (exe + DenuvOwO + coldclient) enumerated + verified, extraction a
  separate decision. bf02 + bf50 staged KEEP (CAS_Screens.jsfb = SDB
  name-pass unblocker; CharMoveSetDataTable + MoveSetPatch = movesets;
  bf50 = sound manifest). bf01 catalogued then deleted (13
  create-a-moveset layout files CONFIRMED; its 1,237 .mcds are
  arena/props/belts, 0 stock hits).
- 15th Steam CAK exists (post-v1.06 patch, ~12 GB, contents unknown).

## 2K26 per-area gaps (catalog-area-summary.json, 5 catalogs, 51,899 files)
- audio_commentary 187 files / 24.9 GB — 0 samples extracted (0%)
- characters_models 5,194 / 7.8 GB — 119 GLBs decoded, ~8% of known .mcd
- audience_crowd 828 / 3.6 GB — C_00 only + shirt textures; 13 bodies,
  ALL _nrm (131 paths), ALL head textures (167 paths), crowd.clips +
  CrowdAI missing (sparse-CAK holes)
- ui_general 4,100 / 3.2 GB — paths inventoried, 0 art pulled
- props 4,119 / 3.1 GB — barely touched (WEAPONS live here)
- animation 697 / 3.0 GB — 147 parsed, 0 playable 2K26 clips in Bannon
- championship_belts 8,508 / 2.3 GB — 99 belts inventoried as registries,
  belt models not pulled
- orion_island 973 / 784 MB — 408 Orion files decoded, dialogue joined
  (2,729/3,021 rows)
- myfaction 613 / 766 MB — untouched
- mygm 447 / 542 MB — 30 tables inventoried
- myrise_career 2,717 / 334 MB — untouched (story mode)
- arena_stadium 3,198 / 187 MB — 0 game arena data decoded (37 community
  .arenaprofile only)
- lightshow_pyro 2,365 / 177 MB — untouched (pyro)
- entrance_cae 9,149 / 100 MB — 80 entrance motions inventoried; some
  entrance media (.bk2/.wem) landed
- showcase 232 / 86.5 MB — untouched (Showcase mode)
- movies_titantron 482 / 78.8 MB — 0 .bk2 pulled
- movesets_moves 43 / 39 MB — CAMMoveData 14,999 records 100%
- creation_cas 192 / 36 MB — 54 categories, 14,440 parts (14,404 named)
- logos 1,049 / 23 MB — untouched (creation logos)
- match_types_rules 70 / 20 MB — 33 match types inventoried
- ai_systems 74 / 16 MB — untouched (wrestler AI + CrowdAI)
- cutscene_story 3,919 / 2.9 MB — untouched
- gameplay_tables 30 / 2.5 MB — gameplay params, untouched
- state_machine 52 / 0.4 MB — untouched (match-flow logic)
- creation_caa 36 / 6.4 MB — arena creator data
- environment 701 / 0.8 MB — untouched

## 2K26 stock (PR #234 audit)
- 936 charIds (535 named, 401 unnamed), ~474 distinct persons, 40
  persona groups / 102 charIds, 673 with movesets, 921 with profiles,
  225 with titantrons.
- Model .mcd IN HAND: 40 slots (10 current wrestlers + 24 refs + 6
  staff). In a catalogued CAK: 1 (a referee). NOT located anywhere:
  894 slots. ALL 43 stock .mcds Bannon needs are NOT in any catalog
  held (incl. all 4 Foley personas, Angle 105, Austin 101, RVD 116,
  Rock 100/344/1157/1413/1497, Taker 103/210/962/1412, Kane 107/348/951,
  Fenix 1453, Abyss 1347, New Jack 1349, Khali 419, Muta 1117).
- Rhino NOT in stock (mod hunt). A-Train NOT in stock (mods only).
- 401 unnamed charIds await the SDB name pass (PR #227 decoded all 12
  .sdb, 714,104 strings; name pass PR #255 done for parts + dialogue).
- SDB name pass (PR #255): f13 cracked (FNV-1a-64 cas_<cat>_<id:05d>),
  12,333/14,404 part keys verified (85.6%); 2,071 resist (unblocker:
  CAS_Screens.jsfb, now staged in bf02); per-part descriptive names
  PROVEN ABSENT from the SDB; game names parts "Category NNN" via
  66 "%03d" format strings; 14,404/14,404 named with the game's scheme.
- Decrypted wiring (PR #257): SDB text (ENG 112,310 + Orion 6,679),
  14,440 parts, 97 AnimIT clips, Island content wired as lazy
  kill-switched bricks; harness 84/84. Seams: clip retarget pending
  (toBannonClip returns retarget-pending), part names + dialogue joins
  = #255 follow-up (registerNames() + dialogue(id) join — still owed).
- AnimIT clips: 169 decoded, 97 landed, 26 motions, 71.1MB. AnimIT
  skeleton 166 joints vs universal rig 175 — discrepancy UNRESOLVED
  (now part of the Toxin/strike-showcase job).
- Movesets: 14,999 CAMMoveData records, 8,167 move IDs, 673 wrestlers x
  358 slots; pooled library 13,499 moves; moveset fill 235/358 across
  209 movesets; 1,515 distinct moves in PR #165 (VPW2 560 + KoC2 955).

## Roster gaps (PR #232, ~09:05 Nov 21 — waves landed since)
- 59 roster: 46 with real models in v2, 12 still need one (11 originals
  Tripo3D/build route + Sombra Negra unwired — 3b wired her since).
- 127 moveset keys: 54 with model, 73 without (54 never hunted, 6
  blocked on Mars, 5 converting, 4 on disk, 1 stock route, 1
  stock-blocked Fenix, 1 unwired, 1 hunted-dead).
- 481 canon: 344 undecodable (KoC2, needs the decoder), 127 low-poly
  only (VPW2, need upgrade), 8 convertible, 2 no model anywhere.
- Canon/model key split: canon keys (Vato, Drake Vane, The Saint...)
  don't resolve to models; only model-key entries do. PR #252 fixed
  23 alias rows (10 LIVE, 13 FORWARD); in-game check owed.
- 23 audited wave characters + 8 in-flight characters have NO moveset
  at all (fight with 4 generic archetype moves unless authored).

## Other games (Nov 20 baseline; other-games lane updates)
- Urban Reign: 1,151 moves (484 named), 3,357 motions, 72 fighters —
  DECODED, wiring only (bone map + Mars's subset call D3).
- AKI N64 five (excl. VPW2, in PR #165): PORTABLE same format —
  No Mercy 1,626 base moves + World Tour/VPW64/Revenge/WM2000 movesets.
- VPW64: 539 models parsed, 12 wrestlers assembled as OBJ + movesets/
  anims decoded, 0 PRs — easiest new win.
- KoC2: 4,018/4,021 strings, 3,019/3,022 move names, English + Hybrid
  ISOs live; MVS motion format has NO decoder (blocks all 955 KoC2
  moves); 155 rigged KoC2 GLBs; 111 KoC2-only creator renders FLAT GRAY
  (textures not extracted — lane 2832086f running arcade-side).
- Def Jam Vendetta/FFNY: formats DOCUMENTED (recomp mod kits + codec
  docs); 1,500+ moves, 82 + 68 Blazin'; GORILLA paid pack proves the
  Def Jam->2K conversion path works (NOT pulled — paid).
- Backyard Wrestling 1+2: move DATA pulled, models decoded (Models
  Resource), animations need fresh .rtt work; ResHax scripts
  login-gated (browser-gated).
- Kurohyo 1+2: format library exists (kurohyo_lib, MIT) — extract +
  convert.
- Yakuza 0: 24,106 files / ~846 MB teardown IN HAND, 0% wired — heat
  actions -> Spirit Actions untouched. Biggest ready-to-wire asset.
- Fire Pro: full game on VM (4.8 GB / 7,771 files), 0 wired; 1,792-file
  C# decompile location unknown.
- Wrestling Empire v1.8.0: full decompile (86 .cs, 212,870 lines);
  LIFE/UNIVERSE/LEGACY/GODWITHIN/WORLD bricks live; v1.8.0 deltas in
  open PRs. nearestNPC bug live until #186 merges (merge coordinator
  may have merged it — engine lane verifies).
- MDickie Blitz3D: 436 .bb files, ~614K lines; 0 .bb in repo (old
  policy); wm2008ce partially wired, other 27 games studied-only.
- Tekken 5: NO ISO (Mars's disc is the only Devil Within route);
  Pantera's 54 DW moves animate (data-only). Tekken 7: 9,550 files in
  GRE (216 GLB models, 1,138 textures, all-characters motbin JSONs);
  King movesets animate for 2 wrestlers; 0 models wired. Tekken 8: no
  UE5 .pak->GLB pipeline exists anywhere.
- GTA V: 2 peds converted (Ronye wired, Jay-Z graft done); GTA
  downloads owed retry (Will Smith x5, Trump Pack + Musk, Travis Scott
  re-download, Ryu Hayabusa, Momiji, Ospreay MediaFire).
- Shadow of War: no files (owned, never pulled); Nemesis-inspired
  header in open PR #149 only.
- Red Faction Guerrilla: nothing (owned twice, never pulled) —
  destructible barricades are Bannon-original.
- Skyrim/Fallout: tooling only, no game files; God Within is
  MDickie-derived, not Bethesda.
- 9 brawler/indie games at 0% with nothing in hand (Party Animals, AEW
  Fight Forever, Action Arcade Wrestling, RetroMania, Wrestle Bounce,
  TNA iMPACT! 2008 not owned; Drunken Wrestlers 2, Pro Wrestling X,
  Toribash Next owned on Steam, empty placeholder dirs).
- TRAUMA: VM 1.21 GB raw, 0 wired. Toribash: VM 388 MB, 0 wired.
  Overgrowth: VM 7.96 GB, 0 wired (4 feel bricks live).
  Neckbreaker/UVPW: no game files exist (unreleased/cancelled);
  research only.

## In-flight RIGHT NOW (do NOT list as unowned gaps — note as in-flight)
- Merge coordinator resumed (#222 + queue; #251 held on Miz ruling).
- Toxin perfection (2nd perfected character) + showcase match
  Toxin vs Locomotive (full speed mobile, 60fps target) + Sting
  strike showcase (AnimIT 166 vs 175 joint mapping part of the job).
- Locomotive perfection (1st perfected character, template).
- Customization ENGINE (PR #268 + #255 + #257 + CAS_Screens.jsfb);
  arcade owns the 2K26 EDIT screens. Face-paint wear-off = match lane.
- Crowd face hunt (real 2K head textures) + ring assembly (WWE-code
  assembly + per-show branding + per-show/per-promotion colors) +
  arena systems (2K26 lighting + crowd seating + rope/mat/apron physics).
- Weapons/physics (weapons + real break logic, ladder finishers,
  REAL Euphoria/Endorphin per license override).
- Movement v1.0.9 (balance + rootFF fix).
- NXT hunt wave 3i (Husky Harris, Ryback/Skip, Bray versions, Harper/
  Brodie Lee, Trevor Lee + Bray '18 converts).
- Raw-push driver (batch-006 verify).
- Preview-clips lane (EVERY move from EVERY wrestling game talked
  about + accessible; 2D-only games data-only, no faked clips).
- KoC2 texture lane (111 flat-gray creator renders -> colored).
- FitGirl remaining: bf100 extract + fg-02 all-3-in-one (~2h), both
  gated on the +200GB Oracle expansion (console step = main chat,
  Mars's 2FA). DODI 2K26 download for bf51/52/60/61/80 recovery.

## Ranking framework (for the final list)
Rank by what matters most for the game FEELING like 2K26 + Bannon
extras. Weight: (1) blocks the showcase match / playability on Mars's
phone; (2) unlocks whole content surfaces (one pull -> many items);
(3) ready-to-wire (sourcing done, wiring not started); (4) Mars-named
priorities (stock-first, real models first, full customization,
face-paint wear-off, 60fps mobile).
