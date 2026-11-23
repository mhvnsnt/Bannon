# Bannon — Created arenas + created shows wiring (draft bricks + specs)

- Date: 2026-11-22. Lane: created arenas + created shows wiring, like 2K26 code.
- Status: **DRAFT — specs + bricks written and validated in the workspace. Nothing
  pushed, nothing merged, nothing proven in-game.** No RUN SHOW / SIM SHOW, no
  `phone_play` census, no append into `BANNON_v150.html` yet — all of that is VM work
  (see §8).
- Builder: `bannon-created-arenas-shows/build_wiring.py` (re-runnable; template is
  `bannon-gap5/arenas/netfed.json`, 128-prop `FBannonArenaSpec` shape; PropsSet
  pattern is `bannon-registry-wired/BANNON_PROPS_SET.json`).
- Sources read first: `bannon-2k26-show-universe-island.md`,
  `bannon-missing-arenas.md`, `bannon-gap5-rebrands.md`,
  `bannon-dynasty-labyrinth-spec.md`, `bannon-shinobi-lighting-crowd.md`,
  `bannon-faceclub-shinobi-island.md`, `bannon-hidden-assets-unhidden.md`,
  `bannon-registry-wired-merge.md`, plus `~/MEMORY.md` Bannon arena/show/creator notes.
- Validation run in this lane: all JSON parses; every arena spec has exactly 128
  props; every PropsSet has exactly 128 points; all 11 `.showprofile` files are
  `ShowProfileStart` + 19 fields; both bricks' `<script>` bodies pass
  `node --check` (extracted to `.js` first — `node --check` on a `.html` file
  itself errors `ERR_UNKNOWN_FILE_EXTENSION`, which is a tooling quirk, not a
  syntax failure).

## 1. What was built (files)

All under `~/workspace/bannon-created-arenas-shows/`:

| File(s) | Contents |
|---|---|
| `arenas/*.json` (16) | Full `FBannonArenaSpec`-shaped specs, 128 props each (see §2) |
| `propsets/*.json` (53) | One 128-point PropsSet per new arena (16) + per 2K26 profile (37); points 0–19 pre-filled, 20–127 empty (see §3) |
| `arenas_37_map.json` | All 37 real 2K26 `.arenaprofile` files mapped to a Bannon target (see §4) |
| `shows/*.showprofile` (11) | 19-field Bannon schema, one per show (see §5) |
| `creator_picker_data.json` | Picker data: 53 arenas + 11 shows |
| `BANNON_CREATED_ARENAS_SHOWS_PICKER.html` | Arena picker + show picker brick (skip-missing-never-404) |
| `BANNON_ARENA_LIGHTING.html` | `arenaRig(g, spec, T)` lighting brick generalising `shinobiRig` (§6) |
| `deploy_additions.json` | Exact dirs to add to BOTH deploy lists (§7) |
| `pr/PR_PACK.txt`, `pr/PR_BODY.md` | Branch → PR instructions + PR body text |
| `build_wiring.py` | Generator (re-run to regenerate everything) |

## 2. Arena wiring status — the 16 new specs

Ring scale throughout is ×1.0 true scale (2K26 measured: 20 ft mat 5.959 m, top
1.067 m, posts ±2.943 m, ropes 0.46/0.91/1.37 m). Steps in every spec are the
owner-confirmed default: two 3-tread staircases, stage side, both corners,
(+3.044, 0, ±3.044) m, yaw 45°/135°. Capacities are design placeholders unless
stated — no book capacity exists for any of these arenas; do not quote them as canon.

