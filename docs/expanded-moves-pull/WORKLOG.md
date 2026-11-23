# WORKLOG — Expanded Moves Pull (Backyard Wrestling / Urban Reign / Def Jam)

Mars order 2026-11-20 ~09:49: pull moves and animations from backyard wrestling
games, Urban Reign, and Def Jam into Bannon as grapples and strikes. Scope it,
pull the pre-made parts first. Workdir: `~/workspace/expanded-moves-pull/`.

Rules: pre-made parts first (GitHub repos+releases first, then modding
communities, decomps/recomps, wikis/FAQs, archive.org). Document every search.
No ROMs/ISOs/whole-game binaries in this workdir or any repo. No repo pushes
(parent handles pushes via the sweep). No paid spending. Running lanes'
workdirs are read-only (koc2-english/work/m3, toukon-english M2 work,
koc2-vpw2-moveside/anim-side-by-side, moveset-library-2k,
predecoded-rule-rollout). Bannon 3D rule: ALL Bannon moves must be 3D
animations — all games in scope are 3D, so their animations qualify.

## 2026-11-20 ~09:55 — Setup + foundational reads
- Read `~/workspace/custom-skills/pre_made_parts_first/SKILL.md`.
- Read `~/workspace/koc2-vpw2-moveside/SOURCES.md` + `sources/aki/SOURCES.md`
  (116 MB AKI hunt: AKI-Club/vpw2 decomp, VPWStudio MIT, Marty Monero AKI
  move-format doc, snesmaster40 VPW2 move list, Default VPW2 Movesets pack,
  AKI Anvil web tool). These are the AKI resources the Def Jam work builds on.
- Created workdir + `sources/`, `notes/` dirs.
- GitHub MCP notes: `search_code` takes `query` (not `q`); first
  `search_repositories` call hit a transient GitHub API 502 — retry.

## Searches (per pre_made_parts_first: what was searched, what was found)
<!-- entries appended as the hunts run -->

## 2026-11-20 ~09:55–10:05 — Urban Reign
- Read `~/workspace/bannon-glb-copy/western-heart/teardown/TEARDOWN-PART-C-URBAN-REIGN.md`
  in full (299 lines, dated 2026-11-07; western-heart HEAD 3334ebf). Teardown
  rated ~95% complete: 285 motion banks / 3,357 motions; 72 fighters; 31 with
  native animation; 484 move names proven; 402 unproven. Local copies verified
  in `~/workspace/wrestling-full-pull/other-games/urban-reign/` (docs, motion
  `*.gyu` shared pools, `tools/` incl. `ur_decode.py`, `ur_gyu.py`,
  `ur_bank_convert.py`, `ur_name_bridge.py`, `ur_motdat_info.py`;
  `brutal-fist/ur-banks.json`). `urban-reign-named-moves.json` verified: 1,151
  moves (484 named + 667 unnamed), 31 fighters, + 829 shared general-pool
  motions in `anim-banks/`.
- GitHub MCP `search_repositories` "urban-reign": 5 results.
- GitHub API: `thiagordsfx/urban-reign-recomp` (GPL-3.0, 87 stars, v1.4.1
  Oct 29 2026) — CLONED OK to `sources/urban-reign-recomp/` (27 MB, the only
  clone that worked). README + modsdk README read.
- Web search "Urban Reign modding": found `Jasonafex/urban-reign-redux`
  (23 stars, NO LICENSE, v0.5 Oct 28 2026). Did NOT download the 2.67 GB
  Google Drive all-in-one package (full commercial game).
- GitHub MCP search for Urban Reign in game-reverse-engineering repo:
  0 results, incomplete_results=true (repo too big for the MCP tree API).

## 2026-11-20 ~09:55–10:05 — Def Jam (Vendetta / FFNY / Icon)
- GitHub API search "defjam": 37 results. "def+jam+vendetta": 2.
  "def+jam+icon": 2.
- `jcsix694/def-jam-vendetta-recomp` (GPL-3.0, 57 stars, v0.6.2 Nov 6 2026):
  clone FAILED (disk quota EDQUOT). 7 files pulled via raw.githubusercontent.com
  (README, CHANGELOG, LICENSE, tools/setup_game.py, tools/prepare_disc.py,
  tools/make_config.py, standard/mod.json). `standard/` dirs listed via API:
  moves/ 18 entries, wrestlers/ DABO + S-WORD, arenas/ THE FACE CLUB SIX SIDES.
