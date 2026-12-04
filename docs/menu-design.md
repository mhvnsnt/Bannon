# Bannon — Main Menu Design (2K26 layout, Bannon contents)

Date: 2026-11-23. Read-only research + design. No repo writes, no pushes.
Owner direction (2026-11-23): the main menu like the 2K game — you play and
practice from the menu itself, laid out the way those 2K games lay their
menus out, with all of Bannon's own stuff in that layout.

## Sources (read, not re-audited)

- `~/workspace/bannon-2k-art-replacement-map.md` §1A/§2A — 2K26 main menu,
  48 tiles, `K26_MAIN_MENU` 31/48 mapped, 17 unmapped; React `K2MainMenu.tsx`
  (PR #170, merged, not appended).
- `~/workspace/bannon-north-star-lane-base.md` — the industry-standard base
  inventory; mode list in §A3/A4 (Story, God Within + Island, Career, MyGM,
  Universe, creators, Arcade).
- `~/workspace/bannon-hidden-systems-catalogue.md` §B — engine menu DOM
  (`#mainMenu` / `#playMenu` / `#pauseMenu` / `#winnerMenu`), mode doors
  `BANNON_OPEN_MODE` → pmExhibition / pmCareer / pmUniverse / pmGodWithin /
  pmFreeRoam / pmTraining.
- `~/workspace/bannon-weapons-cages-matchtypes-menus-part-menus.md` M1–M7 —
  menu/match-select/pause/results inventory.
- `~/workspace/bannon-put-together-matches-modes.md` §7–§8 — modes, Story
  Mode rename, Bannon-only innovations list.

## Addendum — the 2K23 reference (owner, 2026-11-23 08:10 EST)

- **Verified: John Cena is the WWE 2K23 cover star** — on all three
  editions (Standard, Deluxe, Icon), his first series cover since 2K14.
  2K23's Showcase is "Never Give Up" (you play Cena's opponents). The
  owner's ask: the main menu like the 2K game with Cena on the cover —
  play/practice from the menu itself, live menu, so entering a match skips
  the load — built from **that game's actual code/files + 2K26's code/files
  + Bannon's menus**, in that UI/menu layout.
- **2K23 is NOT torn down.** Teardown status (2026-11-23): we do not have
  2K23 torn down in the repos — only scattered mentions in records + one
  2K23 attire (Hawk). 2K22–25 Showcase files are NOT in hand. What IS torn
  down: 2K26 (52,119 files mapped, ≤1.8% extracted, ~0.2% decoded) + 2K19
  (973 clips). No public ready-made fully-decrypted 2K23 dump exists — the
  community route is SmackTalks.org (PAC injection, ARC Tool, pofo files,
  individual mods), not a full teardown. Deep 2K23 files come from the
  owner's own install + the same CAK tooling as 2K26 (Aurora, Windows
  machine). The owner owns the games.
- **What this means for this design:** the layout in this doc is built from
  what is in hand — the 2K26 48-tile map + Bannon's menus. The 2K23 half of
  the owner's instruction is a **pull step, not a design change**: extract
  2K23's menu files from the owner's install (same CAK tooling as 2K26),
  then check this design's group/tile order against 2K23's actual menu
  (`SmartMenu`-equivalent screen file + tile assets) and against 2K26's
  `SmartMenu_Screens.jsfb`. Where 2K23 and 2K26 disagree on layout, the
  owner's instruction names 2K23's layout as the reference — record the
  disagreement, do not silently pick 2K26.
- **One 2K23 fact that already supports this design:** a recorded 2K23
  playthrough shows its main menu listing MyGM, Play, MyFaction, Showcase,
  MyRise **and Universe** — Universe is on 2K23's main menu. That supports
  the U1 hypothesis in §A (one of the 14 unnamed tiles is Universe) but
  does not prove which tile asset it is; the extraction still decides.
- **Cover art:** Bannon never ships Cena or any WWE cover art. The menu's
  cover/hero image is Bannon's own (in-engine render of a Bannon wrestler,
  same slot, same framing as 2K23's Cena cover treatment).

## Standing corrections (do not repeat the old errors)

- The real 2K26 menu screen file is **`SmartMenu_Screens.jsfb`** (39,560 B,
  bf01, catalogued only, NOT extracted, VM-only). **`MainMenu_Screens.jsfb`
  does not exist** — that name appears in older lane docs and must not be
  used, cited, or searched for.
- **The Island is NOT a separate mode and gets NO Island menu entry** (owner
  rule 2026-11-20). The Island folds into God Within: walk out of the locker
  room, through the arena and the parking lot, onto the street, and the
  Island is there. The 2K26 `TheIsland` tile therefore maps to **God
  Within**, not to a new mode.
