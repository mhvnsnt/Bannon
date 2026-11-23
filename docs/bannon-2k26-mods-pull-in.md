# Bannon — WWE 2K26 mods pull-in (pulled today, 2026-11-22)

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357, 2026-11-22)
- Date: 2026-11-22. Method: read-only GitHub + Pro Wrestling Mods public API + public web. **Real downloads, verified where stated** — not a catalogue-only survey. Builds on `assets/reference/modhunt/MOD_CONTENT_HUNT.md` (2026-11-19, PR #146, 1,406 mods catalogued, 154 files staged on the old VM — that staging dir is NOT this VM).
- Downloads live in `~/workspace/bannon-mods/` (this VM, ~3.0 GB verified; only the ERAS resume is still outstanding — see §0).
- Status labels: **PULLED+VERIFIED** (file on disk, format checked), **PULLED-PARTIAL** (truncated, resume needed), **PENDING** (still downloading), **BLOCKED** (needs login / client / browser), **PAID-LIST-ONLY** (owner rule: list once, do not keep checking).

## 0. What actually landed today

| File in `~/workspace/bannon-mods/` | Size | Verified |
|---|---|---|
| `def-jam-vendetta-recomp-main.zip` (GPL-3.0 source, jcsix694) | 49 MB | zip lists 459 files; `overrides/vendetta_ring.cpp` 182 KB, `standard/arenas/THE FACE CLUB SIX SIDES/arena.json` + `model.arena` 2.7 MB extracted |
| `arenas-free-pack-1-rev.zip` (Rev, 2K26 FREE PACK #1) | 509 MB | zip lists: 7 `.arenaprofile`, `Rev_Free_Pack_2026.cak` 532,799,912 B, 1 `.propmaps`, 2 Tribute tutorial PDFs |
| `wrestlemania-42-heisenfick.zip` (heisenfick) | 205 MB | RAR5 test OK; 6 files: 4 `.arenaprofile` + `WRESTLEMANIA_42_MF.cak` 239,209,480 B |
| `wrestlemania-20.zip` (Bestintheworld) | 86 MB | RAR5 test OK; 4 files, 94 MB uncompressed |
| `wrestlemania-30.zip` (TheRedWolf) | 23 MB | zip lists 1 file: `RedWolf_1_WrestleMania30.cak` 23,220,852 B |
| `tlc-2009-ses.zip` (SES) | 121 MB | **PULLED+VERIFIED** — 7zz test OK, 3 files, 149 MB uncompressed |
| `hell-in-a-cell-2009.zip` (TheRedWolf) | 72 MB | **PULLED+VERIFIED** — 7zz test OK, 2 files, 76 MB uncompressed |
| `the-colosseum-xeno.zip` (Xeno) | 251 MB | **PULLED+VERIFIED** — 7zz test OK, 5 entries: `fbx_Colosseum_Flat.cak` 277,718,620 B + 2 `.arenaprofile` + README |
| `jumbo-deathmatch-starter-pack-vol1.zip` (WILDJUMBO2K) | 17 MB | zip lists 93 entries, 6 `.mcd` (light-tube table, light-tube door, Royal Rumble chair ×3 colours, Elias guitar crutch) |
| `icepick-rulz-weapons-pack.zip` (WILDJUMBO2K) | 14 MB | 58 entries, 5 `.mcd` (bamboo sword/kendo ×2, icepick/clown horn, crowbar ×2) |
| `running-with-scissors-weapons-pack.zip` (WILDJUMBO2K) | 7.3 MB | 25 entries, 2 `.mcd` (clown shoe, large door) |
| `halloween-pumpkin-weapon-prop.zip` (WILDJUMBO2K) | 2.6 MB | 12 entries, 1 `.mcd` (large door, pumpkin prop) |
| `irl-bakeme-folder.zip` (JackCrimsonCAWs) | 2.6 MB | 14 entries, 2 `.mcd` (thumbtack, thumbtacks pouch) |
| `dexter-move-pack.zip` (DEXTER) | 1.7 MB | zip lists `.move` + `Clips/*.clip` + `Defs/*.json` (Chaotic Dragon Suplex etc., 10 moves) |
| `EliasPorts.zip` (Foltzyyy) | 167 MB | zip OK, 141 entries, incl. Elias `Attire.mcd` + `baseModel.mcd` |
| `FinnBalorEntrancePort.zip` (Foltzyyy) | 83 MB | zip OK, 114 entries, incl. Finn Bálor 2019 `Attire.mcd` + `baseModel.mcd` |
| `EnzoAndCassPorts.zip` (Foltzyyy) | 1.1 GB | **PULLED+VERIFIED** — HTTP 200, 1,087,078,576 B (exact Content-Length), zip OK, 181 entries |
| `boothlab-2k26.zip` (ChucketCharls64) | 14 MB | zip lists `BoothLab.exe` 1.1.1_beta + manual |
| `too-cool-victory.zip` (JackCrimsonCAWs) | 3.4 MB | zip lists `1001732.adefs` + `1001732.clips` 4,259,368 B + `.jsfb` |
| `light-tube-deathmatch-propset.zip` (WILDJUMBO2K) | 5.3 KB | zip lists 9 entries, 0 `.mcd` (`.jsfb` propset + `LIGHTTUBE.cak`) |
| `eras-2k26-b4g.zip` (B4G.TV) | 533 MB of ~1.59 GB | PULLED-PARTIAL — 300 s curl cap cut it; RAR header physical size 1,588,452,261 B, "Unexpected end of archive". Resume with `curl -C -` and no short timeout. |
| `golden-modders-move-weapon-pack.zip` (WILDJUMBO2K) | 126 MB | **PULLED+VERIFIED** — zip OK, 533 entries, 11 `.mcd` (modded moves incl. Chaos Theory Backbreaker + weapons) |
| `audiencelab-2k26.zip` (ChucketCharls64) | 40 MB | **PULLED+VERIFIED** — zip OK, `AudienceLab.exe` + `texconv.exe` + README |
| `altbelts-2k26.zip` (ChucketCharls64) | 42 MB | **PULLED+VERIFIED** — zip OK, `AltBelts.exe` 2.1.5_beta + README |
| `og-elimination-chamber-fixed.zip` | 1.7 KB HTML | BLOCKED — Drive 404, confirmed dead (also dead in the 2026-11-19 hunt) |
| `wrestlemania-33-2k26.zip` (MediaFire) | deleted | BLOCKED — curl only got the MediaFire HTML page (327 KB); MediaFire needs a browser agent / direct-link extraction |

**Download method that works:** Pro Wrestling Mods API with the site's own public client token from its HTML config (`x-api-token: 5b9c6743…`, read-only listing — token is embedded in `prowrestlingmods.io` page source, same as the 2026-11-19 lane used). Google Drive direct download works via `https://drive.usercontent.google.com/download?id=<id>&export=download&confirm=t` — but it is SLOW here (~0.5–2 MB/s) and the 300 s cap truncates big files; use `curl -C -` resume and no `-m 300`. The old `uc?export=download` endpoint without confirm returns the virus-scan HTML for files over ~100 MB.

## 1. Six-sided ring — the named target

### 1.1 No WWE 2K26 six-sided ring mod exists publicly — re-verified today
- PWM API, all 2K26 uploads (446 total): search "six sided" / "six-sided" / "hexagon" / "hexagonal" / "6 sided" / "Impact Zone" = **0 results**. Confirms the 2026-11-19 hunt.
- Reason (from that hunt, still the best explanation): a true hexagonal ring needs custom geometry AND custom collision; Create-an-Arena cannot change ring shape, and CakeTools/Tribute inject into the existing four-sided ring system. Nobody has published a working hexagonal ring replacement for any 2K game.

### 1.2 What IS pulled today — the Def Jam Vendetta recomp six-sided ring (GPL-3.0)
- **Source:** https://github.com/jcsix694/def-jam-vendetta-recomp — `def-jam-vendetta-recomp-main.zip`, 49 MB, **PULLED+VERIFIED**. License: **GPL-3.0** (LICENSE in the zip). Source only — it builds from your own Def Jam Vendetta PS2 disc (SLUS-20639); no game files ship with it.
- **Six-sided content inside it:**
  - `overrides/vendetta_ring.cpp` (182 KB) — the ring engine generalised to N sides: corner/whip/rope angles computed as `360 / sides`, hexagon-specific handling throughout (rope burn, corners, apron bands, turn logic "a third back on six sides, nothing on four").
  - `overrides/vendetta_arenas.cpp` + `vendetta_ring.h`.
  - `standard/arenas/THE FACE CLUB SIX SIDES/arena.json` — `{"ring": {"sides": 6, "rope distance": 35, "mat height": 10.5, "rope heights": [24.1, 19.3, 14.5], "slump distance": 31, "apron": {"inner": 34, "line": 38.5, "outer": 43}, "ring side": 41, "outside wall": 77}}` (units are the game's own; do NOT treat as cm/metres without checking).
  - `standard/arenas/THE FACE CLUB SIX SIDES/model.arena` (2.7 MB) + textures.
  - Latest release v0.7.3, 2026-11-19; the mod kit ships with a Blender plugin for arena models.
- **Pull-in step for Bannon:** this is the reference implementation for hexagonal rope/corner math. Port the angle logic (`360/sides`, corner bands, whip directions) into Bannon's hex handling; use the Face Club arena.json as the second six-sided reference beside Bannon's own TNA-dimension ring. GPL-3.0: if Bannon distributes code derived from it, that code must be published under GPL-3.0 too — keep the vendetta-derived code in a clearly-marked file with the licence notice, do not silently fold it into Bannon's proprietary code.

### 1.3 What is already in Bannon (do not rebuild from scratch)
- `assets/reference/modhunt/glb/rings/sixsided_ring.glb` — Bannon-original procedural GLB: 6 meshes, 2,592 verts, 864 tris, untextured PBR, Bannon orange ropes/pads. Builder: `assets/reference/modhunt/glb/rings/build_sixsided_ring.py` (pure Python + numpy, writes glTF 2.0). Dimensions: 18 ft corner-to-corner (548.64 cm), 9 ft (274.3 cm) per side, mat 40 in (101.6 cm), apron 12 in, 3 ropes at 20/38/56 in, 6 posts. Flat-top orientation, flat sides at ±Z (hardcam/stage). Steel steps: 3 boxes on the +X flat side (see the steps note in §1.4).
- `unreal/Content/Data/Arenas/modhunt_six_sided_ring.json` — wired arena, ring `"shape": "SixSided"`, `insideRopesCm` 548.64; venue shell at `unreal/Content/Data/Arenas/venues/modhunt_six_sided_ring.json` (TNA Impact Zone-style, 8,000 capacity).
- Engine already supports it: `EBannonRingShape { FourSided, SixSided, Octagon, None }` in `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h`; `octagon.json` is the non-four-sided precedent.
- Web creator: `tools/wwe2k26/bricks/BANNON_CREATE_ARENA_2K26.html` — `ringSides: 6, ringSpec: 'tna'`, `SIX-SIDED` preset, API `hexGeometry` / `hexNearest` / `hexSideOf` / `hexRopeHit`, six-sided geometry "ported from vendetta_ring.cpp (jcsix694, GPL-3.0)". Capture harness `tools/harness/capture_2k26_arenas.cjs` already shoots the hex ring (top-down + ringside).
- **What is still missing to "make a six-sided ring in the creator":** (a) verify the web creator actually offers the six-sided option in the shipped UI (the brick exists; the UI path was not re-verified today); (b) verify hex rope physics + Rapier collision in a live match (the brick has `hexRopeHit`, but a live hex match has not been proven in the docs I read); (c) hex turnbuckle/corner logic in the match engine (6 corners, not 4 — the vendetta_ring.cpp port is the reference for this); (d) rescale check: the hexagon must contain Bannon's 7×5 m gameplay rect (see `docs/2K26_ARENAS.md` + `docs/arenas/img-2k26/hexagon_geometry.png`).

### 1.4 Ring types — owner decision (2026-11-22)
- **LUCHA ETERNAL can use a six-sided ring even though the books never said so — confirmed as canon. Out of the 17 brands, two or three promotions can use a six-sided ring.** Also have four-sided, six-sided, eight-sided, UFC-style octagon, and any other ring types/sides that exist as mods.
- What exists as mods (PWM search, 2026-11-22): **eight-sided: 0 results** ("eight sided" / "eight-sided" — nothing). **Six-sided / hexagon: 0.** **Octagon: 3 results, none is a ring** — "THIS IS LUCHA - AAA Pack" (character, 2K25), "Octagon Jr. GFX" (2K25), "UFC Mini Pack" (2K22, Mega). **UFC: 21 results** — incl. UFC Arena 2K23 (601 dl, Mega) and UFC Arena 2K22 (267 dl, Mega), i.e. octagon *arenas* exist for older 2K games on Mega, not 2K26. **Cage: 58 results** — mostly wrestler names (Christian Cage etc.) + Punjabi Prison cage match (2K25, Mega).
- Consequence: **the eight-sided ring, like the six-sided one, has to be built original in Bannon** — no mod file to pull. Good news: `EBannonRingShape` already has `Octagon` (8-sided) alongside `SixSided`, and `octagon.json` is the existing non-four-sided precedent. The vendetta_ring.cpp N-sides math (§1.2) generalises to 8 sides the same way it does to 6 — port it once, parameterised by side count. UFC Arena 2K23/2K22 (Mega) are the reference pull for octagon arena dressing when the Mega client is set up.

### 1.5 Other six-sided sources (not pulled, for the record)
- **TNA iMPACT! (PS2, 2008)** — native six-sided ring, the authentic geometry. On the Oracle VM at `/home/ubuntu/sourcing/tna/tna-impact-ps2.rar` (3.5 GB, ISO 3.78 GB) — **blocked by the VM disk freeze**; extraction is follow-up work once disk is relieved. Do not re-download the ISO here.
- **Sketchfab — "WWE Monday Night Raw Ring" by FoxnomBoy, CC Attribution, 15.5k tris** — https://sketchfab.com/3d-models/wwe-monday-night-raw-ring-98430b81b24a4550b38a6944453e9a23 — **BLOCKED, needs a free Sketchfab login to download**. Four-sided, not six-sided, but the cleanest CC-licensed reference ring found.
- **YouTube Shorts "WWE SVR 08 With The Six Sided Ring Mod"** (https://www.youtube.com/shorts/Ib-WBXnf6qE) — SVR 2008, not 2K26; no download.

## 2. Arena mods (WWE 2K26)

PWM 2K26 arena category: **36 mods total** (API, 2026-11-22). All 36 listed below with host + status. **Branding rule (owner, 2026-11-22): get ALL branded rings and change ALL branding images/logos to Bannon canon (OTTR books universe / BANNON game). No WWE/AAA/IMPACT branding stays on a ring in Bannon.** So every arena below is geometry/layout/reference first — its WWE logos, apron art, titantron video and show GFX must be re-skinned to Bannon canon before it ships in Bannon.

### 2.1 Pulled / pending (free, Drive-hosted)
| Mod | Author | DLs | Host / Drive file id | Status |
|---|---|---|---|---|
| ARENAS FREE PACK #1 (Raw/SmackDown 2026, Elimination Chamber 2026) | Rev | 724 | Drive `1U45ObfWfNlQBfV_3hlJmiK1M62x6Dux4` | **PULLED+VERIFIED** — 7 `.arenaprofile` + 532 MB `.cak` + `.propmaps` + Tribute PDFs |
| ERAS 2K26 (Boston Garden 88, Collision in Korea 95, Raw 93, WCW Bash at the Beach 95, Halloween Havoc 98/99, WCW MGM, Saturday Night 94/95, Starrcade 93, World War 3, WM 10/11) | B4G.TV | 772 | Drive `1AQoFwhB11f11P5kZ1RTwRA-zhrHAlnkD` | **PULLED-PARTIAL** 533 MB / ~1.59 GB — resume |
| WrestleMania 42 | heisenfick | 1,135 | Drive `19-F5wxQuvEF-Zr-hhkdV4q6xz2G3dbMI` | **PULLED+VERIFIED** — 4 `.arenaprofile` + 239 MB `.cak` |
| WrestleMania 20 | Bestintheworld | 716 | Drive `1IpEG51sJj-tL4HiZ4q29d9Xb1dvF7O46` | **PULLED+VERIFIED** — RAR, 4 files |
| WrestleMania 30 | TheRedWolf | 419 | Drive `1rV3L5IFfKiFHnNOLH8_jP1954KtAQtAv` | **PULLED+VERIFIED** — 1 `.cak` 23 MB |
| TLC 2009 | SES | 567 | Drive `1thn3FJhnOlpYhjscqjJh76sajmYaXpwc` | PENDING — downloading |
| Hell In A Cell 2009 | TheRedWolf | 393 | Drive `1FkSRpnP0K6VX9txr1LeJ6qElvvzJ4PPg` | PENDING — downloading |
| THE COLOSSEUM | Xeno | 93 | Drive `1NpGexaq8mLXIgC_W2-ZUTzSNR22_qDtY` | PENDING — downloading |
| WrestleMania 33 2K26 | JDD36 | 239 | MediaFire `l9vuy5fz98xt70k` | BLOCKED — MediaFire needs browser/direct-link extraction |
| gm_construct | MJey | 412 | Mega `rnYiERZL` | BLOCKED — Mega needs a Mega client/account; try `megatools`/`mega-cmd` or browser |
| CleanSuds Stardom Arena Pack #1 | CleanSuds | 196 | Mega `WgxlXSwS` | BLOCKED — Mega (same as above) |
| T-MAX_X-H's JCW Arena (and Weapons) | T-MAX-X-H | 125 | Mega `kgthxKSD` | BLOCKED — Mega (same as above); this one also has weapons |

### 2.2 Already in Bannon from these packs (do not re-pull)
- **37 real 2K26 arena profiles** in `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` — recovered from ERAS 2K26, Arenas Free Pack #1, WrestleMania 42, JCW Lunacy, GM Construct. 19 pre-registered as `K26_*` presets. The `.arenaprofile` format is already decoded (single-line CSV, `ProfileStart`, 58 fields; parsers: `tools/wwe2k26/arenaprofile_parser.py` + JS parser/writer in the `BANNON_CREATE_ARENA_2K26` brick). **The `.cak` geometry for these arenas was disk-blocked when that lane ran — the packs pulled today (§2.1) are what unblocks it.** v1 renders them through Bannon's procedural arena driven by the real profile fields; when the `.cak` geometry lands, the same presets pick it up.
- 2K19 arena GLBs (Raw `arstadium00029`, SmackDown `arstadium00022`, WrestleMania `arstadium00011`, NXT) already in the repo as `*_2K` presets.

### 2.3 The other 24 arena mods — catalogued, not downloaded (free, Drive folders / Drive files)
Drive **folders** cannot be direct-downloaded with curl — they need a browser agent or a folder-download tool (`gdown --folder`, needs install). Drive **files** below can be pulled the same way as §2.1.
- **Drive folders:** WCW 1996 Arena Pack (QuietTry, 101 dl), WWE 2K23→26 Arena Ports (QuietTry, 228), WWE 2K24→26 Arena Ports (QuietTry, 194), WWE 2K25→26 Arena Ports I/II/III (QuietTry, 237/180/240), NXT 2023 (QuietTry, 115), CM GRIMY ARENAS PACK (radekstasik213, 543).
- **Drive files (pullable next):** CLASH OF CHAMPIONS '16–'17 (TheRedWolf, 123, `1rPxVaYq1SZCz8KCQ6JUTUqkRFmEXanCK`), No Way Out 2009 (TheRedWolf, 237, `1NgoOUqDEop-UKDqFL9T9CWnEREj4DOvn`), Great Balls Of Fire 2017 (TheRedWolf, 195, `1-EllCX1Zf6vyno17J7oYeAL2DNjIqzfT`), WRESTLEPALOOZA PERTH 2026 (TheRedWolf, 335, `1nK6bjZ6cvvXZS-npndWqeWrcZDMU7q-5`), SUMMERSLAM 2023 (TheRedWolf, 175, `127FGPuuThPm9HY6w9GajZPSA2ftsFUoj`), SUMMERSLAM 2022 (TheRedWolf, 226, `1d68f9RqYUvanA92FeYgNkolndyMBFVs1`), NIGHT OF CHAMPIONS 2023 + ELIMINATION CHAMBER 2022 (TheRedWolf, 197, `1QvhHmB2PlE4qPRvgNkHxP1nzbMJ1YXZl`), BACKLASH 2023 (TheRedWolf, 218, `1XITMTf5-J9rLJOJ-Z5gg_Ygkas04zaBW`), WWE BIG TITAINTRON 21-24 (TheRedWolf, 309, `1AkHB1JrNRjA2CDW8TCvRrHX7rezj2Mv9`), NXT STAGE RAMP (WILLAMAZIN, 84, `1qFto8eDJxOYme_qrAJUJXfOOo-rcZQwc`), Custom Metallica Build (TheRedWolf, 181, `1cbweOFBs8Otr0vLJteCNgqjxi9bxS3rD`), Halloween Havoc '97 (QuietTry, 147, `1PewUoQHmNjpnNnZtxbcfMgX2vm91Hk52`), Survivor Series 2009 (SES, 319, `11yiRkmW13IagmbuxvOIhugr4ghBVuS4F`), nWo Souled Out 1997 (QuietTry, 235, `1M4tpWiaTY-LNBiacN4zyop0XQVVwYDzP`), One Night Stand 2008 (SES, 309, `1G2E8q4z6MZfeInPdWa_lXlxKZu-JAimw`), Backlash 2024 + SmackDown Arena Mod (TheRedWolf, 335, `1sVcYYquGF81yAT1Ojva-7Vas0DfOML6Q`).
- **Conversion path for every arena pack:** `.cak` → CAK extraction (CAK Foundry / sourcing lane) → YOBJ→GLB like the 2K19 arenas → Bannon arena JSON + re-skin to Bannon canon. `.arenaprofile` → Bannon preset via the existing parser. `.propmaps` → Bannon `props[]`. **Do not commit the raw `.cak` files to the repo** — extract on the VM, commit the converted GLB + JSON only (same rule as the 2026-11-19 lane: downloaded mod binaries stay out of the repo).

### 2.4 Arena-adjacent, already in the repo
- `assets/reference/wwe2k26/arenas/` raw pack subfolders preserved. `docs/2K26_ARENAS.md` is the arenas-lane record. `docs/arenas/` design + wiring docs. `src/data/arena_parts_2k.ts` catalog (DecodeStatus per part).

## 3. Weapon mods (WWE 2K26)

PWM 2K26 `weapons` category: **11 mods total**. Bannon already has a weapon system to receive them: `BANNON_WEAPONS` — 10 entries (steel chair, barbwire bat, baseball bat, shovel, table, ladder, steel steps, announce desk, wood crate, cardboard box) with pickup/swing/stamina tax/break through the existing weapon laws; `src/components/wwe2k/MatchCreator.tsx` lists chair / table / kendo / sledgehammer / bat as under-ring slots. **What is missing in Bannon: real 2K26 weapon models** — the current weapons are procedural/data entries, not 2K26 meshes.

### 3.1 Pulled + verified
| Mod | Author | DLs | Contents (verified by zip listing) | Pull-in step |
|---|---|---|---|---|
| JUMBO'S DEATHMATCH STARTER PACK vol.1 | WILDJUMBO2K | 529 | 6 `.mcd`: light-tube table, light-tube door, Royal Rumble chair ×3 colours, Elias guitar (light-tube crutch). Each with `.mtls` + `.jsfb` PropConfig + Havok `.hkt` | `.mcd`→GLB (Bake Me path), `.dds`→WebP, `.hkt`→Rapier collider; map to `BANNON_WEAPONS` entries |
| ICEPICK RULZ! Weapons Pack | WILDJUMBO2K | 201 | 5 `.mcd`: bamboo sword/kendo ×2, icepick (clown horn), crowbar ×2 | Same as above |
| RUNNING WITH SCISSORS Weapons Pack | WILDJUMBO2K | 197 | 2 `.mcd`: clown shoe, large door; `.dds` textures | Same |
| Halloween Pumpkin Weapon Prop | WILDJUMBO2K | 45 | 1 `.mcd`: large door (pumpkin prop) | Same |
| IRL BakeMe Folder | JackCrimsonCAWs | 101 | 2 `.mcd`: thumbtack, thumbtacks pouch; `.dds` colour+normal | Same — thumbtacks are the deathmatch floor hazard Bannon lacks |
| Simple Light Tube Deathmatch Propset | WILDJUMBO2K | 188 | 9 entries, `.jsfb` propset + `LIGHTTUBE.cak` | Propset → arena props; `.cak` → extract |

### 3.2 Not yet pulled
- **GOLDEN MODDERS Move/Weapon Pack** (WILDJUMBO2K, 255 dl, Drive `1Ked857fuun08Qs1I3g7OlAPYwcBnj14Q`) — **PULLED+VERIFIED** 2026-11-22 after the Drive queue finished: 126 MB, 533 entries, 11 `.mcd` (modded moves incl. Chaos Theory Backbreaker + weapons).
- **Chair Variants** (meowfin, 278 dl, Mega folder `XrARhAhL`) — BLOCKED, Mega folder. 42 files, 35 MB: `.dds` textures + PNGs + `.mtls` — the chair re-skin pack Bannon's chair system wants.
- **2K26 Lightsaber Pack** (Reave, 161 dl, Mega `QfVQmYqb`) — BLOCKED, Mega.
- **DUST Weapons Pack, Blood & Ash, Halloween Hardware** (JustSMash) — **PAID-LIST-ONLY** (Patreon). Listed once here per owner rule; do not keep checking. Blood & Ash had 1,573 dl, DUST 524 dl — the most-downloaded weapon packs on PWM, and the reason they are on the pay-later list.

### 3.3 Weapon format notes
- `.mcd` + `.mtls` = Bake Me mesh + material; `.dds` = textures (convert with the staged ToFromDDS / texconv); `.hkt` = Havok collision (reference for Rapier collider shapes — do not ship Havok data, rebuild the collider in Rapier); `.jsfb` PropConfig = placement/config.
- No 2K26 weapon **animations** were found as separate mods — weapon swing/hit animations come from the move/clip pipeline (§4), not the weapon packs.

## 4. Moves / animations / entrances (WWE 2K26)

PWM 2K26 `animation` category: **12 mods**. Bannon's own state: 97 clips landed (26 motions, 71.1 MB), 169 decoded, 932 verified moves, 4,829 clips in 26 banks, 4,779 not yet decoded; only the chop (clip 4662) plays in a live match. The packs below are the fastest way to add real move/entrance clips — but they are mostly Mega-hosted.

### 4.1 Pulled + verified
- **Dexters Move Pack 2K26** (DEXTER, 70 dl, Drive `1EMgkdSpekoL5sqojzPYii74wIJi1ZyfL`) — **PULLED+VERIFIED**, 1.7 MB. Per-move folders: `.move` + `Clips/*.clip` + `Defs/*.json` — 10 moves: Chaotic Dragon Suplex, Coup De Grace 2, CX '02, GourdBuster Knee Strike 2, Helluva Kick – Blue Thunder Bomb, Kyle Fletcher Scoop Slam, Powerbomb H-Bomb 1&2, Standing Shooting Star Kamigoye, Stinger Splash – Butterfly Suplex. Pull-in: `.clip` → AnimIT K26 decode (same as Bannon's own clips) → `assets/moves/2k26/clips-animit/`; `Defs/*.json` → move library entries.
- **Elias Ports, Finn Bálor Entrance Port** (Foltzyyy, direct `dl.foltzyyy.com`) — **PULLED+VERIFIED** (§0). These are character+entrance ports (`.mcd` models + `.clips`); entrance data is the useful part for Bannon's entrance system.
- **Too Cool Victory V1** (JackCrimsonCAWs, 121 dl, Drive `1uQS3woEi9ogY0VNJ6jheQKjHoPKthpb3`) — **PULLED+VERIFIED**, 3.4 MB: `1001732.adefs` + `1001732.clips` 4.26 MB + `.jsfb`. A real victory/entrance clip pair in raw `.clips` form — decode with the K26 decoder.
- **Enzo Amore & Big Cass Entrance & Victory Ports** (Foltzyyy) — **PULLED+VERIFIED** 2026-11-22: 1.1 GB, 181 entries. (The first attempt was truncated at 69 MB because the server has no byte-range support; the full re-download completed at exactly the advertised Content-Length.)

### 4.2 Not pulled (Mega — needs a Mega client or browser)
- **Tribute Move Boizzz Big Move Pack — The Ports Pack! (Part 1)** (TheGougus, 2,099 dl, Mega folder `onl2FJbL`, 426 MB) and **9-9 Game Update Match** (TheGougus, 2,033 dl, Mega folder `ZmMx3JLa`, 317.5 MB) — the two biggest 2K26 move packs on PWM. Both Mega folders.
- **Kane 2K15, Goldberg HCTP, Batista SVR 2008, Brock Lesnar Entrance Pack + WWE '13 F5** (Obi bookanobi) — all Mega files. **Brock Lesnar pack is the one with the WWE '13 F5.**
- **Vader Mastodon Entrance, Brothers of Destruction Lighting Fix** (Kreator) — Drive files, pullable next (`1tCko-6lY1ZYUBR_4aBos5a6vm_nq2ahS`, `1IOOxRXrXL3dlKlOeVHPis7ON0i6c1G6r`).
- **Unlocked Moves+ 1.2** (AlexStyles, 2K25, 1,840 dl) — `.cak` 21 MB + `ratanim.adefs` 20 MB + `CAMMoveData.jsfb` 6 MB — the unlock-everything move data; decode `.adefs` (note: the ADefs Decompresser link is dead, Drive 404).

## 5. Tools pulled / catalogued

- **PULLED+VERIFIED:** BoothLab 2K26 (ChucketCharls64, 14 MB, `BoothLab.exe` 1.1.1_beta + manual — announce-booth editor). Mod Injector / GFX Injector / GFX Converter Tools were staged on the old VM (2026-11-19 lane), not re-pulled here.
- **PULLED+VERIFIED:** AudienceLab 2K26 (ChucketCharls64, 40 MB — `AudienceLab.exe` + `texconv.exe`, crowd/audience editor, directly relevant to the fans work) and AltBelts 2K26 (ChucketCharls64, 42 MB, `AltBelts.exe` 2.1.5_beta — championship-belt editor). Both verified by zip listing 2026-11-22 after the Drive queue finished.
- **Catalogued, not pulled:** First Person Camera 2K26 v0.1.2 (TheAceThatRunsThePlace, 646 KB, PWM file `20261018231427315`, requires CakeHook — free CakeHook works; study the approach, Bannon's camera is its own system); Quick-Port Blender Plugin (Vynx.dev, 1,010 dl, https://vynx.dev/QuickPort); Arena Builder (Vynx.dev, 282 dl, https://www.vynx.dev/ArenaBuilder); GENESIS by 2KLive (2K19 suite, 970 MB, https://github.com/2KLive/Genesis — no licence stated); CakeTools 2K22 (16,655 dl — **Mega-blocked**, `EBLOCKED, User blocked`, twice 2026-11-19).

## 6. Everything else 2K26 (catalogue, PWM counts)

- **GFX 125 mods:** TNA iMPACT! '25 + '06 Show GFX, AEW Show GFX, Arena Logos, GFX CHAMP MAKER (free browser tool, https://app.gfxchampmaker.workers.dev/), Monday Night Wars UI Mod. **Re-skin rule applies (§2): GFX is the branding layer — pull the layouts, replace the logos with Bannon canon.**
- **Championships 22 mods:** AAA Championship Pack, IWGP Heavyweight V4, Lucha Underground pack, Impact X-Division / World '21 / Tag Team (ViciousPrism/PJ316), ECW Belt Pack, WWE Championship '13–'14 (63.3 MB). Belts are the one category where the 2K26 geometry is directly usable — AltBelts (§5) is the editor for them.
- **Matches 18 mods (PWM):** Punjabi Prison 2K25 (bamboo cage, `.mcd` + `.mtls` + `.dds`), Ultimate X 2K24 (TNA Ultimate X — the six-sided-adjacent match type), Dumpster Match 2K25/2K24, Darby Allin Casket Match, CLASSIC STEEL CAGE MOD V2, WCW WAR GAMES 2000, HIAC DEATHMATCH 2K24, Elimination Chamber all arenas 2K22. **OG Elimination Chamber (fixed cak) is dead (Drive 404) — do not re-attempt.**
- **Character mods (165 items) are the sibling lane's job** (`MODELS_FOR_SIBLING.md` in the 2026-11-19 lane) — not re-surveyed here. The 2K26 model audit (PR #358, 936 charIds) and texturing all 80 stock character GLBs (PR #366) are the repo-side track for those.

## 7. Other games — study / pull (owner direction, 2026-11-22)

Study design/systems only; do not copy proprietary code/assets. (Owner note in MEMORY.md, 2026-11-22: "cracked" means the code/files have ALREADY been cracked/decoded/extracted so we don't have to do it from scratch — NOT cracked/leaked SDKs. And: work from the already-extracted/decoded 2K26 files in the repo as the base — this task's external downloads were still limited to free/public mods per the brief.)

- **Casual Pro Wrestling (Patrick Dinklage)** — **NOT free on Steam: $14.99**, app 1521100, released 22 Dec 2023, Unity, 81% positive, 662 MB on disk. TapTap lists it as a free APK download (https://www.taptap.io/app/33647443) — **unverified; do not download a Steam game from a third-party APK mirror without checking it is a legitimate free release**. Needs a purchase decision (owner) or a verified free route (browser/app check on TapTap). What to study: ragdoll-physics whiplash, any-number-of-participants matches, couch/online multiplayer, wrestler creation — the "fun first, year-2000 3D wrestling" feel.
- **Neckbreaker: Visceral Pro Wrestling (Steve Masson)** — Steam app 3083730, **release date TBA, not out**. Physics-driven: smash into turnbuckles, get tangled in ropes, dive from a 20 ft balcony, active-ragdoll engine, **four- OR six-sided ring choice**, deep grappling/strikes, weapons (tables, light tubes, 20 ft ladder), career/booker/sandbox modes, creation suite. Study the Steam page + trailers only: https://store.steampowered.com/app/3083730/
- **Ultra Violence / ULTRAVIOLENCE (Gackdaw)** — **unreleased, no publisher, no date**. Deathmatch-logistics game: create-a-weapon, ropes made of light tubes, six table scaffoldings, per-side rope choice (barbed wire / no ropes / light-tube string), tear up the ring mat to expose boards then barbed-wire netting, 1v1 focus, small roster (G-Raver, Ruckus, Lou King Sharp, Akira the Death Samurai, John Wayne Murdoch, Reed Bentley), Gorelando helping with bump/spot animations. Sources: https://dailyddt.com/2021/09/24/ultra-violence-video-game-preview/ and https://www.fightful.com/wrestling/ultra-violence-wrestling-game-developer-provides-update-game/ — study only, nothing to download.
- **Wrestling Empire / WR3D 2K26 mod, Fire Pro Workshop, No Mercy/AKI, GENESIS** — see `MOD_CONTENT_HUNT.md` §3; not re-pulled today.

## 8. Paid / Joe-mashup — one-time list (owner rule: do NOT keep checking)

Per owner decision 2026-11-22: paid stuff and Joe mashup stuff go on a one-time list in the repo — wait for it to go free or pay later, do not keep checking it. This section IS that list (free items above are not on it).

- **Patreon (PWM-linked, 32 items in the 2026-11-19 catalog):** Prince ($10/mo — 2K26 arenas incl. Nuketown, Rust MW2, 2002 Raw/SmackDown climbable arenas, bracelet tacks weapon), Titavius (AEW All In London '26 arena), Believe That Arena (Velocity 2003 arena), PWMods / Joe Mashups (character mods — **Joe Mashups is the "Joe" in this rule**), WWE2KGFX, rgn_3321 (The Rock 1999 pack), MirrorballGFX, PJ316 (AEW World Championship v3.1), JustSMash (Blood & Ash 1,573 dl, DUST Weapons Pack 524 dl, Halloween Hardware), CakeView 26 (camera tool, https://www.patreon.com/PWMods/posts/cakeview-26-156735503).
- **Paid tools:** X-Packer (smacktalks, separate licence per game year), Tribute / CakeView installers (Patreon subscription per Operation Sports guide), Daz3D The Fighting Ring / Z Combat Ring (owner has Daz Genesis access — check his library first), Cults3D 1:12 arena truss STL ($7.99).
- **Joe Mashups specifically:** character mods + entrance animations on Patreon and the PWM Discord (early-access entrance animations) — login-gated + paid. Do not chase.

## 9. What is still blocked / needs a login (do not silently skip)

| Need | Where | Next step |
|---|---|---|
| Mega downloads (gm_construct, CleanSuds Stardom, JCW Arena, Chair Variants, Lightsaber Pack, Tribute move packs, Obi entrance packs) | mega.nz | Install `megatools` / `mega-cmd`, or a browser agent with a free Mega account. Mega free tier has transfer quotas — expect it to take multiple sessions. |
| MediaFire WM33 | mediafire.com/file/l9vuy5fz98xt70k | Browser agent to resolve the direct link, or `mediafire-dl` tooling. |
| Drive folders (QuietTry port packs, CM GRIMY, WCW 1996) | drive.google.com/drive/folders/… | `gdown --folder` or browser agent. |
| Sketchfab Raw ring (CC-BY) | sketchfab.com | Free Sketchfab login (browser agent). |
| smacktalks.org "Get The F Back In 2K19!" arena conversion + 65 movesets/entrances | smacktalks.org | Forum account + browser agent (attachments are login-gated). |
| rigmodels.com WWE arenas/rings (War Games Cage, Weekly Stage 2021, Smackdown Arena 2003, Def Jam Arena) | rigmodels.com | Free account signup + browser agent. |
| TNA PS2 ISO extraction | Oracle VM `/home/ubuntu/sourcing/tna/` | VM disk relief first (was 99% full, 3.2 GB free). |
| Casual Pro Wrestling | Steam $14.99 / TapTap APK | Owner purchase decision, or verify the TapTap free APK is legitimate. |
| ERAS 2K26 resume + Enzo re-download | `~/workspace/bannon-mods/` | ERAS: `curl -C -` resume (~1.06 GB left). Enzo: full re-download running in background. |

## 10. Ordered next steps

1. **Finish the one outstanding download:** ERAS resume (`curl -C -`, ~1.06 GB left). Verify with `unzip -l` / `7zz t` and record size. (TLC, HIAC, Colosseum, Golden Modders, AudienceLab, AltBelts and the Enzo re-download all finished and verified 2026-11-22.)
2. **Six-sided ring in the creator:** verify the web creator offers the six-sided option in the shipped UI; prove a live hex match (rope physics + Rapier collision + 6 corners); port the vendetta_ring.cpp angle math where Bannon's hex handling is missing it. GPL-3.0 file marking for any vendetta-derived code.
3. **Arena `.cak` extraction lane:** extract the pulled `.cak` files (Rev Free Pack 532 MB, WM42 239 MB, WM20, WM30) with CAK Foundry / the sourcing lane, YOBJ→GLB like the 2K19 arenas, wire as `K26_*` presets, **re-skin all branding to Bannon canon**.
4. **Weapons lane:** convert the 5 verified weapon packs (`.mcd`→GLB, `.dds`→WebP, `.hkt`→Rapier collider) into `BANNON_WEAPONS` entries — light-tube table/door, Royal Rumble chair, guitar, kendo, crowbar, clown shoe, thumbtacks first.
5. **Moves lane:** decode Dexter's 10 moves + Too Cool Victory `.clips` with the AnimIT K26 decoder into `assets/moves/2k26/clips-animit/`; Finn/Elias entrance data into the entrance system.
6. **Mega batch:** install a Mega client and pull the Tribute move packs + Chair Variants + JCW/gm_construct (the biggest remaining free haul).
7. **Do not commit raw mod binaries to the repo** — extract on the VM, commit converted GLB/JSON only. One PR per lane, branch → PR → merge, CHECKPOINT.md updated.

## Sources (all URLs used verbatim, nothing invented)

- Pro Wrestling Mods: https://prowrestlingmods.io — API `https://api.prowrestlingmods.io/api/data/2km_uploads` with the site's public client token from its HTML config. PWM 2K26 totals today: 446 uploads; arena 36, weapons 11, animation 12, gfx 125, tool 5, matches 2.
- Def Jam Vendetta recomp: https://github.com/jcsix694/def-jam-vendetta-recomp (GPL-3.0) — https://quiverlauncher.com/apps/def-jam-vendetta-def-jam-vendetta-recompiled
- Foltzyyy direct: https://dl.foltzyyy.com/mods/enzo-and-cass/EnzoAndCassPorts.zip, https://dl.foltzyyy.com/mods/finn-balor-2k20/FinnBalorEntrancePort.zip, https://dl.foltzyyy.com/mods/elias-performances/EliasPorts.zip
- Sketchfab Raw ring: https://sketchfab.com/3d-models/wwe-monday-night-raw-ring-98430b81b24a4550b38a6944453e9a23
- GFX Champ Maker: https://app.gfxchampmaker.workers.dev/
- GENESIS: https://github.com/2KLive/Genesis
- Casual Pro Wrestling: https://steamdb.info/app/1521100/info/ — Steam $14.99; TapTap https://www.taptap.io/app/33647443
- Neckbreaker: https://store.steampowered.com/app/3083730/
- Ultra Violence: https://dailyddt.com/2021/09/24/ultra-violence-video-game-preview/ — https://www.fightful.com/wrestling/ultra-violence-wrestling-game-developer-provides-update-game/
- Prior hunt (source of the catalogue this builds on): `assets/reference/modhunt/MOD_CONTENT_HUNT.md` in `mhvnsnt/Bannon` (2026-11-19, PR #146).
