# Japanese Wrestling Games — Research + Sourcing Records

Lane D research, 2026-11-19. For each game: what it is, why it matters,
where it was obtained from, what was pulled, what was wired in. Evidence
labels per the repo evidence-label law.

## Ranking (community standing + usefulness to Bannon)

1. **Virtual Pro Wrestling 2** — pulled in full (see below).
2. **King of Colosseum II** — Lane E. Do not do here.
3. **Wrestle Kingdom 1/2** — obtainable (archive.org), not yet pulled.
4. **Fire Pro Wrestling Returns** — not on archive.org as a game; Steam
   route is Fire Pro Wrestling World (already in the runbook).
5. **Toukon Retsuden series** — not on archive.org as a game.
6. **Rumble Roses / XX** — obtainable (archive.org), not yet pulled.
7. **All Star Pro Wrestling I–III** — obtainable (archive.org PS2
   Classic rars), visual reference only.
8. **WCW/nWo Revenge** — manual/guide only on archive.org; same AKI
   engine family as VPW2.
9. **Giant Gram 2000** — not on archive.org as a game.
10. **TNA iMPACT!, Legends of Wrestling, WWF Attitude** — low priority.

---

## Virtual Pro Wrestling 2 (AKI, N64, 2000, Japan-only)

- **What:** The consensus best wrestling game ever made. Cagematch #1 of
  all wrestling games (9.75); AJ Styles calls it the best wrestling game
  ever. AJPW Four Pillars roster, shoot-style MMA mode (only N64 game
  with MMA features: timed 15-round bouts, shoot fighters), mask-damage
  mechanics, super finishers, SPIRIT meters, deep edit mode. Bruiser
  Brody playable.
- **Why it matters:** Same AKI engine as No Mercy — every extraction
  method transfers. The deepest move system in the AKI family (4,813
  move animations), and the game Bannon's feel is built on.
- **Where obtained:** archive.org item
  `virtual-pro-wrestling-2-freem-edition-20210128` (FETCH-VERIFIED:
  clean ROM zip 25,952,680 B, ROM SHA1 `82dd25a0...` verified).
  Freem Edition English patch/mod exists (vpw.ajworld.net).
- **What was pulled:** EVERYTHING — full ROM extraction, 13,090 files
  verified, into western-heart `teardown/virtual-pro-wrestling-2/`:
  6,291 animations, 2,470 models, 2,146 textures, 516 WAVs, 130-wrestler
  roster, 17 stables, 396 costumes, Toki1 timing, move damage, Hidden 25
  (23/25 mapped). See `FILE-TABLE-CATALOGUE.md` there.
- **What was wired:** Moveset layer spec (`VPW2-MOVESET-LAYER.md`),
  feel target (`VPW2-FEEL-TARGET.md`), Hidden 25 (`HIDDEN-25.md`),
  moveset summary JSON — all in `docs/jp-sourcing/`.

## King of Colosseum I & II (Spike, PS2, 2002/2004, Japan-only)

- **What:** "3D Fire Pro" — as close to a perfect 3D wrestling game as
  we've gotten. KoC II: ~150 licensed wrestlers (NJPW/AJPW/NOAH/ZERO1/
  World Japan) + 125 unlockable unlicensed/MMA; brilliant AI, individual
  movesets/reversals, match-rating system. AV Club #7 best wrestling
  game. KoC I (Red/Green): GameFAQs "Best 3D Wrestling Game EVER".
- **Why it matters:** The deepest 3D grappling + crowd-psychology
  systems ever shipped. Mars's other priority game.
- **Where obtained:** KoC2 is **Lane E** — not this lane. For the
  record: KoC Green ISO is on archive.org (item
  `king-of-colosseum-green-noah-x-zero-one-disc-ntsc-j-slpm-65206`,
  3.557 GB 7z, SEARCH-VERIFIED); KoC II is NOT on archive.org (only
  G4TV videos).
- **What was pulled:** Nothing (Lane E).
- **What was wired:** Nothing (Lane E).

## Wrestle Kingdom (Yuke's, Xbox 360 Dec 2005 / PS2 Jul 2006, Japan-only)