- **Showcase is renamed Story Mode** (owner decision 2026-11-22). Built from
  the OTTR books; the 2K26 Showcase structure is the pull, the content is
  Bannon canon, never Punk footage.
- **MyRISE is renamed Career Mode.** Career maps onto `BANNON_CAREER` +
  `BANNON_STORY`.
- **Bannon Arcade is NOT abandoned and stays its own surface** — it is live
  at the server root (30 games, EmulatorJS), merged 2026-11-19. It gets a
  Bannon-only tile in the grid (see §D) that opens that surface; it is never
  folded into a 2K26 tile and never deleted for parity.
- **The layout picker is Bannon-only and stays a separate slot** (see §D):
  8 layouts × 7 themes, mix-and-match, default layout `2k26`. It is not a
  tile and it is not merged into the 2K26 grid.
- **Never ship WWE content.** 2K26 supplies the slot map — layout, group
  order, tile order, field order. Every pixel, video, voice and name shipped
  is Bannon's.
- Tile art rule (from the replacement map): Bannon tile art per tile,
  generated, at tile size; wrestler cards are **in-engine renders of the
  model**, never baked portrait PNGs — same as 2K's LargeCards/SmallCards.

## The count problem, stated honestly

The UI catalog lists **48 tile assets** (`UI/Assets/MainMenu/TileAssets/
MM_Tile_*`) but names only **34** of them, grouped HOME 7 / CREATE 11 /
EXTRAS 12 / ONLINE 4. The existing `K26_MAIN_MENU` map in
`src/data/wwe2k26_ui.ts` covers **31** of the 48; **17 are unmapped**.

That means: 34 named tiles + **14 tile assets whose names are not in any
source in hand**. This design maps all 34 named tiles to a Bannon
destination, and holds the 14 unnamed assets as reserved slots U1–U14
(§A, bottom) with a rule for filling them — **they are resolved only by
extracting `SmartMenu_Screens.jsfb` and reading the tile list out of it, or
from `tools/frontend/data/wwe2k26_ui_catalog.json`. No name is invented
here.** The most likely occupant of one unnamed HOME slot is Universe (2K26
has Universe on its main menu; the catalogued 34-name list has no Universe
tile — see row U1). Until the extraction lands, Universe's interim home is
the Play mode door `pmUniverse` (already in the engine).

Exact per-tile asset filenames (`MM_Tile_<exact>`) are likewise taken from
the UI catalog at build time, not asserted in this doc — the catalog gives
the `MM_Tile_*` pattern, not the full per-tile filename list in any source
read here.

Status words used in the map: **wired** (works in the engine today),
**brick** (built, merged to a branch, not appended to `BANNON_v150.html`,
not live), **planned** (structure inventoried, build owed), **offline-eq**
(Bannon offline equivalent of a 2K26 live-service tile — no server
replication, by design).

---

## (a) Full tile map — all 48 slots

Group order and tile order inside each group follow the 2K26 catalogue.
"Resident" = already in the live menu when it opens (engine, ring, default
fighters — see §B). "On-demand" = streamed/loaded only when the tile is
picked, per the owner's streaming rule: only the match's fighters + arena +
clips in play, nothing pulled in or rendered all at once.

### HOME (7 named)

