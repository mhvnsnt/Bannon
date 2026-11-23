# Bannon — Deep Study of All Target Systems

**Date:** 2026-11-22
**Status:** Research complete as far as public sources allow; file saved. No code changed. No pirated downloads. No leaked SDKs hunted.
**Companions:** `bannon-study-unreleased-games.md` (first-pass study), `bannon-euphoria-endorphin-legit.md` (Euphoria/Endorphin legitimate path), `bannon-systems-physics-mechanics.md` (18-item implementation table), `bannon-animations-plan.md`, `bannon-universal-animations-plan.md`.

## 0. Scope — owner corrections, 2026-11-22 (read first)

Two owner corrections changed this study's rules, and they override the original "study design/systems only, do not copy proprietary code" framing:

1. **This is a mod — building on top of the proprietary code/files is the point.** Use the already-extracted/decoded WWE 2K26 files in the repo as the base and wire them in. Do not treat working with those files as off-limits. "Not using it means not doing it right."
2. **"Cracked" means the code/files have ALREADY been cracked/decoded/extracted** so we don't have to do it from scratch — **NOT** cracked/leaked SDKs. The owner did not mean leaked SDKs.

The one hard line that remains: **do not go hunt cracked/leaked SDKs or leaked source to ship as Bannon's own code** — that would put the game at risk when it ships. Everything else: pull in and build on top of what's already extracted, and use the closest legitimately obtainable equivalents where the original isn't obtainable.

Practical consequence for this file: every Bannon mapping below now says **build on the extracted 2K26 base first** (clips, arena profiles, show/universe data already in the repo), and only falls back to open-source equivalents where the 2K26 base has no equivalent (active-ragdoll balance control, motion matching, offline authoring). The "do-not-copy" flags that remain are narrow and specific:

- **Ultra Pro Wrestling's animations** — Insider Gaming reports they were extracted from other companies' titles. Do not copy UPW's animation set into Bannon. Study the AKI *design* (grapple system, career structure) only.
- **Euphoria / Endorphin / Morpheme / Havok Behavior SDKs** — closed, discontinued, unbuyable. No leaked copy is to be sought. Use UE5 built-ins + open equivalents instead.
- **Casual Pro Wrestling itself** — it is a $14.99 commercial Steam game, not free. The "free download on the internet" is a piracy site (SteamUnlocked). Do not download it from there. Legitimate route is a $14.99 Steam purchase (not bought unasked). Study its *systems* from public dev blogs, patch notes, videos and reviews.

## 1. Bannon baseline this study builds on (measured, 2026-11-22)

- Only 2K26 animation working in a live match: **the chop, clip 4662 ('Reach - Chop', 138 frames, 73 tracks)**; stance is frame 0 of that chop. `BANNON_K26.play(fighter, clipHash, {loop, speed, start})`.
- 2K26 decode inventory: **169 clips decoded, 97 landed (26 motions, 71.1 MB)**, 932 verified moves (774 named), **4,829 clip records in 26 banks, 4,779 not yet decoded**. Decoder: vendored AnimIT (MIT, isMrSUL/AnimIT, commit 0fb2c28, release 2.1.0).
- HANDOFF_CURRENT_WORK owed: (a) more 2K26 clips — idle/walk/run loops + strike/slam library; (b) paired moves via **J_Opponent**; (c) engine attack timing driven by clip impact frame. Dive-clip gap (poseDive procedural, Frog Splash data-only); submission-clip gap (no poseHold/poseSub).
- Physics: **Rapier 0.14.0 pinned — do NOT bump to 0.21.0**; `BPHYS` (incl. `linkGrab` grapple joints, `buildRingModel` trimesh colliders), `LIFTPHYS`, trauma camera shake (Eiserloh), hit-stop law `min(12, 2+damage×slope+finisher?4+ko?3)`, impact router, DI-06 victim resistance, slow-mo finisher-KO, CCDIKSolver (MIT). v1.0.7 RAGGED diagnosis: open-loop springs toward clip targets, no balance controller, no animation/physics separation; walk pelvis 0.377 m vs 0.88–0.90 m target, servo error 0.457 m mean, torso lean 43.7°, foot slide 1.03–1.24 m/s, strike "LAUNCH" root 19.36 m.
- Owner direction (verbatim intent): engine to work more like the WWE 2K26 engine but with all Bannon engine stuff built in, Unreal, euphoria/endorphin-type falls and ragdolls, all working wired in on top of 2K26 stuff — **2K26 animation as base layer, Bannon active ragdoll on top, Rapier as physics world**.
- The "abandoned game" is **still NOT identified**. No file names a game as "the abandoned game". Candidates only: The Wrestling Code (trademark abandoned Dec 29, 2025, second time; dev says still in development; no public build) and Ultra Pro Wrestling (see §5). Gate: empty named slot until the owner names it.
- "Ultraviolence Pro Wrestling" conflates **two different games** — Ultra Violence (Gackdaw, §4) vs Ultra Pro Wrestling (HyperFocus, §5). Never treat them as one.

## 2. Casual Pro Wrestling (CPW) — the live reference

### 2.1 Identity (verified)
- Solo dev **Patrick Dinklage**, Steam Early Access, **$14.99**, released 22 Dec 2023, **662 MiB**, Unity (now Unity 6000.3.17), **v0.19.3 (8 Oct 2026)**. No demo, no itch.io page. All-time peak **24** concurrent players; last-30-days peak **6**. Reviews Very Positive (~80–86% of 63–71 reviews).
- Sources: Steam store page (app 1206470 — price/version from the store listing as checked 2026-11-22); CPW changelog 0.19.0–0.19.3 (Steam news, read 2026-11-22); The SmackDown Hotel, "Casual Pro Wrestling: The Indie Wrestling Game Gone Old School", https://www.thesmackdownhotel.com/news/casual-pro-wrestling-the-indie-wrestling-game-gone-old-school ; The SmackDown Hotel, "Casual Pro Wrestling Updates: Extreme Wrestling Reloaded!", https://www.thesmackdownhotel.com/news/casual-pro-wrestling-updates-extreme-wrestling-reloaded

