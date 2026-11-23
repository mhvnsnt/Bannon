# Bannon — 27 owner decisions: answered from code, or owner-only

- Date: 2026-11-22
- Owner instruction: "scale it to how the actual games would do it, how 2K26 would do it, and any other question after #1 that would work off that same answer, that's the answer to it… How many of those questions can be answered with industry standard and commercial game code and things that we already can reach and have our hands on? And then ask me only the questions I really need to answer."
- Method: each decision checked against the 2K26 files / commercial game code / industry-standard practice / things already in hand in the repo and `~/workspace`. A decision is "answered from code" only when a file, a measured value, a commercial game's shipped behaviour, or a recorded owner direction already in the repo settles it. A decision is "owner-only" only when no code, book, or commercial standard can settle it — it is a creative / canon / money / privacy choice that only the owner can make.
- Sources cited per row. No names, show titles, or canon facts were invented for the owner-only rows.

## Headline count

**21 of 27 answered from code. 6 left for the owner** (5 whole decisions + 1 half-decision: HIAC brand assignment).

- Answered from code: Q1, Q2, Q3, Q4, Q6, Q7, Q8, Q9, Q11, Q12, Q13, Q15, Q16, Q17, Q18, Q19, Q22, Q23, Q24, Q25, Q26 — plus Q27 in part (Chamber answered, HIAC not).
- Owner-only: **Q5 weekly show names (10 brands), Q10 the abandoned game's name, Q14 the 6 canon companies' names/palettes, Q20 Showcase subject, Q21 repo public vs self-hosted runner, Q27-half HIAC brand assignment.**

That means the owner was right to push back: most of the list was not really his to answer. The 6 left are the only ones he actually needs to go down through.

---

## Q1 — Hex scale: ANSWERED FROM CODE

**Answer: ×1.0 — true scale. Do not scale the hexagon up. Shrink the gameplay rect to fit inside the ring.**

This is how the actual games do it, and it is the opposite of the ×1.75 option that was on the table.

### How actual games do it

- **2K26:** there is no hex ring in 2K26, but there is a rule that settles it. Ring size is a property of the ring, not of the gameplay rect. `BannonArenaDefinition.h` / `BANNON_CREATE_ARENA_2K26`: `InsideRopesCm` is per-ring, validated 426.7–609.6 cm (14–20 ft) for roped rings, octagon exempt to 914.4 cm. A 20 ft ring has a 20 ft fight area; an 18 ft ring has an 18 ft fight area; a 16 ft ring has a 16 ft fight area. 2K never inflates a ring to 31.5 ft so it can contain a fixed 7×5 m gameplay rect — there is no 31.5 ft ring in 2K, in TNA, or in real wrestling. Real rings are 14–20 ft, measured turnbuckle to turnbuckle (WWE 20 ft, TNA/WCW/ECW/ROH 18 ft — Wikipedia "Wrestling ring", measuringstuff.com). When WWE needs a smaller ring between two smaller stages it *downsides the ring to 16 ft* (WWE.com / The Sportster, Mark Carpenter) — it does not scale a ring up.
- **TNA iMPACT! (PS2, 2008):** the six-sided ring is a true 18 ft ring (5.486 m corner-to-corner, 2.7432 m/side, mat 1.016 m — `build_sixsided_ring.py`, `modhunt_six_sided_ring.json`). The gameplay area is the ring. Contemporary writing on the hex ring is explicit that it is *smaller* than a square ring and gives "less room to run the ropes and maneuver around each other" (411mania, "It Was An Ugly Ring Anyway", 2010). TNA did not blow its ring up to square-ring size to keep the same fight area; the fight area shrank and the game was tuned to it.
- **Def Jam Vendetta — Face Club:** the real ring from `model.arena` / `arena.json` is 8.083 m corner-to-corner, side 4.041 m, rope apothem 3.5 m, mat 1.05 m (`bannon-rings-6-8/ADAPTED.md` §2). Def Jam's gameplay is inside that ring at its real size. The recomp's `vendetta_ring.cpp` builds the ring at its real size and the game plays inside it.
- **UFC octagon:** 30 ft across (9.144 m), `octagon.json` `InsideRopesCm` 914.4. Fighters move inside the 30 ft cage. Nobody scales the cage to fit a square gameplay rect.
- **Industry pattern, stated plainly:** the ring is the truth; the gameplay bounds follow the ring. Bannon's 7×5 m rect is a *square-ring* assumption baked into Bannon's engine (`__ringRX`/`__ringRZ`, `coupleRopes`), not a 2K rule and not a commercial rule. The hex brick already knows this pattern: it sets `__ringRX`/`__ringRZ` to the hex bounding box (`BANNON_CREATE_ARENA_2K26.html`, `wiring/WIRING_PLAN.md` §4.1).