- `vyanhursky/DefJamFFNY-recomp` (MIT, 274 stars, v1.2.0 Nov 19 2026): clone
  FAILED (quota). 28 files pulled via raw (~444 KB): full `docs/research/`
  animation-format docs + fighter-mod docs + LICENSE + README. LICENSE fetched
  and verified MIT (GitHub API NOASSERTION was a detection miss).
- `comoria08/defjam_recomp` (MIT, 31 stars): clone FAILED (quota). README +
  LICENSE pulled. `vh-ssantos/DefJam-xbox-RE` (MIT, 11 stars): clone FAILED
  (quota). README + notes/hd-rea.md + LICENSE pulled.
- Others noted, not pulled: `R-drg/defjam-sw` (13 stars), `PotatoRecomp/
  DefJam-FFNY-Android` (15 stars), `datfooldive/DEFJAM-XBERecomp-Linux`
  (7 stars), `elripalda/defjam-ps5`, `Cwf1997/defjamvendetta` (0 stars, 1 KB,
  effectively empty).
- Web search "Def Jam extraction": found the Fandom Blazin' Moves table —
  read in full, transcribed to `sources/defjam/blazin-moves.md` (Vendetta 41
  fighters × 2 = 82; FFNY 68 entries; Takeover 67).
- Web search "Def Jam moves WWE 2K port": CONFIRMED GORILLA Modding Tools
  Patreon "Def Jam Finishers Pack for WWE 2K26" (8 finishers, paid) + YouTube
  video crediting @MrCreeperHD. NOT pulled (paid, no paid spending allowed).
- Witedawg Vendetta Movelist FAQ v0.75 (GameFAQs, direct.txt mirror) pulled:
  `sources/defjam/faqs/vendetta-movelist-witedawg.txt` (51 KB).
- `PercAngle312/Icon-Recomp` (Def Jam Icon, 0 stars, no license,
  playtest-stage) — noted, low priority. `FantasticPanic/Fighter_prototype`
  unrelated.
- NOTE: two `browser.open` results (Def Jam recomp project pages) were flagged
  by a system prompt-injection check — used as fact sources only; no
  downloads/installs followed from them. One `exec` result (git clone run)
  failed an execution-risk check — clones are read-only; nothing built or
  executed.

## 2026-11-20 ~09:55–10:05 — Backyard Wrestling
- GitHub API search "backyard wrestling": 4 results, ALL irrelevant (0-star
  main-menu repo, two SFML 2D games, a Django app for a real backyard league).
  No extraction/modding work on GitHub.
- Web searches (3 rounds incl. Xentax/Models Resource): found ResHax community
  work by Henchman800 + AlbinoLeopard (PS23DFormat): GAMEDATA.WAD archive
  (PS2 + Xbox); QuickBMS WAD unpacker (file 2767), texture extractor (2768),
  static mesh extractor (2769), skeletal mesh extractor (Blender 2.49b).
  File pages opened (descriptions only — download links not captured in the
  page text). Models Resource has nearly all BYW1+2 models (Henchman800,
  2022–2024). Animation gap identified: `.rtt` format + debug-menu animation
  player (Henchman800 quote). Thread (SOLVED) on level meshes:
  reshax.com/topic/18205 (submesh offsets solved by DKDave Aug 2025).
- Move counts from FAQs/manuals: BYW1 31 wrestlers / 23 styles / 7 levels
  (DragonLord893 GameFAQs FAQ v1.0); BYW2 CAW moves + 25 supermoves
  (GameSpot preview; MysticWeirdo GameFAQs strategy guide §4.8 Moves).

## 2026-11-20 ~10:06–10:15 — ResHax downloads + GameFAQs FAQs (Wayback)
- ResHax `?do=download` curl attempts for files 2767/2768/2769: all returned
  "Sign In" HTML pages (2767: HTTP 200 ~96 KB; 2768: HTTP 403; 2769: HTTP 200
  ~96 KB). **Downloads are login-gated. No account created, no login
  attempted — flagged to parent as BROWSER-GATED.** HTML files deleted.
  Skeletal-mesh script's file-page URL not captured (listed on Henchman800's
  ResHax content page).