| # | Arena | Brand / ring | Lighting rig | Geometry | Filled props /128 |
|---|---|---|---|---|---|
| 1 | `shinobi_island` — Shinobi Island / Level 99 | SHINOBI, SixSided 18 ft, Face Club authentic (side 4.041 m, corner-corner 8.083 m, ropes 136/88/40 cm, mat 105 cm) | `shinobiRig` (dark black + `#39ff14`, lasers, 4 moving heads, pyro, 600-fan instanced crowd, 3 draw calls) | **IN HAND** — textured GLBs verified by eye (`shinobi_island_arena.glb` 7,719 tris + `shinobi_island_ring.glb` 1,224 tris) | 108 |
| 2 | `lucha_eternal` — Lucha Eternal | LUCHA, SixSided 18 ft, TNA hex (bbox 5.486 × 4.752 m, ropes 51/97/142 cm) | `arenaRig` (`#e67e22`) | **IN HAND (ring)** — `tna_sixsided_ring_lucha.glb`; arena shell from ring kit (texturing owed) | 107 |
| 3 | `dynasty_labyrinth` — Dynasty's Labyrinth | DYNASTY, FourSided 20 ft, 8 variants in one spec: 7 layers + Tower roof | `arenaRig`, torch/gothic | **SPEC ONLY** — no geometry; 4-vs-7 gatekeeper problem OPEN, no layer names/keys, accent `#ff7a1a` is a flagged placeholder only | 91 |
| 4 | `citadel` — The Citadel / Iron Directorate | BANNON, FourSided 20 ft | `arenaRig` | SPEC ONLY | 90 |
| 5 | `gallery` — The Gallery | STICKUP, FourSided 20 ft | `arenaRig`, gothic | SPEC ONLY | 89 |
| 6 | `noise` — The Noise | SANDLOT, FourSided 18 ft | `arenaRig`, DIY punk | SPEC ONLY | 90 |
| 7 | `temple` — The Temple | LUCHA, FourSided 20 ft | `arenaRig`, Mayan | SPEC ONLY | 89 |
| 8 | `administration` — The Administration | AWE, FourSided 20 ft | `arenaRig`, corporate | SPEC ONLY | 90 |
| 9 | `sanctuary` — Sanctuary / Rebels | NWC, FourSided 20 ft | `arenaRig` | SPEC ONLY | 89 |
| 10 | `heaven` — Heaven / Mainland / Writers Room | HOLLYWOOD, FourSided 20 ft | `arenaRig` | SPEC ONLY | 89 |
| 11 | `level99_arena` — Level 99 Arena | SHINOBI, SixSided 18 ft, Face Club ring | `shinobiRig` (floating-platform variant) | **RING IN HAND**, floating platform shell SPEC ONLY | 108 |
| 12 | `hiac2009` — Hell in a Cell 2009 | BANNON, FourSided 20 ft, slot **905** | `arenaRig`, pyro | PROFILE IN HAND, geometry pending (`.cak` 75.6 MB unextracted) | 89 |
| 13 | `tlc2009` — TLC 2009 | BANNON, FourSided 20 ft, slot **888** | `arenaRig`, pyro | PROFILE IN HAND, geometry pending (RAR5 + `.cak` 149 MB) | 90 |
| 14 | `wm20` — WrestleMania 20 | AWE, FourSided 20 ft, slot **TBD** | `arenaRig`, pyro | PROFILE UNREADABLE HERE (RAR5) — slot/template/show/logo all unknown until `unrar` on VM | 87 |
| 15 | `colosseum` — The Colosseum | BANNON, FourSided 20 ft, slot **TBD** (blank in profile) | `arenaRig`, torch | PROFILE IN HAND (64-field format), geometry pending (`.cak` 277.7 MB) | 89 |
| 16 | `wm30` — WrestleMania 30 | AWE, FourSided 20 ft, slot **TBD** | `arenaRig`, pyro | **NO PROFILE AT ALL** — identity lives only inside the unextracted `.cak` (23.2 MB) | 87 |

Notes:
- **Shinobi Island vs Level 99 Arena are two different arenas** (owner 2026-11-22:
  Level 99 gets its own arena AND a place in Island mode AND a place inside the
  SHINOBI Island preset AND its own show — all of that). `shinobi_island` is the
  nightclub venue (Face Club geometry); `level99_arena` is the floating magnetic
  platform / AR cloud city, miles above the Pit.
