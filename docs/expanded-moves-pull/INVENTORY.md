# Expanded Moves Pull — INVENTORY

**Date:** 2026-11-20
**Ordered by:** Mars (2026-11-20 ~09:49) — pull moves and animations from
Backyard Wrestling, Urban Reign, and Def Jam into Bannon as grapples and
strikes. Follow-up (~10:04): add the FULL AKI catalogue.
**Method:** pre-made parts first (Mars's standing rule) — GitHub repos +
releases searched first, then modding communities, then FAQs/wikis. Every
search is logged in `WORKLOG.md`. No ROMs/ISOs/whole-game binaries
anywhere in this workdir. No repo pushes from this task.
**Workdir:** `~/workspace/expanded-moves-pull/`

## Bannon's 3D rule

ALL Bannon moves must be 3D animations (Mars, 2026-11-20 ~09:14). Every
game in this inventory is a 3D game, so its animations qualify. The only
2D-only AKI titles (Animastar GB, Game Boy Color) are flagged in §4 and
excluded as animation sources — they contribute move DATA at most.

## Mars's naming rule for pulled moves

Pulled moves KEEP their original names. The same name in multiple games
is disambiguated by source game ("KoC2 Elbow" / "VPW2 Elbow", numbered
if needed). No two moves share a display name.

---

## 1. Urban Reign (Namco, PS2, 2005) — ALREADY DECODED

**Status: no fresh decoding needed. Remaining work is Bannon-side wiring.**

A full teardown already exists in western-heart
(`teardown/urban-reign/`, rated ~95% complete — highest in the coverage
matrix), dated 2026-11-07. Local copies under
`~/workspace/wrestling-full-pull/other-games/urban-reign/`.

### What it has

| Item | Count |
|---|---|
| Motion banks / searchable motions | 285 banks / 3,357 motions |
| Fighters (char001–char072, textured GLBs) | 72 |
| Fighters with native animation embedded in game GLBs | 31 |
| Move names PROVEN (Phase-5 gate, max deviation ≤0.10 mm) | 484 |
| Move records unproven | 402 (307 identified only in another fighter's bank; 92 with no bank in the shipped disc; 3 borderline over the gate) |
| Total moves in `urban-reign-named-moves.json` | 1,151 (484 named + 667 unnamed) |
| Shared general-pool motions (`anim-banks/`) | 829 |
| Fighters that are proxy-only (no native animation) | 41 |
| P1 records with NO source bank in the shipped disc (jump kicks, double air kick) | 5 — only a live emulator capture could source them |

- Names are annotated as `motdatName` in `game/assets/movesets/ur-charNNN.json`.
- Unnamed clips keep their `ur_mNNN` clip id and `ur_name: null` — never guess a name.
- Sample named moves: `cbco_bckrariat` (ur_m000, 71 frames),
  `cbco_dwngnuke_asi_y` (ur_m004, 20 frames).
- Tools already exist locally: `ur_decode.py`, `ur_gyu.py` (motion-bank
  decoder), `ur_bank_convert.py`, `ur_name_bridge.py`, `ur_motdat_info.py`;
  `brutal-fist/ur-banks.json` is the source of the named-moves JSON.
- Combat system (from the teardown): Circle = strike (3-press string,
  third hit juggles), Triangle = grapple (low/high/air grapples, counters,
  reversals, each with its own animation per character), Square = timed
  dodge/deflect (no block button), R1 = target lock, X = run/wall run-up
  into diving strikes/grapples. SPA meter: Circle+Triangle (neutral =
  knockback, Up = big slow charged attack, Left/Right = multi-hit combo,
  Down = status buff). Double-Team Attacks with AI partner
  (launch-and-catch slam). 30+ weapons, destructible environments,
  body-region damage. Unlockable SPAs include wrestling moves (running
  powerbomb, stunner, leg whip, mid-air powerbomb). Tekken guests Paul
  Phoenix and Marshall Law.

### What is NOT decoded

- Stage geometry (7 stage PPKs) — not decoded.
- Mission `.bin` field layout — unknown.
- VGS tile payload — undecodable (layout reference only).
- Per-fighter assignment of the 829 general-pool motions — still owed
  (runtime capture is the Phase-4 spec).

### What blocks Bannon wiring

1. **Missing bone map** (see `tools/moves/ur_bank_to_bannon.py`) — the
   named-moves JSON `_note` says conversion is blocked on it.
2. **Subset decision is Mars's call (D3)** — which of the 1,151 moves go in.
3. **Names staged verbatim as data (D5)** — Mars decides verbatim vs
   Bannon-rename.

### Pre-made parts found (this task)

- `thiagordsfx/urban-reign-recomp` — **GPL-3.0**, 87 stars, v1.4.1
  (Oct 29, 2026), PS2Recomp-based, USA SLUS-21209, 60 FPS, up to 8
  players. **Cloned to `sources/urban-reign-recomp/` (27 MB)** — the only
  clone that worked (local disk quota blocked the rest). Has `modsdk/`
  (mod = one DLL/`.so`; pnach patches, PS2 memory read/write,
  `on_frame` callback) and `mods/CoopTool`. Value for Bannon is
  secondary — the teardown already covers moves far deeper; its source
  documents code layout.
- `Jasonafex/urban-reign-redux` — 23 stars, **NO LICENSE file**, v0.5
  (Oct 28, 2026). "More fighters, revised movesets, new voices, music
  and menus." **Do NOT download the all-in-one 2.67 GB Google Drive
  package — it is a ready-made modded disc (full commercial game).**
  The Mod Manager + Editor route (GitHub release v0.5.0) is lawful only
  with an owned USA ISO. Redux's value is methods/measurements (grounded
  idles, skeleton repairs, string-connection fixes), not its disc.

---

## 2. Def Jam

Def Jam Vendetta + Fight for NY are **AKI Corporation** games — same
engine family as VPW2 / WWF No Mercy (see §4). Def Jam Icon is NOT AKI
(EA Chicago) and is scoped separately below.

### 2a. Def Jam Vendetta (GC/PS2, 2003, AKI + EA Canada)

| Item | Count |
|---|---|
| Characters (manual) | 44 |
| Moves claimed (manual) | "over 1,500 varying moves" |
| Blazin' moves (Fandom table, US release) | 82 (41 fighters × front + rear) |
| JP-only fighters (from recomp) | S-WORD (Kross' Ova Zan), DABO (Hitman's License) |

- Full Blazin' table transcribed to `sources/defjam/blazin-moves.md`.
- Move-list source pulled: Witedawg's Movelist FAQ v0.75 (GameFAQs) →
  `sources/defjam/faqs/vendetta-movelist-witedawg.txt` (51 KB). Covers
  all fighters (Heroes Briggs/Spider/Tank/Proof at levels 1–3, 12 Def Jam
  artists, rest of roster).
- Manual says 44 characters; the Fandom table's 41 + JP-only S-WORD and
  DABO = 43; the 44th is unaccounted for — do not guess.
- **Recomp — the big pre-made part:** `jcsix694/def-jam-vendetta-recomp`
  — **GPL-3.0**, 57 stars, 61 MB, v0.6.2 (Nov 6, 2026), PS2 USA
  SLUS-20639 via PS2Recomp + paraLLEl-GS (Vulkan). **Clone FAILED
  (disk quota)** — full repo available on the Oracle VM later. Its
  **mod kit + Blender plugin** is the prize: wrestlers with their own
  models, skins, attires, movesets, animations, voice lines; "your own
  animations: moves, intros, victories and taunts, posed frame by frame,
  with their own sounds and cameras" — the project has reverse-engineered
  the animation format well enough to AUTHOR new animations. Also built
  in: **six-sided ring** (THE FACE CLUB SIX SIDES — note: a six-sided
  ring mod for 2K26 is a named Bannon target), cage match, JP-version
  content, camera styles incl. WWF No Mercy, match-speed options incl.
  No Mercy's pace. `standard/moves/` has 18 entries (BIG BANG, BIG HOMER,
  CUTTING EDGE, DABO BLAZIN' TAUNT, DABO CROUCHED TAUNT, DABO INTRO,
  DABO TAUNT, DABO VICTORY, DEVIL MAY KRY, FLYING ZERO, HITMAN'S LICENSE,
  KROSS' OVA ZAN, S-WORD BLAZIN' TAUNT, S-WORD CROUCHED TAUNT, S-WORD
  INTRO, S-WORD TAUNT, S-WORD VICTORY, SUCKER BALL STOMP);
  `standard/wrestlers/` = DABO, S-WORD; `standard/arenas/` = THE FACE
  CLUB SIX SIDES.