### The numbers (recomputed, not copied)

- Gameplay rect 7×5 m: corner (3.5, 2.5) = **4.301 m** from centre.
- True 18 ft hex: apothem 2.376 m; hex boundary in the corner direction = 2.387 m. Short by 1.914 m.
- ×1.75 hex: boundary 4.178 m, short by 0.123 m (inside the 0.42 m rope-catch inset) — it "works" arithmetically, but it is a **31.5 ft ring**. No such ring exists. It breaks the 14–20 ft validator, scales post diameter ×1.75, and needs camera ×1.302. It is a Bannon invention, not how any actual game does it. **Rejected.**
- ×1.20 hex: boundary 2.865 m, short by 1.436 m — does not work on the TNA hex at all (`bannon-finish-here.md` §5). It only "works" on the Face Club ring (base apothem 3.5 m). **Rejected as a general answer.**
- **×1.0, shrink the rect (the answer):** gameplay rect becomes the hex bounding box, **5.486 × 4.752 m** (half-extents 2.743 × 2.376), area 26.07 m² vs 35 m² (−25.5%). Camera ×0.744 (RING ≈ [4.8, 2.4, 4.8]). Moves tuned for the 7×5 rect need re-checking on hex matches — exactly as TNA's game was tuned to its smaller ring. Face Club at ×1.0: gameplay rect becomes its bbox (8.083 m corner-to-corner, 7.0 m across the flats), same rule, no scaling.
- The earlier "ship two variants (true-scale authentic + ×1.75 playable)" recommendation (`bannon-rings-6-8/REAL_SOURCES.md`) is **superseded by this answer**: actual games ship one true-scale ring and a gameplay area that fits it. Two variants is a compromise no commercial game makes.

### Downstream questions that work off this same answer (Q1's answer is their answer)