- **LUCHA six-sided is the TNA rebrand** (owner-confirmed canon 2026-11-22).
  The TNA ring GLB is in hand; the AAA six-sided variant (`sixsided_aaa.glb`)
  is not wired here — it stays the AAA reference, not the Bannon ring.
- **Dynasty Labyrinth variants:** layers 1–7 all read name UNKNOWN /
  gatekeeper UNASSIGNED (pool of 4: Minotaur, Radiant Child, Starry Knight,
  Surrealist) / Key UNKNOWN. Nothing was assigned — the Book 4 `.txt` grep
  settles it. Tower-roof variant: two rings + one cage (`Props/2080_Wargames_Cage`),
  50-person War Games; team split / entry order / win condition / roof NOT
  stated; prove 30 live before promising 50; live play today is 1v1 only.
- **Cage matches do NOT belong to a brand's arena** (owner 2026-11-22): any
  brand can run Chamber/HIAC/cage matches at any arena. The cage props in
  these specs are match hardware, not brand assignments.
- **Gap-5 arenas are NOT duplicated here** — `netfed`, `proving_ground`,
  `sandlot` specs already exist in `bannon-gap5/arenas/` (128 props each,
  owner-approved 2026-11-22, free-only). They are referenced in the picker
  data via their show entries and in §5; the PR pack copies them from
  `bannon-gap5/` (see §7).
- Branding images: only SHINOBI (4/20) and LUCHA (4/20) have any on disk;
  all other new arenas have **0/20** — their spec image refs are marked
  `missing — generate at measured canvas`. No image was invented as existing.
  (Gap-5 brands are 20/20 already.)

## 3. PropsSets — 128 points, 0–19 pre-filled, 20–127 empty

One file per arena in `propsets/` (53 files: 16 new + 37 profile-mapped).
Pattern (from `bannon-registry-wired/BANNON_PROPS_SET.json`):

| Points | Contents |
|---|---|
| 0–2 | Steel steps: `0032_silver_stair` + `0033_silver_upper_stair` at (+304.4, 0, +304.4) cm yaw 45°, `0034_silver_lower_berth_stair` at (+304.4, 0, −304.4) cm yaw 135° |
| 3–4 | Announce table `0006` + cover `0007`, ringside (0, 0, −650) |
| 5 | Ring bell `0003`, (350, 0, −350) |
| 6 | Light rig `9271_Light_Rig`, stage (0, 0, 1200) |
| 7 | Pyro cannon `9108_Pyro_Cannon`, stage (−400, 0, 900) |
| 8 | Seating bowl `6058_Arena_Seats` (heavy decimation needed before use) |
| 9–12 | Cages **where applicable only**: `hiac2009` → HIAC 2067 at point 10; `dynasty_labyrinth` → WarGames cage 2080 at point 10; Chamber profile (slot 183) → `6312_Elimination_Chamber2017` at point 10. All other arenas: points 9–12 empty (cages are per-match hardware, not per-arena). |
| 13–19 | Ambulance 6454, Truck 9361, Arcade Machine 9350, Belt Pedestal 9438, Urn 2155, Tube Man 6056, Crowd Sign 9363 (template defaults) |
| 20–127 | Empty — free attachment points, fill from the 819-prop registry in the creator |

Per-arena dressing inside the arena specs (not the PropsSets) uses the hidden
props mapped in `bannon-missing-arenas.md` §4b (e.g. Labyrinth: 2080 + 2064 +
urn + mirror plane; Citadel: 2064 + flag + SUV; Noise: sign + trash can +
crowbar). Every dressing prop whose `.mcd` is not yet converted is labelled
"extraction pending (VM mcd2glb)" — placement specs only, no geometry claimed.
The 13 weapon GLBs already converted (`bannon-weapons-glb/glb/`, e.g. table
0005) are the only dressing props with GLBs in hand besides the ring kit.

## 4. The 37 in hand — profile map