- Wayback Machine CDX + fetch (GameFAQs bot-walls direct curl):
  - Gorfus FFNY "Style Combination Movesets" (FAQ 32840): captures
    20190206, 20240213, 20250720 — fetched latest (20250720140636) →
    `sources/defjam/faqs/ffny-style-combination-movesets-gorfus.txt` (29 KB).
  - DragonLord893 BYW1 FAQ (FAQ 32652): capture 20190126031456 → `sources/
    backyard-wrestling/faqs/byw1-faq-dragonlord893.txt` (26 KB).
  - MysticWeirdo BYW2 Strategy Guide (FAQ 38263): capture 20190205113446 →
    `sources/backyard-wrestling/faqs/byw2-strategy-guide-mysticweirdo.txt`
    (147 KB). Body verified: §4.8 Moves present.
  - SuperTriforce Ultimate Muscle Move List (FAQ 72393): capture
    20190225125912 → `sources/aki/faqs/ultimate-muscle-move-list-supertriforce.txt`
    (74 KB).
  All extracted from archived HTML with a Python html.parser text extractor;
  provenance headers in each file.

## 2026-11-20 ~10:06–10:15 — FULL AKI CATALOGUE (follow-up)
- Browser search "AKI Corporation syn Sophia list of games developed
  wrestling": Wikipedia syn Sophia games list (primary source) + MobyGames
  (29 credited games) + GameSpy + Nintendo Fandom. Base catalogue built from
  Wikipedia's list; cross-checked against the others.
- Browser search "AKI Corporation K-1 Fighting Illusion PlayStation game":
  K-1 games are by **Daft Co.** (Wikipedia: K-1 The Arena Fighters, K-1
  Revenge, K-1 Grand Prix all list Developer: Daft). NOT AKI.
- Browser search "Ultimate Fighting Championship Dreamcast 2000 developer AKI
  Corporation": UFC Dreamcast is by **Anchor Inc.** (DC), Opus (PS1), Fluid
  Studios (GBC) — Wikipedia, VGChartz, Metacritic, gamesdatabase all agree.
  NOT AKI. Absent from Wikipedia's syn Sophia list.
- Browser search "Animastar Dreamcast AKI wrestling engine game": Animastar
  is AKI (DC, Jun 15 2000, JP only, self-published) but a monster
  raising/RACING game, not combat. Excluded as a move source. Also found:
  WCW Mayhem 2 / WCW 2000 (PS2) was to be developed by AKI, canceled; its
  engine was recycled for Def Jam Vendetta.
- Browser search "Ultimate Muscle Legends vs New Generation GameCube AKI
  engine wrestling": AKI, GC, JP Nov 22 2002 / NA Jun 5 2003, Bandai.
  "Streamlined No Mercy engine" (homeofprowrestling); "N64 wrestling engine
  given an anime licence" (nostalgiabit); "based on the AKI engine"
  (SuperTriforce FAQ). 30+ characters, CAW up to 40, KO-only. GameFAQs move
  list exists (SuperTriforce, FAQ 72393) — pulled via Wayback (see above).
- Browser search "Kinnikuman Muscle Grand Prix AKI PlayStation 2 arcade
  wrestling game engine": MGP series verified (Arcade System 256 Mar 15 2006,
  16 wrestlers; Max PS2 Jul 27 2006, 33 wrestlers; MGP2 Arcade Jun 21 2007;
  MGP2 Tokumori PS2 Sep 25 2008). NEW Virtua-Fighter-style engine (4-button,
  meters, motion inputs, juggles), NOT the grapple engine (LaunchBox).
  Galactic Wrestling (PS2 2004): "built on the grappling engine AKI made for
  the N64 games" (nostalgiabit).
- browser.open https://www.nostalgiabit.com/companies/aki (full 26-title list):
  cross-check vs Wikipedia. FOUND: two Toukon Road games listed under AKI —
  **wrong** (see next entry). OMITS vs Wikipedia: World Fishing, arcade MGP
  games, SimCity DS/2, all syn Sophia post-2009 (Kurohyō, Style Savvy,
  Fitness Boxing 3). Lists MGP2 Tokumori genre as "Racing" (data error).
  Do not trust this page for developer attribution.