- Files pulled (via raw.githubusercontent.com):
  `sources/defjam/vendetta-recomp-jcsix694/` — README.md, CHANGELOG.md,
  LICENSE (GPL-3.0), `tools/setup_game.py`, `tools/prepare_disc.py`,
  `tools/make_config.py`, `standard/mod.json` (7 files, ~152 KB).
- `Cwf1997/defjamvendetta` — 0 stars, 1 KB, MIT, "a decompilation
  project of Def Jam: Vendetta for PS2" — effectively empty; noted only.

### 2b. Def Jam: Fight for NY (GC/PS2/Xbox, 2004, AKI + EA Canada)

| Item | Count |
|---|---|
| Fighting styles | 5 (Streetfighting, Kickboxing, Martial Arts, Wrestling, Submissions) |
| Three-style combinations | 30 |
| Blazin' moves (Fandom table) | 68 entries (67 named fighters + Hero "Various") |

- Move-list source pulled: Gorfus's GameFAQs FAQ "Style Combination
  Movesets" (Xbox, v1.1, 2004) documents all 30 combinations →
  `sources/defjam/faqs/ffny-style-combination-movesets-gorfus.txt`
  (29 KB, via Wayback Machine capture 20250720140636 — GameFAQs
  bot-walls direct fetch).