`arenas_37_map.json`: all 37 real 2K26 `.arenaprofile` files
(`bannon-actual-arenas/arenaprofiles-2k26.json`), each mapped to a Bannon
target. Counts: 7 Rev Free Pack (RAW/SD 2026 ×3 each + Chamber 183), 24 ERAS
(WM 1–12, NWA/WCW/Halloween Havoc/Starrcade/RAW 93/Boston Garden/Collision
in Korea), 4 WM42 (990–993), JCW Lunacy, GM Construct. Target mapping follows
`bannon-2k26-show-universe-island.md` §4.2: RAW 2026 → BUC, SMACKDOWN 2026 →
JPCW, WM 1–12 → AWE, Halloween Havoc 98 → NWC, Halloween Havoc 99 → STICKUP,
Collision in Korea 95 → SHINOBI, WM42 → HOLLYWOOD, the rest of ERAS → LEGACY,
JCW → NETFED, GM → PROVING GROUND, Chamber 183 → OCTAGON (cage hardware, not
a brand arena). Logo is rewritten to NONE on Bannon export for every profile
(reskin rule). These 37 are **map entries + PropsSets only** — no full
`FBannonArenaSpec` was generated for them (profile data only, no geometry);
the per-profile build recipe is the missing-arenas §3b clone recipe
(nearest-profile clone + Bannon spec + reskin plan). Their PropsSets are the
template pattern above, with the Chamber slot getting the Chamber structure
at point 10.

## 5. Shows — 19-field `.showprofile` files

Schema (header + 19 fields): `name, arena, slogan, colours, day, gm,
participants, numberOfMatches, matchTable, championships, divisions,
powerRankings, sections, profileLogo, sourceProfile, reskinTarget, tagline,
themeSong, graphicsTheme`. (The Gap-5 files used 17 fields; `themeSong` +
`graphicsTheme` were added here because 2K26 Show Details holds theme song +
graphics — the 19-field order still needs verification against the repo
parser `BANNON_CREATE_SHOW_2K26` before export.)

| Show | Day | Brand | Arena | Status |
|---|---|---|---|---|
| MONDAY NIGHT NWC | Monday | NWC | `nwc_2k` | DRAFT — GM/roster/match table TBD (owner) |
| WEDNESDAY NIGHT SLAUGHTERHOUSE | Wednesday | STICKUP | `stickup_2k` | DRAFT — GM/roster/match table TBD |
| FRIDAY NIGHT JPCW | Friday | JPCW | `jpcw_2k` | DRAFT — GM/roster/match table TBD |
| SATURDAY NIGHT LEVEL 99 | Saturday | SHINOBI | `shinobi_island` | DRAFT — GM/roster/match table TBD |
| SUNDAY NIGHT CORE UNLOCKED | Sunday | BUC | `bannon_2k` | DRAFT — GM/roster/match table TBD |
| MONDAY NIGHT IRON | Monday | IRONDOJO | `irondojo_2k` | DRAFT — GM/roster/match table TBD |
| WEDNESDAY NIGHT VOGUE | Wednesday | HOLLYWOOD | `hollywood_2k` | DRAFT — GM/roster/match table TBD |
| NetFed (Gap-5) | **TBD** | NETFED | `netfed` | DRAFT — weekly show name TBD, **not invented** |
| The Proving Ground (Gap-5) | **TBD** | PROVING GROUND | `proving_ground` | DRAFT — weekly show name TBD, **not invented** |
| Sandlot (Gap-5) | **TBD** | SANDLOT | `sandlot` | DRAFT — weekly show name TBD, **not invented** |
| War Games Tournament Turmoil | Event (Book 4 finale) | DYNASTY | `dynasty_labyrinth` | DRAFT — event show; War Games specifics TBD |