| # | 2K26 tile | Bannon destination | Opens | Resident / on-demand |
|---|---|---|---|---|
| H1 | Play | **Exhibition / Quick Fight** (`pmExhibition`) | Match Setup screen (§C1), then Character Select (§C2), then the match. This is the tile the owner asked for: play from the menu itself. | Resident: engine, ring kit, default fighters, match-setup shell. On-demand: chosen fighters' GLBs, chosen arena, clips beyond the resident set. |
| H2 | MyRise | **Career Mode** (`pmCareer`, `BANNON_CAREER`) | Career hub: division-based storylines, heel/babyface pivotal choices, keep playing after the main stories. Chapter contents are 2K26 MyRISE structure; the story is OTTR canon. | Resident: hub shell. On-demand: career chapter data, career fighters, career arenas. Career chapter contents are still missing (2,451 MyRISE files unextracted) — hub opens, chapters land one at a time. |
| H3 | MyGM | **MyGM / Promoter Mode** (`BANNON_2K26_MODES`, MyGM tables) | GM hub: 50-week season, brands = the 17 OTTR promotions, Power Cards (toggleable), scouting, trades, drafts, Hall of Fame. Renames per the modes doc: General Manager → Promoter, WWE brands → OTTR promotions. | Resident: hub shell. On-demand: the 30 MyGM tables (only stars/DCGs decoded so far; Dramas 358 KB and the rest undecoded — season play waits on Tier 0 decode). |
| H4 | TheIsland | **God Within** (`pmGodWithin`, `BANNON_GODWITHIN_ISLAND` + `BANNON_LIFE`) — NOT a separate Island mode | God Within hub / walkable world: locker room → arena → parking lot → street → Main Hub → 4 districts → 4 rings → 4 shops → arcade → Barber/Face Paint/Ink/CAS booth → shops. The Island is reached by walking out, inside God Within. 16 quests, OTTR factions (not 2K26's Tradition/Shadows/Anarchy). | Resident: hub shell + locker-room start. On-demand: Island zones, quest data, shop stock — streamed zone by zone as the player walks, never all at once. |
| H5 | Showcase | **Story Mode** (`BANNON_STORY`, `StoryMaster` / `StoryModeConfig` / `STY_B<book>_<nnn>`) | Story hub: chapter-select timeline (lock/tick/highlight), chapter cards (match / event / arena / rewards), Relive / Change History / Create tabs, objective list, unlock splash. Content is the books, Book 1 first, one chapter / one proof / one PR. | Resident: hub shell. On-demand: chapter file, its cutscene MP4s (3 per chapter), its arena, its fighters. No chapter files exist yet — hub opens, Book 1 chapters land first. |
| H6 | MyFaction | **Cards / Collection** (`BANNON_CARDS`) — offline equivalent | Card collection: view, sort, build teams (Quick Swap as a Bannon team mode). Display-only today; card values live in unextracted MyFaction files. | Resident: collection shell. On-demand: card art/data per set. No pack/server play — offline only, by design. |
| H7 | RingsidePass | **Reward Track** — offline equivalent | Season reward track: earn tiers by playing (matches, Story chapters, God Within quests), claim unlocks (arenas, attires, debuting wrestlers). | Resident: track shell + earned-tier state (localStorage). On-demand: unlock art per tier. Not a server pass; nothing purchased. |

### CREATE (11 named)

All eleven open the K2-kit creators (`src/components/wwe2k/`,
`K2Shell` / `K2CategoryList` / `K2SearchSort` / `K2Prompts` / `K2Counters`,
red `#e31837`). All save to `bannon_<kind>_v1`. The creators are the
shelves; the extracted 2K26 content is what goes on them — no creator is
rebuilt to match a tile.

| # | 2K26 tile | Bannon destination | Opens | Resident / on-demand |
|---|---|---|---|---|
| C1 | Superstar | **Create-A-Wrestler** (CAS) | Custom Superstar creator: 200 slots, 60 attire layers + 40 head/body, 40+ body templates, body morphing, two-tone hair, paybacks, attributes (cap 150, performance-only, never gate a move). Portrait is an in-engine render on save. | Resident: creator shell. On-demand: part libraries (1,617 Available / 1,096 Purchasable / 122 Rewards / 2 DLC from the Island decode), saved creations. |
| C2 | Moveset | **Create-A-Moveset** | Custom Move-Set creator: v127 MOVE LIBRARY, 30 combos, 5 signatures + 5 finishers, paybacks, per-move AI. Slot→situation map comes from `create_moveset/*.jsfb` (verify PR #384 first — do not re-derive from guides). | Resident: creator shell + move library index. On-demand: clip data per move (932 verified moves; clips stream per moveset, not the whole bank). |
| C3 | Entrance | **Create-An-Entrance** (CAE) | Entrance creator: advanced timeline (champion, double champion, MITB, default, teams), 631 entrance sets, 606 victory sets, 2,080-hash registry, 302 trons. Assignments come from Tier 0 (`EntranceListData.jsfb` 375 KB, `SuperStarTronSetup.jsfb` 19 KB) — decode first, do not guess assignments. | Resident: creator shell. On-demand: entrance motions, tron video per superstar. |
| C4 | Arena | **Create-An-Arena** (CAA) | Arena creator: 37 `.arenaprofile` presets (56/58 fields, round-trip verified), nearest PropsSet per arena, ring size/shape picker (14–20 ft + free slider; four/six/octagon — LUCHA six-sided is the only owner-confirmed six-sided assignment), freely moveable parts, scale the ring bigger/smaller — more freedom than 2K26's creator, with everything from it in. | Resident: creator shell + current arena. On-demand: arena presets, prop GLBs, branding art per surface. |
| C5 | Championship | **Create-A-Championship** (CAC) | Championship creator: 99-belt registry, 12 logo groups. Belt preview is a labelled procedural stand-in until real belt geometry lands (2.3 GB in bf01/02/03, not extracted) — never present the stand-in as the real belt. | Resident: creator shell + registry. On-demand: belt art/geometry per belt. Display names wait on the Sdb decode. |
| C6 | Show | **Create-A-Show** | Show creator: all 9 2K26 sections one-for-one (Show Details / General Manager / Participants / Number of Matches / Match Table / Edit Championships + MITB / Edit Divisions / Edit Power Rankings / Day) + Saved + card. **One editor, not two:** the React `ShowCreator.tsx` (6 sections) and the in-engine 9-section brick must be merged into one editor — do not build a third. Saves `.showprofile` (19-field Bannon format). | Resident: creator shell. On-demand: show data, match-card themes (`MatchUp` project — extract first). |
| C7 | MITB | **Create-A-MITB** | Briefcase designer: preset thumbnails + Mr Money settings (`MITB_PresetBriefcaseThumbnails.jsfb` 112 B, `MrMoneySettings.jsfb` 84 B — decode, do not invent values). Briefcase geometry is extracted, never modelled. | Resident: creator shell. On-demand: briefcase art/thumbnails. |
| C8 | Victory | **Create-A-Victory** (CAVictory) | Victory creator: victory motions per superstar from Tier 0 (`VictoryListData.jsfb` 30 KB). | Resident: creator shell. On-demand: victory motions. |
| C9 | Video | **Create-A-Video** (CAVID) | Video creator: tron/entrance/show videos from Bannon MP4s (never `.bk2` — Bannon ships MP4/WebM). | Resident: creator shell. On-demand: video files per creation. |
| C10 | Image | **Create-A-Image** | Image creator: 2,000 slots, custom images for arenas/trons/signs. | Resident: creator shell. On-demand: image library. |
| C11 | Sign | **Create-A-Sign** | Sign creator: crowd signs (1024×1280 canvases, surfaces 19–20 in the branding spec). | Resident: creator shell. On-demand: sign art. |

### EXTRAS (12 named)

| # | 2K26 tile | Bannon destination | Opens | Resident / on-demand |
|---|---|---|---|---|
| X1 | Gameplay | **Options — Gameplay tab** (`K2Options.tsx`, `K26_SETTINGS_SCHEMA`) | Difficulty, Weight Detection, Stamina Mode, Submission/Pin Mini-Game, Trading Blows, Chain Wrestling, Rope Break, Blood, Stun, Subtitles, Tutorial Tips. Wired today: difficulty, lowerThird/subtitles. Stored-only (wire to a real consumer first): blood, cameraShake, hardcore. Not in Bannon yet: weight detection, stamina mode, minigames, trading blows, chain wrestling, rope break — build-only engine features on the 2K26 schema, not new settings. | Resident: the whole Options schema (tiny). Nothing on-demand. |
| X2 | Controls | **Options — Controls tab** | Control mapping + Control Help. Touch layout lives here too (see §B4). | Resident. |
| X3 | Audio | **Options — Audio tab** | Music volume, match music, commentary volume, crowd volume. Wired today: musicVolume, matchMusic. | Resident. |
| X4 | Jukebox | **Jukebox** (`BANNON_JUKEBOX`) | Track list + assignment (entrance themes, menu music, show music). Track list waits on `MusicList.jsfb` (64 KB) decode — do not invent a track list. Bannon tracks only, never 2K26's. | Resident: jukebox shell + track index. On-demand: audio files per track (streamed, not preloaded). |
| X5 | LockerCodes | **Locker Codes** — offline equivalent | Enter codes to unlock rewards (local code list, offline). No server validation — codes ship with the build or are added in updates. | Resident: code entry + unlock state. |
| X6 | PC | **Performance Center / The Training Ground** (`pmTraining`, `BANNON_WARM`) | 13 drills (OUNCE_SJC_Tutorial, PC_BigSlams, PC_Final, PC_FreePlay, PC_Grabs, PC_HighFlying, PC_IQuit, PC_Running, PC_SpecialTechs, PC_Strikes, PC_TechWrestling, PC_ThirdPerson, PC_Weapons + Master + DrillsList). Drill contents come from extraction — do not author 13 drills from scratch. Bannon's existing 4 training minigames are NOT the 13 drills. | Resident: training-ground shell. On-demand: drill data + drill arena (the training ring only). |
| X7 | Roster | **Roster** | Full roster browser: every wrestler, in-engine render card (LargeCard/SmallCard framing, same as 2K), attributes, moveset, attire, stable. 936 charIds audited; 255 named in one registry; the rest wait on Sdb. | Resident: roster index + names. On-demand: model renders per wrestler (rendered in-engine on first view, cached after). |
| X8 | GraphicSettings | **Options — Graphics tab** | Graphics quality, resolution scale, crowd density, post effects (8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter — bf01, not extracted yet). Stored-only today: graphicsQuality — wire to a real consumer first. This is where the phone performance fix lives (the owner's <2 FPS playtest): quality presets that actually drop tris/shaders. | Resident. |
| X9 | InputSettings | **Options — Input tab** | Input device settings, button mapping, touch layout, vibration (vibration is not in Bannon yet — build-only). | Resident. |
| X10 | Benchmark | **Benchmark / Performance Census** | Runs the phone census (tris, skinned meshes, shader programs, FPS) and reports it — the same census the performance lane runs by hand, as a tile the owner can run himself. Bannon use of a 2K26 tile; the numbers it reports are Bannon's live build. | Resident: census runner. On-demand: nothing (measures what's resident). |
| X11 | Credits | **Credits** | Bannon credits: the owner, the books, the team, the tools, the 2K26 base acknowledged as the slot map (not as shipped content). | Resident: credits text. |
| X12 | DeletionUtility | **Save Data / Deletion Utility** | Manage and delete local data: creations (`bannon_<kind>_v1`), saves, Universe/GM seasons, downloaded content. Confirm-before-delete, per item and per category. Never deletes the base game. | Resident: data manager. On-demand: nothing. |

### ONLINE (4 named)

All four are **offline equivalents by design**. 2K26's online is live-service
and cannot be replicated; Bannon does not plan server replication for any of
them. Each tile says so on its face, in plain words, instead of pretending a
server exists.

| # | 2K26 tile | Bannon destination | Opens | Resident / on-demand |
|---|---|---|---|---|
| O1 | CC (Community Creations) | **Community Creations — local export/import** | Browse everything made across the creators; export a creation as a file, import one from a file. Cloud sharing is NOT wired (Supabase stubs, `CLOUD_ENABLED` false). Category data comes from the 2K26 CC tables, pulled offline. | Resident: creation index. On-demand: creation files being viewed/imported. |
| O2 | Leaderboards | **Leaderboards — local** | Local seasons + leaderboards in localStorage: match records, Story progress, God Within ranks (Bronze 4 → Platinum 1 structure, local). No global board. | Resident: local records. |
| O3 | Lobbies | **Local Play / MyTAG (local co-op tag)** | Local multiplayer lobby: two players, one device (or local network when that lands). MyTAG's structure (tag teams, ranked) is reused offline; no server matchmaking. | Resident: lobby shell. On-demand: second player's fighter. |
| O4 | OnlineOptions | **Online Options — local** | Local-network settings and the honest note: online play is not available; these settings cover local play only. This tile is dimmed with its reason until local network play exists — never shown as live. | Resident. |

### Reserved — 14 unnamed tile assets (U1–U14)

These 14 exist as `MM_Tile_*` assets in the 48-tile set but are named in no
source read here. They are **not** invented, guessed, or assigned a Bannon
destination in this design. Fill rule, in order:

1. Extract `SmartMenu_Screens.jsfb` (VM-only, 39,560 B bf01) and read the
   tile list out of it; or read the full asset list from
   `tools/frontend/data/wwe2k26_ui_catalog.json`.
2. Check the 31-tile `K26_MAIN_MENU` map against it — the 17 unmapped tiles
   are these 14 plus the 3 named tiles not yet in the map.
3. Only then assign destinations. Prime candidates, in priority order, to be
   confirmed by the extraction (not asserted here):
   - **U1 — Universe.** 2K26 has Universe on its main menu and the named
     list has no Universe tile. If the extraction confirms a Universe tile,
     it maps to Universe (`pmUniverse`, `BANNON_UNIVERSE`, 167 UNI_Actions,
     7 weekly shows + PLEs, Wizard / Draft / Watch Show inside it). Until
     then Universe's home is the Play mode door `pmUniverse`.
   - **U2 — Tournament.** Tournament flow/values (16 files) need a door;
     if no tile confirms, Tournament lives inside Play → Match Setup →
     MatchCategory (per `TournamentMatchOptions`).
   - **U3 — Store / DLC.** 2K26 Store tile, if present, maps to a Bannon
     offline equivalent only (browse owned content; nothing purchased).
   - **U4–U14 — unassigned.** Hold as blank slots in the grid (dimmed,
     labelled "coming from the menu file") until the extraction names them.
     A blank slot is honest; a guessed tile is a lie the owner will tap.

---

## (b) Live-menu behavior spec

The menu is not a loading screen and not a static page. It sits **over a
live arena with two wrestlers in it**, and the player can move and practice
while the menu is up. Picking Play drops the menu overlay and the match
starts from the set already resident — no reload, no new load screen.

### B1. The menu arena (what is behind the menu)

- **Arena:** the default arena — the 2K26 ring kit (17 real GLBs, live
  today), default branding, default lighting. No arena shell behind the menu
  (shells are on-demand per match); the ring, mat, ropes, posts and apron
  are the resident set.
- **Who is in it (defaults):** **Toxin (player) vs Locomotive (AI).** These
  are the probe pair the animation lanes already use (Toxin-vs-Locomotive
  match), so the menu arena reuses a pair that is already proven to load and
  stand in the ring. Defaults are changeable: the last two fighters the
  player picked (saved in localStorage) replace the defaults on next open.
- **Referee:** the generic referee model stands at ringside (live today via
  `BANNON_REF`), walks to the ring when Play is picked.
- **Crowd:** none behind the menu by default. The crowd bowl is the
  expensive part (the owner's <2 FPS playtest); the menu arena runs bare so
  the menu itself stays fast. Crowd loads only when a match starts, per the
  match's arena settings.

### B2. What the two wrestlers do while you browse

- **Player fighter (Toxin by default):** stands in the ring in idle stance.
  Idle today is the only wired idle — VPW2 stance 1A92 (the chop's frame 0
  is the same stance family). The player can **move him with the stick /
  touch joystick and practice while the menu is up**: walk the ring, and
  throw the chop (clip 4662 "Reach – Chop", the one live clip). That is the
  honest practice set today — movement + chop — and the menu must never
  promise a move that is not wired. As anim-live lands (27 mod moves), each
  newly wired move becomes practicable in the menu arena the same day it
  lands in a match; the menu arena is the first place a new move is proven,
  before it is claimed anywhere else.
- **AI fighter (Locomotive by default):** idles opposite the player,
  shuffles position occasionally, and acts as the practice dummy — he takes
  the chop, sells it, and resets to his corner. He does not attack while the
  menu is up (no AI offense in the menu arena; offense starts when Play is
  picked). If the player walks into him, the forklift-stick carry works —
  the owner's mechanic that already works (carry/move a held opponent) —
  and the player can carry him around the ring while browsing.
- **No match state while browsing:** no timer, no pin, no count, no health
  change, no win/lose. Practice hits do not end anything. The menu arena is
  a sandbox, not a match.
- **Menu open = game running, not paused.** The engine keeps rendering the
  arena behind the menu at the menu's own quality preset (see B3). If the
  phone cannot hold frame rate with the arena live behind the menu, the
  menu offers "still backdrop" (a frozen render of the arena) — the player's
  choice, never a silent downgrade.

### B3. Play: dropping the menu and starting the match

1. Player picks **Play** (H1) → Match Setup (§C1) → Character Select
   (§C2) → confirms. The menu overlay fades; the two selected fighters are
   already the resident set if they are the defaults, otherwise their GLBs
   stream in (one loading beat, with a progress note — never a fake
   instant).
2. **Quick Fight shortcut:** from the menu arena, a single "FIGHT NOW"
   button (bottom bar, always visible) skips setup and starts a 1v1 with
   the two fighters already in the ring, current arena, default rules
   (standard: DQ/count-out on). This is the fastest path from menu to
   fighting and the one the owner will use most.
3. The referee walks in, entrances play only if the player asked for them
   in setup (entrances are on-demand; default is skip-to-ring), the bell
   rings, and the match starts from the resident set. No reload of the page,
   no re-download of the engine.
4. **Back to menu:** pause → "Quit to Main Menu" returns to the same live
   menu arena, same two fighters, same positions reset to corners. Quitting
   never reloads the page.

### B4. Phone usability (the owner plays on his phone)

The owner playtests on a phone PWA, and his playtest already found fight
buttons that do not tap/respond on touch. The menu must not repeat that.

- **Touch targets:** every tile, button and tab is at least **48 dp**
  (≈ 56 px at the phone's density) on its shortest side, with at least
  8 px of gap between targets. No tiny tiles. The 48-tile grid on a phone
  is **2 columns** (never 4+), tiles at least 96 px tall, group tabs across
  the top (HOME / CREATE / EXTRAS / ONLINE) — swipe or tap to change
  group, never a long scroll through all 48.
- **The menu never covers the fight controls.** While the menu is up, the
  menu is a **panel, not a full-screen block**: top ~60% of the screen is
  the tile grid; the bottom bar holds the live controls — joystick side,
  FIGHT NOW, Hide Menu (practice with no panel), and the pause button.
  "Hide Menu" drops the panel entirely so the player practices full-screen,
  and a floating menu button brings it back.
- **One-thumb reach:** FIGHT NOW, Hide Menu and the group tabs sit in the
  bottom third. Nothing the player needs mid-practice is at the top of the
  screen.
- **No hover-only anything.** Every tile shows its name and its destination
  in text on the tile itself — no tooltips, no hover states, no icon-only
  tiles.
- **Dimmed tiles are honest.** A tile with no Bannon version yet is dimmed
  and says why in plain words on the tile ("Needs the menu file — not
  built yet", "Online only in 2K — local version coming"), exactly as
  `K2MainMenu.tsx` already does. A dimmed tile never looks tappable and
  never silently does nothing when tapped — tapping it shows the reason.
- **Performance guard:** the menu arena runs at the Graphics preset's
  menu quality. If FPS drops below the preset's floor while the menu is up,
  the menu offers the still-backdrop option (B2) once, in plain words, and
  remembers the choice.

### B5. What is resident in the live menu vs on-demand (summary)

Resident when the menu opens (the set Play starts from): the engine,
`#mainMenu` / `#playMenu` DOM, the ring kit GLBs, the two default fighters
(Toxin + Locomotive, decimated), the generic referee, the idle stance, the
chop clip, the tile art for the 48 tiles, the Options schema, the menu
layout/theme picker state. Nothing else.

On-demand, loaded only when picked: every other fighter's GLB, every arena
shell and branding set, every clip beyond the chop, Story chapter files and
their MP4s, Universe/MyGM/Career data tables, God Within zones past the
locker room, creator part libraries, jukebox audio, card art. This is the
owner's streaming rule applied to the menu: all files stay in the game,
nothing pulled in or rendered all at once.

---

## (c) Screens the menu needs beyond the tile grid

The tile grid is the front door, not the whole menu. These screens hang off
it, in 2K26's screen/field order — not a fresh design.

### C1. Match Setup (Play → setup)

From `MatchSelect_Screens.jsfb` / `MatchCreator_Screens.jsfb` (catalogued
only — extract and copy field order) and `UI/Projects/2K23_CharacterSelect`:
**MatchSelectHome → MatchCategory → MatchOptions → MatchRule → Arena →
Belt.** In the engine today this is the play menu's `.match-row` (QUICK
FIGHT / ARENA / DIFFICULTY / OPPONENT) and `.play-grid` — the setup screen
keeps those rows and adds, in 2K26's order: match type (33 types; live play
is 1v1 only today, the other 32 are sim-only until the multi-man engine
lands — the setup screen says so per type), win condition (15), rules
(DQ, count-out, rope break, time limit — values from `MatchCreatorTables.
jsfb` once decoded, never invented), environment (5), minigame (11, where
the type has one), arena, belt on the line, MITB cash-in where a holder
exists. Tournament lives here under MatchCategory
(`TournamentMatchOptions`).

### C2. Character Select

From `UI/Projects/2K23_CharacterSelect`: **LargeCards / SmallCards** — live
in-engine renders of the model, same camera/framing as 2K's LargeCard,
captured to PNG at card size per wrestler (`assets/images/cards/
<wrestler>_large.png` / `_small.png`). Grid of SmallCards, selected
fighter shown as a LargeCard with attire, attributes, moveset and stable.
Player 1 / Player 2 (or AI) sides. Defaults are the menu-arena pair.
Roster filter/search/sort on every list (Bannon-only, kept).

### C3. Mode hubs (one per HOME tile)

- **Story hub** (H5): chapter-select timeline, chapter cards, Relive /
  Change History / Create tabs, objective list, unlock splash — per §2D of
  the replacement map.
- **Career hub** (H2): division storylines, pivotal-choice display,
  standings, next chapter.
- **MyGM hub** (H3): season screen (week, brands, standings, Power Cards,
  budgets, scouting, trades, drafts) on the 30-table structure.
- **Universe hub** (U1, interim via Play door): show list (7 weekly shows
  + PLEs), this week's card, rivalries, divisions, power rankings, Wizard
  (first setup), Draft, Watch Show — all inside Universe, none as a
  top-level tile.
- **God Within hub** (H4): the walkable world itself is the hub — locker
  room start, zone map, quest list (16), faction standing, shops, towers.
- **Cards hub** (H6) and **Reward Track** (H7): collection grid and tier
  ladder.

### C4. Pause (`#pauseMenu`)

From `PauseMenu_Screens.jsfb` (main game) + Orion `PauseMenu` (Island
variant) — catalogued only; extract and copy row order/contents into the
existing `#pauseMenu` shell. Rows: Resume, Settings (the K2-styled SETTINGS
button already in the first pause grid — opens the settings panel, closes
back to pause, Escape closes), Menu Layouts picker (openable from pause),
Controls, Restart Match, Quit to Main Menu, Quit to God Within (when the
match was entered from God Within). The engine `#pauseMenu` + `#pauseBtn`
shell is live today; it keeps its shape and gains the 2K26 row order.

### C5. Winner / Results (`#winnerMenu`)

From `UI/Projects/match_result` and `replay` (catalogued only) plus the
Highlight Reel (189 files, refs only) and `MyStats_Database.db` (139 KB,
missing — extract first, Tier 0-adjacent). The `#winnerMenu` shell exists
today; it becomes a real results screen: winner + how (pin / submission /
etc.), match stats (from MyStats once decoded), replay viewer, Highlight
Reel player, "Rematch" (same fighters, same arena — fastest path back in),
"Change Fighters" (back to Character Select), "Quit to Main Menu" (back to
the live menu arena). No results-stats screen, replay viewer or Reel player
exists today — all three are built from the extracted project layouts, not
from a fresh design.

### C6. Options (`K2Options.tsx`)

Already built (PR #170): Gameplay / Presentation / Balancing / Controls /
Audio tabs from `K26_SETTINGS_SCHEMA`. Wired rows are live controls; the
rest are dimmed with their reason. The EXTRAS tiles X1/X2/X3/X8/X9 all open
this one screen on the matching tab — five tiles, one screen, no duplicate
options screens.

---

## (d) What is Bannon-only on top of the 2K layout

Kept as separate slots, per the standing rule. None of these replaces a 2K26
tile, and none is hidden inside one.

1. **Menu layouts × themes (the layout picker).** 8 layouts (2K26 tile grid
   + No Mercy, KoC2, WM2008, WE, WEncore, Hard Time, Tekken 7) and 7 UI
   themes, picked **separately** — any combination works. Layout owns
   positions/sizes/arrangement/order (`body[data-ui-layout]`); theme owns
   colours/fonts/backgrounds (`body[data-ui-menu]` / `body[data-ui-hud]`).
   Default layout: `2k26`. The picker lives in the play menu (MENU LAYOUTS
   tile in the engine's play menu, not in the 48-tile grid) and in the pause
   menu. 2K26 parity is the *default* layout, not the only look. Never
   collapse the slots into a single "2K26 look". Screenshot-proof per
   layout still owed.
2. **Bannon Arcade tile (B1).** A Bannon-only tile appended to the HOME
   group, clearly marked Bannon-only (no `MM_Tile_*` asset): opens the
   Arcade surface (30 games, live at the server root). The Arcade stays its
   own surface; the tile is a door, not a reskin.
3. **Universe's interim door.** Until the U1 extraction confirms a Universe
   tile, Universe is reached from Play (`pmUniverse`). That door is
   Bannon's interim routing, not a 2K26 tile.
4. **Creator freedom beyond 2K26.** Free move/rotate/scale on every arena
   part, drag-to-move in 3D, 128 props with physics, ring size/shape
   picker, rope types 2K26 lacks — these live *inside* the CREATE tiles,
   not as extra tiles.
5. **Search + sort + filter on every list.** Bannon-only, in Roster,
   Character Select, creators, Community Creations, Jukebox.
6. **The forklift-stick carry and the owner's physics/mechanics.** These sit
   **on top of** the 2K26 base animation (owner architecture rule: 2K26
   animation first, owner's mechanics on top, hand in hand) — they are not
   menu items and never replace a base move in the menu arena.
7. **Benchmark as owner tool (X10).** The 2K26 Benchmark tile's Bannon use
   is the phone census — a Bannon purpose on a 2K26 slot.

---

## Build order (first screen first)

1. **First: the HOME tile grid over the live menu arena, with Play working
   end-to-end.** Grid (7 HOME tiles, dimmed-honest where not built) +
   live arena (Toxin vs Locomotive, idle + move + chop practice, Hide Menu)
   + FIGHT NOW + Play → Match Setup → Character Select → match start from
   the resident set. This is the owner's ask in one screen: play/practice
   from the menu itself. Prove it on the phone: menu opens fast, tiles tap,
   FIGHT NOW starts a match, quit returns to the same live arena.
2. **Second: the CREATE group** (11 tiles → the 12 K2 creators, already
   built as React components) wired into the grid.
3. **Third: EXTRAS + ONLINE** (Options tabs, Jukebox, Roster, Training
   Ground, local CC/Leaderboards/Lobbies) — mostly shells over existing
   bricks.
4. **Fourth: the mode hubs** (Story, Career, MyGM, Universe, God Within)
   as their data lands — each hub opens when its brick is appended, never
   before, and never as a fake.
5. **Fifth: menu-file extractions** (VM-only) — `SmartMenu_Screens.jsfb`
   (2K26) to name the 14 reserved slots and check the 31-tile map, and the
   2K23 menu files from the owner's own install (same CAK tooling) to check
   this design against 2K23's actual menu layout, which the owner named as
   the reference. Whenever disk allows; they fill U1–U14 and confirm or
   correct this design's tile order. Until then, nothing in this design
   depends on either extraction.

## Open questions (owner calls, not guesses)

- Universe tile: confirm from the `SmartMenu_Screens.jsfb` extraction
  whether one of U1–U14 is Universe (expected, not asserted).
- Story Mode canon subject (owner picks — book character / Bannon himself?).
  The Story hub opens regardless; the first chapter's subject is the call.
- Menu-arena defaults: Toxin vs Locomotive is the design's default because
  it is the proven probe pair. If the owner wants his own first two
  fighters as the defaults, that is a one-line change.
- Still-backdrop fallback: offered once in plain words when FPS drops; the
  owner's choice is remembered. No silent downgrade.