- Blazin' moves can be purchased at Stapleton Athletics in story mode.
- **Recomps (all MIT — LICENSE files fetched and verified; the GitHub
  API's NOASSERTION was a detection miss):**
  - `vyanhursky/DefJamFFNY-recomp` — **MIT** (© 2026 Vlad Yanhursky),
    **274 stars**, 78 MB, v1.2.0 (Nov 19, 2026), Xbox USA via xboxrecomp
    toolchain, Windows/macOS/Linux/Steam Deck. Site:
    https://vyanhursky.github.io/DefJamFFNY-recomp/ — **Clone FAILED
    (disk quota).** Its `docs/research/` is the **animation-format gold
    mine** — full RE of the FFNY animation system. Also fighter-mod
    support (v1.2.0), `docs/fighter-mod-authoring.md`, roadmap incl.
    custom fighters/stages/modes and a "Def Jam: The Takeover
    expansion". Discord: discord.gg/xNvBs23ZBw.
  - `comoria08/defjam_recomp` — **MIT**, 31 stars, 4 MB, French project,
    Xbox USA, `.mod` file support (zip with `mod.ini`), Vendetta
    characters / Blazin' Moves mods shown on YouTube. Clone FAILED
    (disk quota).
  - `vh-ssantos/DefJam-xbox-RE` — **MIT**, 11 stars, 915 KB,
    XboxXBE-Recomp, Portuguese README, Direct3D 12. Its `notes/` are
    HD-texture notes, NOT game-format RE; `tools/` has generic Xbox
    tooling. Clone FAILED (disk quota).
  - Others (not pulled): `R-drg/defjam-sw` (13 stars, Switch/Linux),
    `PotatoRecomp/DefJam-FFNY-Android` (15 stars),
    `datfooldive/DEFJAM-XBERecomp-Linux` (7 stars),
    `elripalda/defjam-ps5` (PS5 remaster built on vyanhursky's).
- Files pulled from vyanhursky (28 files, ~444 KB) to
  `sources/defjam/ffny-recomp-vyanhursky/`: `docs/research/` — README,
  fighter-animation-bank-records, -curve11, -curves-18-19, -curves-20-21,
  -output-context, -quaternion-codec, -scalar-codec, -type13,
  -vector-codec, fighter-authored-animation, fighter-behavior-definitions,
  fighter-behavior-registration, fighter-blazin-registration,
  fighter-m2-motion-audit, fighter-motion-adapter-abi,
  fighter-motion-core-table-audit, fighter-motion-table-capacity,
  fighter-mod-m1-m2, workshop-retail-movesets, combat-telemetry,
  disc-layout; `docs/` — fighter-mod-authoring, fighter-mod-support,
  fighter-capabilities, fighter-mod-acceptance; plus LICENSE + README.
  Notable unpulled items (for later if needed):
  `fighter-mod-runtime-2026-11-02.md` (108 KB),
  `fighter-mod-handoff-2026-11-07.md` (45 KB), `fighter-m1-loader-audit`,
  `fighter-m1-render-audit`, `PROGRESS.md` (250 KB, repo root).
- Files pulled from vh-ssantos: README.md, `notes/hd-rea.md`, LICENSE.
  From comoria08: README.md, LICENSE.

### 2c. Def Jam → WWE 2K ports CONFIRMED (proves the pipeline exists)

GORILLA Modding Tools Patreon, "Def Jam Finishers Pack for WWE 2K26"
(posted ~Oct 24, 2026) — **PAID**, 8 finishers: Pushover, Balls to the
Wall, Hostility, Over Hard, Pogo Stick, Swing Time, Tumbling Act,
Flatline. "Real Def Jam animation, frame for frame." Distributed via
Discord #patreon-mods, install via Gorilla Mod Manager. YouTube video
"WWE 2k26 Def Jam Vendetta/Fight For NY Blazin Moves Mods (8 Finishers)"
credits @MrCreeperHD (Swing Time = Ghostface Killah, Tumbling Act =
Chukklez, Over Hard = Custom, Pogo Stick = Custom, Pushover = Capone,
Hostility = Havoc, Balls To The Wall = Redman, Flatline = Cruz).
**NOT pulled — paid, and no paid spending is allowed.** Recorded as proof
the Def Jam anim → 2K conversion path works. Relevant: the
moveset-library-2k lane finished SPEC.md 2026-11-20 ~09:57 (791 lines,
from real 2K26 files: 14,999 CAMMoveData records, 8,167 move IDs, 673
wrestlers × 358 slots; `.jsfb` = FlatBuffers decoded from scratch) — so
2K's move format is now decoded, which is the bridge format for any
Def Jam→2K work.

### 2d. Def Jam: Fight for NY: The Takeover (PSP, 2006, AKI)

- 67 Blazin' entries (same list as FFNY except Suspect = N/A).
- GitHub: `MODZARF/Def-Jam-Fight-For-NY-The-Takeover---Traduccion-al-Espanol-PSP-`
  (0 stars) — Python tool applying a 98% Spanish text-translation patch.
  Text-only, but proves PSP file access.
- vyanhursky's FFNY recomp roadmap includes a "Def Jam: The Takeover
  expansion" — future pre-made part to watch.

### 2e. Def Jam Icon (PS3/Xbox 360, 2007, EA Chicago) — NOT AKI, low priority

- Different engine (EA Chicago). `PercAngle312/Icon-Recomp` — 0 stars,
  26 KB, **no license**, playtest-stage Xbox 360 recomp via ReXGlue SDK,
  updated 2026-11-14. Very early. Scope separately; lowest priority in
  this inventory.
- (`FantasticPanic/Fighter_prototype` is an unrelated 2019 prototype.)

---

## 3. Backyard Wrestling 1 + 2 (PS2/Xbox, Paradox Development / Eidos)

Engine: Paradox's proprietary "Enviro-Mental" engine. **No extraction /
modding work on GitHub at all** (GitHub API search "backyard wrestling"
2026-11-20: 4 results, all irrelevant — a 0-star main-menu repo, two
SFML 2D games, a Django app for a real backyard league).

### 3a. Backyard Wrestling: Don't Try This at Home (2003)

| Item | Count |
|---|---|
| Wrestlers | 31 |
| Styles | 23 (15 named) |
| Move categories | Styles / Throws / Slams / Aerial Throws / Aerial Slams / Finishers |
| Levels | 7 |

- Move DATA pulled: DragonLord893 GameFAQs FAQ v1.0 (2004) →
  `sources/backyard-wrestling/faqs/byw1-faq-dragonlord893.txt` (26 KB,
  via Wayback capture 20190126031456).
- Hidden Palace prototype note: BYW1 prototype (Jul 13, 2003) CAW moves
  "are named after actual wrestling moves which were strangely re-edited
  for release" — the prototype names may be the real wrestling names.

### 3b. Backyard Wrestling 2: There Goes the Neighborhood (2004)

- CAW with customizable moves per category (grappling, jump, dash,
  ground attacks); **25 supermoves** (finishers) to choose from
  (GameSpot preview).
- Move DATA pulled: MysticWeirdo FAQ/Strategy Guide (GameFAQs Xbox FAQ
  38263) → `sources/backyard-wrestling/faqs/byw2-strategy-guide-mysticweirdo.txt`
  (147 KB, via Wayback capture 20190205113446; §4.8 Moves).

### 3c. Pre-made parts (ResHax community — LOGIN-GATED, not downloaded)

Main archive is **GAMEDATA.WAD** (PS2 + Xbox). Scripts by Henchman800 +
AlbinoLeopard (PS23DFormat), on ResHax
(`https://reshax.com/files/category/3-scripts/`):

| Script | ResHax file page | Status |
|---|---|---|
| BYW 1/2 — unpack GAMEDATA.WAD (QuickBMS, all versions PS2 + Xbox) | `https://reshax.com/files/file/2767-backyard-wrestling-12-unpack-gamedatawad/` | Login-gated |
| BYW 1/2 — extract Textures (BMS + Noesis, .TEX, all PS2 versions) | `https://reshax.com/files/file/2768-backyard-wrestling-12-extract-textures/` | Login-gated |
| BYW 1 — extract static Mesh (.MESH → .3ds with UVs) | `https://reshax.com/files/file/2769-backyard-wrestling-1-extract-static-mesh/` | Login-gated |
| BYW 1/2 — extract skeletal Mesh (Blender 2.49b Python, wrestlers + NPCs, PS2; Xbox not fully tested), v1.0.0 | Listed on Henchman800's content page (`https://reshax.com/profile/10596-henchman800/content/`); file-page URL not captured | Login-gated |

- Direct curl of the Invision `?do=download` pattern returned "Sign In"
  pages for all three (2767: HTTP 200 HTML; 2768: HTTP 403; 2769: HTTP
  200 HTML). **Downloads require a ResHax account. No account was
  created and no login was attempted — flagged to the parent as
  BROWSER-GATED.** The scripts are small (QuickBMS/BMS/Blender Python)
  and would be the first thing to grab once a login is available.
- Thread (SOLVED):
  `https://reshax.com/topic/18205-backyard-wrestling-1-2-level-mesh-mesh-help-needed-with-submesh-positionrotation/`
  — level files: 11 files per level (e.g. 96.MESH, magic "2EMP", 450
  submeshes; 97–100.DATA unknown blocks); submesh offset floats solved
  by DKDave Aug 2025.
- **Models Resource has nearly all BYW1+2 models** (Henchman800,
  2022–2024): characters, CAW parts, weapons, map objects, NPCs, in
  .dae/.obj + textures.
- **Animation is the gap:** per Henchman800, "animations seem to be
  used per level as well. the games debug menu has an animation player
  and must be drawing the info from the .rtt file within the map folder."
  No community animation extraction exists yet — **the .rtt format +
  debug-menu animation player is the fresh-work lead for BYW animations**
  (see NEXT-STEPS.md). The format work may also apply to X-Men: Next
  Dimension and Mortal Kombat: Shaolin Monks (the only other Paradox
  PS2 games; Shaolin Monks also uses GAMEDATA.WAD).

---

## 4. THE FULL AKI CATALOGUE (follow-up, Mars 2026-11-20 ~10:04)

Every AKI Corporation / syn Sophia combat game — wrestling, MMA,
boxing, fighting — anything with moves/animations Bannon could pull.
Verified against Wikipedia (syn Sophia games list), MobyGames, GameFAQs,
and Giant Bomb. **Known starting points were verified, not trusted:**
two of them turned out NOT to be AKI (see §4c).

Company history: founded June 19, 1995 as **The Man Breeze** (1995–1997),
renamed **AKI Corporation** (1997–2007), renamed **syn Sophia, Inc.**
(April 1, 2007). Ready 2 Rumble Revolution was developed under
**AKI Corporation USA**.

### 4a. Engine generations

| Generation | Engine | Games |
|---|---|---|
| **Gen 0 — PS1** | First AKI grapple engine (PlayStation) | Virtual Pro-Wrestling (1996), WCW vs. the World (1997) |
| **Gen 1 — N64** | The famous AKI engine; **all six games share the move format — directly portable** | World Tour, VPW64, Revenge, WrestleMania 2000, VPW2, No Mercy (1997–2000) |
| **Gen 2 — 6th-gen** | N64-engine lineage on GC/PS2/Xbox/PSP ("streamlined No Mercy engine") | Ultimate Muscle (2002), Def Jam Vendetta (2003), Galactic Wrestling (2004), Def Jam FFNY (2004), Muscle Generations (PSP 2006), The Takeover (PSP 2006) |
| **Gen 3 — MGP** | NEW Virtua-Fighter-style fighting-game engine (4-button, meters, motion inputs, juggles) — NOT the grapple engine | Muscle Grand Prix (Arcade 2006), MGP Max (PS2 2006), MGP2 (Arcade 2007), MGP2 Tokumori (PS2 2008) |
| **Gen 4 — Wii boxing** | Wii boxing engine (motion controls) | Ready 2 Rumble Revolution (2009) |
| **syn Sophia PSP** | Yakuza-style brawler engine (for Sega) | Kurohyō (2010), Kurohyō 2 (2012) |
| **Fitness** | Fitness boxing | Fitness Boxing 3 (Switch 2024) |

Lineage note: AKI was developing a sequel to EA's WCW Mayhem
(**WCW 2000 / WCW Mayhem 2**, PS2) that was CANCELED — **its engine was
recycled for Def Jam Vendetta** (per the syn Sophia Wikipedia article).
That is the Gen 1 → Gen 2 bridge.

### 4b. The catalogue — 22 combat games

Format key: **PORTABLE** = shares the VPW2/No Mercy move format
(directly portable). **SAME-FAMILY** = N64-engine lineage, needs
verification/porting per game (different containers). **DOCUMENTED** =
animation format documented by the community, extraction + conversion
still needed. **FRESH** = no format work exists, fresh RE needed.
**LIB-EXISTS** = a format library exists, animation extraction still needed.

#### Gen 0 — PlayStation

| Game | Platform | Year | Moves / roster | Extraction work | Format |
|---|---|---|---|---|---|
| Virtual Pro-Wrestling | PS1 (JP only) | 1996 | First AKI wrestling game | None found | FRESH |
| WCW vs. the World | PS1 | 1997 | 60 wrestlers, 30–40 moves each (~1,800–2,400 instances); full per-wrestler move lists exist as FAQs (Donovan Keith / DragonFly Moon, GameFAQs + musee-des-jeux-video PDFs; QUE124 FAQ) | None found (GitHub: 0 results; web: FAQs only) | FRESH |

- WCW vs. the World is the English version of the VPW lineage (Japanese
  wrestlers renamed for the US release). PMPW lesson applies: port from
  the English version first where possible.

#### Gen 1 — Nintendo 64 (the six — directly portable)

| Game | Platform | Year | Moves / roster | Extraction work | Format |
|---|---|---|---|---|---|
| WCW vs. nWo: World Tour | N64 | 1997 | 43 wrestlers | VPWStudio (MIT), Monero format doc | PORTABLE |
| Virtual Pro Wrestling 64 | N64 (JP only) | 1997 | 125 wrestlers (per TheSportster) | VPWStudio, Monero doc | PORTABLE |
| WCW/nWo Revenge | N64 | 1998 | Expanded World Tour roster | VPWStudio, Monero doc | PORTABLE |
| WWF WrestleMania 2000 | N64 | 1999 | WWF roster | VPWStudio, Monero doc | PORTABLE |
| Virtual Pro Wrestling 2: Oudou Keishou | N64 (JP only) | 2000 | 2,543 base moves | VPWStudio, AKI-Club/vpw2 decomp, Monero doc, AKI Anvil, recomps — **already pulled into Bannon (PR #165)** | PORTABLE |
| WWF No Mercy | N64 | 2000 | 1,626 base moves | VPWStudio, Monero doc, AKI Anvil, recomps | PORTABLE |

- The AKI resources live in `~/workspace/koc2-vpw2-moveside/` (SOURCES.md
  + `sources/aki/`): VPWStudio (MIT) covers all six games; Marty
  Monero's AKI move-format doc is the best single format doc (animation
  = 4 B header + 98 B frames, 19 bones; moveset→animation formula);
  snesmaster40's VPW2 move list (2,122 moves); Default VPW2 Movesets
  pack (all 98 + 3 CAWs); AKI Anvil web tool; AKI-Club/vpw2 decomp.
- VPW2's moves already LANDED as Bannon PR #165 (2026-11-20 ~09:27):
  1,515 distinct moves (560 VPW2 + 955 KoC2). The other five N64 games'
  movesets are the highest-value remaining pull in this catalogue —
  same format, no fresh decoding, just extraction.

#### Gen 2 — 6th-gen (N64-engine lineage)

| Game | Platform | Year | Moves / roster | Extraction work | Format |
|---|---|---|---|---|---|
| Ultimate Muscle: Legends vs. New Generation | GameCube | 2002 (JP Nov 22, 2002; NA Jun 5, 2003) | 30+ characters; 20 story characters; CAW up to 40; signature finishers; KO-only (no pins); cel-shaded | None on GitHub (search noisy — fitness repos only). Move DATA pulled: SuperTriforce GameFAQs move list → `sources/aki/faqs/ultimate-muscle-move-list-supertriforce.txt` (74 KB, Wayback 20190225125912) | SAME-FAMILY ("streamlined No Mercy engine" — homeofprowrestling; "N64 wrestling engine given an anime licence" — nostalgiabit; "based on the AKI engine" — SuperTriforce FAQ) |
| Def Jam Vendetta | PS2 / GC | 2003 | 44 chars; 1,500+ moves; 82 Blazin' | jcsix694 recomp + mod kit + Blender plugin (GPL-3.0) — see §2a | DOCUMENTED |
| Galactic Wrestling: Featuring Ultimate Muscle | PS2 | 2004 | Kinnikuman roster | None (GitHub: `MESKH4H4/Galactic-Wrestling-Featuring-Ultimate-Muscle` is a Portuguese comparison website, not extraction) | SAME-FAMILY ("built on the grappling engine AKI made for the N64 games" — nostalgiabit) |
| Def Jam: Fight for NY | PS2 / Xbox / GC | 2004 | 5 styles, 30 combos; 68 Blazin' | vyanhursky recomp + full animation-format docs (MIT) — see §2b | DOCUMENTED |
| Kinnikuman Muscle Generations | PSP (JP only) | 2006 (Feb 2) | Tag wrestling, Dream Tag arc | None found | SAME-FAMILY (Ultimate Muscle series) |
| Def Jam FFNY: The Takeover | PSP | 2006 | 67 Blazin' | Spanish text-patch tool (MODZARF); vyanhursky roadmap: Takeover expansion — see §2d | DOCUMENTED (FFNY-derived) |

#### Gen 3 — Muscle Grand Prix (fighting-game engine, NOT the grapple engine)

| Game | Platform | Year | Moves / roster | Extraction work | Format |
|---|---|---|---|---|---|
| Kinnikuman Muscle Grand Prix | Arcade (Namco System 256, JP only) | 2006 (Mar 15) | 16 wrestlers, 11 stages | None | FRESH |
| Kinnikuman Muscle Grand Prix Max | PS2 (JP only) | 2006 (Jul 27) | 33 wrestlers, 15 stages; story mode | None | FRESH |
| Kinnikuman Muscle Grand Prix 2 | Arcade (System 256, JP only) | 2007 (Jun 21) | (syn Sophia credit) | None | FRESH |
| Kinnikuman Muscle Grand Prix 2 Tokumori | PS2 (JP only) | 2008 (Sep 25) | Expanded MGP2 | Korean text patch: `snake759494/kinnikuman-muscle-grand-prix-2-tokumori-ps2-korean-patch` (0 stars; ~3,060 strings — menus, descriptions, command lists, technique names; text only, proves PS2 file access) | FRESH |

- System 256 arcade hardware is PS2-based, so PS2 tooling may apply to
  the arcade versions too.
- Different engine from the grapple games: 4-button fighter, Virtua
  Fighter-like controls, meters, motion inputs, juggles — but still
  ring ropes and an emphasis on throws.

#### Gen 4 — Wii boxing

| Game | Platform | Year | Moves / roster | Extraction work | Format |
|---|---|---|---|---|---|
| Ready 2 Rumble: Revolution | Wii | 2009 (Mar 17) | 18–20 caricatured boxers; punches, dodges, special moves, combos, extreme knockdowns, "Rumble" combos (incl. wrestling + kung fu moves); CAW Championship Mode | None found (GitHub: irrelevant; web: press/marketing only) | FRESH |

- Developed under AKI Corporation USA, published by Atari. Boxing only
  — punches and dodges, no grappling system. Lowest priority in the
  catalogue for Bannon's grapple/strike pull.

#### syn Sophia PSP brawlers — format library EXISTS

| Game | Platform | Year | Moves / roster | Extraction work | Format |
|---|---|---|---|---|---|
| Kurohyō: Ryū ga Gotoku Shinshō | PSP | 2010 | Yakuza spin-off brawler (Sega) | `mosamadeeb/kurohyo_lib` (MIT) + `mosamadeeb/kurohyo_elpk_blender` — ELPK containers; `pose` = animations (skeletons + cameras); `mode` = models; `skel` = skeleton hierarchy; `base` = skeleton base transforms | LIB-EXISTS |
| Kurohyō 2: Ryū ga Gotoku Ashura Hen | PSP | 2012 | Yakuza spin-off brawler (Sega) | Same library (covers Kurohyō 1 and 2); `artart78/kurohyou2` fansub scripts | LIB-EXISTS |

- kurohyo_lib README pulled to `sources/aki/kurohyo/kurohyo_lib-README.md`.
  Credits CapitanRetraso/rELPKckr (ELPK unpacker). The `pose` animation
  format is documented — Kurohyō animations are extractable with
  pre-made parts; conversion to Bannon clips is the remaining work.

#### Fitness (marginal)

| Game | Platform | Year | Notes |
|---|---|---|---|
| Fitness Boxing 3: Your Personal Trainer | Switch | 2024 | syn Sophia. Boxing exercise routines — moves exist but are fitness drills, not combat animations. Listed for completeness; not a pull target. |

### 4c. Verified NOT AKI (common confusions — do not claim)

| Game | Actually by | Evidence |
|---|---|---|
| **UFC (Dreamcast, 2000)** — was in the starting list | **Anchor Inc.** (Dreamcast), Opus (PS1), Fluid Studios (GBC); published by Crave | Wikipedia, VGChartz, Metacritic, gamesdatabase — all agree. Absent from Wikipedia's syn Sophia games list and MobyGames' syn Sophia credits. |
| **K-1 Fighting Illusion series** (PS1/Saturn, 1996–2001) | **Daft Co.** (published by Xing/THQ/Jaleco) | Wikipedia: K-1 The Arena Fighters, K-1 Revenge, K-1 Grand Prix all list Developer: Daft. |
| **Toukon Road: Brave Spirits + Toukon Road 2** (N64, 1998) | **Yuke's** (published by Hudson Soft) | Giant Bomb, BoardGameGeek (×2), TheSportster, J&L Game, TheGamesDB, SmackDown Hotel — all say Yuke's. **Note:** nostalgiabit's AKI company page WRONGLY lists both Toukon Road games under AKI (and gets Brave Spirits' year wrong as 1997; it released Jan 4, 1998). Do not trust that page for developer attribution. Toukon Road belongs to the Yuke's/Toukon family, not AKI. |
| **Def Jam Icon** (PS3/360, 2007) | **EA Chicago** | See §2e. |
| **WCW Mayhem 2 / WCW 2000** (PS2) | AKI — but **CANCELED**, never released | Its engine was recycled into Def Jam Vendetta. Lineage only, not a pullable game. |

### 4d. Non-combat AKI / syn Sophia (excluded — no moves to pull)

Tactics Formula (Saturn 1997, board game), Animastar (Dreamcast 2000,
monster raising/racing — NOT a fighting game; the creatures race),
Animastar GB (GBC 2001, 2D card/racing), World Fishing (Windows 2001),
Touch Panic / Mawashite Tsunageru Touch Panic (DS 2006, puzzle),
SimCity DS (2007) / SimCity DS 2 (2008), Ganbaru Watashi no Kakei Diary
(DS 2007), Style Savvy series (DS/3DS 2008–2017), Cross Treasures (DS
2009), Pretty Rhythm / PriPara series (Arcade/3DS/Switch), Fashion
Dreamer (Switch 2023). Animastar Puzzle (Dreamcast) was announced and
canceled.

### 4e. Format-compatibility summary

| Compatibility | Games |
|---|---|
| **PORTABLE** — VPW2/No Mercy move format, direct | N64 six: World Tour, VPW64, Revenge, WM2000, VPW2 (done), No Mercy |
| **SAME-FAMILY** — N64-engine lineage, verify/port per game | Ultimate Muscle, Galactic Wrestling, Muscle Generations |
| **DOCUMENTED** — animation format documented, extract + convert | Def Jam Vendetta (mod kit), FFNY (codecs), The Takeover (FFNY-derived) |
| **LIB-EXISTS** — format library exists, extract + convert | Kurohyō 1, Kurohyō 2 |
| **FRESH** — no format work, fresh RE needed | VPW (PS1), WCW vs. the World (PS1), MGP series (×4), Ready 2 Rumble Revolution, Fitness Boxing 3 |

---

## 5. Summary — what Bannon gets from this pull

| Source | Moves/animations | State |
|---|---|---|
| Urban Reign | 1,151 moves (484 named + 667 unnamed), 3,357 motions, 72 fighters | DECODED — wiring only (bone map + Mars's subset call) |
| Def Jam Vendetta | 1,500+ moves, 82 Blazin' | Format documented (mod kit) — extract + convert |
| Def Jam FFNY | 30 style combos, 68 Blazin' | Format documented (codecs) — extract + convert |
| Def Jam The Takeover | 67 Blazin' | FFNY-derived — extract + convert |
| Backyard Wrestling 1 | 31 wrestlers, 23 styles | DATA pulled; models decoded; animations need fresh .rtt work |
| Backyard Wrestling 2 | CAW moves, 25 supermoves | DATA pulled; models decoded; animations need fresh .rtt work |
| AKI N64 five (excl. VPW2, already in) | No Mercy 1,626 base moves + World Tour/VPW64/Revenge/WM2000 movesets | PORTABLE — same format, extract only |
| AKI PS1 pair | WCW vs. the World ~1,800–2,400 instances; VPW unknown | DATA exists (FAQs); format needs fresh work |
| Ultimate Muscle + Galactic + Muscle Generations | 30+ chars each, signature finishers | SAME-FAMILY — verify format, then extract |
| Kinnikuman MGP series | 16–33 wrestlers per game | FRESH format work |
| Kurohyō 1 + 2 | Brawler movesets | LIB-EXISTS — extract + convert |
| Ready 2 Rumble Revolution | Boxing (18–20 boxers) | FRESH format work, lowest priority |
| Def Jam Icon | — | Barely-started recomp, lowest priority |

**Headline:** the biggest pre-made wins are (1) Urban Reign — already
decoded, just wire it; (2) the five remaining N64 AKI games — same move
format as VPW2, no fresh decoding; (3) Def Jam — animation formats
documented well enough to author new animations; (4) Kurohyō — a format
library with animations already exists. The fresh-work items are BYW
`.rtt` animations, the PS1 AKI pair, and the MGP series.

**Next steps:** see `NEXT-STEPS.md` (concrete fresh-decoding plan).
**Provenance:** see `PROVENANCE.md` (+ `SHA256SUMS`).
**Search log:** see `WORKLOG.md`.