Slogans/colours/logo slots are verbatim from `bannon-2k26-show-universe-island.md`
§4.1. Two Mondays + two Wednesdays is canon (Book 5 ch. 25–29 vs 45–46), not
a mistake. Every show carries "up to 8 titles, 2 MITB briefcases" per the
2K26 Create-A-Show structure. **No weekly show names were invented** — for
the 10 brands without a weekly in the repo (AWE, LUCHA, RISING, MAPLE,
OCTAGON, LEGACY, NETFED, PROVING, SANDLOT, DYNASTY) the name is TBD / owner
decision, unless the book `.txt` grep finds one. The React `ShowCreator.tsx`
(6 sections) vs in-engine `BANNON_CREATE_SHOW_2K26` (all 9 sections) merge is
still open — the picker brick calls `loadShow` on the in-engine brick and
alerts (never crashes) if it is not loaded.

## 6. Lighting wiring

- `BANNON_ARENA_LIGHTING.html` — `arenaRig(g, spec, T)`: generalises
  `shinobiRig()` (`bannon-rings-6-8/viewer/render.html`, fixed show time
  T=3.1 in the harness) into a parameterised rig driven by each arena spec's
  `lighting` block: accent, fog, moving-head count, lasers on/off, pyro
  on/off. Same phone-cheap rules as the Shinobi rig: 1 shadow-casting spot
  (1024 map) + N moving spots (no shadows) + hemisphere/ambient fill,
  additive translucent beams/lasers (no real volumetrics), instanced crowd
  (3 draw calls), **no SSAO pass** (~30–50% frame time on phone), gradient
  AO discs for contact shadows.
- Per-arena rig reference is in each spec's `lighting.rig` / `rigRef`:
  `shinobiRig` for `shinobi_island` + `level99_arena` (dark black + `#39ff14`,
  holographic/digital, lasers + pyro + 600-fan crowd); `arenaRig` for the
  other 14 (accent-tinted, heads/pyro per spec).
- Crowd-reaction hooks: every spec's lighting block carries
  `crowdReactionHook: "crowdReaction(momentum01)"` — crowd bob + phone-light
  amplitude 0..1 driven by match momentum (`BANNON_UNIVERSE`). The Shinobi
  crowd is a still in the harness (bob baked in); wiring it to
  `crowdReaction` is owed at append time.
- Animated sweep: in the game T advances per frame and the heads sweep; the
  harness fixes T=3.1 so the still is deterministic.
- Close-view HUD rule (shinobiRig §5b fix): HUD panels are NOT rendered in
  close view — carried in the lighting brick as `closeViewHud: false` and in
  every spec's lighting block.

## 7. Creator picker + deploy lists

- Picker brick `BANNON_CREATED_ARENAS_SHOWS_PICKER.html`: arena picker (53
  entries: 16 new + 37 profile-mapped) + show picker (11 entries). It wraps
  `BANNON_CREATE_ARENA_2K26.loadArena` / `BANNON_CREATE_SHOW_2K26.loadShow`
  when those bricks are loaded, and alerts (never fetches, never 404s) when
  an entry is spec/profile-only or its brick is not loaded. Append **after**
  `BANNON_CREATE_ARENA_2K26` / `BANNON_CREATE_SHOW_2K26` — append order
  matters. Data lives in `creator_picker_data.json` (embedded into the brick
  at build time).
- **Deploy lists — exact paths to add, in the same PR, to BOTH files**
  (`tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` **and**
  `scripts/bundle_apk_assets.cjs`), or it 404s on phone/APK:
  - `assets/creation/arenas/` (16 new specs)
  - `assets/creation/propsets/` (53 PropsSets)
  - `assets/creation/shows/` (11 showprofiles)
  - `assets/reference/modhunt/glb/rings/` (Shinobi + TNA six-sided GLBs)
  - `assets/props/2k26/` (converted hidden-prop GLBs when they land)
  - Already-covered — verify again at PR time, do not assume:
    `assets/reference/wwe2k26/glb/arena/`, `assets/reference/wwe2k26/arenas/`
  - Full list + per-file destinations in `deploy_additions.json`.
- Repo destinations (PR pack, `pr/PR_PACK.txt`): arena specs →
  `assets/creation/arenas/`, PropsSets → `assets/creation/propsets/`,
  showprofiles → `assets/creation/shows/`, 37-map + picker data →
  `assets/creation/`, bricks → `tools/bricks-2k26/`. Gap-5 specs/shows are
  copied from `bannon-gap5/` in the same PR (they already exist; do not
  re-generate them here).