- Browser search "Toukon Road Brave Spirits Nintendo 64 AKI Hudson wrestling
  game": Toukon Road 1 (Jan 4 1998, 16 wrestlers) + Toukon Road 2 (Dec 26
  1998, 26 wrestlers) are by **Yuke's** (Hudson Soft) — Giant Bomb,
  BoardGameGeek ×2, TheSportster, J&L Game, TheGamesDB, SmackDown Hotel all
  agree. NOT AKI. They belong to the Yuke's/Toukon family.
- GitHub API searches (unauthenticated, 7s sleeps between queries):
  - "animastar": 3 results, all irrelevant (Hexo theme, web animation
    framework, empty site). No extraction work.
  - "kinnikuman": 5 results. One relevant: `snake759494/
    kinnikuman-muscle-grand-prix-2-tokumori-ps2-korean-patch` (0 stars,
    Korean text patch for MGP2 Tokumori PS2 SLPS-25881, ~3,060 strings —
    text only). Rest irrelevant.
  - "toukon+road": 0 results.
  - "ultimate+muscle": 67 results, top 5 all irrelevant (fitness/typing
    apps). No game extraction work.
  - "wcw+vs+the+world": 0 results. No GitHub work.
  - "ready+2+rumble": 7 results, all irrelevant (web rebuild of original
    R2R, school project, etc.). No Revolution extraction.
  - "kurohyo": 13 results. **REAL FIND:** `mosamadeeb/kurohyo_lib`
    (MIT, 3 stars, updated 2023-11-29) — "Library for reading Kurohyo 1
    and 2 file formats" — ELPK containers, `pose` animations, models,
    skeletons; + `mosamadeeb/kurohyo_elpk_blender` (6 stars, Blender
    addon); + `artart78/kurohyou2` (fansub scripts). README pulled to
    `sources/aki/kurohyo/kurohyo_lib-README.md`.
  - "def+jam+takeover": 1 result — `MODZARF/Def-Jam-Fight-For-NY-
    The-Takeover---Traduccion-al-Espanol-PSP-` (0 stars, Python tool,
    98% Spanish text patch). Text-only.
  - "galactic+wrestling": 3 results. `MESKH4H4/Galactic-Wrestling-
    Featuring-Ultimate-Muscle` (0 stars, 35 MB, Jul 29 2026) checked via
    API: README.md + comparacoes/ + index.html — a Portuguese comparison
    website, NOT extraction. Other two are unrelated games.
- Browser search "\"WCW vs. the World\" PlayStation modding extraction
  moves": 60 wrestlers, 30–40 moves each (Lutris box copy); full
  per-wrestler move lists as FAQs (Donovan Keith / DragonFly Moon,
  GameFAQs + musee-des-jeux-video PDFs; QUE124 FAQ). No format work found.
- Browser search "Ready 2 Rumble Revolution Wii modding extraction models
  animations": AKI Corp USA, Wii, Mar 17 2009, Atari; 18–20 caricatured
  boxers; no extraction/modding work found anywhere (press/marketing only).
- Browser search result note: one earlier batch (exec + browser.open +
  browser.search) was interrupted without durable result and was redone in
  full; no data was lost. The old background quota/du exec (started ~09:57)
  was killed (SIGTERM) after ~17 min with no output — no longer needed given
  the AGENTS.md quota note.

## 2026-11-20 ~10:15 — Deliverables written
- `INVENTORY.md` — per-game inventory + full AKI catalogue (§4).
- `NEXT-STEPS.md` — concrete fresh-decoding plan (tiers 0–3). No heavy
  decoding started.
- `PROVENANCE.md` + `SHA256SUMS` — per-file provenance + manifest.
- `sources/defjam/blazin-moves.md` — full Blazin' Moves transcription
  (Vendetta 82, FFNY 68, Takeover 67). Recount note: FFNY is 68 entries
  (67 named + Hero "Various") — an earlier count of 67 was off by one;
  the fresh count from the re-fetched table is 68.
- Total pulled: 47 files via curl + 1 clone (urban-reign-recomp, 27 MB).
  No ROMs/ISOs/whole-game binaries.
