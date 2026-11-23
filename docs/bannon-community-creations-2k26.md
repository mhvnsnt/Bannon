# Bannon — WWE 2K26 Community Creations access

Owner question, 2026-11-22: do we have access to 2K26 Community Creations from
online? Can we download stuff from it and wire up everything from 2K26 that
would make that possible? Owner clarification: **DOWNLOAD first, upload second.**
The mod community can handle it in all those areas — prioritize mod-community
download sources as the working download route, official 2K CC server download
as the secondary / longer-term route.

## Plain answer

**No — Bannon cannot access the official WWE 2K26 Community Creations online,
and it cannot download from it directly.** There is no public API, no website
download, and no way to browse it from a browser or a script. It only exists
inside the game itself. **Yes — we CAN download the same kind of content
(CAWs, arenas, shows, movesets, images, championships, weapons) from the mod
community, and that is the working download route.** 25 packs / 5.6 GB are
already on disk in `~/workspace/bannon-mods/`, verified.

## 1. How Community Creations actually works in WWE 2K26

Sources: 2K / Steam store page; macmyths.com how-to guide; geekchamp.com
Custom Superstar FAQ; gamerblurb.com / tilplay.com cross-platform pages;
athlonsports.com 2K26 CC pack guides (Big Boss Man by DrGorillaNuts, Jake Paul
by WittyWitterson#52808). No official public API was found anywhere — every
source describes the same in-game-only flow.

- **Server-side, inside the game client only.** Launch WWE 2K26, sign in to the
  platform account the game requires, main menu → **Online → Community
  Creations → Downloads**, pick a category (Superstars, Arenas, Championships,
  Images, Shows, Movesets, etc.), search / filter, open the detail page,
  **Download**, wait for the confirmation. The download installs into the
  game's local creation storage and is then usable in Exhibition, Universe,
  MyRISE/Career and other modes that allow created superstars.
- **What you need:** the game itself (own it — Steam $59.99 before the
  ~early-2027 delisting, or PS5 / Xbox Series X|S / Switch 2), an internet
  connection, the platform account signed in, and free creation storage.
  2K26 expanded it: **200 CAS save slots** (was 100), expanded image capacity,
  deeper body/face morphing, 2-tone hair colour blending.
- **Uploads:** the game asks after you create a superstar whether to upload;
  or Online → Community Creations → Uploads, pick an empty slot. 2K's own
  terms (quoted in the guides): uploaded creations may be accessed, downloaded
  and retained by other 2K26 users.
- **Images:** the only web piece is the official **Image Uploader** on the
  WWE 2K website: upload a JPG/PNG under 1 MB at a set size (512×512, 256×256,
  128×128, 1024×1024, 1024×512, 1024×256, 1024×128, Face Photo 512×512,
  Custom Portrait 1024×1024, Crowd Sign 128×128), pick your platform, then in
  game go Online → Community Creations → **Image Manager → Incoming** and
  download it. That is a web *upload* form, not a CC *download* API.
- **Platform pools — NOT one universal pool (2K26):**
  - PS5 + Xbox Series X|S + Nintendo Switch 2 share one CC pool.
  - **Steam (PC) is a SEPARATE pool** — Steam players cannot see console
    uploads, consoles cannot see Steam uploads, and Steam players cannot load
    or view custom images from other platforms.
  - Switch 2 cross-platform content can be delayed by review.
  - No cross-platform online *matches* — only CC content is shared.
  - 2K25 and 2K26 creations are not interchangeable.
- **Local files:** a downloaded creation lives in the game's local save data
  on that machine/console. There is no documented `.pac` / `.caw` file you can
  just fetch from a URL, and no documented server endpoint. The local save
  format is proprietary and, for 2K26, not yet decoded in Bannon's workspace.
  (Older games' save tools exist for other titles — e.g. Fire Pro — but no
  2K26 CC save decoder is in hand. Do not claim one exists.)
- **What this means for Bannon:** Bannon is a web/PWA game, not the 2K26
  client, and it has no 2K platform account, no 2K server session, and no
  2K26 install in this sandbox. It cannot call the CC server. The only way
  Bannon ever gets a specific official-CC creation is: **on a Windows host
  with the owner's own 2K26 install, download it in-game (Steam pool only),
  then pull the local save files off that machine and decode them** — the same
  pipeline as the mod packs (.clip → K26Decode, .mcd → GLB). That step is
  NOT done and needs the Windows host + owner install + a live Steam sign-in,
  which this sandbox cannot do. A live-browser task could do the in-game
  download on the owner's machine only if the owner plays it there.

## 2. What 2K26 code/files in hand already relate to Community Creations

From the workspace records (hidden-systems catalogue, show-mode audit 28,
weapons/cages/menus part-menus, closed-source equivalents):

- **Community Creations is system 26 of 28, score 0.** 27 files + MovesCategoryData
  + image flow. Category data is **catalogued only, not pulled** — the 27 files
  live in the 2K26 file catalogues (bf01/bf02/bf03, CAKs), not in the workspace.
  The offline-reusable part (category data) has never been pulled.
- **What already exists in Bannon (offline equivalent, by design):** React
  `CommunityCreations.tsx` lists everything made across creators; export =
  download a `.json`; import = read a `.json`, validate kind + name. Cloud
  sharing is **NOT wired** — Supabase stubs `uploadCreationToCloud` /
  `fetchCloudCreations` exist with `CLOUD_ENABLED` false. No online play, no
  store, no locker codes.
- **Creation suites already in Bannon:** Create-A-Superstar, Create-A-Moveset
  (13 `create_moveset/*.jsfb` files catalogued in bf01+bf03, **not extracted**),
  Create-A-Victory, Create-A-Video (plan only), Create-A-Image (logo system,
  ~5 MB localStorage cap), Create-A-Sign, Match Creator, Create-A-Story
  (offline JSON export/import — the offline CC equivalent), Create-A-Finisher,
  2K Towers format, offline CC manifest schema (37/37 self-test pass in
  `BANNON_OMG_MATCHCREATOR.html`).
- **2K26 files that would need wiring to make a real CC download work:**
  1. The 27 CC category files + MovesCategoryData (extract from CAKs via
     Aurora, Windows + owner install — VM/CAK only).
  2. The CC image flow (Image Uploader sizes above; Bannon's ImageCreator
     already uses the same sizes — 512×512 logo, 1024×512 show image,
     2048×512 wordmark).
  3. The local CC save format — **unknown / undecrypted for 2K26**. Needs a
     downloaded creation's save files from a real 2K26 install to reverse.
  4. The creation-slot system: 200 CAS slots in 2K26 (Bannon: localStorage
     saves; no slot cap enforced yet — owner decision owed).
  5. Online (94 files) rule/lobby config tables — reusable offline, not pulled.
- **Live-service parts that cannot be replicated:** CC upload/download server,
  MyFACTION card server, online play, Store/DLC purchases, locker codes.
  Bannon equivalents are offline by design. Do not plan server replication.

## 3. What CAN be downloaded from online instead — the working route

### 3a. Pro Wrestling Mods (prowrestlingmods.io) — PRIMARY download source
- Free to browse; account needed to download (Steam login works). **All mods
  on the site are free** (Operation Sports guide), but most need an installer
  to work in 2K26 on PC: **Tribute / CakeView** — Patreon subscription
  (paid tools; do NOT buy without owner approval — owner rule: paid stuff goes
  on a one-time list, wait for free or pay later).
- PWM 2K26 totals (2026-11-19 catalog): **446 uploads** — arena 36, weapons 11,
  animation 12, gfx 125, tool 5, matches 2.
- **API note (honest):** the mods-pull-in doc records a public client token
  from the site's HTML config (`x-api-token: 5b9c6743…`, truncated in the doc).
  I tested it 2026-11-22: `api.prowrestlingmods.io/api/data/2km_uploads`
  returned **401 Unauthorized** with that truncated token. The full token was
  never recorded, so the API route is **unverified — do not claim it works**.
  The site itself returns 200. The working route is the website + Google Drive
  / Mega links on each mod page.
- **Download method that works (verified in the mods lane):** Google Drive
  direct `https://drive.usercontent.google.com/download?id=<id>&export=download&confirm=t`
  with `curl -C -` resume (slow, ~0.5–2 MB/s, no 300 s cap); the old
  `uc?export=download` endpoint returns a virus-scan HTML page for files
  over ~100 MB. Mega: `megatools` / `mega-cmd` with a free Mega account,
  free-tier transfer quotas, multiple sessions for big packs.

### 3b. Nexus Mods (nexusmods.com) — secondary
- Hosts WWE 2K25/2K26 mods by category/tag; free browsing, premium = faster
  downloads / ad-free. Same installer problem as PWM (Tribute/CakeView).
  No Bannon downloads from Nexus are on disk yet — unverified for 2K26.

### 3c. What is ALREADY on disk in Bannon (5.6 GB, 25 zips, verified)
`~/workspace/bannon-mods/` — the download catalogue in the brick. By category:
- **Arenas (9):** Rev Free Pack #1 (Raw/SmackDown 2026 + Chamber 2026, 509 MB),
  ERAS (1.5 GB, 24 arenas, sha256 verified), Colosseum, WM42, TLC 2009, WM20,
  HIAC 2009, WM30 (no profile — do not invent), OG Chamber (DEAD 1,652 B
  HTML 404 — do not re-attempt; Chamber is in hand via Rev).
- **Movesets (3):** Dexter Move Pack (10 moves / 60 clips, decoded — 135 clips
  decoded total with Golden Modders), Golden Modders (25 moves / 77 clips,
  533 entries, 11 .mcd), Too Cool victory clips.
- **Superstars (3):** Elias ports (167 MB), Enzo + Big Cass ports (1.1 GB,
  incl. EntranceInstaller.exe — Windows-only, never executed here — and
  Theme.wem), Finn Bálor entrance port (83 MB). Finn 177 joints (best rig),
  Cass 175, Elias 310 (hair rig), Enzo 462 (hair rig).
- **Championships (1):** AltBelts 2K26 (42 MB).
- **Weapons (5):** Icepick Rulz, Jumbo Deathmatch Vol 1, Running With
  Scissors, Halloween pumpkin prop, Light Tube propset.
- **Shows / crowd (2):** AudienceLab, BoothLab.
- **Images (1):** IRL Bakeme folder.
- **Source (1):** Def Jam Vendetta recomp (Face Club geometry source).
- **Biggest remaining free haul (NOT yet downloaded):** Tribute Move Boizzz
  Big Move Pack — The Ports Pack Part 1 (TheGougus, 2,099 dl, Mega 426 MB)
  and 9-9 Game Update Match (2,033 dl, Mega 317.5 MB); JCW Lunacy arena,
  GM Construct, Chair Variants, Lightsaber Pack, Obi entrance packs — all
  Mega-hosted, need a Mega client + free account. **Patreon (paid, do NOT buy
  without owner approval):** Prince ($10/mo — Nuketown, Rust MW2, 2002
  Raw/SmackDown), Titavius, Believe That, PWMods / Joe Mashups (Joe — on the
  one-time paid list), WWE2KGFX, rgn_3321, MirrorballGFX, PJ316, JustSMash
  (DUST Weapons Pack — FREE, label was stale), CakeView 26.

### 3d. Named official-CC creations (examples, in-game download only)
- Big Boss Man pack by **DrGorillaNuts** (multiple attires, full moveset,
  84 OVR, custom crowd signs) — Online → Community Creations → Downloads →
  Superstars → Search tag `DrGorillaNuts` / `Big Boss Man`.
- Jake Paul pack by **WittyWitterson#52808** — hashtags `#JakePaul`,
  `#Witty226`, `#ABC2K`.
- These are **not** downloadable from Bannon. They are the test cases for the
  Windows-host in-game download route in §1.

## 4. The Bannon side — brick built (download first)

Files: `~/workspace/bannon-community-creations/BANNON_COMMUNITY_CREATIONS.js`
(node --check clean, headless tests PASS) + `.html` wrapper.
- `CATALOGUE` — 25 entries, all on disk, verified (9 arena, 3 moveset,
  3 superstar, 1 championship, 5 weapon, 2 show, 1 image, 1 source).
  Test: catalogue 25, arena 9, moveset 3, superstar 3, weapon 5.
- `searchCatalog(query, category)` — Bannon-first ordering (Bannon rank 0,
  mod community 1, official CC 2). No Bannon-authored entries exist yet —
  recorded honestly, not invented.
- `downloadEntry(id)` — the download flow: search → download (Drive resume
  / Mega / on-disk) → verify (zip + size + sha256) → install (per-pack route:
  .clip → K26Decode, .mcd → GLB, .arenaprofile → creator, .cak → Aurora) →
  wire (register in creation library, Bannon first, WWE kept as extra).
  Refuses unknown IDs and the dead OG Chamber link rather than inventing.
- `officialCCDownload(creatorTag, name)` — returns `in_game_only` with the
  exact in-game steps and the Windows-host route. Never pretends to download.
- `uploadCreation / exportCreation / importCreation` — upload is the SMALL
  later section: local `.json` export/import (same format as
  `CommunityCreations.tsx`), validate kind + name, refuse bad JSON. No server
  upload exists in Bannon; uploading TO 2K CC is only possible from inside
  2K26 itself (200 CAS slots).

## 5. What is still blocked

1. **Official CC download from Bannon: blocked by design.** No public API,
   no web download, Steam pool separate from console pool. Unblocks only via
   a Windows host + owner's 2K26 install + in-game download + local save
   pull + save-format reverse. Needs a live-browser/Steam step the sandbox
   cannot do — parent agent to arrange, owner to play/sign in.
2. **2K26 CC category files (27 + MovesCategoryData): not pulled.** In CAKs;
   needs Aurora (Windows) + owner install. VM/CAK only.
3. **2K26 CC local save format: unknown.** No decoded sample in hand.
4. **PWM API token: truncated, 401 on test.** Website + Drive/Mega is the
   verified route; do not claim the API works until the full token is re-read
   from the site's HTML config.
5. **Mega batch not downloaded:** Tribute move packs, JCW, GM Construct,
   Chair Variants, etc. Need a Mega client + free account + multiple sessions
   (free-tier quota).
6. **Paid installers / paid packs:** Tribute/CakeView (Patreon), Prince
   $10/mo, Joe Mashups — owner rule: one-time paid list, do NOT buy, do NOT
   keep checking.
7. **Brick is workspace-only:** not in the repo, not in a PR, not live. Needs
   the GitHub connector landing route (already connected as mhvnsnt).
8. **No Bannon-authored creations yet:** the catalogue is all mod-community
   so far. Bannon-first ordering is built in, but there is nothing Bannon-made
   to put first until the creator lanes land.

## Sources
- Web (2026-11-22): Steam WWE 2K26 page; macmyths.com CC wrestler guide;
  geekchamp.com Custom Superstar FAQ; gamerblurb.com + tilplay.com
  cross-platform pages; athlonsports.com Big Boss Man / Jake Paul CC guides;
  operationsports.com How To Download Mods In WWE 2K26; prowrestlingmods.io
  (site 200, API 401 on truncated token, tested 2026-11-22).
- Workspace: `bannon-2k26-mods-pull-in.md` (PWM catalog, Drive/Mega methods,
  5.6 GB on disk); `bannon-hidden-systems-catalogue.md` §11 (CC 27 files);
  `bannon-show-mode-audit-28.md` (system 26, score 0); `bannon-weapons-cages-
  matchtypes-menus-part-menus.md` S15 (CommunityCreations.tsx, Supabase
  stubs, CLOUD_ENABLED false); `bannon-2k26-show-universe-island.md`
  (live-service note); `bannon-career-gm-universe-100.md` §1.7.
