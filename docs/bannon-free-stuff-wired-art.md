# Bannon — All the free best stuff, pulled in and wired up + all the game art

Owner direction, 2026-11-22: get all of that pulled in and wired up, all the free
best stuff pulled in and wired up into the repo into the areas where it'll be
doing the work so we always have it and always have it attached to what it
needs to do so I don't need to redescribe what we can use it for — and then
everything else that 2K does in its games and all the other wrestling games
do that we can use all this different stuff for, so we can fill in the game
UI art, all the game art, the menu art, the render art — like the renders are
going to come from actually in game really just like how 2K does their created
people, but all the other stuff like we'll need the videos, the art, the
different images, the UI, the HUDs, all of that shit so we can make all of that.

Machine-readable version of this file (the thing the repo actually reads):
[bannon-free-stuff-wired/FREE_TOOLS_REGISTRY.json](sandbox://workspace/bannon-free-stuff-wired/FREE_TOOLS_REGISTRY.json)
— every tool below has a `wired_to` repo path in it, so each tool is attached
to its job and does not need re-describing.

**Honest status, first:** this is a DRAFT registry + wiring plan, not a merge.
No repo clone / `gh` auth exists in this workspace (private repo, `gh`
installed, not logged in), so nothing below is claimed as merged or live.
Text PRs go through the GitHub connector; binaries need a VM git push.
What IS done here: every free tool/system is inventoried, its free terms
verified against vendor pages / prior lanes, and attached to the exact repo
area where it does its work. The §7 run sheet is the order to land it.

## 1. The rule for all of this

- **Free only.** Nothing bought, no card on file, no paywall bypass.
- **Real source first:** 2K26 files in the repo, then other games, then
  generated. Generated art is labelled generated; hand-built stand-ins are
  labelled stand-in, never presented as real.
- **Renders come from actually in-game, just like 2K does created people.**
  Fighter portraits, arena renders, chapter art are rendered from the actual
  game models/arenas — never AI-generated wrestler faces as renders.
- **Never show a grey/untextured render as finished.**
- Every new asset dir goes in **BOTH** deploy lists
  (`build_deploy_tree.py` WHOLE_DIRS + `bundle_apk_assets.cjs`) or it 404s
  on phone/APK.
- Branch → PR, CHECKPOINT first, one area / one proof / one PR.
- **Verify every free tier on the vendor's own pricing page on the day work
  starts** — free allowances change monthly.

## 2. Generative video — the free best stuff, wired to Story Mode

From `bannon-story-mode-cutscene-videos.md` (2026-11-22). WWE's cutscene
videos are **`.bk2` (Bink 2, licensed, NOT free)** — 219 of them, 5.45 GB in
hand, study only, never ship. Bannon ships **MP4 (H.264, 1280×720)** — the
web/PWA build plays MP4/WebM natively. Never generate match action (AI
mangles hands/faces/holds) — match spots are RTR, in-engine.

| Tool | Free allowance | Job (wired to) |
|---|---|---|
| **Google Flow — Veo 3.1 Lite** (quality pick) | 50 credits/day = 5 × 8 s clips/day, 720p, native audio, no on-frame watermark (invisible SynthID only), commercial use | Story Mode hero MP4s — chapter intros, post-match movies → `assets/story/cutscenes/STY_B<book>_<nnn>_<slot>.mp4` + `CUTSCENES.json` |
| **Seedance 2.0** (volume pick) | ~100 credits/day, 1080p, up to 10 s, no watermark per seedance.tv — **VERIFY on seedance.tv first** (a reseller says free = 5 credits once; if it doesn't hold, fall back to Flow + Wan) | Story Mode bulk MP4s — mid-chapter + post-match, ~68–100 clips → same `assets/story/cutscenes/` + `CUTSCENES.json` |
| **Wan 2.2 local** (unlimited pick) | Unlimited, $0/clip, Apache 2.0, no watermark, full commercial rights; 720p/24 fps, ~6 clips/hour on one consumer GPU (~24 GB VRAM for 14B) | Unlimited cutscene MP4s — the "generate a whole bunch" route, no daily cap → same `assets/story/cutscenes/`; run on VM / rented GPU if no local GPU. Use 2.2 only — Wan 2.6 is NOT reliably open-weights (weights never published, hosted-only) |
| **CapCut desktop** (assembly, not generation) | Free editor, no watermark, up to 4K export, commercial use | Cutscene assembly — trim, audio, fade, per chapter |

Volume: per chapter 3 MP4s (intro / mid / post), 8 s each. Floor: 34 chapters
× 3 = **102 clips, ~816 s ≈ 13.6 min, ~800 MB** at 720p. Flow alone = 21 days;
Seedance if verified = 5–10 days; Wan local = ~17 hrs unattended. Realistic
plan: Flow for hero intros + Seedance/Wan for the rest, in parallel.
Re-count after the TXT grep (no OTTR `.txt` is on disk — the grep needs a
git-authed checkout or Drive copy; the floor is 27 named entries, ≥34 playable
matches, true total unknown and certainly higher).

## 3. Voiceover / TTS — the free best stuff, wired to Story Mode audio

Researched 2026-11-22 (techraisal.com free-TTS round-up, vendor terms Mar–Jun
2026; yaps.ai 12-tool check, Oct 2026). Scripts come from the books, in the
cleaned writer's voice. Registry: `assets/story/audio/VOICES.json`
(chapter, slot, voice id, script file+line, status).

| Tool | Free allowance | Job (wired to) |
|---|---|---|
| **Kokoro-82M (local)** | No cap, Apache 2.0, commercial use, WAV/MP3 | **Bulk narration + promo dialogue** — the workhorse. ~10 voices, mostly English; quality below ElevenLabs — bulk, not hero |
| **Piper (local)** | No cap, GPL-3.0 code — check each voice licence before shipping | Offline fallback / per-character voices → same `assets/story/audio/` |
| **TTSMaker** | 20,000 chars/week, 600+ voices / 100+ languages, MP3/WAV/OGG, commercial use, no credit, no signup | Short lines / promos, no account → same `assets/story/audio/` |
| **ElevenLabs free tier** | 10,000 chars/month (~7–8 min), 5,000+ voices / 70+ languages | **Hero promos ONLY — best realism, trial use.** Free tier is NOT commercial (attribution required, monetisation barred until $5 Starter). Do NOT ship free-tier ElevenLabs audio commercially |

## 4. Image generation — the free best stuff, wired to game art

Researched 2026-11-22 (datacamp.com, genaipick.com, masaischool.com,
scalopa.com). The Muse media pipeline is already in use for branding
(97/340 images done — see §5). The local open models are the unlimited tap;
the hosted tools are for concept / text-in-image work.

| Tool | Free allowance | Job (wired to) |
|---|---|---|
| **Muse media pipeline (in use)** | Already in use; PIL-verified at exact target px; rate limit HTTP 429 after 4–8 images per brand agent — resume in batches of 4 | Branding images: 20 surfaces × 17 brands = 340 → `bannon-branding/<brand>/` + `assets/images/bannon_show_images.json` |
| **FLUX Schnell (local)** | Unlimited self-hosted, Apache 2.0, commercial OK, needs 8 GB+ GPU | Photorealistic game art — menu art, posters, arena dressing, promo art → `assets/images/` + per-area art dirs |
| **Stable Diffusion 3.5 (local)** | Unlimited self-hosted, Creative ML Open RAIL-M | Game art / concept art, unlimited local → `assets/images/` + per-area art dirs |
| **Google Gemini — Nano Banana 2** | ~20 images/day free at up to 1K resolution | Quick concept / menu art, browser-based → concept only; final art goes through the in-engine / FLUX pipeline |
| **Ideogram 3.0** | 10 slow credits/week, no watermark, commercial use allowed per 2026 tests; free images are public in the community gallery — verify terms before shipping | **Text-in-image art ONLY** — logos, posters, banners, signage (90–95% text accuracy) → logo/wordmark/poster surfaces |
| **Leonardo AI** | 150 tokens/day, refreshed daily | Game art / concept art, easy web UI → concept only |
| **Adobe Firefly** | Free monthly generative credits; trained on licensed content — safest legal footing of the hosted tools | Commercially-safe art → commercial-safe surfaces |

Rejected for shipping: Kling/PixVerse/Hailuo (watermarked, non-commercial
free tier), Runway (125 credits once), Dreamina (non-commercial),
Bing/Microsoft Designer free (non-commercial, watermarked, square).

## 5. Game art — the full pipeline (this is §4 applied to every surface)

### 5a. Renders — IN-ENGINE ONLY, like 2K does created people

- Fighter portraits, arena renders, chapter art, Story Mode stills: rendered
  from the actual game models/arenas (Blender/three.js harness, 1280×720,
  textured — never grey). This is how 2K does created people, and it is how
  Bannon does its people.
- In hand: 24 actual-arena PNG renders (1280×720) from verified GLBs; Face
  Club textured renders (Def Jam original — the Shinobi reskin replaces the
  logo/art, not the geometry); turnbuckle-fix renders (12 fresh, 1280×720,
  verified by eye, nothing floating).
- **Never AI-generated wrestler faces as renders.** AI images are for
  branding/posters/dressing, never for a person's face.

### 5b. Branding images — 20 surfaces × 17 brands = 340

Status (from `bannon-branding/INDEX.md`, 2026-11-22): **97/340 done** — 26
keep (downscale only), 71 re-make, 243 missing; no brand complete; rate limit
was HTTP 429, resume in batches of 4. Re-make batch 2 done (8/71): NETFED /
SANDLOT / SHINOBI mat-centres + BUC wordmark at exact target px, PIL-verified.

Canvases (measured, `bannon-branding-measurements.md` — apron is 1024×256,
NOT 1024×128):

| Surface | Canvas (px) |
|---|---|
| Logo primary | 512×512 |
| Wordmark lockup | 2048×512 |
| Mat centre | 1024×1024 |
| Apron front / side / back | 1024×256 each |
| Turnbuckle pads | 512×512 |
| Announce table front / side | 1024×256 |
| Floor | 1024×1024 |
| Titantron | 1024×512 |
| LED apron | 1024×256 |
| Stage / ramp | 1024×512 |
| Barricade | 1024×768 |
| Arena banner | 1024×512 |
| Light-rig banner | 1024×768 |
| Posters (×2) | 1024×1536 |
| Crowd signs (×2) | 1024×1280 |

Brands: BUC, BANNON, AWE, JPCW, NWC, LUCHA, RISING, MAPLE, IRONDOJO,
SANDLOT, OCTAGON, LEGACY, NETFED, PROVING, STICKUP, HOLLYWOOD, SHINOBI.
All Bannon canon — no WWE/AAA/IMPACT branding stays.
Gap-5 APPROVED, free-only (2026-11-22): JCW Lunacy → NETFED, GM Construct →
PROVING GROUND, Nuketown → SANDLOT. Nuketown is paid ($10/mo Patreon) — do
NOT buy it; closest free equivalent. Face Club → Shinobi Island: Level 99
reskin, SHINOBI accent #39ff14 neon green on #0a0a0a, show SATURDAY NIGHT
LEVEL 99 — whole arena + ring, fully textured, no grey anywhere.

### 5c. UI / menu art / HUDs

- Menus set up exactly like WWE's: hub tile, chapter-select timeline with
  lock/tick/highlight, chapter cards with match/event/arena/rewards split,
  Relive/Change/Create tabs, objective list, unlock splash — with all menu
  images replaced by Bannon portraits/arenas/belts/chapter art.
- UI in hand: **8,073 UI paths, 83 screens, 96 projects, 29 state machines,
  48 main-menu tiles** — 1/83 parsed (`CAS_Screens.jsfb`, 159,872 B),
  31/48 tiles mapped. Parse + wire per screen.
- HUD: 2K26 two-meter layout on Bannon's 1-momentum engine — verify before
  shipping, do not present the mismatch as finished.
- Create-A-Titantron (WWE '13, last game) as a Bannon video builder on top
  of the branding image pipeline; Titantron movies selectable in 2K24+ —
  choosing ≠ creating, Bannon builds the creator.
- Custom music / soundtracks (last in 2K14, officially removed): Bannon
  ships its own music import (its own tracks + user tracks), PC
  `.pck`/`.wem` swap is the working model — never depend on 2K's licensed
  store.
- Commentary depth (era teams, 3-man booth, JR/Lawler Showcase-only):
  per-era commentary teams, jointly-recorded banter, mode-scoped booths —
  structure, not 2K's lines.

### 5d. Videos (non-RTR) and RTR

- Non-RTR movies (establishing shots, backstage, promos, post-match):
  generated MP4s, §2. Per chapter 3 clips; registry `CUTSCENES.json`.
- RTR (in-engine, real-time render): Bannon models/arenas, book spots in
  book order (shine → heat → comeback → finish), same slots/camera cuts/
  timing as WWE's RTR, Bannon's people and the book's spot as the motion.
  Mid-match RTR triggers when a gated objective is done, then control
  returns. RTR is gated on clips (932 verified moves, 4,779 still undecoded)
  — generate the MP4s now, build RTR as the clips land.
- Slingshot's live-action half becomes RTR ↔ book-text/comic-panel hard
  cuts (Bannon has no live-action footage of its own story).

## 6. Everything else 2K and the other wrestling games do — wired per area

### 6a. WWE 2K26 files in the repo (use first — primary source)

Ring kit (17 GLBs, 56 textures / 42 blobs), 33 match types, Showcase shell
(89 files, 56 distinct — `PNK000/PNK010…` + `ShowcaseMaster` +
`ShowcaseModeConfig`, values/subtitles missing), Universe (167 `UNI_Action`
actions), MyGM tables, 37 arena profiles, 88 PropsSets, 99 landed clips
(932 verified moves), 219 `.bk2` videos (study only), 99 belts (2.3 GB,
unextracted). Scores: content ~10%, structure 12/28 systems, **0/28 at
score 2, 0% appended to `BANNON_v150.html`**. Only live: ring kit (PR #351)
+ chop clip 4662 (PR #353). Append batches A0–A3 are the first work that
moves live % off 0%.

### 6b. Hidden 2K26 assets — 819 props, unhidden

From `bannon-hidden-assets-unhidden.md`: 819 real props (809 with `.mcd`,
422.96 MB, 533 with Havok `.hkt`, 2,221 `.dds`), 5 hidden arena profiles
(HIAC 905, TLC 888, WM20, Colosseum — most buildable, WM30 has none),
103/222 part slots empty (free attachment points), 8 `.cak` packs
unextracted (~3.36 GB). Top picks wired in the draft registry
(`bannon-wiring-hidden-assets/BANNON_HIDDEN_ASSETS.json` + `.html`):
`6058_Arena_Seats` (45.59 MB, whole seating bowl — chairs loaded but never
placed), `6312_Elimination_Chamber2017`, `2067_HIAC_Rust`,
`2754_Goldberg_Backstage` (whole backstage room), `2080_Wargames_Cage`
(Tower-roof finale — do not build from scratch), `2511_Elimination_Chamber`,
`2064_Steel_Cage`, `9361_Truck_316`, `9301_M4_Tank`, `6454_Ambulance`,
`2501_Eddie_Convertible`, `9437_Time_Bomb`, `9435_Shark_Cage`,
`9350_Arcade_Machine` (Bannon Arcade dressing), `9438_Title_Belt_Pedestal`,
`2155_urn`. 13 weapon GLBs already converted (20.5 MB, workspace only, NOT
in repo); 806 props not yet converted; 0/819 in any picker. Standard path:
`.cak` → `.mcd` → GLB (`tools/mcd2glb/mcd.py`) → `.dds` → WebP (1024 phone
/ 2048 desktop) → `.hkt` → Rapier collider (never ship Havok) → register in
`BANNON_HIDDEN_ASSETS.json` → picker entry (`arena_parts_2k.ts` /
`ArenaCustomizer.tsx`, cap 20 → 128) → BOTH deploy lists → branch → PR.

### 6c. Removed features — pulled from the last game they were in

From `bannon-removed-features-ladder-cage.md` + `bannon-removed-features-modes.md`
(2026-11-22). Headline correction: most of the complaint list is NO LONGER
removed — 2K restored it in 2K24–2K26, so the source is the 2K26 files in
hand, not an old disc.

**Genuinely removed (wire the last game's form):**
- Diving finisher off a ladder (Frog Splash / Swanton / Super Stomp / RKO
  off ladder, incl. through a table) — last **2K20**, **returned in 2K25**
  (wire the 2K25 form). Gap 2K22–2K24.
- Break-Out Finisher (throw opponent through the steel-cage wall = instant
  cage win) — last **2K20**, never returned as a finisher (wall break is now
  damage-based).
- OMG Moments as a system (label, Skills/Abilities assignment, finisher-cost
  gate, 37 OMGs) — last **2K20**. Most spots survived as regular moves.
- Buried Alive — last full **SvR 2008**, Showcase-only in 2K16. Reuse the
  2K26 Casket win-check skeleton + gravesite/backhoe dressing.
- Championship Scramble — last **WWE '13**. Reuse 2K26 Iron Man timer +
  falls-tracking, add interim-champion state + leaderboard.
- Slobber Knocker (one health bar, survival) — last **2K14**. 2K14 recomp is
  the local lead (`~/workspace/bannon-sdks/wwe2k/wwe2k14-recomp`).
- First Blood — last **2K14** via Match Creator. Needs 2K14 files + a
  bleed-state win check; owner decides whether blood-win belongs in Bannon.
- Lumberjack — SvR era, exact last year unverified. Needs an SvR-era source.
- Create-A-Story / Story Designer — last **2K14**. Build on the 167-action
  Universe registry (the player-driven twin of Bannon Story Mode).
- Create-A-Finisher — last **2K14**. Chain up to 10 of Bannon's decoded
  2K26 clips.
- Create-A-Titantron — last **WWE '13**.
- Match Creator (custom match rules builder) — last **2K14**. Bannon Match
  Creator = 33-type registry + rule toggles + custom win-condition picker
  (rule values in undecoded `MatchCreatorTables.jsfb`, 73,280 B, Tier 0).
- 2K Towers — last **2K20**. Tower format survives inside 2K26 MyFaction
  (World Tour / Weekly Towers) — build Bannon towers on that, no old disc.
- Road To WrestleMania — last **WWE '12**. Fold its structure
  (per-superstar branching arcs, backstage roaming, mini-quests) into Bannon
  Story Mode, not a separate mode.
- Universe depth still removed: show intros, draft (last 2K17), interference
  (last 2K14), momentum choice — Bannon-original rebuild on the 167-action
  registry. Promos are RESTORED in 2K25 — pull from 2K26.
- GM Mode original depth (SvR 2006–08) vs MyGM (2K22+, stripped, expanded
  2K23–26) — pull MyGM from 2K26, original depth needs SvR sources.
- MyCareer free-roam / morality / own-name depth — last **2K18**. Pull the
  *systems* (free-roam hub, morality meter, branching choices, 15-year sim),
  not 2K's fixed stories.

**Restored — do NOT treat as removed, pull from 2K26 in hand:** Special
Guest Referee (2K24), Inferno (2K26), I Quit (2K26), 3 Stages of Hell
(2K26), Casket (2K24), Ambulance (2K24), Gauntlet ×3 varieties (2K24),
Advanced Create-An-Entrance (2K23), chain wrestling (2K25), Dumpster
(2K26, brand-new), steel-cage escape by door OR climb + pin/sub (2K26).
Cage-top finishers and paired ladder finishers were **never removed**
(verified in 2K22–2K25) — what was lost was the OMG prompt/cost, not the spot.

**Not in hand — must be acquired from the owner's own copies (no pirated
copies sought):** WWE '12, WWE '13, 2K14 full files, SvR 2006–2008, 2K15–2K20.
The 2K14/2K16 recomps in `~/workspace/bannon-sdks/wwe2k/` are the legal lead.

### 6d. Other wrestling games — fold-ins on top of 2K26

From `bannon-other-wrestling-games-survey.md` (2026-11-22). Ranked
combat-first. AKI N64 grapple engine is Rank 1 (GPL-3.0 recomps in hand:
VPW2Recomp, WWFNoMercyRecomp, VPWStudio MIT — `~/workspace/bannon-sdks/aki/`).
Def Jam FFNY 5 styles + Face Club arena (GPL-3.0). Fire Pro CPU Logic is
the best AI. TNA Ultimate X / Six Sides of Steel is the prize match type.
MDickie / Wrestling Empire resolver (PR #140) + universe. KoC2 shoot-rule
book. Tekken frame systems. HCTP grapple/body-part/weight. Urban Reign.
VPW2: 98 wrestlers, 14,118 moves, 6,291 clips, PR #128 open, 0 playable.
Buy list ~$69.46 (CPW $14.99 + WE $19.99 + RetroMania $19.99 + AAW $14.99)
— **nothing bought**. UPW: design reference ONLY, do NOT acquire/reuse its
animations/models/code (Insider Gaming Sep 2026 allegations).

### 6e. SDKs / engines on disk (free, in hand)

`~/workspace/bannon-sdks/`: AKI recomps, Def Jam/HCTP, Tekken, 2K14 BSD-3,
Godot 4.7.2, **Rapier 0.14.0 pinned — do NOT bump**, N64Recomp MIT,
PS2Recomp GPL-3.0. NOT built, NOT wired, no PR. PSXRecomp: PolyForm
Noncommercial 1.0.0, reference/build-machine only, NOT pulled. Euphoria /
Endorphin: cannot be bought/licensed by anyone at any price — equivalents
only (UE5 Physical Animation / Game Animation Sample, twin-body Rapier +
SIMBICON, Cascadeur free tier).

## 7. Where each thing is wired — per area (so it never needs re-describing)

| Area | What is attached to it (registry entry) |
|---|---|
| **Story Mode** | Showcase base (2K22–2K26, 85 core matches, 88 slots) → `StoryMaster` + `StoryModeConfig` + `STY_B<book>_<nnn>` chapters; video Flow/Seedance/Wan → `assets/story/cutscenes/` + `CUTSCENES.json`; voice Kokoro/TTSMaker/ElevenLabs-hero → `assets/story/audio/` + `VOICES.json`; RTR in-engine from book spots; menus = WWE chapter-select layout, Bannon images. Pick-a-character variable objectives: winner path = book path ("Relive"), loser path = alternate path to a win ("Change History", WHAT-IF cutscene, rejoins canon next chapter). |
| **Universe** | 2K26 167 `UNI_Action` actions + `UniverseData.jsfb` (238 KB, Tier 0 decode) + promos (2K25 restore) + show-intro MP4s per show (generated, §2) + draft/interference/momentum (Bannon-original rebuild on the 167-action registry). |
| **Island** | Quest markers 9374–9378 + medallions 9442–9445 + tarot cards 9446/9479–9485 (hidden props, Island not arena picker); backstage dressing (`2754_Goldberg_Backstage`, `9350_Arcade_Machine`); Level 99 Arena — own show/arena, choosable, in Island + story, inside SHINOBI preset. |
| **Arena creator** | 37 profiles + 5 hidden + 819 hidden props + 88 PropsSets; picker cap 20 → 128 prop points; free placement — MORE freedom than 2K26 (owner); steps default two 3-tread staircases at (+304.4, 0, ±304.4) cm; hex scale ×1.0 true scale, shrink gameplay rect to hex bbox (5.486 × 4.752 m). |
| **Show creator** | 9 Create-A-Show sections; `.showprofile` Bannon-defined (19 fields, no `.showprofile` in 2K); 7 Book 5 weeklies as template. Weekly show names + 6 canon companies are IN THE BOOKS — search, do not ask owner. |
| **Create-A-Superstar / Create-A-Finisher** | 2K26 moveset editor + decoded clips (97 landed, 169 decoded, 932 verified moves); Create-A-Finisher chains up to 10 clips (2K14 form); renders in-engine like 2K created people. |
| **Weapons / cages / match engines** | 13 weapon GLBs (20.5 MB) + 149 weapon-class props + 32 cage/structure props; `BANNON_WEAPONS_2K26.html` + `BANNON_CAGES.html` + `BANNON_MATCH_ENGINES.html` (live multi-man, entry-queue, object-win core, `node --check` clean); removed spots: diving ladder finisher (2K25 form), Break-Out Finisher (2K20 form), Buried Alive (Casket skeleton + gravesite/backhoe). |
| **Menus / HUD / UI art** | 8,073 UI paths, 83 screens, 48 tiles (31/48 mapped); menu images = Bannon portraits/arenas/belts/chapter art; HUD per 2K26 layout (verify the 2-meter / 1-momentum mismatch); Create-A-Titantron builder on the branding pipeline; own music import (`.pck`/`.wem` swap model). |
| **Branding / rebrand** | 17 brands × 20 images = 340 (97 done); gap-5 approved free-only (JCW→NETFED, GM Construct→PROVING GROUND, Nuketown→SANDLOT, do NOT buy Nuketown); Face Club → Shinobi Island Level 99 reskin (#39ff14 on #0a0a0a). |

## 8. Run sheet — land it in this order

1. **Decode Tier 0** (`MatchCreatorTables.jsfb` + `UniverseData.jsfb`,
   Batch A1, VM) — unlocks rule values for every restored type at once +
   the Match Creator builder + Universe data. One job, ~10 features.
2. **Append A0–A3** — first work moving live % off 0% (merged ≠ live is
   the biggest blocker; web-upgrade head is ~20 merges ahead of main
   `eb352e4` — append runs on a `muse/web-upgrade` checkout, then syncs
   to main).
3. **Weapons landing** — copy the 13 converted GLBs + 64/64 WebPs, don't
   re-convert; decimate cone (0046) + door (4412) first (each ~23% of the
   617k-tri budget).
4. **Cages** — Rev → HIAC → TLC `.cak` extraction (Aurora, VM; `unrar`
   first for RARv5; ERAS resume ~1.06 GB).
5. **Hidden props batch** — top 20 from the registry, `.mcd` → GLB →
   WebP → Rapier collider → picker (cap 128) → BOTH deploy lists.
6. **Branding** — re-make remaining 63 + 243 new images in batches of 4
   (HTTP 429), PIL-verified, at exact target px.
7. **Story Mode video + voice** — Flow hero intros + Seedance/Wan bulk,
   Kokoro bulk narration; one chapter / one proof / one PR.
   TXT grep first (turns "≥34" into the true match count).
8. **Removed features** — diving ladder finisher (2K25 form) + Break-Out
   Finisher (2K20 form) first, then Buried Alive, Create-A-Story on the
   167-action registry, Create-A-Finisher on the decoded-clip library.
9. **Merges** — #387 → #389 → #388 → #198 → #148 → #130 → #147, then
   the append; fresh `phone_play` census + `report.json` after each batch.

## 9. Still blocked / VM-only — exact next steps (not claimed as done)

- Repo clone / `gh` auth (no shell auth; `gh` installed, not logged in) —
  text PRs via GitHub connector, binaries via VM git push.
- `.cak` extraction (Aurora, Windows/VM; `unrar` first; ERAS resume ~1.06 GB).
- Tier 0 bf02 decodes (Batch A1, `jsfb-walk.js`, VM-only inputs).
- Sdb decode (12+6 encrypted, 0 decoded — blocks every name).
- Append A0–A3 + fresh `phone_play` census.
- 4,779/4,829 clips undecoded; 2K19 texture embed (resume lane running on
  owner go-ahead 2026-11-22 16:52 ET).
- GLB/binary git pushes (7 ring GLBs, weapons GLBs/WebPs, TNA #382 pieces,
  PR #389 GLBs).
- No OTTR `.txt` book file on disk — TXT grep/count needs a git-authed
  checkout or Drive copy.
- Old-game files not in hand (WWE '12, WWE '13, 2K14 full files, SvR
  2006–2008, 2K15–2K20) — owner's own copies only; 2K14/2K16 recomps are
  the local lead.

## Sources

- `bannon-story-mode-cutscene-videos.md` (Flow/Seedance/Wan, .bk2, volume math)
- `bannon-hidden-assets-unhidden.md` + `bannon-hidden-props-catalogue.md` +
  `bannon-hidden-systems-catalogue.md` + `bannon-hidden-arenas-catalogue.md`
  (819 props, 5 profiles, 8 .cak packs, 8,073 UI paths)
- `bannon-removed-features-ladder-cage.md` + `bannon-removed-features-modes.md`
  (last-game table, restored vs still-removed)
- `bannon-other-wrestling-games-survey.md` (AKI/Def Jam/Fire Pro/TNA/MDickie/KoC2)
- `bannon-story-mode.md` + `bannon-story-mode-showcase-base.md` +
  `bannon-story-mode-objectives-count.md` (Story Mode, 85 Showcase matches, ≥34 book matches)
- `bannon-branding/INDEX.md` + `bannon-branding-measurements.md`
  (97/340 images, canvases)
- `bannon-everything-wired-done.md` + `bannon-wiring-hidden-assets/` +
  `bannon-wiring-weapons-cages-mitb/` (draft bricks, PR #391, merge queue)
- Free TTS (2026-11-22): techraisal.com free-TTS round-up (Mar–Jun 2026
  vendor terms); yaps.ai 12-tool check (Oct 2026)
- Free image gen (2026-11-22): datacamp.com; genaipick.com; masaischool.com;
  scalopa.com (free tiers checked Nov 2026 — verify on vendor pages before relying)