## 8. What cannot be wired without VM/git auth — exact blocker

**Not attempted to push or merge — no git auth in this sandbox.** Recorded
exactly as attempted (2026-11-22):

- `git -C ~/workspace status` →
  `fatal: not a git repository (or any parent up to mount point /home)` +
  `Stopping at filesystem boundary (GIT_DISCOVERY_ACROSS_FILESYSTEM not set).`
  There is no Bannon checkout in this workspace at all.
- `gh auth status` → `You are not logged into any GitHub hosts. To log in,
  run: gh auth login`
- No branch was created, no PR was opened, no `gh` command was run against
  the repo, no clone was attempted (private repo, no auth). The PR pack in
  `pr/` is branch→PR **ready** (branch `muse/created-arenas-shows-wiring`
  from `muse/web-upgrade` → base `muse/web-upgrade`, CHECKPOINT.md first,
  add-only, no force), but it needs a machine with a checkout + git auth.

VM-only work that this lane cannot do (not a git problem — needs the Oracle
VM / a machine with the checkout):
1. `.cak` extraction (Aurora CAK Foundry; `unrar`/WinRAR first for the RARv5
   packs: ERAS, WM42, WM20, TLC) — HIAC, TLC, WM20, WM30, Colosseum geometry.
2. `.mcd` → GLB conversion for the 806 unconverted hidden props
   (`tools/mcd2glb/mcd.py` + `measure_glb.py` + `.dds`→WebP + `.hkt`→Rapier
   rebuild) — every dressing prop in §2–§3 except the ring kit + 13 weapons.
3. GLB/binary git pushes (Shinobi/TNA rings, converted props) — text push
   cannot carry binaries.
4. Append bricks into `BANNON_v150.html` + `BANNON_v150.src.html`
   (`append_bricks.py` pattern), deploy-tree check in both lists, fresh
   `phone_play` census on the hosted build, RUN SHOW + SIM SHOW per show.
5. Tier 0 bf02 decodes (`UniverseData.jsfb`, `MatchCreatorTables.jsfb`,
   `TeamsTable.jsfb`) — the per-type rule values and Universe values these
   shows/arena specs still need.
6. Book 4 `.txt` grep (settles the Labyrinth 4-vs-7, layer names, Keys,
   Tower vs Tower of Babel).

## 9. Honest gaps (do not present as done)

- **14 of 16 new arenas are spec-only** (no geometry). Only Shinobi Island
  (full) and Lucha Eternal / Level 99 (ring only) have GLBs in hand.
- **0 of 11 shows proven**: no RUN SHOW, no SIM SHOW, no `phone_play`.
  GM, rosters, match counts, match tables, divisions, power rankings are
  all TBD (owner) in every showprofile.
- **0 of 37 profiles have a full arena spec** — map + PropsSet only.
- **Branding images 0/20** for 14 of 16 new arenas (SHINOBI/LUCHA 4/20).
- **WM20 slot unknown, WM30 has no profile, Colosseum slot blank** — all
  TBD after VM extraction; nothing was guessed.
- **Dynasty branding (accent/logo/capacity) is GAP**; `#ff7a1a` is a flagged
  placeholder, not a book colour. Labyrinth layers/keys/gatekeepers are
  unassigned by design.
- **19-field showprofile schema is unverified** against the repo parser
  (`BANNON_CREATE_SHOW_2K26`); Gap-5's files used 17 fields.
- **Lighting is a brick + spec references, not a live rig** — `shinobiRig`
  is still harness-only; `arenaRig` has not run in the game; crowdReaction
  wiring is owed at append time.
- **CI/Pages status is not re-verified in this lane** (see
  `bannon-2k26-show-universe-island.md` §5.4: CI down for billing, Pages
  frozen) — merging does not currently update the Pages PWA; the testable
  surface is the hosted VM build.