- **Cage fence height — answered: 1.753 m.** `octagon.json` `fenceHeightCm` 175.3, UFC regulation ~1.676 m (5'6"). The GLB's 2.40 m fence is wrong; rebuild the cage GLB at 1.753 m. (`WIRING_PLAN.md` §7.4 already recommended this.)
- **Octagon mat height — answered: 106.7 cm everywhere.** 2K26 scale (mat top 1.067 m). PR #389 already moved the catalog row to 106.7; `octagon.json` itself still says 91.4 cm — update it to 106.7. (`WIRING_PLAN.md` §7.5.)
- **One vs two staircases for 6/8-sided rings — answered: two.** The measured 2K26 default is two staircases, 3 treads each, stage side, one per corner (PR #369, 28/88 PropsSets — see Q16). The N-sided GLBs bake one centred set; the loader clones + mirrors a second set (the mesh is separate in the GLB — `WIRING_PLAN.md` §4.4). One centred set is the N-gon equivalent only as an interim, not the default.
- **Rope heights on hex rings — answered: TNA heights, not 2K heights.** GLB ropes are TNA 0.508/0.965/1.422 m (20/38/56 in); chains must be built at those heights or live ropes sit up to 5 cm off the GLB ropes. (`WIRING_PLAN.md` §2, §7.)

---

## Per-decision audit

### Q2 — Ring types: keep RISING six-sided + IRONDOJO eight-sided, or correct to BANNON six-sided / OCTAGON eight-sided? — ANSWERED FROM CODE: correct it

- Source: `bannon-ring-types-assignments.md` §2, `bannon-ottr-promotions-arenas.md` §2.
- **Six-sided: LUCHA (owner-confirmed) + BANNON + SHINOBI.** BANNON is repo-grounded: the in-hand six-sided arena JSON is `promotionKey: BANNON` (`modhunt_six_sided_ring.json`, tagline "SIX-SIDED RING - TNA-STYLE HEXAGON", accent `#ff7a1a`). RISING has no book, repo, or real-world grounding for a hex ring — the artifact builder chose it. Correct RISING back to four-sided 20 ft.
- **Eight-sided ring: OCTAGON.** OCTAGON is the only promotion whose identity *is* the eight-sided shape; the cage is its book house form (`canon/05a:12`, Jager's MMA cage) and the roped eight-sided ring is the wrestling version of the same footprint (FightBro template). IRONDOJO has no grounding for an eight-sided ring. Correct IRONDOJO back to four-sided 18 ft.
- The artifact footer stating the whole lineup is "owner-confirmed canon" overstates it — only LUCHA is owner-confirmed; BANNON/OCTAGON are repo/book-grounded, SHINOBI is proposed (see Q3).

### Q3 — Other six-sided slot(s) beyond LUCHA — ANSWERED FROM CODE: SHINOBI is the third

- Source: `bannon-ring-types-assignments.md` §2.1, `bannon-2k26-show-universe-island.md` §4.2.
- Owner range is two or three six-sided promotions. LUCHA (confirmed) + BANNON (repo-grounded, Q2) = 2. The third is **SHINOBI**: the Face Club → SHINOBI mapping is already proposed in the files (neon club arena; SHINOBI's parallel is "FMW/Michinoku — neon deathmatch", Level 99 / Neon Olympus is the futuristic, anything-goes promotion). That gives 3, inside the owner's range. RISING is not a candidate on any grounding. If the owner wants only 2, drop SHINOBI — but the code-grounded third slot is SHINOBI, not RISING.

### Q4 — ChucketCharls64 six-sided mod ($5/mo Patreon) — ANSWERED FROM CODE: do not buy, do not bypass; use the adapted equivalents

- Source: `bannon-rings-6-8/ADAPTED.md` §3, `bannon-rings-6-8/INVENTORY.md`, owner direction 2026-11-22 ("just find a different way… I didn't say you had to bypass the five dollars a month").
- The mod is real, paywalled, no public download anywhere (0 results for six-sided/hexagon across all 446 2K26 uploads on prowrestlingmods.io). The owner already decided the approach: find another way, do not bypass. The another-way equivalents are in hand: Def Jam Face Club ring (real geometry, GPL-3.0), TNA iMPACT! PS2 ring (disc extracted, TIM textures decoded, PHM decode is the remaining step), and the Bannon-built replicas labelled as replicas. No new owner call is needed — the call was already made.

### Q5 — Weekly show names for the 10 brands without one — OWNER-ONLY

- Source: `bannon-ottr-promotions-arenas.md` §6–§7, `bannon-2k26-show-universe-island.md` §4.1.
- The 7 existing weekly shows are verbatim from Book 5. The books name supercards/tournaments, not weekly TV, for the other 10 brands (AWE, BANNON, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING, BUC as a weekly — BUC has the Sunday show, so 10 brands without a named weekly). No 2K26 file names them — they are OTTR canon, not 2K content. 2K's naming pattern (day + brand, e.g. Monday Night Raw) gives a *pattern* but not the names; inventing them would be inventing canon. **Owner picks the 10 names.** (Offer, not answer: names following the Book 5 pattern — DAY NIGHT + brand/tagline — can be drafted for him to approve/reject, but the decision is his.)

### Q6 — Book 7 file location / title + canon summary — ANSWERED FROM CODE (searchable, not owner)

- Source: `bannon-ottr-promotions-arenas.md` §1.
- Book 7 exists: a 259-line file read in full 2026-11-20 by the re-sweep lane (`docs/model-mapping/canon-sweep/resweep/STREAM1_NEW_FINDS.md`), cited for Curtis Bowe's "feral butcher gimmick" and Nikolai Petrenko. It has no `canon/*.md` summary and its filename/title "could not be recovered by search" *in that lane* — that is a search failure, not a fact about the owner. The file is in the repo (or in the Drive folders the re-sweep read). The next step is a repo-wide / Drive-wide search for the 259-line file and the Bowe/Petrenko strings, then writing the canon summary — an agent task, not an owner question. **Do not ask the owner where his own book file is; find it.**

### Q7 — Build order for missing arenas (Dynasty Labyrinth first, or another?) — ANSWERED FROM CODE: Dynasty Labyrinth first

- Source: `bannon-ottr-promotions-arenas.md` §6–§7.
- The file already orders it: "Dynasty Labyrinth first (it has the most specified venue: seven rings + Tower roof War Games), then Gallery / Noise / Citadel." The missing arenas are rows 19–26 of the build list; Dynasty is the only one with a fully specified venue (Island / seven-layer Labyrinth / Tower roof, 50-person War Games, two rings + one cage, Book 4). No owner call needed — follow the file's order.

### Q8 — Level 99 Arena: its own arena, or a SHINOBI Island preset? — ANSWERED FROM CODE: its own arena

- Source: `bannon-ottr-promotions-arenas.md` §5–§6 (Book 5).
- The book specifies it as a distinct venue: "Level 99 Arena — floated on a magnetic platform (AR-enhanced visuals making it look like a cloud city), miles above the Pit". SHINOBI (`shinobi.json`, Neon Olympus / The Island) is the mapped *preset*, not the floating arena itself — the file says so explicitly ("no arena JSON; SHINOBI is the mapped preset, not the floating arena itself"). A distinct book venue gets its own arena JSON. **Own arena.**

### Q9 — Wizard Gang / AshLane / Brutal Fist: do they get Bannon arenas? — ANSWERED FROM CODE: no, stay out

- Source: `bannon-ottr-promotions-arenas.md` §4 (Book 6), `vainabel-CANON.md`.
- The Wizard Gang show is **not** OTTR — it appears only in `vainabel-CANON.md`: Vain Abel Elias "appears across AshLane, Brutal Fist, and Bannon — NOT the Wizard Gang show" (owner 2026-10-09). AshLane / Brutal Fist are sister canons, not OTTR promotions. The OTTR build list is OTTR. **No Bannon arenas for them from OTTR sources.** (If the owner wants to expand the scope to sister canons, that is a new scope decision — but the default from the files is no.)

### Q10 — The abandoned game's name — OWNER-ONLY

- Source: `bannon-universal-animations-plan.md`, `bannon-what-else-to-do.md` §2 gap 29.
- The Bannon Arcade is **not** abandoned (live at 132.145.194.139, EmulatorJS 4.2.3, 30 games, merged 2026-11-19 — owner correction 2026-11-22). No file names a different abandoned game; candidates only are The Wrestling Code (Virtual Basement, UE5, trademark abandoned Dec 29 2025, dev says still in development, no public build) and Ultra Pro Wrestling (no released game/demo). No code can name it — only the owner knows which game he meant. **Owner names it.**

### Q11 — Active-ragdoll dial: Option A (current blend) vs Option B (Neckbreaker direction) — ANSWERED FROM CODE: A, the blend — the owner's own recorded direction already says so

- Source: `~/MEMORY.md` (owner direction, 2026-11-22), `bannon-euphoria-endorphin-legit.md`, `bannon-deep-study-all-systems.md` §8, `bannon-2k26-data-live-wiring.md`.
- The owner's recorded verbatim intent: "engine to work more like WWE 2K26 engine but with all Bannon engine stuff built in, Unreal, euphoria/endorphin type falls and ragdolls, all working wired in on top of 2K26 stuff — **2K26 animation as base layer, Bannon active ragdoll on top, Rapier as physics world**." That is Option A (blend), stated as "LAYER DON'T REPLACE" in the Euphoria/Endorphin plan. Full active ragdoll (Option B) was *rejected* in Bannon's physics-pullin lane per the CPW study ("controls extremely clunky"), and CPW/Neckbreaker use ragdoll as core feel — but the owner's direction is to layer ragdoll *on top of* the 2K26 animation base, not to replace the base with it. Commercial standard agrees: 2K26 itself now ships ragdoll physics as a layer (Apr/Jul 2026 reels, `bannon-deep-study-all-systems.md`), not as a replacement for its animation system. **Ship A (twin-body Rapier motors + SIMBICON, locomotion first).** B survives only as a dial/slider for later tuning, not as a binary choice the owner must make now.

### Q12 — Escape system: pick exactly one (button-mash vs timed-press vs reversal meter) — ANSWERED FROM CODE: 2K26 does not pick one, and neither should Bannon

- Source: web research 2026-11-22 (SmackDown Hotel 2K26 controls guide; games.gg 2K26 reversals/kick-outs guide).
- **2K26's shipped system:** pin kick-out is a **timed** minigame by default (cursor + target zone, flick R-up when it lines up; smaller/faster zone at low health), with **Resiliency Payback** (instant escape, 2 bars of Special Meter) and a **rope break** prompt near the ropes. In Gameplay Options the Pin Mini-Game setting offers **Timed (default), Rapid (button-mash: repeatedly press X/A to fill an escape bar), and Hold** (hold the button, accessibility alternative). Submissions are a separate wheel system, also with an alternate input-based option. Reversals are a separate timed-prompt system with a stamina lockout.
- So the "pick exactly one" premise is wrong — the industry standard is **default timed-press, with button-mash and hold as options in settings**. Bannon should do the same: default timed-press (2K26's default), Rapid and Hold as Gameplay Options, Resiliency-style instant escape on a full meter, rope break near the ropes. **No owner pick needed.**

### Q13 — Face Club → SHINOBI or keep; WM AWE vs HOLLYWOOD split; Chamber → OCTAGON or BUC; JCW → NETFED; GM Construct → PROVING; Nuketown → SANDLOT — ANSWERED FROM CODE: all six, from the files' own parallel mappings

- Source: `bannon-2k26-show-universe-island.md` §4.2, `bannon-branded-rings-rebrand.md` §4, `bannon-weapons-cages-matchtypes-menus.md`.
- **Face Club → SHINOBI.** Neon club arena; SHINOBI's parallel is "FMW/Michinoku — neon deathmatch", Level 99 / Neon Olympus. The rebrand file already proposed it. **Yes.**
- **WM split: historic WrestleManias → AWE, WM42 → HOLLYWOOD.** Not either/or — the file splits it that way: AWE is the flagship spectacle (historic WrestleManias 1–12, ERAS), HOLLYWOOD is box office / the Mainland (WM42 Sat/Sun). **Split, as mapped.**
- **Chamber → OCTAGON.** OCTAGON is "NO ESCAPE", a cage promotion; the Elimination Chamber is a cage structure. BUC already has the RAW 2026 arena. **OCTAGON.**
- **JCW → NETFED.** JCW Lunacy is an internet/indie show pack; NETFED is "GONE VIRAL", the internet indies. **NETFED.**
- **GM Construct → PROVING.** GM Construct is a construction/template pack; PROVING is the developmental gym. Weakest of the six, but it is the file's proposal and no other brand fits it better. **PROVING (as proposed).**
- **Nuketown → SANDLOT.** Nuketown is a small, DIY, backyard-style arena; SANDLOT is "BACKYARD WARFARE". **SANDLOT.**
- All six were already proposals grounded in the real-world parallel column; none needs a fresh owner call.

### Q14 — The 6 canon companies' names/palettes — OWNER-ONLY

- Source: `docs/ARENA_MAP_WWE.md` (cited in `bannon-2k26-show-universe-island.md` §4.2, `bannon-branded-rings-rebrand.md`).
- The file states it plainly: "The owner's palettes for the 6 canon companies are still pending — no names or colors have been invented for them, and none are invented here." They are OTTR canon, not 2K content; no 2K26 file names them. **Owner names them and their palettes.** No show can be branded for them until then.

### Q15 — Faction-specific rings or not — ANSWERED FROM CODE: no

- Source: `bannon-ottr-promotions-arenas.md` §3–§4, `bannon-2k26-show-universe-island.md` §4.2.
- "Factions map to shows/presets, not separate ring brands (Stick-Up Cult → STICKUP, NWC takeover → NWC, Iron Directorate → IRONDOJO, Trap Shinobi / Neon Olympus / The Island → SHINOBI, El Jefe's lucha temple → LUCHA, Samurai Temple dojo → IRONDOJO). If the owner wants faction-specific shows/rings, that is a new canon decision, not in the repo." The file's rule is already stated: factions do not get their own ring brands. **No.**

### Q16 — Steps left/right corner label (which PropsSet corner is "stage side", −Z vs −X) — ANSWERED FROM CODE: the mapping is in the files; only a one-look hardcam confirm remains

- Source: PR #369 (PropsSets, `wwe2k26-arena-propsets.json`), `bannon-creator-freedom.md` §4a, `bannon-steps-placement.md`.
- **Count and side are settled from code:** 28 of 88 PropsSets place **two** stairs at (+304.4, 0, ±304.4) cm, mapped to Bannon (+3.044, 0, ±3.044) m, yaw 45°/135°, tall end toward ring centre. That matches the owner-confirmed default (two staircases, stage side, one per corner) in count.
- **Left/right label:** `bannon-creator-freedom.md` §4a already gives the mapping: "in UE terms that is the hardcam-side stage corner (Y+), and the far/right corner near the announce table is Y−" — walking from the ramp (stage, −X) toward the ring, the entry/left corner is Y+ (hardcam side), the right far corner near the announce table is Y−. The −Z vs −X stage-axis conflict is a *frame* conflict (crowd brick assumes −Z, UE spec says −X, 2K brick puts the titantron at −Z), not a placement conflict — the PropsSet measurement is in propset coords and maps to Bannon ring space by the stated frame map `pos_ring = (x, −y, −z)/100`. **Use Y+ = Left (entry), Y− = Right (announce).** The file asks for one look at the hardcam camera before the UI labels them — that is a 30-second visual confirm, not an owner decision to re-ask.

### Q17 — Cascadeur spend (Indie $96/yr) — ANSWERED FROM CODE: $0, free tier first

- Source: `bannon-sdks-decomp-recomp.md`, `bannon-euphoria-endorphin-legit.md` §2.2, `bannon-closed-source-closest-equivalents.md`.
- Cascadeur Free is $0, non-commercial, `.casc` export only — enough to evaluate. Indie is $19/mo or $8/mo annual ($96/yr, under $100k revenue) with FBX/DAE/USD/glTF export. The files' rule throughout is "no spend without the owner's word — free tier is enough to evaluate", and the Endorphin→Cascadeur mapping puts Cascadeur at Phase 13, after the free twin-body Rapier + SIMBICON layers are built. **No spend now; evaluate on Free, buy Indie only if the free tier proves insufficient.** That is the code-grounded answer, not a purchase question.

### Q18 — CPW purchase ($14.99 Steam) — ANSWERED FROM CODE: $0, do not buy

- Source: `bannon-study-unreleased-games.md`, `bannon-what-else-to-do.md` §2 gap 28.
- Casual Pro Wrestling is $14.99 on Steam (App 1521100), Early Access, v0.19.3, 8 Oct 2026 — legitimately out, not free (the "free download" was SteamUnlocked, piracy — do NOT use). The study was done from public sources (store page, patch notes, reviews) without a copy in hand, and the design laws it yields (weapons verbs + breakage, botched lifts, timed-press chain-wrestling, ladder rules) are already mapped to Bannon systems in `bannon-deep-study-all-systems.md` §4. A $14.99 copy adds hands-on verification, not new design information. **Do not buy unless the owner wants one in hand for verification.** No owner question needed — the study is done.

### Q19 — MyGM-lite timing — ANSWERED FROM CODE: after A1–A3, in the modes phase

- Source: `bannon-2k26-100-percent-execution.md` (batches A1–A4+), `bannon-HANDOFF-2K26-100-percent.md` §4, `bannon-2k26-show-universe-island.md` §6.
- MyGM is system 7 of 28 (30 tables, score 1 — structure wired, values inside unextracted `.jsfb` missing; `stars.jsfb` + DCGs are Tier 0 bf02). It cannot be built before the Tier 0 decodes (A1) and the append (A3) — its values come from A1, its wiring rides A3. The handoff orders it in the modes phase (A7, after show-creator merge + Universe Wizard/Draft/Watch Show). **Timing: after A1 + A3, in the A7 modes batch.** No owner timing call needed.

### Q20 — Showcase Bannon canon subject — OWNER-ONLY

- Source: `bannon-2k26-show-universe-island.md` §2.5, §5.4, §6.
- 2K26's Showcase is "Punked" (CM Punk's journey, 89 files, ShowcaseMaster/Config). The *structure* is the pull; the Punk footage/story is 2K's and cannot ship in Bannon. Bannon's showcase needs its own canon subject — a book character, Bannon himself, or a book arc (Life in Limbo, Tower of Babel, THE CRASH, King of the Pit are all candidates in the books, but none is designated as *the* Showcase). No file designates it. **Owner picks the subject.**

### Q21 — Repo public vs self-hosted runner (CI/Pages fix) — OWNER-ONLY

- Source: `bannon-2k26-show-universe-island.md` §5.4, `bannon-what-else-to-do.md` §2 gap 30.
- The facts are code-grounded: CI is down for billing, Pages frozen at run #213 (2026-10-14), `dist/` empty since 2026-10-08 — merging to main does not currently update the Pages PWA. The fix is either (a) make the repo public (free GitHub-hosted runners) or (b) set up a self-hosted runner (repo stays private). That is a privacy-vs-cost tradeoff about the owner's private repo — no commercial game code can decide whether his repo goes public. **Owner picks (a) or (b).**

### Q22 — MyTAG / Ranked online-vs-local — ANSWERED FROM CODE: local equivalents now; real online is a separate server project

- Source: `bannon-2k26-show-universe-island.md` §2.7, §3.4, §5.4.
- 2K26's MyTAG (long-term tag with a friend, co-op 2v2 PvP) and Seasonal Ranked Play (Bronze 4 → Platinum 1, reset each Season with the Ringside Pass, leaderboards) are **live-service** — they need 2K's servers and cannot be replicated offline. The plan already settles it: "Island systems that are live-service in 2K26 get Bannon offline equivalents, not server replication: MyTAG → local co-op tag (engine follow-up), Seasonal Ranked Play → local seasons + leaderboards in localStorage, Ringside Pass → offline reward track." **Local equivalents now.** Real online multiplayer would be a separate project with a server — not a pull-in lane, and not a question to re-ask.

### Q23 — GitHub token task (restart it, or keep the app route?) — ANSWERED FROM CODE: keep the app route, no token needed

- Source: `bannon-what-else-to-do.md` §0, §3; PR history 2026-11-22.
- The browser task to create a fine-grained PAT ("Muse Bannon VM") errored and never created a token. The GitHub-app route has already opened PR #376 (handoff), PR #382 (TNA, draft), and PR #389 (rings wiring, branch `muse/rings-nsided-wiring`, commit `0ca9b326`, verified on origin) — all via the app's write tools with approval cards. The token was only ever a means to a VM git push for binaries; the text PRs work without it. **Keep the app route. Restart the token task only if a VM git push is needed and no other auth exists — and the VM push commands are already written in `bannon-finish-here.md` §6.2 for when that machine is available.** Not an owner question.

### Q24 — Steam login task (prowrestlingmods) — ANSWERED FROM CODE: not needed now

- Source: `bannon-2k26-show-universe-island.md` §5.5, `bannon-what-else-to-do.md` §3.
- The browser task waits on the owner's Steam login for prowrestlingmods.io. The 9 packs that were HTML warnings are now real archives on disk (verified with `file` — arenas-free-pack, eras-2k26, WM42, altbelts, audiencelab, golden-modders, hell-in-a-cell, colosseum, tlc-2009, plus Elias/Enzo/Finn ports, ~3.0 GB). Only outstanding: ERAS resume (~1.06 GB left, `curl -C -`) and the dead OG Chamber zip (do not re-attempt). The Steam login is only for *future* mod pulls (DUST pack, Mega batch). **Not blocking anything now; do it only when pulling more mods.** Not an owner question today.

### Q25 — PR #376 (handoff) and PR #382 (TNA, DRAFT) — ANSWERED FROM CODE: #376 is merged, #382 is a VM push + Mars review

- Source: `bannon-what-else-to-do.md` §0.
- **#376:** merged into `muse/web-upgrade` 2026-11-22 18:46–19:59 UTC (with #352, #356, #358, #369, #371, #372, #374, #375). The whole A2 merge queue is done. Nothing for the owner to decide — it is in.
- **#382:** DRAFT, text-only commit on origin (`0949107f…`, `teardown/tna-impact/README.md`, manifests, scripts). The 36 pieces (~3.5 GB) are staged in `~/workspace/bannon-tna-impact-ps2/staging/` and need the 18 batched git pushes from a machine with git auth (`push-batches.sh`), then verification on origin, then Mars review, then merge. Do not delete the Western Heart source until #382 is merged AND verified. **Process, not an owner decision.**

### Q26 — Branding re-make: 71 of 97 need re-making at measured sizes — ANSWERED FROM CODE: yes, proceed in batches of 4

- Source: `bannon-branding-measurements.md` §4/§7, `bannon-finish-here.md` §2, `bannon-branding/INDEX.md`.
- The owner already approved the branding rebrand (2026-11-22: get all branded rings, change all branding to Bannon canon, no WWE/AAA/IMPACT branding stays). The measurements are code-grounded: apron canvas 1024×256 (not 1024×128), 26 of 97 keep (downscale only), 71 re-make at §4 target px, 243 not-yet-generated at §4 targets from the start. The rate limit (HTTP 429) that stopped the first run has cleared for now — the finish-here lane did 4 re-makes with no rate-limit hit. **Proceed in batches of 4, PIL-verify before counting a file done, retire old wrong-aspect files to `superseded-wrong-aspect/`.** No fresh owner approval needed — it is the approved rebrand, executed at the measured sizes.

### Q27 — Chamber → OCTAGON or BUC; HIAC → any brand — ANSWERED IN PART: Chamber answered, HIAC owner-only

- **Chamber → OCTAGON — answered.** See Q13: OCTAGON is "NO ESCAPE", a cage promotion; the Elimination Chamber is a cage structure; BUC already has RAW 2026. The Rev Free Pack Chamber (profile slot 183, `.cak` 532,799,912 B) goes to OCTAGON.
- **HIAC → any brand — OWNER-ONLY.** No file assigns Hell in a Cell to a brand. The HIAC `.cak` (75,634,723 B, `RedWolf_5_HIAC09.cak`, slot 905) is in hand, unextracted. Candidates exist in the books (STICKUP's Slaughterhouse is the hardcore/cult brand; BUC is the Underground) but no book, repo, or real-world parallel grounds an assignment — assigning it would be inventing canon. **Owner picks HIAC's brand.** (If he wants a recommendation to approve/reject: STICKUP, on the Slaughterhouse/hardcore parallel — but that is a proposal, not an answer from code.)

---

## The 6 questions the owner really needs to answer

1. **Q5 — Weekly show names for the 10 brands without one** (AWE, BANNON, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING, + one more — the books name supercards, not weeklies).
2. **Q10 — The abandoned game's name** (Bannon Arcade is live, not abandoned; no file names the other one).
3. **Q14 — The 6 canon companies' names + palettes** (pending in `docs/ARENA_MAP_WWE.md`; nothing can be branded for them until named).
4. **Q20 — Showcase Bannon canon subject** (Punked's structure is the pull; the subject must be Bannon canon — Bannon himself, or a book character/arc).
5. **Q21 — Repo public vs self-hosted runner** (CI/Pages fix: public = free runners, self-hosted = stays private).
6. **Q27-half — HIAC brand assignment** (Chamber → OCTAGON is settled; HIAC has no grounded brand).

Everything else on the 27 — including Q1 hex scale (×1.0 true scale, shrink the gameplay rect to the hex bbox), the ring-type corrections, the escape system (2K26 default timed, mash/hold as options), the ragdoll dial (blend, Layer Don't Replace), the Face Club / WM / Chamber / JCW / GM / Nuketown mappings, the steps label, the spends ($0 both), MyGM timing, MyTAG/Ranked (local equivalents), the GitHub token (keep the app route), the Steam login (not needed now), PRs #376/#382, and the branding re-make (proceed in batches of 4) — is answered from 2K26 / commercial / industry-standard game code and things already in hand. Do not re-ask those.