### 2.2 What was watched / read
- Video "It's Getting Crowded" (Royal Rumble promo, late Jan — year per article context ~2022): YouTube embed https://www.youtube.com/embed/wj_owRTm85k — ring loaded beyond 8 wrestlers, ragdoll chaos, fighting continues outside the ring with a chair. **Could not watch the video itself** (text fetch only returns the embed + article description); what is recorded here is the article's description of it.
- Video "Foreign Objects" (weapons showcase): YouTube embed https://www.youtube.com/embed/eZ7W7N5Qd5A — chair, table, kendo stick, toilet plunger, broomstick, **fragments of a broken table** as usable objects; throwing objects; opponent can catch. Same limitation: description only, not a viewed transcript.
- Steam dev blog on weapons (read via Steam news feed, https://store.steampowered.com/news/posts/?feed=steam_community_announcements&enddate=1650730359 ): "weapons that aren't being carried around are handled by the physics simulation. This means that wrestlers being slammed and thrown around (as ragdolls, as you'll recall) fully interact with them." Weaker weapons (brooms) break after limited use; tables break; **fragments remain as objects**.
- Facebook clip (2026-01-25, lordzofchaoz_gaming / Dom Perez): https://www.facebook.com/reel/778542001944551/ — 27-second clip, wrestler lifts a trash can overhead, suplexes opponent, opponent lands hard and stays incapacitated. Caption: "Casual pro wrestling game with ragdoll". Description only; video not played.
- Patch notes 0.19.0–0.19.3 (Steam changelog, read 2026-11-22): 0.19.0 timed-press chain-wrestling minigame replacing button-mash; 0.19.1 botched-lift rate lowered (CPW shipped it too high and had to tune it down); 0.19.2 ladder matches (briefcase hangs via actual rope physics, ladder placement matters, untie minigame several times, protective barrier around climbed ladder, climb is an active decision — Y / Q near top); 0.19.3 (8 Oct 2026) current. Modding Update #2 (Mar 2026): humanoid 3D-model import via Codeberg package, custom mp3/ogg entrance themes, Steam Workshop.

### 2.3 Systems learned, with Bannon mapping

| # | CPW system | What was learned | Bannon mapping — existing system → add/change, file/PR, verification |
|---|---|---|---|
| 1 | **Animation-led + ragdoll on the wrong end** | CPW is animation-led; the *victim* goes ragdoll on impact. This is Bannon's already-validated model, not the opposite. The earlier "reject full active ragdoll per CPW study" line was about *player-controlled* full ragdoll (clunky controls), not victim ragdoll. | Keep `BANNON_K26` clip-driven attacker + ragdoll victim. Do not re-litigate. Owner decision still open on the **active-ragdoll dial**: Option A (current blend, safest on phone) vs Option B (Neckbreaker direction, physics on every grapple/slam/strike). |
| 2 | **Weapons: physics-handled, breakable** | Unheld weapons live in the physics sim; bodies thrown into them interact. Breakage is per-weapon durability (brooms few hits, tables one big impact). Broken tables leave **fragments as throwable objects**. Verbs: strike / throw / place / stack; placement rules learned from bugs (set a table, lay opponent on it; set a chair, suplex opponent onto it upside-down). | New brick `BANNON_WEAPONS_2K`: weapon = Rapier rigid body with durability + break threshold + fragment spawn on break; verbs strike/throw/place/stack. Build on 2K26 weapon prop data already in repo (GOLDENMODDERS / DUST / Chainsaw Gnarly packs — see `bannon-2k26-mods-pull-in.md`). Verify: throw chair at victim mid-slam, table breaks under Frog Splash, fragment pickup works on phone. |
| 3 | **Botched lifts** | Lift attempts can fail; CPW shipped the fail rate too high and lowered it in 0.19.1. Lesson: botch rate is a *tuned number*, not a binary. | Add to `LIFTPHYS`: lift success = f(strength gap, fatigue, damage); botch = victim slips / attacker staggers, never a teleport. Ship rate low, tune from playtest. Verify: 100 lift attempts at even strength, botch rate in 5–15% band. |
| 4 | **Chain-wrestling minigame (timed-press)** | 0.19.0 replaced button-mash with a timed-press minigame. | Bannon already has a scoring/reversal-meter question open (pick timed-press OR meter, not both — see §4.3). CPW is evidence for timed-press. Touch `BANNON_CHAIN` / move-execution seam PR #130 (M5, open, stacked on #117 — the gate turning a playable clip into a fought move). |
| 5 | **Ladder matches (0.19.2)** | Briefcase hangs via **actual rope physics**; ladder placement matters; untie minigame several times; protective barrier around climbed ladder; climb is an active decision (Y / Q near top), not automatic. | New: `BANNON_LADDER` — briefcase on a rope constraint, ladder as placeable prop with placement validity, climb as held input, untie as timed-press. Reuse 2K26 ladder-match rules from the extracted files as the base where present. Verify on phone: briefcase swings when ladder is bumped. |
| 6 | **CAW import pattern** | Modding Update #2: humanoid 3D-model import via a Codeberg package + custom mp3/ogg entrance themes + Workshop. | Bannon already has Mixamo 58-joint canonical rig (61 GLBs), `BONE_MAP_EXACT`, and a creator. Add: import path that retargets an imported humanoid onto the canonical rig + theme-music slot. Do not copy CPW's Codeberg package code; the *pattern* (import → retarget → creator) is the takeaway. |
| 7 | **4- and 6-sided ring, 50 wrestlers, 30+ entrance themes, Workshop, couch/online multiplayer** | Ring-type switch is a first-class option in CPW. | Bannon already has a six-sided builder (`assets/reference/modhunt/glb/rings/build_sixsided_ring.py`) and two six-sided rings in repo (Def Jam Face Club GPL-3.0, `SIXSIDED_BANNON` TNA-dimension). Wire ring-type into the arena creator as a picker (see `bannon-creator-freedom.md`). **Owner decision 2026-11-22: LUCHA ETERNAL can use a six-sided ring even though the books never said so — confirmed as canon. Two or three of the 17 promotions can use a six-sided ring; the other one or two are still to be decided. Ring types to support: four-sided, six-sided, eight-sided, UFC-style octagon, and any other ring types/sides that exist as mods.** |
| 8 | **What CPW does badly (reviews)** | Sluggish/unresponsive controls, bare-bones gameplay, no finishers/tags/entrances yet. Ragdoll humour and CAW praised. | Bannon's edge is exactly the gaps: clip-driven finishers (2K26 base), tags, entrances (entrance clip 8407 already landed as a body clip). Do not copy CPW's control feel. |

### 2.4 What remains (CPW)
- No legitimate copy in hand: `~/workspace/bannon-study/casual-pro-wrestling/` is an empty directory, recorded as such. A $14.99 Steam purchase is the legitimate route; not bought unasked.
- Videos above were described, not watched with transcripts — YouTube transcripts were not retrievable via text fetch. A live-browser viewing session could confirm weapon-verb details (catch timing, stack rules).

## 3. Neckbreaker: Visceral Pro Wrestling (Steve Masson)

### 3.1 Identity (verified)
- **Steam App 3083730, TBA, not yet available.** No price, no demo, no store update since July 2024. Only newer signs: a 2025-era clip (wooden spike stuck in a back) and a Lucha Joe promo Sep 2026.
- Source: Steam page for Neckbreaker: Visceral Pro Wrestling (App 3083730), read 2026-11-22; Lucha Joe promo Sep 2026 (social, as reported in prior study).

### 3.2 Systems learned, with Bannon mapping

| # | Neckbreaker system | What was learned | Bannon mapping |
|---|---|---|---|
| 1 | **Physics-driven active ragdoll, "no two impacts the same"** | Core feel is ragdoll, not animation. Turnbuckle smashes, rope tangles, 20 ft balcony dives. | This is the Option B direction for the active-ragdoll dial. Build: Layer A twin-body Rapier motors + Layer B SIMBICON balance (§7) on top of the 2K26 clip base — never replace the clip base. Strength dial from `LIFTPHYS` fatigue. Owner decision required before flipping the dial to B. |
| 2 | **Rope tangles** | Bodies can tangle in ropes (not just bounce off). | New: rope as a chain of Rapier bodies (Bannon rope collision already uses chains — `BPHYS.buildRingModel` skips `rope_*` meshes for trimesh, chains own rope collision). Add tangle state: limb caught → escape minigame / ref break. Verify: dive into ropes, body hangs, escape works. |
| 3 | **Overexertion on lifts** | Lifting beyond capacity costs the attacker — the lift itself is the risk. | Merge with CPW botched lifts (§2.3 #3) into one `LIFTPHYS` overexertion model: stamina cost scales with weight gap; overexertion → botch or self-stagger. One system, two sources. |
| 4 | **Crowd momentum** | Crowd reacts and feeds back into the match (momentum meter concept). | New: crowd-momentum meter driven by move impact / near-falls / dives; feeds comeback / finisher availability. Ties to the fans work (32 instanced crowd meshes, 0 skinned) — crowd *reaction* is cheap (shader/colour + bob amplitude), crowd *count* is the expensive part already being optimised. |
| 5 | **Career / booker / sandbox modes** | Three modes, not one: play a career, book the show, sandbox everything. | Bannon's show/Universe work (§6) is the booker mode. Career = MySUPERSTAR-equivalent on Bannon's creator + OTTR canon. Sandbox = creator freedom (move/place/scale anything). Map each to existing lanes rather than building a fourth mode. |
| 6 | **4- or 6-sided ring; tables / light tube / ladder weapons; deep grappling/strikes; creation suite; tournaments (knockout/round-robin); customisable match types** | Breadth is the point: ring-type picker, weapon set, tournament brackets. | Ring-type picker (§2.3 #7); weapons (§2.3 #2); tournaments = bracket logic on top of the show system (§6). Creation suite = arena/show creator freedom work. |

### 3.3 What remains (Neckbreaker)
- No demo, no playable build, no code. Everything above is design-level, from the Steam page + clips. Cannot verify rope-tangle or overexertion tuning — Bannon must tune its own numbers.
- **Conflict flagged, not decided:** Bannon's physics-pullin lane rejected full active ragdoll per the CPW study ("controls extremely clunky"), but CPW and Neckbreaker use ragdoll as core feel. Reversing that needs an explicit owner decision (the dial, §2.3 #1).

## 4. Ultra Violence (Gackdaw) — deathmatch game

### 4.1 Identity (verified)
- Deathmatch game, Mortal Kombat × wrestling. No Steam page, no publisher, no crowdfunding (deliberate). No public update found since Sep 2021 (Fightful Sep 2020 interview, Daily DDT Sep 2021 preview — Daily DDT preview dated 2021-09-24, read 2026-11-22). Likely dormant; **not claimed dead**. Dev had 14 years in games, Arkham team.
- Roster (8–16): G-Raver, Ruckus, Lou King Sharp, Akira the Death Samurai, John Wayne Murdoch, Reed Bentley. 1v1 only.

### 4.2 Systems learned, with Bannon mapping

| # | Ultra Violence system | What was learned | Bannon mapping |
|---|---|---|---|
| 1 | **Create-A-Weapon** | Weapons built from parts by the player. | Extend `BANNON_WEAPONS_2K`: weapon = parts list (handle + head + extras like thumbtacks / light tubes / barbed wire) with combined durability/damage. Free packs already in hand give the part library: thumbtack chair, spiked 2x4, thumbtack bat, loose thumbtacks, wooden skewers, barbed-wire trampoline, barbed-wire casket, light-tube chairs/boards. |
| 2 | **Create-A-Ring with per-side ropes** | Each side of the ring can have different ropes: barbed wire / no ropes / light tubes, per side. | Ring config becomes per-side data (ropes by side × tier already exists as a 2K26 creator category — see `bannon-creator-freedom.md`). Extend the 2K26 base: rope material per side (cable / barbed wire / light tube / none) with matching damage + tangle behaviour. The Pit already has steel cable ropes in OTTR canon (Book 5). |
| 3 | **Layered ring destruction** | Tear the mat up to expose boards, then tear boards to expose a barbed-wire netting underneath. Ring destruction is layered, not binary. | New: ring-surface state machine mat → boards → wire netting, each layer with its own damage/break threshold and visual swap. Verify: three-stage destruction in one match on phone. |
| 4 | **Six table scaffoldings** | Scaffolds as climbable structures with dives off them. | Reuse the balcony-dive / climb system (§3.2 #2, §2.3 #5): scaffold = climbable prop + dive origin. 2K26's own ragdoll video shows the same shape (see §6.4). |
| 5 | **Crowd-thrown weapons** | Crowd throws weapons into the ring. | Cheap version: crowd-throw events on momentum peaks (§3.2 #4) — a weapon arcs in from the crowd sector, lands as a physics body. Ties crowd momentum to weapons. |
| 6 | **Tony Hawk-style scoring + reversal meter** | Move + taunt scoring; a reversal meter builds and is spent. | **Pick one:** timed-press chain minigame (CPW, §2.3 #4) OR a reversal meter (Ultra Violence). Not both — two competing skill systems confuse the fight. Owner call. If meter wins, it lives in the move-execution seam (PR #130 gate). |
| 7 | **Gorelando helps bump/spot animations** | A helper character spots/bumps — i.e. paired-move assistance is a designed role, not an accident. | Supports the paired-moves work (J_Opponent): receiver clips are first-class, and a third-party "spotter" is just a paired move with a different role. |

### 4.3 What remains (Ultra Violence)
- No build, no code, no update since Sep 2021. All design-level. The scoring/meter choice (§4.2 #6) is an owner decision.

## 5. Ultra Pro Wrestling (UPW, HyperFocus / Sam Vallely) — AKI successor

### 5.1 Identity (verified)
- AKI N64 spiritual successor (VPW → No Mercy). Kickstarter **£61,801 (Feb 2023, target £17,000, cleared in 3 days)**. **No released game or demo**; Early Access targeted Nov 2026–Jan 2027, not official. Team exodus Aug 2026. ~156 wrestlers/estates signed on (incl. The Hardys, Demolition, families of Eddie Guerrero and Chris Candido). FAQ: targeting 100 unique male/female wrestlers, PC (Steam) then Switch/PS4/5/Xbox Series X|S, demo planned before launch, ranked online with the Global Internet Wrestling Championship defended weekly on "UPW Monday Blast".
- Sources: Kickstarter, https://www.kickstarter.com/projects/hyperfocusgames/ultra-pro-wrestling-video-game/description?lang=de ; FAQs, https://ultraprowrestling.com/faqs ; Fightful announcement (2023-03-02), https://www.fightful.com/wrestling/hyperfocus-games-releases-announcement-trailer-ultra-pro-wrestling-video-game/ ; Insider Gaming investigation, https://insider-gaming.com/problems-behind-ultra-pro-wrestling/ ; GameFAQs Q&A thread, https://gamefaqs.gamespot.com/boards/394592-ultra-pro-wrestling/80468131?page=2

### 5.2 Systems learned, with Bannon mapping

| # | UPW system | What was learned | Bannon mapping |
|---|---|---|---|
| 1 | **185 moves: 184 AKI remakes + 1 new** | Dev update: "184 are direct remakes of the AKI games and one is a brand new move that belongs to one of our DLC characters." Front grapples alone: 184 moves being animated. Hands posed/sorted across the catalogue before demo. | Bannon's equivalent base is the 2K26 clip bank (932 verified moves, 4,829 records) + VPW2 (98 wrestlers, 14,118 moves, 10,765 linked, 6,291 clips, PR #128 open). The *lesson* is catalogue discipline: every move animates attacker + receiver as a pair, hands posed. Do not import UPW's moves — see the do-not-copy flag below. |
| 2 | **"Pure wrestling" — AKI grapple engine** | Simple controls, no button/d-pad memorisation; you are responsible for executing each move in a sequence; skill rewarded. Grapple-first, not strike-first. | Bannon's move-execution seam (PR #130) should feel AKI: grapple → direction + button → paired move. The 2K26 clip base supplies the animation; the AKI *flow* supplies the input model. |
| 3 | **Button-mash kickouts** | Pinned/submission escape is repeated pressing, representing the wrestler's struggle to wake up — explicitly opposed to timing minigames. | Directly conflicts with CPW's timed-press chain minigame (§2.3 #4). **One escape system, owner picks:** button-mash (AKI/UPW) vs timed-press (CPW) vs reversal meter (Ultra Violence). Bannon cannot ship all three on the same input. |
| 4 | **No in-match cinematics** | Moves play out in the ring, no cutaway cinematics. | Bannon already does this (clip-driven, in-engine). Keep it. |
| 5 | **Legacy Career spanning multiple decades (1980s–modern), territories US/UK/Japan/Mexico/Canada, stables form/break/reform, in-game unlocks (no microtransactions)** | Career is the spine; eras and territories structure it. | Bannon's career spine is OTTR canon (7 books, 17 promotions) + the show system (§6). Territory/era structure maps to OTTR's eras (Warlord Era, etc.). Unlocks map to Bannon's creator unlocks. |
| 6 | **Ranked online: one champion, weekly defence on a live-streamed show** | The Global Internet Wrestling Championship can be held by one person at a time, defended at least weekly on "UPW Monday Blast". | Bannon online is out of scope for this study, but the *show* pattern (weekly defence show) maps to the 7 weekly shows already in canon (MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, etc. — see `bannon-branded-rings-rebrand.md`). |

### 5.3 Do-not-copy flag (UPW)
- Insider Gaming (investigation, read 2026-11-22) reports UPW's animations were extracted from other companies' titles — "I've processed over 900 animations now," Vallely wrote (per the article). **Do not copy UPW's animation set into Bannon.** Study the AKI design (grapple flow, career, kickouts) only. Bannon's animation base is its own already-extracted 2K26 files + VPW2 + Tekken + 2K19 — not UPW's extracted set. This flag is about UPW's provenance, not about Bannon's own 2K26 extraction (which the owner has directed us to build on, §0).

### 5.4 What remains (UPW)
- No game, no demo. Patreon videos (back-grapple 5-min video, head-sculpting video) are paywalled — not watched. Early Access date is a target, not a promise.

## 6. WWE 2K26 — Create-A-Show / Universe / The Island (the base)

Per §0, this is the base Bannon builds on — already-extracted/decoded files in the repo, not a from-scratch rebuild. The public sources below describe what the modes *are*; the repo's extracted files are what Bannon *wires in*.

### 6.1 Sources
- Steam, https://store.steampowered.com/app/3717070/WWE_2K26/?curator_clanid=42307422 ; Xbox King of Kings Edition, https://www.xbox.com/en-us/games/store/wwe-2k26-king-of-kings-edition/9NV786NC82BV ; BrutalGamer details rollout (2026-02-02), https://brutalgamer.com/2026/02/02/wwe-2k26-details-roll-out-with-massive-roster-cm-punk-showcase-and-the-island/
- Note: 2K26's own new ragdoll physics — Facebook reel, https://www.facebook.com/reel/2040808283152892/ (backstage warehouse, ladder climb, thrown off a platform onto a table, limp ragdoll; posted 2026-04-02, 12K likes, mixed/sceptical comments) and Instagram reel, https://www.instagram.com/reel/DbICmjnCcaN/ (montage: suplexed off an ambulance roof, thrown from scaffolding into tables, dropped from cages, slammed through barricades; posted 2026-07-23, 32K likes). 2K itself is now shipping ragdoll — Bannon's active-ragdoll layer is convergent with the base game, not a departure from it. (Descriptions only; videos not played.)

### 6.2 Universe mode — systems learned
- **CONTROL YOUR UNIVERSE**: WWE Draft finally arrives in Universe; control weekly shows and PLEs, Superstar rivalries, outcomes. **Universe Creation Wizard** (set weekly shows and PLEs, Superstars per show, champions, starting month). **Watch Show mode**. Improved Money in the Bank cash-ins (cash in on any eligible title, not one targeted title). More Promo types.
- **Add New Show**: import a downloaded/created show or build a new show; customise RAW and SmackDown (rosters, championships, divisions). Each show supports **up to 8 championship titles** (men's/women's, tag, intergender-supported, two MITB briefcases).
- **Draft**: shows trade Superstars over a week; create/edit/remove drafts, **max 8 drafts at once**; supplemental shows (e.g. NXT) as draftable rosters; draft rounds take place during the show's match cards.
- **Bannon mapping**: Bannon already has `BANNON_CREATE_SHOW_2K26` brick (all 2K26 show sections, RUN SHOW / SIM SHOW) and a React `ShowCreator` — **not merged; merging them is the work**. No `.showprofile` format exists in 2K — Bannon's is Bannon-defined. Build on the extracted Universe files in the repo: show = roster + divisions + up-to-8 titles + PLE calendar; draft = trade window + max 8 concurrent drafts; MITB = cash-in on any eligible title. Bannon's 7 weekly shows + 17 promotions are the content that fills this structure (see `bannon-ottr-promotions-arenas.md`, 28-row build list). **Verify the actual 2K26 pull-in percent** — the owner said 5% earlier, maybe 10–15% now; do not repeat either number without measuring what fraction of the extracted Universe/Show/Island files are actually wired into a working build.

### 6.3 MyGM — systems learned
- 50-week seasons (default), budgets **$3M–$7M ($5M default)**, rosters ~20–35 per brand, **20 GMs** (new: Bobby Heenan, Stacy Keibler, Anonymous GM; GMs with movesets can be drafted), brands Raw/SmackDown/NXT/NXT 2.0/WCW/ECW/NXT Mutiny with starting Power Cards, draft (sort by Ring Level / fighting style), intergender matches, double-booking, custom championships, **10 new match rules, 8 new match types, 11 new PLEs** (Clash in Paris, Crown Jewel, Battleground, Evolution, Great American Bash, Halloween Havoc, Night of Champions, No Mercy, Worlds Collide, Survivor Series: War Games, Elimination Chamber), Power Cards for PvP, shake-ups, slammies, commissioner goals, emails, tweets, superstar perks, revised logistic unlocks, Immortal difficulty above Extreme, Hall of Fame goal.
- **Bannon mapping**: MyGM is the *booker game* on top of the show system — budgets, Power Cards, commissioner goals, shake-ups. Bannon does not need to clone MyGM's WWE brands; the *systems* (season length, budget, power cards as one-shot boosts, goals) port onto the 17 OTTR promotions. Lowest priority of the §6 systems — shows + Universe first, MyGM-style management after the shows run.

### 6.4 The Island — systems learned
- Bigger and more social, **now on PC for the first time**; choose **one of three factions**, battle for control in co-op; revamped progression; **new Scrapyard Brawl environment** (also a match arena); fresh Towers; new shops and branded gear; expanded MySUPERSTAR builder with **face-scan importing**; upgraded quests with Superstar voiceovers, cutscenes and dialogue screens.
- New match types in 2K26 generally: **I Quit, Inferno, Dumpster** (plus Three Stages of Hell per the BrutalGamer rollout); stackable tables; new usable objects incl. shopping carts and thumbtacks; larger interactive environments. 2K Showcase: CM Punk rivalries. MyFACTION: Faction Chemistry, run-in support, Quick Swap team mode, intergender lineups.
- **Bannon mapping**: The Island is a *hub world* — Bannon's equivalent is the Bannon Arcade / Universal Console (live at 132.145.194.139/, EmulatorJS 4.2.3, 30 games, merged into main 2026-11-19 — NOT abandoned) plus the arena/show creator as the social hub. Faction choice (1 of 3) maps to OTTR factions; Towers map to gauntlet/tower match structures; shops/gear map to the creator's unlocks; face-scan maps to the creator's face/hair work (PR #364 John Ford face/hair fix is adjacent). Quests with cutscenes/dialogue map to OTTR book-story quests. **Not verified in sources checked:** the three Island faction *names* — no source in this study names them. Do not invent them.
- **Bannon mapping — match types**: I Quit / Inferno / Dumpster are new match-type rules to add on top of the 2K26 base; stackable tables + shopping carts + thumbtacks extend the weapons system (§2.3 #2).

### 6.5 Create-an-Arena (the creator base — from `bannon-creator-freedom.md`)
- 2K26 categories Bannon must get 100% of, with more freedom on top (owner decision): Venue (~10 shells), Crowd, Movie (per-surface video + LED modes), Arena Lighting + Visual Condition, Props (128 points, anywhere except ramp/ring/most of ringside), Stage (Move Part — giant screen anywhere incl. above ring/seats), Ring (LED apron, per-post LED since 2K25 1.07, aprons by side, mat, steel steps, ropes by side × tier, pads by tier), Ring Side (1–2 announce tables, barricade, fence, floor mat, layout), Ribbons/signage, 12 menu images, 1024×512/256/128 canvases. 2K26 deltas: LED barricades, new announcer-table styles, more mat/apron/table options, past-event apron library. **No standalone "Create a Show" creator in 2K** — custom shows are made inside Universe mode.
- Bannon today: UE data model fields every 2K category but never compiled/rendered (UE 5.8 not installed); web creator (`ArenaCustomizer.tsx`, 11 tabs) live but shallow — one rope colour, no size/shape/type picker, no Crowd/Movie/Signage tabs, stage parts capped at 20 (not 128), logos capped at 20 (not 2,000), no steps control, one 7.0 × 5.0 m ring for every arena. Steps default CONFIRMED by owner: two staircases, 3 treads each, stage side, one per corner.

## 7. Euphoria / Endorphin — the active-ragdoll theory (legitimate path only)

Full detail lives in `bannon-euphoria-endorphin-legit.md`. Summary here, updated for the §0 scope correction: the *theory* is studied from public papers/talks; the *implementation* is UE5 built-ins + open equivalents + Bannon's own Rapier layer. No SDK is bought, licensed, or hunted — because there is nothing to buy.

### 7.1 What Euphoria / Endorphin actually are
- **Dynamic Motion Synthesis (DMS)**: full simulation of body, muscles, motor nervous system; adaptive behaviours / an AI nervous system replacing canned animation; characters act/animate themselves; sensors read the environment; self-preservation (grab ledges, protect head, break falls, stumble/recover). No two interactions identical. Replaces large mocap libraries.
- **Endorphin** = the same DMS, offline: behaviours (Catch Fall, Stumble, etc.) layered on an event timeline, parameters tweaked and re-simulated, baked to animation for playback.
- **Euphoria** = DMS at runtime, in-game (GTA IV, RDR, GTA V, Max Payne 3).
- **Status (verified):** NaturalMotion (Oxford spin-out, 2001) acquired by Zynga Jan 2014 for **$527M**; Take-Two acquired Zynga May 2022 (~**$12.7B**). Zynga closed the Oxford office Oct 2017; Euphoria licensing ceased by 2017. No public SDK, source, price list, or licensing contact. Rockstar's evolved version inside RAGE is internal proprietary; RAGE was never licensed out. **Endorphin: discontinued 2014, unbuyable.** Full version was **$9,495** (2006). Internet Archive Learning Edition (2.7.1) has motion export disabled, non-commercial only — study only. Morpheme / Havok Behavior: same story, discontinued, closed.

### 7.2 Closest legitimately pullable equivalents (verified this study)

| Equivalent | Licence / price | What it gives Bannon | Concrete pull-in step |
|---|---|---|---|
| **UE5 Game Animation Sample (UE 5.8, final update)** — free on Fab, 500+ animations | Free with UE5 (assets licensed for use with UE only, incl. commercial projects) | **Closest thing to commercial Euphoria that exists and is obtainable.** New Ragdoll Pawn `SandboxCharacter_Mover_Ragdoll`: powered ragdoll with fall protection, injury, flailing, rolling, driven by joint motors via the **Physics Control Component**; motion-matched getup animations blending from ragdoll pose back into animation. Also Pose Search / Motion Matching, Control Rig + Locomotor + FBIK, multi-character shoves/tackles. | Download from Fab on the UE 5.8 build machine (Phase 0 prerequisite — UE never compiled in Bannon yet). Study the Ragdoll Pawn's Physics Control profiles (different response for hit vs fall) and port the *profile idea* to the web brick as strength profiles. Do not copy the 500 animations into the web build — they are UE-licensed. Sources: https://www.unrealengine.com/tech-blog/download-the-latest-game-animation-sample-project-now-updated-for-ue-5-8 ; https://www.unrealengine.com/blog/game-animation-sample?lang=en |
| **Rapier 0.14.0 (already in Bannon)** — Apache-2.0 | Already pinned; do NOT bump to 0.21.0 | Joint motors (`configureMotorPosition`, ForceBased model), 120 Hz substeps + CCD, deterministic. The web active-ragdoll foundation. | Build `BANNON_ACTIVERAGDOLL.js` brick: ghost skeleton, ~15-body ragdoll, explicit joint frames, ForceBased motors, strength dial from `LIFTPHYS` fatigue, combat-live gating. Start with locomotion only, measured against BEFORE_NUMBERS (§1). |
| **UNKING active ragdoll (three.js + Rapier, web)** — devlog, free to read | Public devlog (not a licence grant — read, don't copy code wholesale) | The clearest *web* recipe: 14 rigid bodies / 13 joints (pelvis, abdomen, chest, head, upper arm, forearm, thigh, shin, foot per side); knees/elbows hinges with Rapier limits; shoulders/hips/neck/spine ball joints with *soft* cone limits as torque (hard limits shudder when crushed); pelvis/chest/head CCD; muscles as PD controllers (kp 520, kd 38); upright controller (stiffer PD 1100/140); pelvis spring holding 0.97 m standing height; fixed **120 Hz step, 5 solver iterations**; impulses applied equal-and-opposite to parent so muscles can't push the body through air. | Use as the tuning reference for the Bannon brick. Numbers are starting points, not gospel — Bannon's rig is 166-joint rest / Mixamo 58-joint canonical, not UNKING's 14-body rig. Source: https://unking.space/blog/telekinesis-and-ragdolls/ |
| **Jolt Physics 5.7.0** — MIT | Free, MIT | Multi-core rigid-body + collision, used by Horizon Forbidden West and Death Stranding 2. **v5.7.0 is always deterministic now** (determinism switch removed). Native lane already vendoring it (325M). Not for web. | Native/UE lane only: evaluate Jolt vs Rapier for the UE build when Phase 0 exists. Do not swap the web build off Rapier. Sources: https://github.com/jrouwe/JoltPhysics/blob/master/README.md ; https://github.com/jrouwe/JoltPhysics/releases/tag/v5.7.0 |
| **Cascadeur (Nekki)** — offline authoring, modern Endorphin successor | Free $0 (non-commercial, `.casc` export only); **Indie $19/mo or $8/mo annual ($96/yr, under $100k revenue, FBX/DAE/USD/glTF export)**; **Pro $49/mo or $33/mo annual ($396/yr, unlimited)**. Yearly converts to perpetual after 12 months. | Physics-based posing/inbetweening, AutoPhysics, mocap cleanup, ragdoll feature. Offline authoring only — not a runtime system. Nice-to-have, not a need. | No spend without owner's word. If bought: Indie, for cleaning/finishing 2K26 clips (esp. paired moves) before they land. Price check: one secondary source lists $29/$121 — conflicting; **the vendor's own plans page is the final word** before any purchase. Sources: https://useaiforx.com/tool/cascadeur/ ; https://tooliverse.ai/tools/cascadeur |
| **active-ragdoll-rs** (Rust, Rapier3D adapter) | Licence not verified in this study — **check before copying any code** | PD joint-torque controllers + centre-of-mass balance solvers; 11-bone humanoid; state machine (Following / LosingStrength / GainingStrength / Dead). | Study only until licence is confirmed. Source: https://code.brandonhubbard.com/active-ragdoll-rs/ |
| **SIMBICON balance** — `mfirmin/SimbiconJS` (MIT) + `mfirmin/coach.js` (GPL-2.0) | MIT (SimbiconJS) / GPL-2.0 (coach.js — note: GPL, not MIT) | The balance controller Bannon lacks: 4-state FSM, torso/swing-hip control (`tau_stance = -tau_torso - tau_swing`), balance feedback `theta_d = theta_d0 + c_d*d + c_v*v`, capture-point stepping. DART now ships a robot-agnostic SIMBICON (Atlas + Unitree G1) — evidence the law ports across bodies. | Port the *control law* (not the Ammo.js code) onto Rapier: Layer B balance controller under Layer A motors. Respect GPL on coach.js — do not paste it into Bannon; reimplement the law. Sources: https://github.com/mfirmin/coach.js/ ; https://github.com/dartsim/dart/pull/2786 |
| **Motion matching** — `orangeduck/Motion-Matching` (MIT) / UE5 Pose Search built-in | MIT / UE built-in | Replaces clip-blend guessing with pose search over the clip database — the right way to drive locomotion once the 2K26 bank is decoded. | Phase C (after locomotion ragdoll works). UE lane uses Pose Search; web lane ports the search, not UE code. |
| **a-character-controller** (kyambuthia, MIT, React Three Fiber + Rapier) | MIT | Hybrid controller with SIMBICON-style gait + capture-point stepping + Mixamo retargeting into joint motors. **Currently WIP/unstable — author says the active ragdoll "does not work yet", can kneel/collapse/oscillate.** | Study the architecture (gait FSM, phase-based pose targets, COM/capture-point feedback) only. Do not adopt the code — it is explicitly not production. Source: https://github.com/kyambuthia/a-character-controller |
| **mattvb91/rapierjs-ragdoll** | **No licence — reference only, do not copy code** | Three.js + Rapier.js ragdoll demo, bone sync loop, Blender/GLTF mapping. | Read the sync-loop pattern; write Bannon's own. Source: https://github.com/mattvb91/rapierjs-ragdoll (via https://dev.to/mattvb91/realistic-ragdoll-physics-in-threejs-1pko ) |
| **sergioabreu-g/active-ragdolls** (Apache-2.0) + **hobogalaxy/UnityActiveRagdoll** (MIT) | Apache-2.0 / MIT | Twin-body active-ragdoll references (from repo Phase 4 study). | Unity one is benchmark only (Bannon is not Unity). Apache one is a candidate reference for the twin-body pattern. |

### 7.3 Bannon build plan (from `bannon-euphoria-endorphin-legit.md`, unchanged by scope correction)
- **Layer A** twin-body Rapier motors + **Layer B** SIMBICON balance + **Layer C** motion matching (later). **LAYER, DON'T REPLACE** — `LIFTPHYS`, clips, movement brick sit on top; nothing deleted.
- Web sketch: `BANNON_ACTIVERAGDOLL.js` brick (ghost skeleton, ~15-body ragdoll, explicit joint frames, ForceBased motors, strength dial from `LIFTPHYS` fatigue, 120 Hz substeps + CCD, combat-live gating).
- UE5 sketch: Pose Search, Physics Control, Control Rig/Locomotor, Physics Asset on the 175-joint rig, Game Animation Sample as reference. **UE5 work blocked until Phase 0 (a UE 5.8 build machine) exists — UE never compiled.**
- Start with locomotion only, measured against BEFORE_NUMBERS (§1); then strikes/grapples + paired moves via J_Opponent + clip-driven impact timing.
- Nov 2026 Epic-forum GTA4/RDR2-style recipe (never switch to passive ragdoll; Control Rig → Pose Snapshot → Physical Animation Component) is recorded in the Euphoria file — follow it in the UE lane.

## 8. Cross-target synthesis — the decisions Bannon still owes the owner

These are the same decisions listed in the companion files; this study does not resolve them, it sharpens them:

1. **Active-ragdoll dial** — Option A (current blend, safest on phone) vs Option B (Neckbreaker full-physics direction). Evidence added: CPW proves animation-led + victim ragdoll works and is fun; Neckbreaker proves full-physics is a viable core feel; 2K26 itself now ships ragdoll. The dial is a *setting*, not a rewrite — the spec works under either.
2. **Escape system — pick exactly one:** button-mash kickouts (AKI/UPW) vs timed-press chain minigame (CPW) vs reversal meter (Ultra Violence). They compete for the same input. Recommendation from this study: timed-press, because it already exists in Bannon's chain-wrestling thinking and CPW proved it at 0.19.0 — but it is the owner's call.
3. **Six-sided ring assignment — partly decided 2026-11-22:** LUCHA ETERNAL six-sided is confirmed canon. Two or three of the 17 promotions total can use a six-sided ring; the other one or two are still to be decided — do not assign them by assumption. Ring types to support: four-sided, six-sided, eight-sided, UFC-style octagon, and any other ring types/sides that exist as mods.
4. **The abandoned game's name** — still an empty slot (§1).
5. **Actual 2K26 pull-in percent** — verify by measuring wired files vs extracted files; do not repeat 5% / 10–15%.
6. **MyGM-style management** — after shows run, not before.
7. **Cascadeur spend** — no spend without owner's word (Indie $96/yr is the candidate).

## 9. Prioritised pull-in order (build on the 2K26 base first)

1. **Phase 0** — restore the deployable surface + fresh `phone_play` census + name the abandoned game. (Blocks honest measurement of everything else.)
2. **2K26 clip decode** — idle/walk/run loops → strikes → grapples/slams/reversals; dive clips (Frog Splash first); submission clips; paired moves via J_Opponent; clip-driven impact timing. (The base everything else stands on.)
3. **Weapons** — CPW verbs + breakage + fragments, built on the 2K26 weapon prop packs already in hand; then Create-A-Weapon parts + per-side ring config (Ultra Violence) + layered ring destruction.
4. **Ladder matches** — CPW 0.19.2 rules on the 2K26 base.
5. **Active ragdoll Layer A+B** — Rapier motors (UNKING tuning reference) + SIMBICON balance law; locomotion first, measured vs BEFORE_NUMBERS.
6. **Botch + overexertion** — one `LIFTPHYS` model from CPW + Neckbreaker.
7. **Crowd momentum + crowd-thrown weapons** — cheap reaction layer on the optimised crowd.
8. **Shows / Universe / Island** — merge `BANNON_CREATE_SHOW_2K26` + `ShowCreator`; draft (max 8); MITB any-eligible-title; Watch Show; Island hub via the Arcade + creator.
9. **Career / booker / sandbox** — OTTR canon career on the show system; booker = MyGM-lite after shows run.
10. **Motion matching (Layer C)** — after the clip bank is decoded and locomotion ragdoll works.
11. **Rope tangles + scaffoldings + balcony dives** — climb/dive family, one system.
12. **Tournaments** — knockout/round-robin brackets on the show system.

Every step: branch → PR → merge, CHECKPOINT.md first, no direct main pushes, no force, verification on the phone (not local census alone), deploy rule (new asset dirs in BOTH `build_deploy_tree.py` WHOLE_DIRS and `bundle_apk_assets.cjs`).

## 10. What could NOT be watched / read (honest gaps)

- **Videos**: YouTube/Facebook/Instagram clips in §§2–6 were described from article text, embeds, and platform summaries — not played with transcripts. YouTube transcripts were not retrievable via text fetch. A live-browser viewing session could confirm CPW weapon-verb timing (catch windows, stack rules) and 2K26 ragdoll behaviour.
- **CPW**: no legitimate copy in hand; `~/workspace/bannon-study/casual-pro-wrestling/` is empty. Steam purchase ($14.99) not made unasked.
- **Neckbreaker**: no demo, no build, no store update since July 2024. Rope-tangle and overexertion tuning cannot be verified — Bannon tunes its own numbers.
- **Ultra Violence**: no build, no update since Sep 2021. All design-level.
- **UPW**: no game, no demo. Patreon videos (back grapples, head sculpting) paywalled — not watched.
- **Euphoria/Endorphin**: no SDK exists to read. Theory from public papers/talks only; the UE5 Game Animation Sample was described from Epic's announcement, not downloaded (no UE 5.8 build machine in Bannon yet).
- **The Island**: the three faction names were not found in any source checked — not invented here.
- **2K26 Universe/Island internal formats**: Bannon's `.showprofile` is Bannon-defined; there is no 2K `.showprofile` to copy. The extracted 2K26 files in the repo are the source of truth for what Bannon wires in — this study did not re-inventory them (see `bannon-animations-plan.md` and the show/universe lane for that inventory).
- **Cascadeur pricing**: secondary sources conflict ($19/$49 vs $29/$121). Vendor plans page is final before any purchase.
- **active-ragdoll-rs licence**: not verified — study only until confirmed.

## 11. Source index (URLs used verbatim from search results; no invented URLs)

- CPW (SmackDown Hotel): https://www.thesmackdownhotel.com/news/casual-pro-wrestling-the-indie-wrestling-game-gone-old-school
- CPW (SmackDown Hotel, Extreme Reloaded): https://www.thesmackdownhotel.com/news/casual-pro-wrestling-updates-extreme-wrestling-reloaded
- CPW videos: https://www.youtube.com/embed/wj_owRTm85k ; https://www.youtube.com/embed/eZ7W7N5Qd5A
- CPW Steam news feed: https://store.steampowered.com/news/posts/?feed=steam_community_announcements&enddate=1650730359
- CPW clip (Facebook): https://www.facebook.com/reel/778542001944551/
- UPW Kickstarter: https://www.kickstarter.com/projects/hyperfocusgames/ultra-pro-wrestling-video-game/description?lang=de
- UPW FAQs: https://ultraprowrestling.com/faqs
- UPW (Fightful, 2023-03-02): https://www.fightful.com/wrestling/hyperfocus-games-releases-announcement-trailer-ultra-pro-wrestling-video-game/
- UPW (Insider Gaming): https://insider-gaming.com/problems-behind-ultra-pro-wrestling/
- UPW (GameFAQs Q&A): https://gamefaqs.gamespot.com/boards/394592-ultra-pro-wrestling/80468131?page=2
- WWE 2K26 (Steam): https://store.steampowered.com/app/3717070/WWE_2K26/?curator_clanid=42307422
- WWE 2K26 (Xbox): https://www.xbox.com/en-us/games/store/wwe-2k26-king-of-kings-edition/9NV786NC82BV
- WWE 2K26 (BrutalGamer, 2026-02-02): https://brutalgamer.com/2026/02/02/wwe-2k26-details-roll-out-with-massive-roster-cm-punk-showcase-and-the-island/
- WWE 2K26 ragdoll (Facebook, 2026-04-02): https://www.facebook.com/reel/2040808283152892/
- WWE 2K26 ragdoll (Instagram, 2026-07-23): https://www.instagram.com/reel/DbICmjnCcaN/
- UE5 Game Animation Sample (UE 5.8): https://www.unrealengine.com/tech-blog/download-the-latest-game-animation-sample-project-now-updated-for-ue-5-8
- UE5 Game Animation Sample (original): https://www.unrealengine.com/blog/game-animation-sample?lang=en
- UNKING active ragdoll (Rapier/web): https://unking.space/blog/telekinesis-and-ragdolls/
- active-ragdoll-rs: https://code.brandonhubbard.com/active-ragdoll-rs/
- Jolt Physics README: https://github.com/jrouwe/JoltPhysics/blob/master/README.md
- Jolt 5.7.0: https://github.com/jrouwe/JoltPhysics/releases/tag/v5.7.0
- SimbiconJS / coach.js: https://github.com/mfirmin/coach.js/
- DART SIMBICON PR: https://github.com/dartsim/dart/pull/2786
- a-character-controller: https://github.com/kyambuthia/a-character-controller
- rapierjs-ragdoll (via dev.to): https://dev.to/mattvb91/realistic-ragdoll-physics-in-threejs-1pko
- Cascadeur pricing (checked Sep 30, 2026): https://useaiforx.com/tool/cascadeur/
- Cascadeur (alt): https://tooliverse.ai/tools/cascadeur
- Endorphin Wrestling Rampage (YouTube, community Endorphin wrestling clips): https://www.youtube.com/watch?v=PdP8R-BwDFs