- **What:** Modified WWE Day of Reckoning engine. NJPW+AJPW+NOAH+
  freelancers, 46 wrestlers; Drama mode (train under top stars);
  Cagematch 8.27; IGN praised Drama mode/graphics. WK2 (PS2, May 2007)
  Cagematch 8.0. PS2 version has Brock Lesnar + Giant Bernard exclusive;
  360 has Fujita.
- **Why it matters:** Yuke's engine lineage to AEW: Fight Forever and
  the Day of Reckoning games — the other great wrestling-engine family
  besides AKI.
- **Where obtained:** archive.org item `wrestle-kingdom-english`
  (SEARCH-VERIFIED: `Wrestle Kingdom (English).zip` 3.449 GB, game
  present). XboxKit item is filler/video only.
- **What was pulled:** Nothing yet — obtainable now, queued.
- **What was wired:** Nothing yet.

## Fire Pro Wrestling series / Returns (Spike, PS2 2005 JP / 2007 US)

- **What:** Returns: 327 pre-made wrestlers, 500 CAW slots, 1,649 moves,
  timing-based grappling, 8-player; GameFAQs 10/10 reviews ("My Pick for
  Greatest Wrestling Game Ever"); AV Club #2. Fire Pro Wrestling World
  (PC) is the current version; full decompile already in the GRE repo.
- **Why it matters:** The timing-based grappling system is the reference
  for Bannon's grapple timing; the CAW depth is the reference for the
  creator.
- **Where obtained:** Returns is NOT on archive.org as a game (only a
  scanned manual). Fire Pro Wrestling World is a Steam target (app
  564230, already in the runbook); archive.org fallback item
  `fire-pro-wrestling-world` confirmed (FETCH-VERIFIED: v2.15.2 rar,
  2.87 GB) — Steam is the authorized route per Mars, IA is the fallback.
  Modding: PWGR (Mike DG) is the current framework; Carlzilla's Mod
  Suite is deprecated.
- **What was pulled:** Fallback verified, not downloaded (Steam route).
- **What was wired:** Nothing new (GRE decompile already exists).

## Toukon Retsuden series (Yuke's/Tomy, PS1 1995–1998, TR4 Dreamcast 1999)

- **What:** Yuke's first wrestling series, led to SmackDown. NJPW
  license; rock-paper-scissors grapple system (strikes > power >
  submission > strikes); TR3 best of series; TR4 GameFAQs "THE BEST
  Wrestling game Ever" (9/10 gameplay). US version of TR1 = Power Move
  Pro Wrestling (fictional roster).
- **Why it matters:** The root of the Yuke's engine family; the
  rock-paper-scissors grapple is a design reference.
- **Where obtained:** PS1 game NOT on archive.org via title search
  (only WonderSwan ROMs, an arcade MAME zip, and guide/manual scans).
- **What was pulled:** Nothing.
- **What was wired:** Nothing.

## All Star Pro Wrestling I–III (Square, PS2, 2000–2003, Japan-only)

- **What:** First PS2 wrestling game; gorgeous graphics, muscle physics,
  best blood — but analog-stick controls panned (GameSpot 4/10 for ASPW1;
  Famitsu 31/40). ASPW2 GameFAQs 7/10 (graphics 10, gameplay 6, no edit
  mode); ASPW3 8/10.
- **Why it matters:** Visual reference only (muscle physics, blood).
  Lowest priority.
- **Where obtained:** archive.org PS2 Classic rars (SEARCH-VERIFIED):
  ASPW I 566 MB, ASPW II 516 MB.
- **What was pulled:** Nothing.
- **What was wired:** Nothing.

## Rumble Roses / XX (Konami, PS2 2004 / Xbox 360 2006)

- **What:** All-female, built on Yuke's SmackDown engine; decent
  grappler under fanservice. PS2 reviews 6–8/10 (GameSpot 6.2); XX
  Metacritic 62, user 6.5, stripped story mode ("franchise killer").
  Face/heel persona system doubles the roster.
- **Why it matters:** Yuke's engine on non-WWE content; persona system
  is a design reference.
- **Where obtained:** archive.org (SEARCH-VERIFIED): `rumble-roses-usa`
  holds `Rumble Roses(USA).chd` 0.948 GB; `rumble-roses-xx-4-b-4-e-07-d-1`
  holds 3.124 GB rar (XX game). The `rumble-roses` item is only an E3
  video, not the game.
- **What was pulled:** Nothing yet — obtainable now, queued.
- **What was wired:** Nothing yet.

## WCW/nWo Revenge (AKI, N64, 1998)

- **What:** Best-selling N64 wrestling game, best-selling third-party
  N64 game at the time; GameRankings 83%, IGN 8/10; "second greatest
  wrestling game ever" per fans. Same AKI engine family as VPW2.
- **Why it matters:** AKI lineage; VPW2 contains Revenge leftovers
  (drums music file, costume texture).
- **Where obtained:** archive.org has manual + Prima guide only, no ROM
  item via title search.
- **What was pulled:** Nothing.
- **What was wired:** Nothing.

## Giant Gram 2000 (Sega AM1/WOW, Dreamcast/NAOMI, 2000, Japan-only)

- **What:** AJPW + NOAH, ~50 wrestlers, counter system (grapples counter
  strikes, throws counter grapples, strikes counter throws).
- **Why it matters:** The counter-system design is a reference for
  Bannon's reversal design.
- **Where obtained:** NO game on archive.org (only scans/manual).
- **What was pulled:** Nothing.
- **What was wired:** Nothing.

## TNA iMPACT! (Midway, 2008, PS3/360/PS2/Wii)

- **What:** IGN 6.4, Metacritic 64; great character models, Unreal
  engine + Havok, Ultimate X match, but shallow movesets, no CAW on Wii,
  no Knockouts. Low priority.
- **Where obtained / pulled / wired:** Nothing.

## Legends of Wrestling 2 (Acclaim) / WWF Attitude

- **What:** LoW2: WhatCulture #15 best; "Marmite", gameplay hangover from
  WWF Attitude (complicated combos). Attitude: cherished presentation,
  loathed complicated combos. Low priority.
- **Where obtained / pulled / wired:** Nothing.

## Modding communities (public resources only)

- **VPW Studio / AKI Club** (vpw.ajworld.net): VPWStudio is MIT,
  GitHub `AKI-Club/VPWStudio`, supports all AKI N64 games. The VPW2
  decompilation project (`AKI-Club/vpw2`) is active. Freem (AJ)
  suspended AKI hacking activities May 19, 2026. (FETCH-VERIFIED:
  cloned, tools compiled and used.)
- **prowrestlingmods.io**: file hosting, Steam login; wiki at
  wiki.prowrestlingmods.io; downloads are JS-gated (BROWSER-GATED —
  see BROWSER-QUEUE.md).
- **SmackTalks** (smacktalks.org): active forums, 2K mods/tools
  (CakeTools, Data Editor, CCT, X-Packer paid — DO NOT BUY per standing
  rule). (SEARCH-VERIFIED.)
- **Aurora Forge** (auroraforge.live): free, 2K25/2K26 CAK tool; GitHub
  repo 404, direct Linux URL 404 as of 2026-11-19 — get from site at
  run time (BROWSER-GATED).
- **Fire Pro modding**: PWGR by Mike DG (mikedg.com) is current;
  Carlzilla deprecated; Steam Workshop is the CAW source.

## Inventory: obtained vs obtainable vs Steam-gated

- **Obtained + pulled:** VPW2 (full), No Mercy (other lane), 2K19
  (full-pull staging), Fire Pro World decompile (GRE repo).
- **Obtainable now (public/free, not yet pulled):** Wrestle Kingdom
  (IA), Rumble Roses + XX (IA), All Star Pro Wrestling I+II (IA),
  KoC Green (IA, Lane E's call).
- **Steam-gated:** AEW Fight Forever, Neckbreaker, RetroMania, Action
  Arcade Wrestling, WrestleQuest, Pro Wrestling X, TEW 2013, 2K
  Battlegrounds — see `STEAM-RUNBOOK-ADDENDUM.md`. Verify ownership
  when the downloads start.
- **Not obtainable from checked sources:** Fire Pro Returns (game),
  Toukon Retsuden (PS1), Giant Gram 2000, WCW/nWo Revenge (ROM), KoC II
  (IA has no game item), Ultra Violence (not on Steam).
