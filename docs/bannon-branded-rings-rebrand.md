# Bannon — branded rings, rebranded to Bannon canon

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357, 2026-11-22)
- Date: 2026-11-22
- Method: GitHub read tools only + public web search. No local clone, no code changes, no downloads.
- Owner decision (2026-11-22): **get ALL the branded rings, and change ALL the branding images and logos on them to match Bannon canon** — the OTTR books universe and the BANNON game. **No WWE / AAA / IMPACT / TNA branding stays on a ring in Bannon.**
- Status labels: **in repo** (a file in `mhvnsnt/Bannon`), **in hand** (a real file in `~/workspace/bannon-mods/`), **video-only** (proven to exist by footage, no download source found), **paid/watchlist** (needs a Patreon / installer / login), **failed download** (the file on disk is not what it claims to be).

## 0. The short version

- Bannon already has the machinery for this: a **reskin pipeline** (`src/data/arena_reskin.ts`) whose stated rule is *"nothing ships looking like WWE"*, and a **logo registry** (`assets/images/bannon_show_images.json`, v1.0.0, 73 slots) with real Bannon logos for all 17 canon brands.
- Bannon canon branding is fully specified for **17 brands + 7 weekly shows** (colours, taglines, logo/apron/titantron/floor/wall slots). No canon logo is missing for any of the 17 — but **no canon logo art exists yet for factions as separate ring brands**, and the **6 canon companies' palettes are still pending** (see §5).
- The branded rings worth pulling in are: the **2K26 six-sided AAA and IMPACT rings (video-only, no download found)**, the **37 2K26 arena profiles** (RAW / SmackDown / WrestleMania / NXT / ERAS / WM42 / JCW / GM), the **4 2K19 GLB arena sets** (RAW / SmackDown / WrestleMania / NXT), **WMXIX arenas** (1,167 PNG textures), **WM20 / WM30 / WM42** packs, and the **two six-sided rings already in the repo** (Def Jam Face Club, GPL-3.0; Bannon's own TNA-dimension ring).
- **Honest blocker on the downloads:** 9 of the files in `~/workspace/bannon-mods/` are Google Drive virus-scan warning HTML pages, not archives (see §1.4). The Arenas Free Pack, ERAS pack, WM42, Colosseum, Hell in a Cell, TLC 2009, Golden Modders pack, alt belts and AudienceLab did **not** actually land. They need a re-download through the Drive confirm flow (browser work), not a re-catalogue.
- **No canon doc assigns a six-sided ring to any Bannon promotion.** The strongest mapping (AAA six-sided → Lucha Eternal) is a proposal, not a canon fact — owner call needed (§4).

## 1. Branded rings — what exists, where, and what branding each carries

### 1.1 Six-sided rings

| Ring | Branding it carries | Source / status | Format |
|---|---|---|---|
| AAA six-sided | Bright yellow ring, turquoise ropes, **BARDAHL** branding, big illuminated **AAA** logos | Video-only. Gameplay Oct 14–15 2026, shared on X by Titavius; Nov 4 post credits `@ChucketCharls64 and team`. **No download link found** in web search (prowrestlingmods.io, Patreon, X). Titavius has a Patreon (AEW All Out '26 post) — treat as paid/watchlist until a free link surfaces | Unknown (2K26 mod, likely `.cak` / Tribute) |
| IMPACT six-sided | Blue ropes, **IMPACT WRESTLING** on the apron | Video-only, same source/date as AAA. Same "no download found" status | Unknown |
| THE FACE CLUB SIX SIDES (Def Jam Vendetta recomp) | Def Jam "Face Club" — light canvas mat, club crowd | **In repo:** `assets/reference/defjam-vendetta-recomp/six-sided-ring/` — `arena.json`, `vendetta_ring.cpp/.h`, `model.arena`, `picture.png`, GPL-3.0. Also **in hand:** `~/workspace/bannon-mods/def-jam-vendetta-recomp-main.zip` (51 MB, real zip) | `arena.json` params (decimetres), PS2 `DJARENA1` model |
| SIXSIDED_BANNON (Bannon's own) | None yet — procedural, TNA dimensions (9 ft sides, 18 ft corner-to-corner) | **In repo**, PR #146 (open, not in `muse/web-upgrade`); brick rebuilds it procedurally from parameters | Procedural GLB / brick params |

Note the correction to the repo's own doc: `docs/2K26_ARENAS.md` says "No public 2K26 six-sided ring mod exists (the hunt found nothing — that finding stands)". That finding is now **out of date** — the AAA and IMPACT six-sided rings demonstrably exist on video (Oct 2026). What is still true is that **no public download was found** for them.

### 1.2 WWE 2K26 branded arenas (profiles — geometry is disk-blocked, branding is in the profile fields)

37 real `.arenaprofile` files, `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json`. Branding carried per profile:

| Pack | Arenas | Branding in the file |
|---|---|---|
| 2K26 FREE PACK byRev | RAW 2026 RTW/NG/MSG, SMACKDOWN 2026 RTW/NG/MSG, ELIMINATION CHAMBER 2026 (slots 181–189) | Show RAW / SMACKDOWN / PPV, announcer ALICIA TAYLOR, logo position TOP RIGHT, CURRENT WWE LOGO (implied by template; logo field is per-profile) |
| ERAS 26 V4 | WrestleMania 1–12, NWA ON TBS, WCW Saturday Night 94/95, WCW MGM, Bash at the Beach 95, World War 3, Halloween Havoc 98/99, Starrcade 93, RAW 93, Boston Garden 88, Collision in Korea 95 (slots 801–824) | **CLASSIC WWE LOGO on all 24**, era GOLDEN ERA, announcer MIKE ROME |
| WrestleMania 42 by MF | WM42 Sat/Sun afternoon/night (slots 990–993) | CURRENT WWE LOGO, LARGE VENUE, ALICIA TAYLOR |
| JCW Lunacy (T-MAX) | JCW LUNACY | Announcer DISABLED, show MAIN EVENT |
| GM Construct | GM CONSTRUCT | Variant of slot 670 |

V1 rendering: these render through Bannon's procedural arena or the mapped 2K19 GLB sets, driven by profile fields (show → accent colour, era → gold accent). The WWE logo field is **carried in preset data, not rendered** in v1 — but it must be stripped/replaced before any `.arenaprofile` export ships, or Bannon would export a WWE-branded profile.

### 1.3 WWE 2K19 branded arena sets (in repo, real geometry + real textures)

| Set | GLBs | Branding |
|---|---|---|
| RAW | `arstadium00029` (162,604 tris) + `arfloor00062` | Real 2K19 RAW textures via `texmap.json` — WWE logos on aprons/mats/trons |
| SmackDown | `arstadium00022` + `arfloor00062` | Real 2K19 SmackDown textures — WWE logos |
| WrestleMania | `arstadium00011` + `arentrance00105` + `arceilinglight00007` | Real 2K19 WrestleMania textures — WWE logos |
| NXT | `arentrance00018` + `arfloor00062` | Real 2K19 NXT textures — WWE logos |

These are the sets the 2K26 profiles map onto (35 of 37). **This is the biggest live WWE-branding surface in the game**: the boot arena is `RAW_2K` (real 2K19 MSG geometry) whenever 2K arenas are enabled.

### 1.4 Branded packs in `~/workspace/bannon-mods/` — what actually landed

Checked 2026-11-22 by `file` + `unzip -l`. **9 files are Google Drive virus-scan warning HTML pages (~2.4 KB), not archives — failed downloads:**

| File on disk | Real status |
|---|---|
| `arenas-free-pack-1-rev.zip` | HTML warning page — FAILED |
| `eras-2k26-b4g.zip` | HTML warning page — FAILED |
| `wrestlemania-42-heisenfick.zip` | HTML warning page — FAILED |
| `the-colosseum-xeno.zip` | HTML warning page — FAILED |
| `hell-in-a-cell-2009.zip` | HTML warning page — FAILED |
| `tlc-2009-ses.zip` | HTML warning page — FAILED |
| `golden-modders-move-weapon-pack.zip` | HTML warning page — FAILED |
| `altbelts-2k26.zip` | HTML warning page — FAILED |
| `audiencelab-2k26.zip` | HTML warning page — FAILED |

**Real files in hand:**

| File | Contents | Branding |
|---|---|---|
| `wrestlemania-20.zip` (RAR v5) | `3WM_20(FIXED)/` — arena props, `.propmaps`, `.cak` (truncated per repo doc) | Contains a literal **`Old_WWElogo_Cover.propmaps`** file — WWE logo asset |
| `wrestlemania-30.zip` | `RedWolf_1_WrestleMania30.cak` (23 MB) | WrestleMania 30 arena data, WWE-branded |
| `def-jam-vendetta-recomp-main.zip` (51 MB) | Full recomp repo, GPL-3.0 | Def Jam Face Club six-sided ring (see §1.1) |
| `dexter-move-pack.zip` | `.move` + `.clip` files | Moves, not rings |
| `halloween-pumpkin-weapon-prop.zip`, `icepick-rulz-weapons-pack.zip`, `irl-bakeme-folder.zip`, `jumbo-deathmatch-starter-pack-vol1.zip`, `running-with-scissors-weapons-pack.zip` | `.mcd` weapon/prop models + `.mtls` + Havok `.hkt` + `.dds` textures | Weapons/props, not rings |

The failed 9 need re-download with the Drive `confirm=t` flow (browser work — a generic subagent cannot do the click-through). Do not re-list them as "pulled" until a real archive lands.

### 1.5 Other branded rings / arenas (not in hand)

| Ring / arena | Branding | Status |
|---|---|---|
| Nuketown (Call of Duty map, Prince) | Call of Duty Nuketown, standard WWE ring in the street | Paid — Prince's Patreon, $10/month tier for arenas. Watchlist, not pulled |
| HADY v1 global pack | 95 arenas, 200+ superstars, 45 hacked moves | Free per YouTube pinned comment; download not verified in hand — needs a pull attempt |
| WMXIX arenas | WWE (WMXIX-era) aprons/mats/trons/barricades | **In repo:** `assets/stages/wmxix/` — 40 OBJ point clouds (0 faces, not playable) + **1,167 PNG textures**. Identities "likely", unconfirmed. Reskin reference only |
| ECW-style venue | ECW | Reskin slot only (`arena_reskin.ts` `ecw` slot) — no ECW asset in hand |
| AEW All Out '26 (Titavius) | AEW | Patreon, "Available Now! On Discord". Watchlist |

## 2. Bannon canon branding — what the rebrand targets are

Source of truth: `docs/BANNON_SHOWS.md` (7 shows, Book 5 *Level 99*), `docs/arenas/ARENA_CATALOG.md` (17 presets), `assets/images/bannon_show_images.json` (logo registry v1.0.0, 73 slots used of 2,000, 17 brands).

### 2.1 The 17 canon brands (each gets a ring brand)

| Brand | Full name | Label on apron | Tagline | Accent | Tron | Arena key |
|---|---|---|---|---|---|---|
| BUC | BANNON Underground Championship | BUC | UNDERGROUND | `#ffcf33` | `#ffcf33` | BANNON_2K |
| BANNON | BANNON | BANNON | THE ARCHITECT | `#ff7a1a` | `#ff7a1a` | BANNON_2K |
| AWE | Apex Wrestling Entertainment | AWE | GLOBAL SPECTACLE | `#ffcc33` | `#ffcc33` | — |
| JPCW | Japan Proresu Championship Wrestling | JPCW | STRONG STYLE | `#33ccff` | `#33ccff` | JPCW_2K |
| NWC | NWC (The Vandal / Cassian Thorne) | NWC | HOSTILE TAKEOVER | `#22ff88` | `#22ff88` | NWC_2K |
| LUCHA | Lucha Eternal | LUCHA ETERNAL | LUCHA ETERNAL | `#e67e22` | `#ffd24a` | — |
| RISING | Rising Sun Circuit | RISING SUN | KING'S ROAD | `#ff3b3b` | `#ffffff` | — |
| MAPLE | Maple Chain | MAPLE CHAIN | THE DUNGEON | `#16a085` | `#16a085` | — |
| IRONDOJO | Iron Dojo | IRON DOJO | SHOOT-STYLE | `#8895a5` | `#8895a5` | IRONDOJO_2K |
| SANDLOT | Sandlot | SANDLOT | BACKYARD WARFARE | `#b8862f` | `#8a6a2a` | — |
| OCTAGON | Octagon League | OCTAGON | NO ESCAPE | `#11cfff` | `#11cfff` | — |
| LEGACY | Legacy Territories | LEGACY | TERRITORY DAYS | `#b8912f` | `#d9b84a` | — |
| NETFED | NetFed | NETFED | GONE VIRAL | `#2980f0` | `#2980f0` | — |
| PROVING | The Proving Ground | PROVING GROUND | PROVE IT | `#7f8c8d` | `#9aa7a8` | — |
| STICKUP | Stick-Up Cult | THE CULT | THE CONGREGATION | `#ff2222` | `#ff2222` | STICKUP_2K |
| HOLLYWOOD | Hollywood | HOLLYWOOD | BOX OFFICE | `#d4af37` | `#ffe08a` | HOLLYWOOD_2K |
| SHINOBI | Shinobi 99 | SHINOBI 99 | LEVEL 99 | `#39ff14` | `#39ff14` | SHINOBI_2K |

Plus **canon-only, no arena yet:** **The Pit** (Jack Slade's promotion, Industrial Zone Sector 3, steel cable ropes — `canon/05a_book5_level99_part1.md:35,55,82,83`, `unreal/Content/Data/Arenas/canon_the_pit.json`). The Pit is the one canon venue with a **different ring spec in the books** (steel cable ropes, not standard ropes) — flag for the ring-type mapping, not just branding.

### 2.2 The 7 weekly shows (Book 5, verbatim names — no renames)

| Show | Day | Brand | Arena | Slogan | Colours | Logo slots (registry) |
|---|---|---|---|---|---|---|
| MONDAY NIGHT NWC | Monday | NWC | NWC_2K | "They fight for honor. We fight for equity." | `#7a3ad0` / `#22ff88` | logo 20015, apron 20115, tron 20215 |
| WEDNESDAY NIGHT SLAUGHTERHOUSE | Wednesday | STICKUP | STICKUP_2K | "Blood for the Martyr." | `#ff2222` / `#1e1e1e` | logo 20025, apron 20125, tron 20225, floor 20315, wall 20415 |
| FRIDAY NIGHT JPCW | Friday | JPCW | JPCW_2K | "We are the bone-breakers. We are the architects of pain." | `#2c3e78` / `#33ccff` | logo 20014, apron 20114, tron 20214 |
| SATURDAY NIGHT LEVEL 99 | Saturday | SHINOBI | SHINOBI_2K | "I am the meta. I am the frame rate." | `#39ff14` / `#0a0a0a` | logo 20027, apron 20127, tron 20227, floor 20314, wall 20414 |
| SUNDAY NIGHT CORE UNLOCKED | Sunday | BUC | BANNON_2K | "You can't delete the root directory." | `#ffcf33` / `#111111` | logo 20011, apron 20111, tron 20211, floor 20311, wall 20411 |
| MONDAY NIGHT IRON | Monday | IRONDOJO | IRONDOJO_2K | "We don't fight for ratings. We fight for rations." | `#8895a5` / `#34495e` | logo 20019, apron 20119, tron 20219 |
| WEDNESDAY NIGHT VOGUE | Wednesday | HOLLYWOOD | HOLLYWOOD_2K | "Tonight we don't wrestle. We perform." | `#d4af37` / `#111111` | logo 20026, apron 20126, tron 20226 |

Two Mondays + two Wednesdays is canon (Act I lineup vs post-Crash lineup, Book 5 ch. 25–29 vs 45–46), not a mistake.

### 2.3 Logo art that already exists

- Registry: `assets/images/bannon_show_images.json` — 73 slots. Surfaces: logo 512×512 PNG (transparent, SVG vector source kept alongside), apron 1024×128 PNG, titantron 1024×512 PNG/JPG (2:1, matches the 8.4×4.2 m tron), floor 1024×1024, wall 1024×1024.
- Files: `assets/images/shows/<brand-lower>/` — `logo.png`, `apron.png`, `titantron.png` (`.jpg` for BUC / STICKUP / SHINOBI, AI photo art), plus `floor.png` / `wall.png` for **6 brands (BUC, BANNON, AWE, SHINOBI, STICKUP, LUCHA)** — corrected 2026-11-22 per `bannon-branding-measurements.md` ruling C5 (the registry has floor + wall for 6 brands, not the 3 v1 flagships as previously written).
- Methods recorded in the registry: generative (PIL), vector (hand SVG → PNG via headless Chromium), AI (look-checked, white-keyed).
- **Gap:** only those 6 brands have floor/wall art. The other 11 brands have logo/apron/titantron only. Floor/wall for the rest is owed, not missing-by-design.
- **Gap:** the registry names *brands*, not weekly shows — e.g. BUC brand set is "BANNON Underground Championship" while the weekly show is SUNDAY NIGHT CORE UNLOCKED. Both levels are book-grounded; the rebrand must use the brand set for ring branding, not the show name.

### 2.4 Factions — they map to shows/presets, not to separate ring brands

No canon doc gives a faction its own ring brand separate from its promotion/show. Factions that appear in the books map onto existing brands:

- Stick-Up Cult → STICKUP brand / SLAUGHTERHOUSE show
- NWC / The Vandal's takeover → NWC brand / MONDAY NIGHT NWC
- Iron Directorate → IRONDOJO brand / MONDAY NIGHT IRON
- Trap Shinobi / Neon Olympus / The Island → SHINOBI brand / LEVEL 99
- El Jefe's lucha temple → LUCHA brand
- Samurai Temple dojo → IRONDOJO brand

If the owner wants faction-specific rings (e.g. a Cult-only ring distinct from the STICKUP show ring), that is a **new canon decision, not in the repo** — flag, don't invent. The OTTR promotions/factions mapping lane (`bannon-ottr-promotions-arenas.md`, in progress at time of writing) is the place that list lands.

### 2.5 Gap: the 6 canon companies

`docs/ARENA_MAP_WWE.md` states it plainly: *"The owner's palettes for the 6 canon companies are still pending — no names or colors have been invented for them, and none are invented here."* (`tools/generative/world/ring_variants.py`: HOUSE + COMPANY_01–06 are placeholder colour slots.) Until the owner names them, no ring can be branded for them. Do not fill this gap with guesses.

## 3. How Bannon already does ring branding (the machinery to reuse)

### 3.1 The reskin pipeline — `src/data/arena_reskin.ts` (exists, use it, don't rebuild it)

- `ReskinPlan`: source WWE arena → target Bannon arena + `ReskinPalette` (primary / accent / mat / ropes / trim) + `LogoSwap[]` + `NameSwap[]` + `TrimSwap[]`.
- `LogoSwap` slots: **`mat` | `apron` | `tron` | `barricade` | `stage`** — `wweLogo` (label, e.g. 'RAW logo') → `bannonLogoUrl` (uploaded logo URL from the creator).
- `NameSwap`: e.g. 'Monday Night RAW' → Bannon name. `TrimSwap`: trim / decal / banner / ringpost.
- `applyReskinPlan()` is a **pure function** — settings in, new settings out, original untouched; the arena remembers what it was reskinned from, so history is never lost. The creator has a Reskin panel that runs it.
- `ReskinnableArenaSettings` fields a reskin touches: `arenaName`, `matTexture`, `matColor`, `apronColor`, `apronLogoUrl`, `tronLogoUrl`, `barricadeLogoUrl`, `ropeColor`, `lightingRig`, `lightingColor`, `ringPostColors`, `reskin`.
- **Stale gap:** `WWE_ARENA_SLOTS` has 8 slots (raw, smackdown, nxt, wrestlemania, summerslam, royal_rumble, msg, ecw) but `BANNON_ARENA_TARGETS` has only **6** (fire, cold, void, god_within, backyard, stickup) — the old 3-theme model. It does **not** include the 17 canon brands. Extending the target list to all 17 is step 1 of the work (§6).
- House palette default: Fire theme — primary/accent/mat/ropes/trim `#ff4500` / `#2c2420`.

### 3.2 The logo registry — `assets/images/bannon_show_images.json` (exists, PR #208)

See §2.3. `BANNON_SHOWS.logoSlots()` resolves each show to its slot IDs; paths resolve through `window.BANNON_IMAGES` once PR #208 lands; until then slot IDs with null paths and nothing breaks.

### 3.3 Ring mats and aprons — the catalog

- `src/data/arena_parts_2k.ts`: `wwe2k19_arena_ring_mats` — ring canvas + centre logo, canvas 1024×1024; `wwe2k19_arena_apron` — apron textures, two per file (perpendicular sides), canvas 1024×256, shared apron mesh. Both `part-known-path-UNVERIFIED` (2K19 PAC subfolder / 2K26 CAK inner path TBD).
- Bannon's own mat: `assets/ring/bannon_mat_logo.png` — BANNON centre logo on the canvas mat (used by the titantron screen in the catalog; the web ring's mat is a canvas texture with BANNON/FIGHTER centre logo, seams and scuffs).
- Mat styles in the creator (not arenas): King's Road Gold, Canvas Noir, Madison Square Blue, Metallic Mech Grid.
- Hex ring mat: canvas texture on a `ShapeGeometry` with planar UVs — hexagon border + 6 corner pads + centre logo. The Face Club gets a **light canvas mat** like the DJV reference. Rebranding a hex ring means regenerating this canvas with the canon brand's logo/colours, not swapping a texture file.

### 3.4 Texture-swap tools

- `tools/assets/optimize_gltf.cjs --mode=texture --max=1024` — WebP via sharp. Use for any GLB texture swap (2K19 arena GLBs, ring kit GLBs). **KTX2 is not wired** in that tool (header says it would need KTX2Loader + Basis transcoder + zstd fallback) — WebP only.
- `tools/blender/build_bannon_ring.py` — bakes the web ring GLB (`assets/ring/bannon_ring.glb`); steel steps are baked in there too. A rebrand that touches the baked ring means editing the script + Blender rebuild, not editing the GLB.
- `tools/wwe2k26/arenaprofile_parser.py` + brick JS `parseArenaProfile` / `writeArenaProfile` — the `.arenaprofile` round-trip. The logo field ([33]: NONE / CLASSIC WWE LOGO / CURRENT WWE LOGO) must be rewritten to NONE on export of a rebranded arena, and the u64 part hashes export empty for customs.

## 4. Rebrand mapping — every branded ring → its Bannon canon brand

Rule applied: geometry is raw material; the brand is chosen by the closest canon parallel already recorded in the repo (ARENA_CATALOG.md "real-world parallel" column, BANNON_SHOWS.md). Where no parallel exists, the mapping is marked **owner call** — not guessed.

### 4.1 Six-sided rings (the owner's headline ask)

| Branded ring | → Bannon canon brand | Why (repo-grounded) | Ring type in Bannon |
|---|---|---|---|
| AAA six-sided (yellow, BARDAHL, teal ropes) | **LUCHA ETERNAL** | Catalog: LUCHA's real-world parallel is explicitly "AAA/CMLL — bright, masks, chaos"; festival mood, `#e67e22` / `#ffd24a` | Six-sided, LUCHA colours, LUCHA apron/mat/tron |
| IMPACT / TNA six-sided (blue ropes, IMPACT apron) | **SIXSIDED_BANNON as the generic six-sided custom variant** (no canon brand assigned) | No canon doc ties TNA/IMPACT to any Bannon promotion. Bannon already has a TNA-dimension six-sided ring as the fallback/custom variant — keep it unbranded-generic rather than forcing it onto a promotion | Six-sided, BANNON house branding, selectable in Create-A-Arena |
| THE FACE CLUB SIX SIDES (Def Jam) | **SHINOBI 99** (proposal) / or keep as FACE_CLUB_6 base | Face Club is a neon club arena; SHINOBI's parallel is "FMW/Michinoku — neon deathmatch", neon mood, `#39ff14`. This is the closest fit but it is a **proposal — owner call**. The brick already treats it as the base (`FACE_CLUB_6`) with a light canvas mat | Six-sided, SHINOBI neon rebrand if approved, else keep Face Club as a named variant with its own (non-WWE) branding |
| SIXSIDED_BANNON (TNA dims) | Generic / custom | Already Bannon's own; no external brand to strip | Six-sided, house branding |

**Owner decisions needed (do not proceed on guesses):**
1. Does any OTTR promotion use a six-sided ring as its *house* ring? No book/canon source in the repo says so. If the answer is LUCHA (AAA parallel), the AAA ring becomes the LUCHA house ring. If another promotion, say which.
2. Face Club → SHINOBI, or keep Face Club as its own named thing? (Def Jam branding is not WWE branding, but it is still not Bannon canon — the owner rule says all branding becomes Bannon canon, so it needs a canon home or a rename.)
3. Should the generic SIXSIDED_BANNON stay available as an unbranded custom six-sided option in the creator? (Recommended: yes — it is the only six-sided ring with no licensing or download problem.)

### 4.2 Four-sided WWE 2K26 / 2K19 branded rings → canon brands

The 2K19 GLB sets are the geometry; the 2K26 profiles are the branding/preset layer. Map by show, using the mapping already recorded in `docs/2K26_SHOWS.md` ("Shows reference the arenas workstream's `*_2K` keys") and `docs/BANNON_SHOWS.md` §Arenas:

| Branded source | → Bannon canon brand / arena | Notes |
|---|---|---|
| RAW 2026 RTW / NG / MSG (2K26 profiles 181/186/188) + 2K19 RAW set (`arstadium00029`) | **BUC — BANNON_2K** (Sunday Night Core Unlocked) | Already mapped in BANNON_SHOWS.md: BANNON_2K = RAW 2026 NG / RAW. RAW red → BUC gold `#ffcf33` on black |
| SMACKDOWN 2026 RTW / NG / MSG (182/187/189) + 2K19 SD set (`arstadium00022`) | **JPCW — JPCW_2K** | Already mapped: JPCW_2K = SmackDown 2026 MSG / SD. SD blue → JPCW `#2c3e78` / `#33ccff` strong style |
| NXT (2K26 template NXT) + 2K19 NXT set | **PROVING GROUND** (developmental) | Catalog parallel for PROVING is explicitly "NXT/OVW — developmental drill". NXT branding → PROVING GROUND, `#7f8c8d` |
| WrestleMania 1–12, WM42 (ERAS + MF packs) + 2K19 WM set (`arstadium00011`) | **HOLLYWOOD** (big-event) and **AWE** (flagship spectacle) | WM42 → HOLLYWOOD_2K is already mapped (WrestleMania 42 Sunday Night). ERAS WM1–12 → AWE "GLOBAL SPECTACLE" `#ffcc33` is the natural home for the historic big-event set; owner to confirm the split (WM42 = Hollywood, historic WM = AWE) |
| WCW Saturday Night / MGM / Bash at the Beach / Halloween Havoc / Starrcade / NWA on TBS (ERAS) | **LEGACY** (Territory Era) | Catalog: LEGACY parallel is "NWA/Crockett — 80s smoky southern", Territory Era. Halloween Havoc 98/99 → NWC_2K / STICKUP_2K are already mapped for the two shows (see below) — those two keep their show mapping, the rest go LEGACY |
| Halloween Havoc 98 | **NWC — NWC_2K** | Already mapped in BANNON_SHOWS.md: NWC_2K = WCW Halloween Havoc 98 / WM set |
| Halloween Havoc 99 | **STICKUP — STICKUP_2K** | Already mapped: STICKUP_2K = Halloween Havoc 99 / WM |
| RAW 93 / Boston Garden 88 / Collision in Korea 95 | **LEGACY**, except Collision in Korea → **SHINOBI — SHINOBI_2K** | Already mapped: SHINOBI_2K = Collision in Korea 95 / WM. RAW 93 + Boston Garden 88 → LEGACY |
| ELIMINATION CHAMBER 2026 (183) | **OCTAGON** (cage) or **BUC** | Chamber is a structure, not a weekly brand. Octagon League is the cage brand ("NO ESCAPE"). Owner call: chamber geometry as an OCTAGON variant, or a BUC big-event variant |
| JCW Lunacy | **NETFED** (internet indies, chaotic) | Catalog: NETFED parallel is "GCW/internet indies — chaotic spot-fests". JCW Lunacy is the closest fit; announcer DISABLED fits an indie show. **APPROVED 2026-11-22, free-only** |
| GM Construct | **PROVING GROUND** (GM/construct = developmental construct) | **APPROVED 2026-11-22, free-only.** It is a construct/template arena, not a branded show arena |
| Nuketown (Prince, COD) | **SANDLOT** (backyard / outdoor DIY) or keep as a named novelty | COD branding is not WWE, but it is not Bannon canon either. Sandlot is the outdoor/backyard brand. **APPROVED 2026-11-22, free-only** — paid source ($10/mo Patreon) NOT pulled; free-only Bannon-original equivalent |
| WM20 / WM30 packs | **AWE / HOLLYWOOD** (historic WrestleMania) | WM20 RAR + WM30 `.cak` are in hand (§1.4). Same split as WM1–12 — owner confirms |
| ECW-style venue (reskin slot only, no asset) | **STICKUP** (Slaughterhouse) | Catalog: STICKUP parallel is explicitly "ECW-in-a-cathedral — grunge, cult heat". When an ECW-style asset lands, it rebrands to STICKUP |

### 4.3 What each rebrand actually swaps (per ring)

For every branded ring, all of these surfaces get the canon brand — nothing WWE/AAA/IMPACT survives on any of them:

| Surface | Source of the brand in the original | Bannon replacement | Tool / file |
|---|---|---|---|
| Mat centre logo | 2K19/2K26 mat texture; WMXIX PNG mats | Canon brand logo (registry logo slot, 512×512) on the canvas mat | `arena_reskin.ts` LogoSwap `mat`; `bannon_mat_logo.png` pattern; hex mat = regenerated canvas |
| Apron (all sides) | Apron textures (2 per file, 1024×256 / registry 1024×128) | Canon apron (registry apron slot, e.g. BUC 20111) with brand label + tagline | LogoSwap `apron`; `assets/images/shows/<brand>/apron.png` |
| Turnbuckle pads | Pad textures / pad colour | Canon accent colour pads; no WWE logo | `ringPostColors` / pad colour in palette; trim swap |
| LED apron / LED posts | LED colour + any logo | Canon accent LED | Palette `accent` |
| Titantron | Tron screen texture | Canon titantron (registry tron slot, 1024×512) | LogoSwap `tron`; `assets/images/shows/<brand>/titantron.png` |
| Barricade | Barricade panels / broadcast boards | Canon brand boards | LogoSwap `barricade` |
| Stage / ramp / entrance | Stage dressing, portal pillars | Canon palette + name | LogoSwap `stage`; palette `primary` |
| Ring skirt | Pleated skirt + printed promotion band | Canon brand band (e.g. apron skirt printing `BUC`) | Palette + name swap |
| Crowd signs | 2K crowd signs (where present) | Canon brand signs — only if the crowd system carries them; otherwise out of scope for the ring rebrand | Crowd lane, not ring lane |
| `.arenaprofile` logo field | Field [33]: CLASSIC / CURRENT WWE LOGO | NONE (or the canon brand name if the format supports it — it does not; the field is a WWE logo enum, so NONE + the brand lives in the Bannon preset, not the profile) | `arenaprofile_parser.py` / brick writer |
| Ring name / show name | e.g. 'Monday Night RAW' | Canon show/brand name (NameSwap) | `arena_reskin.ts` NameSwap |
| Rope / trim / post colours | RAW red, SD blue, etc. | Canon accent (palette `ropes`, `trim`, `ringPostColors`) | Palette |

## 5. What still carries WWE (or other outside) branding if shipped as-is — audit list

| # | Asset / surface | Outside branding that would ship | Fix |
|---|---|---|---|
| 1 | 2K19 GLB arena sets (RAW/SD/WM/NXT) via `texmap.json` | Real WWE logos on aprons, mats, trons, barricades | Reskin pipeline per ring (§4.2) + `optimize_gltf --mode=texture` on the GLBs; do not ship the raw sets as the boot arena |
| 2 | Boot arena `RAW_2K` | Real 2K19 MSG geometry + WWE textures | Same as #1 — the boot preset is the highest-priority rebrand |
| 3 | 37 `.arenaprofile` presets | Logo field CLASSIC/CURRENT WWE LOGO; show names RAW/SMACKDOWN/WRESTLEMANIA | Rewrite logo field to NONE on export; preset display names already use Bannon keys (`K26_*`) — verify no WWE show name leaks into the picker UI |
| 4 | WMXIX textures (`assets/stages/wmxix/`, 1,167 PNGs) | WWE aprons/mats/trons/barricades | Reskin reference only — strip logos before any texture ships (per `docs/ARENA_MAP_WWE.md`) |
| 5 | WM20 RAR in `~/workspace/bannon-mods/` | `Old_WWElogo_Cover.propmaps` — a literal WWE logo file | Strip/replace before any WM20 asset is converted; do not convert the logo cover |
| 6 | WM30 `.cak` in `~/workspace/bannon-mods/` | WrestleMania 30 WWE arena data | Rebrand per §4.2 (AWE/HOLLYWOOD) when converted |
| 7 | 2K26 ring kit GLBs (`assets/reference/wwe2k26/glb/arena/`, 17 GLBs) | **Unverified** — branding in the ring kit GLBs was not checked in this lane (no tri/texture manifest exists for that set). Do not claim they are clean | Audit the 17 GLBs' textures for WWE logos as part of the ring-kit step-0 per-mesh dump |
| 8 | Face Club six-sided ring | Def Jam "Face Club" branding (not WWE, still not Bannon canon) | Rebrand per §4.1 decision 2, or rename as a Bannon-original variant |
| 9 | AAA / IMPACT six-sided rings (video-only) | AAA / BARDAHL / IMPACT WRESTLING | Rebrand per §4.1 when/if a download lands; BARDAHL is a sponsor logo — it goes, not just the AAA mark |
| 10 | Nuketown (if pulled) | Call of Duty branding | Rebrand per §4.2 or keep as a clearly-labelled novelty; paid, so watchlist |
| 11 | `docs/` and code comments | WWE names in docs, slot ids (`raw`, `smackdown`), comments | Docs are not shipped to players; no code change needed for comments, but the *picker UI strings* must show Bannon names |
| 12 | Crowd shirts / signs | 2K19 `crowdseats` textures only (no people) — low risk | Verify when crowd textures land; not a ring blocker |

## 6. Work plan (ordered)

1. **Fix the failed downloads first** (browser work): re-download the 9 HTML-warning files in `~/workspace/bannon-mods/` via the Drive confirm flow — Arenas Free Pack #1, ERAS 2K26, WM42, Colosseum, Hell in a Cell, TLC 2009, Golden Modders, alt belts, AudienceLab. Until they land, the ERAS/WM42 rebrands in §4.2 are mappings of repo copies, not of the packs themselves.
2. **Extend the reskin targets**: `src/data/arena_reskin.ts` `BANNON_ARENA_TARGETS` 6 → all 17 canon brands (plus The Pit when its arena exists). Add the 17 palettes from §2.1. This is the single code change that unblocks every rebrand below.
3. **Boot arena first**: rebrand `RAW_2K` → BUC (gold `#ffcf33` on black, BUC logo/apron/tron from registry slots 20011/20111/20211). This is what the player sees first; it is also the largest WWE surface (§5 #1–2).
4. **2K19 sets**: rebrand the other three GLB sets (SD → JPCW, WM → AWE/HOLLYWOOD, NXT → PROVING GROUND) with `optimize_gltf --mode=texture` (WebP, max 1024) + reskin plans. Verify with `phone_play` census — texture swaps must not regress the tris budget.
5. **Six-sided rings**: (a) Face Club → owner decision (§4.1 #2); (b) AAA six-sided → LUCHA once a download is found — until then, build the LUCHA six-sided ring from the in-hand SIXSIDED_BANNON geometry + LUCHA branding (no download needed); (c) keep SIXSIDED_BANNON as the generic custom six-sided option.
6. **`.arenaprofile` hygiene**: logo field → NONE on every Bannon export; picker shows Bannon preset names only. Add a check to `test_brick_logic.cjs` (or the arena test) that no exported profile carries a WWE logo value.
7. **WMXIX / WM20 / WM30**: strip WWE logos at conversion time, per the existing rule in `docs/ARENA_MAP_WWE.md`; WM20's `Old_WWElogo_Cover.propmaps` is never converted.
8. **Floor/wall art for the 14 non-flagship brands** (registry gap, §2.3) — needed before those brands' arenas look finished, but not a blocker for the ring rebrand itself (rings need logo/apron/tron, which exist for all 17).
9. **The 6 canon companies**: blocked on the owner naming them + their palettes (`docs/ARENA_MAP_WWE.md`). No work to do until then.
10. **Verification per ring**: screenshot before/after (arena catalog harness `tools/harness/arena_catalog_capture.cjs`), a `ReskinPlan` saved per ring (history preserved by the pipeline), and a grep-check that no WWE/AAA/IMPACT/BARDAHL string or logo texture ships in the built arena.

## 7. Gaps and owner decisions (do not guess these)

1. **Six-sided house ring**: does any OTTR promotion use a six-sided ring as its house ring? (Proposal: LUCHA gets the AAA six-sided. Awaiting owner.)
2. **Face Club → SHINOBI or keep as its own variant?** (Proposal: SHINOBI. Awaiting owner.)
3. **WM1–12 / WM20 / WM30 split**: AWE vs HOLLYWOOD for historic WrestleManias. (Proposal: WM42 = Hollywood, historic WM = AWE. Awaiting owner.)
4. **Elimination Chamber 2026**: OCTAGON variant or BUC big-event variant?
5. **JCW Lunacy → NETFED, GM Construct → PROVING GROUND, Nuketown → SANDLOT — APPROVED 2026-11-22, free-only.** (Was "Proposals in §4.2. Awaiting owner.") Nuketown paid source ($10/mo Patreon, Prince) NOT pulled — free-only Bannon-original equivalent. Mapping landed as PR from branch `muse/gap5-rebrands` vs `muse/web-upgrade` (see `~/workspace/bannon-gap5/pr/`).
6. **The 6 canon companies**: names + palettes pending from the owner.
7. **Faction-specific rings**: no repo source gives factions separate ring brands. If wanted, owner defines which factions get their own ring vs sharing their promotion's.
8. **AAA / IMPACT six-sided downloads**: no public download found (video-only). They sit on the paid/watchlist until a free link surfaces or the owner approves a Patreon pull (Titavius Patreon exists; the six-sided ring itself has no confirmed price tier).
9. **2K26 ring kit GLB branding**: unverified — needs the ring-kit step-0 dump.
10. **The Pit**: canon venue with steel cable ropes — needs a ring-type decision (different ropes, not just different branding) and an arena build; `canon_the_pit.json` exists in Unreal, not in the web build.

## Sources

- `docs/BANNON_SHOWS.md` — 7 shows, Book 5, logo slot table, 16 promotion brands
- `docs/arenas/ARENA_CATALOG.md` — 17 presets, branding, canon sources, The Pit
- `assets/images/bannon_show_images.json` — logo registry v1.0.0, 73 slots, 17 brands, surface sizes/methods
- `docs/2K26_ARENAS.md` — 37 profiles, six-sided rings, `.arenaprofile` format, disk blocks
- `docs/2K26_SHOWS.md` — show creator, 35/37 mapping, Bannon's 16 promotion brands
- `docs/ARENA_MAP_WWE.md` + `src/data/arena_reskin.ts` — reskin pipeline, WWE slots, "nothing ships looking like WWE"
- `assets/reference/defjam-vendetta-recomp/six-sided-ring/ATTRIBUTION.md` — Face Club, GPL-3.0
- `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` — 37 profiles, zero steps/crowd fields
- `~/workspace/bannon-mods/` — checked by `file` + `unzip -l`, 2026-11-22 (9 failed HTML downloads, 9 real files)
- Web search 2026-11-22 — AAA/IMPACT six-sided videos Oct 14–16 2026 (Titavius / @ChucketCharls64), Titavius Patreon, Operation Sports mod guide, Prince Nuketown ($10/mo Patreon)
