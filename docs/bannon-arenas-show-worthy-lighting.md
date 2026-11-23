# Bannon — arenas show-worthy: production lighting + created arenas/shows

Date: 2026-11-22/23. Consolidated record of three parallel lanes.
Sources: `bannon-arenas-audit.md` (audit), `bannon-arenas-lighting-build.md`
(lighting build), `bannon-created-arenas-shows-wiring.md` (wiring).
Pattern source: `bannon-shinobi-lighting-crowd.md` (shinobiRig, DONE harness proof).

## Headline — honest first

**Production lighting is built for every arena in hand, in the render harness,
and verified by eye where stated. Exactly one arena was already lit + crowded +
textured + eye-verified end to end before this run: Shinobi Island. That is
still the only arena that is lit + crowded + textured + wired-spec'd together.**

- **Lit now (harness): 19 scenes** via one reusable `arenaRig(g, cfg)` —
  Shinobi (2), Face Club (2), LUCHA/TNA, AAA/IMPACT/BANNON six-sided,
  eight-sided ring/cage, OCTAGON, 2K19 RAW→BUC / SD→JPCW / WM→HOLLYWOOD-AWE /
  NXT→PROVING, 2K26 ring kit→BANNON, BANNON ring, BANNON stadium.
  **39 `*_lit.png` renders, 1280×720, 0 shot errors** in
  `bannon-rings-6-8/renders/`; **13 eye-checked** by the lighting lane,
  25 more rendered cleanly but not individually viewed (verdict rests on the
  viewed sibling shot of the same scene — marked as such in the lighting record).
- **Created arenas/shows wired (draft, branch→PR ready, NOT pushed/merged):**
  16 new arena specs (128 props each), 53 PropsSets (128 points each),
  37-profile map, 11 `.showprofile`s (19-field schema), creator picker brick
  + lighting brick, deploy-list additions, PR pack
  (`muse/created-arenas-shows-wiring` → `muse/web-upgrade`).
- **NOT live on the playable build:** nothing in this run is in
  `BANNON_v150.html`. Live state remains ring kit (PR #351) + chop clip 4662
  (PR #353) only. No RUN SHOW / SIM SHOW, no `phone_play` census.
- **Geometry gap:** 14 of the 16 new arena specs are spec-only (no GLB).
  Only Shinobi Island (full) and Lucha Eternal / Level 99 Arena (ring only)
  have geometry in hand. All 8 `.cak` arena packs remain unextracted.

## 1. The rig — `arenaRig(g, cfg)` (Shinobi pattern, parameterised)

File: `bannon-rings-6-8/viewer/render.html` (503 lines added, syntax-checked).
`shinobiRig(g)` is kept as a thin wrapper over
`arenaRig(g, ARENA_RIGS.shinobi_arena)` — Shinobi was **verified, not rebuilt**:
re-shot renders reproduce its numbers exactly (arena 8,307 tris,
ring 1,764–1,812 tris). Shooter: `bannon-rings-6-8/shoot_lit.py`.
GLBs linked as 23 symlinks in `bannon-rings-6-8/viewer/glb/` (no copies).

Per arena, same pattern, parameterised by `ARENA_RIGS`:
- **Ambient / AO (dark stays dark, bright stays bright):** tinted hemisphere +
  faint ambient fill per palette; FogExp2 0.0008–0.004 by arena size; **one
  shadow-casting spot only, 1024 map** (key light); gradient AO discs under
  ring/posts/steps; glowing floor outline (six/eight-sided rings only).
  **No SSAO, deliberately** — a full-screen AO pass costs ~30–50% frame time
  on a phone. Contact shadows + AO discs + hemisphere fill are the substitute.
- **Light rig (2K 9271/9289/9250 spec, procedural stand-ins):** square truss
  at trussY 9–24 m, 4/6/8 moving-head fixtures, each with lens disc, sweeping
  SpotLight (accent/accent2 alternating, no shadows) + additive beam cone
  (opacity 0.03–0.06) + floor light pool. Fixed show time T=3.1 in the harness;
  in-game T advances and heads sweep.
- **Lasers** (where canon fits): 8 thin additive beams fanning **outward**
  from truss corners over the crowd. **Pyro** (2K 9108 spec, stand-in):
  additive sprite + cone at stage corners.
- **LED / tron:** no new LED geometry — LED apron/posts, titantron and stage
  screens are already in the GLBs; the rig adds the accent wash that makes
  them read. The 39 procedural `yModelMovie` screens still render screens-off
  near-black (viewer choice; in-game they play video).
- **Crowd (2K-style, cheap):** instanced, **3 draw calls total**
  (torso/head/phones), ~48 tris/fan, phones on 8–25% by venue; two low accent
  point lights at crowd level (no shadows).
- **AR / HUD:** Shinobi / Level 99 ONLY (24 panels, far side only,
  billboarded, gated off in close view — the measured fix for the
  "laser wall" streak bug). No other arena gets HUD panels.
- **Guards kept:** finite bounding boxes on all crowd InstancedMeshes +
  `frustumCulled=false` (three.js r160 `computeBoundingBox()` NaN bug blanks
  close renders); NaN-guard on camera `lookAt`.

Two alignment fixes in the generalisation (Shinobi numbers otherwise verbatim):
1. Truss is a real square now (proof's bar loop built a doubled centre bar).
2. All 8 lasers are truly outward (proof had 2 fanning diagonally across).

**Honesty label:** truss, moving heads, beam cones, lasers, pyro cones and
crowd bodies are **procedural stand-ins built to 2K prop specs**
(9271/9289/9250/9282/9251, pyro 9108, LED_Bulb_01, CROWD FIX 3). Real `.mcd`
rigs are **not converted** — they live only inside `bakedfile01` on the
(unreachable) Oracle VM; `mcd2glb` is a VM-only step.

## 2. Per-arena lighting spec

Canon mappings: RAW→BUC `#ffcf33`, SD→JPCW `#2c3e78`/`#33ccff`,
NXT→PROVING `#7f8c8d`, WM→HOLLYWOOD `#d4af37` / AWE `#ffcc33` (WM42 =
Hollywood, historic WM = AWE is a **proposal, not an owner decision**),
TNA six-sided→LUCHA `#e67e22`/`#ffd24a`, Face Club→SHINOBI `#39ff14`,
eight-sided→OCTAGON `#11cfff`.

| Arena (scene) | Look | Accent | Heads / truss | Lasers | Pyro | Crowd | HUD |
|---|---|---|---|---|---|---|---|
| SHINOBI 99 / Level 99 (`shinobi_arena`, `shinobi_ring`) | dark black + green, AR cloud-city club | `#39ff14` / `#00e5ff` | 4 / y=10.5 | yes | yes | 600, phones 10% | **yes, 24** |
| Face Club original (`faceclub_arena`, `faceclub_ring`) | dark club, red | `#e04030` / `#ffb03a` | 4 / y=10.5 | no | no | 600, phones 10% | no |
| LUCHA ETERNAL (`tna_lucha`, `lucha_ring`) | bright festival, warm | `#e67e22` / `#ffd24a` | 4 / y=9 | yes | yes | 600, phones 15% | no |
| AAA source (`six_aaa`) | bright yellow / teal | `#ffd21a` / `#00b8a9` | 4 / y=9 | yes | yes | 600, phones 15% | no |
| IMPACT source (`six_impact`) | bright TV blue | `#1f6fff` / `#9fd4ff` | 4 / y=9 | no | no | 600, phones 15% | no |
| Six-sided BANNON (`six_bannon`) | bright orange | `#ff7a1a` / `#ffc24a` | 4 / y=9 | no | yes | 600, phones 15% | no |
| Eight-sided generic (`eight_ring`) | bright neutral TV | `#9fb4ff` / white | 4 / y=10 | no | no | 600, phones 10% | no |
| Eight-sided cage (`eight_cage`) | dark MMA cage | `#ff3b3b` / `#ff8a5c` | 4 / y=10 | no | no | 600, phones 10% | no |
| OCTAGON (`octagon`) | bright cyan, NO ESCAPE | `#11cfff` / white | 4 / y=10 | yes | yes | 600, phones 10% | no |
| RAW shell → BUC (`raw2k`) | bright production, gold | `#ffcf33` / `#ff7a1a` | 6 / y=18 | no | yes | 800, phones 12% | no |
| SmackDown shell → JPCW (`sd2k`) | bright production, blue | `#2c3e78` / `#33ccff` | 6 / y=18 | no | no | 800, phones 12% | no |
| WrestleMania → HOLLYWOOD/AWE (`wm`) | brightest, big-event gold | `#d4af37` / `#ffcc33` | 8 / y=24 | yes | yes (4 corners) | 800, phones 15% | no |
| NXT → PROVING (`nxt`) | flat bright TV, developmental | `#7f8c8d` / white | 4 / y=12 | no | no | 400, phones 10% | no |
| 2K26 ring kit → BANNON (`ringkit`) | bright production, orange | `#ff7a1a` / `#ffc24a` | 4 / y=9 | no | yes (flanking tron) | 600, phones 12% | no |
| BANNON ring (`bannonring`) | bright production, orange | `#ff7a1a` / `#ffc24a` | 4 / y=9 | no | no | 600, phones 12% | no |
| BANNON stadium (`bannon_stadium`) | bright production, orange | `#ff7a1a` / `#ffc24a` | 6 / y=18 | yes | yes | 800, phones 12% | no |
| NETFED (`netfed`) — SPEC ONLY | dim warehouse, streamed indie | `#2980f0` / `#33ccff` | 4 / y=7 | no | no | 400, phones **25%** | no |
| PROVING GROUND (`proving_ground`) — SPEC ONLY | flat gym fluorescents | `#7f8c8d` / white | 2 / y=10 | no | no | 200, phones 8% | no |
| SANDLOT (`sandlot`) — SPEC ONLY | outdoor backyard, dusk floods | `#b8862f` / `#ffd24a` | 0 (pole floods y=6) | no | no | 300, phones 10% | no |

Notes: WM scene already contains the real 2K ceiling rig
(`arceilinglight00007`, 116,237 tris) — procedural truss hangs above it
(y=24); when the real rig is measured, remove the procedural truss, don't
stack it. 2K19 stadium scenes have **no ring in them** (stadium + floor /
entrance only) — crowd rings an empty floor spot in inside shots; a combined
stadium+ring-kit scene is owed. WM/SD/NXT still carry WWE branding in source
textures (only the RAW shell has a BANNON rebrand) — lighting is canon,
branding is the retexture lane's owed work.

## 3. Budget table (phone / PWA, harness-measured `window.__tris`)

Lighting itself is cheap everywhere: **404–828 rig tris, 1 shadow map, no
SSAO.** The budget problem is venue geometry, not lighting.

| Scene | Base GLB tris | Rig tris | Crowd (fans × ~48) | Scene total |
|---|---|---|---|---|
| shinobi_arena | 7,719 | 588 | 600 → 28,800 | 37,107 |
| shinobi_ring | 1,224 | 588 | 600 → 28,800 | 30,612 |
| faceclub_arena | 7,719 | 412 | 600 → 28,800 | 36,931 |
| tna_lucha | 1,490 | 540 | 600 → 28,800 | 30,830 |
| lucha_ring / six_aaa | 1,224 | 540 | 600 → 28,800 | 30,564 |
| eight_ring | 1,620 | 420 | 600 → 28,800 | 30,840 |
| eight_cage | 1,140 | 404 | 600 → 28,800 | 30,344 |
| octagon | 1,620 | 548 | 600 → 28,800 | 30,968 |
| ringkit | ~119,400 (un-optimised; optimiser proved 27,662 — ship that) | ~400 | 600 → 28,800 | ~148,600 |
| bannonring | 11,610 | ~396 | 600 → 28,800 | 40,806 |
| raw2k / sd2k | 240,984 | ~550 / 531 | 800 → 38,400 | ~279,934 / 279,915 |
| wm | 224,038 | 828 | 800 → 38,400 | 263,266 |
| nxt | 139,232 | 396 | 400 → 19,200 | 158,828 |
| bannon_stadium | 240,984 | 660 | 800 → 38,400 | 280,044 |

2K19 stadium shells are 162,604 tris each (RAW shell to ≤30k proven
unreachable by decimation — part-culling/LOD is an owner content decision);
raw ring kit ~119k (barricade 48,448 + ropes 49,740 = 98,188 of it). Crowd is
the second cost (19–38k); in-game LOD owed: far fans torso+head only, near
fans get phones.

## 4. Audit — per-arena show-worthy status (before lighting, from audit lane)

- **2K19, 8 GLBs (688,861 tris):** PASS RAW shell, SD shell, WM ceiling rig;
  PASS WITH DEFECTS WM bowl (seats wear wall texture, zebra striping), WM31
  stage, NXT stage, floor (UV smear), LED apron (screens rotated ~90°).
  Repair applied: 14 NaN-UV fixed, 46 unmapped fallback-covered; 39 procedural
  screens screens-off black by design. No lighting/crowd before this run.
- **2K26 ring kit, 17 GLBs:** show-worthy as a kit (~120k tris placed, 80%
  of ~150k phone budget); 16/17 textured; exception `2k26_floor_mattress.glb`
  (1,003 tris, 0 images, deliberate dark flat — needs CAK re-extract or a
  keep-the-flat decision). Real titantron 19.544×5.954 m.
- **Face Club / Shinobi:** Face Club full GS build 6,563/7,719 tris (85.0%)
  textured; old 2-texture build (384 tris) is stale/superseded. **Shinobi:
  SHOW-WORTHY** — the only fully lit + crowded arena.
- **TNA six-sided:** 1,482 tris, 100% real TNA textures. **LUCHA rebrand
  1,490 tris: SHOW-WORTHY**, renders PASS, arena JSON FINAL, not yet landed.
- **Six/eight-sided procedural:** six-sided 1,224 tris (97.1% textured),
  eight-sided ring 1,620 (97.8%), cage 1,140 (88.4%, fence translucent PBR).
  Eight-sided is Bannon-original — no real source exists (three lanes agree).
  Cage fence 2.40 m in GLB vs 1.753 m spec — rebuild before shipping.
- **Bannon retextures, 6 GLBs:** BANNON ring PASS WITH DEFECTS (ropes/pads
  render pale gold, not orange — Blender mesh rebuild needed; skirt solid
  orange, not banner art); LUCHA/OCTAGON rings PASS; RAW stage/floor + stadium
  PASS WITH DEFECTS (stage wordmarks fragment across atlases).
- **37 `.arenaprofile`s + 5 hidden (HIAC 905, TLC 888, WM20, Colosseum
  blank-slot 64-field, WM30 no profile):** data only, no geometry, not
  renderable alone.
- **Gap-5 specs (NETFED/PROVING/SANDLOT):** spec only, no geometry, not wired,
  no RUN/SIM SHOW. Branding images 20/20 per brand.
- **Missing arenas (13, Labyrinth first):** spec only. 4-vs-7 gatekeeper
  problem unresolved; no Dynasty accent/capacity/logo; Book 4 grep still owed.
  Colosseum is the closest existing shell to the Labyrinth.
- **`.cak` packs (8):** all unextracted (FDIR v9.9/Oodle, Aurora Windows-only,
  undownloadable here). ERAS now PULLED+VERIFIED (1,588,452,459 B, sha256
  `b7117bcf…`, `unrar t` all OK) but its `.cak` is still unextracted.
  OG Chamber dead, 3rd confirmation.

## 5. Renders — eye-check verdicts

All `*_lit.png` in `bannon-rings-6-8/renders/`, 1280×720. **13 eye-checked**
by the lighting lane; other 25 shot with zero errors, verdict rests on viewed
sibling shot + clean render.

| Shot | Verdict |
|---|---|
| `shinobi_arena_wide/close_lit`, `shinobi_ring_wide/close_lit`, `shinobi_arena_inside_lit` | PASS — regression. Dark black + `#39ff14`, SHINOBI 99 / LEVEL 99 mat, crowd with phones, pyro glow, beams. One diagonal laser sweep crosses wide frame (intentional, same as proof). Close view clean — no laser wall, no HUD streak. |
| `tna_lucha_wide/close_lit`, `lucha_ring_wide/close_lit` | PASS — bright festival. LUCHA ETERNAL apron + mat logo read, orange/gold beams + lasers, crowd with orange phones, hex floor outline, pyro. (First pass too dark/wide — hemi 1.5→1.8, crowd lights 10→30, fixed and re-shot.) |
| `six_aaa_wide/close_lit` | PASS — yellow ring, teal ropes, yellow/teal beams and lasers, yellow phones. Accent-swap machinery works. |
| `six_impact_wide/close_lit`, `six_bannon_wide/close_lit` | PASS — blue TV / orange house respectively; no lasers/pyro where canon says none. |
| `eight_ring_wide/close_lit`, `octagon_wide/close_lit` | PASS — cyan OCTAGON mat reads, floor outline, cyan lasers + pyro on Octagon, plain bright TV on generic eight-sided. |
| `eight_cage_wide/close_lit` | PASS — dark cage, red accent, no lasers/pyro, crowd reads. |
| `faceclub_arena_wide/close_lit`, `faceclub_ring_wide/close_lit` | PASS — dark red club; Def Jam SOUTH mat reads (correct: labelled original, not Shinobi reskin). Truss bar crosses wide frame, red beam cones read as heavy red wedges — truss/beams working, not a defect. |
| `ringkit_wide/close_lit` | PASS WITH NOTE — bright production, truss + beams + crowd + pyro flanking tron all read. Mat/floor render pale and mottled: source 2K26 texture, not overexposure (key 110→90 / hemi 1.6→1.4 barely changed it). No BANNON branding yet — kit branding audit owed. |
| `bannonring_wide/close_lit` | PASS — BANNON orange ring, bright production. |
| `raw2k_inside_lit`, `sd2k_inside_lit`, `bannon_stadium_inside_lit` | PASS — real arena interiors: gold/blue/orange beams, crowd with phones, stage + barricades, light pools, pyro. BANNON stadium shows orange rebrand panels. Wide shots of these three are not informative — 200 m shell occludes everything from outside (known limitation; inside is the shot). |
| `wm_inside_lit` | PASS — WRESTLEMANIA stage, gold beams + lasers, crowd with gold phones, pyro cones, light pools. Real ceiling-rig columns dominate; procedural truss hidden behind/above them. Still reads WRESTLEMANIA from source texture — rebrand owed. |
| `nxt_inside_lit` | PASS WITH NOTE — flat grey/white TV lighting, correct for PROVING. Stage white slabs are a source-texture defect (pre-existing), not a lighting artefact. Crowd thin at 400 fans — right for a developmental gym. |

Key renders (paths under `~/workspace/bannon-rings-6-8/renders/`):
shinobi_arena_inside_lit.png, shinobi_ring_wide_lit.png,
tna_lucha_wide_lit.png, octagon_wide_lit.png, raw2k_inside_lit.png,
wm_inside_lit.png, ringkit_wide_lit.png, bannon_stadium_inside_lit.png,
faceclub_arena_wide_lit.png, nxt_inside_lit.png.

## 6. Created arenas + created shows — wiring (draft, PR-ready, not landed)

All under `~/workspace/bannon-created-arenas-shows/` (2.9 MB), generator
`build_wiring.py` (re-runnable; template = Gap-5 `netfed.json`, PropsSet
pattern = registry `BANNON_PROPS_SET.json`).

- **16 new arena specs** (`arenas/*.json`), `FBannonArenaSpec`-shaped, exactly
  128 props each, ×1.0 true scale, owner steps (+3.044, 0, ±3.044) m yaw
  45°/135°: Shinobi Island, Lucha Eternal, Dynasty Labyrinth (7 layers +
  Tower roof as 8 variants in one spec), Citadel, Gallery, Noise, Temple,
  Administration, Sanctuary, Heaven, Level 99 Arena, HIAC 2009 (slot 905),
  TLC 2009 (slot 888), WM20 (slot TBD), Colosseum (slot TBD, 64-field),
  WM30 (no profile). Gap-5 arenas not duplicated — referenced from `bannon-gap5/`.
- **53 PropsSets** (`propsets/*.json`), 128 points each, 0–19 pre-filled
  (steps/announce table/ring bell/light rig/pyro/seating bowl; cages only
  where applicable — HIAC, WarGames, Chamber 183), 20–127 empty.
- **37-profile map** (`arenas_37_map.json`): every real 2K26 `.arenaprofile`
  mapped to a Bannon target (RAW 2026→BUC, SD 2026→JPCW, WM 1–12→AWE,
  Havoc 98→NWC, Havoc 99→STICKUP, Korea 95→SHINOBI, WM42→HOLLYWOOD, rest of
  ERAS→LEGACY, JCW→NETFED, GM→PROVING), logo→NONE on export. Map + PropsSet
  only, no full spec (profile data only, no geometry).
- **11 `.showprofile` files** (header + 19 fields: Gap-5 17 + `themeSong` +
  `graphicsTheme`): all 7 Book 5 weeklies with verbatim slogans/colours/logo
  slots, 3 Gap-5 shows with weekly name **TBD — not invented**, plus War Games
  Tournament Turmoil event. GM/roster/match tables TBD (owner) in all.
  Two Mondays + two Wednesdays is canon, not a mistake.
- **Creator picker brick** (`BANNON_CREATED_ARENAS_SHOWS_PICKER.html`, 53
  arenas + 11 shows, skip-missing-never-404) and **lighting brick**
  (`BANNON_ARENA_LIGHTING.html`, `arenaRig(g, spec, T)` generalising
  `shinobiRig` — 1 shadow spot, moving heads, lasers, pyro, instanced crowd,
  no SSAO, `crowdReaction(momentum01)` hook, close-view HUD gate). Both
  scripts pass `node --check` (extracted to `.js`; `node --check` on `.html`
  errors `ERR_UNKNOWN_FILE_EXTENSION`, a tooling quirk). All JSON parses;
  128-counts asserted.
- **Deploy lists:** exact dirs for BOTH `tools/hosting/build_deploy_tree.py`
  WHOLE_DIRS and `scripts/bundle_apk_assets.cjs` in `deploy_additions.json` +
  `pr/PR_PACK.txt` (branch `muse/created-arenas-shows-wiring` →
  `muse/web-upgrade`, CHECKPOINT first, add-only) with PR body in
  `pr/PR_BODY.md`.

Wiring status: geometry in hand — Shinobi Island only (full textured GLBs);
Lucha Eternal + Level 99 Arena ring-only. **14/16 new arenas spec-only.**
Shows: **0/11 proven** — no RUN SHOW, no SIM SHOW, no `phone_play`, no append
into `BANNON_v150.html`. Branding images 0/20 for 14/16 arenas
(SHINOBI/LUCHA 4/20); Gap-5 brands 20/20.

## 7. What is still NOT done and why

- **Game wiring (not harness):** `arenaRig` is a render-harness proof. Game
  brick (arena-spec entry + loader + animated sweep over time instead of
  fixed T=3.1 + crowd wired to `crowdReaction` / match momentum) is drafted
  (`BANNON_ARENA_LIGHTING.html`) but not appended, not in any PR, not on the
  playable build. Harness numbers are not in-game measurements.
- **Repo landing blocked (exact):** `git -C ~/workspace status` →
  `fatal: not a git repository`; `gh auth status` → `You are not logged into
  any GitHub hosts.` No Bannon checkout in this sandbox, no branch created,
  no PR opened, no clone attempted. Needs a machine with a checkout + git auth.
- **Real 2K rig geometry:** `.mcd` light rigs / pyro (9271, 9108, …) are
  VM-only (`mcd2glb` on the unreachable Oracle VM). Stand-ins swap for real
  GLBs when the VM is back: Aurora extract → `mcd2glb` → measure → decimate →
  same mounts.
- **WM ceiling rig:** real `arceilinglight00007` is in the WM scene but
  unmeasured — procedural truss stacked above it. Measure it and remove the
  procedural truss for WM.
- **Stadium + ring combined scene:** 2K19 stadium scenes have no ring; inside
  shots ring an empty floor. Combined scene (stadium + ring kit + steps +
  barricade + announce table) owed before any of these reads as a match venue.
- **Rebrand textures for WM / SD / NXT:** only the RAW shell has a BANNON
  rebrand. WM still reads WRESTLEMANIA, SD/NXT still carry WWE branding in
  source textures. Ring-kit branding audit also owed.
- **Crowd reactions:** crowd is a still (bob baked in). Wiring to
  `crowdReaction` owed at append time, same as Shinobi.
- **Stadium LOD / part-culling:** shells (162,604 tris) and raw kit (~119k)
  blow the phone budget on geometry alone; lighting adds ~0.5k. RAW-shell-to-30k
  decision (part-culling/LOD, owner content call) still open.
- **Phone census:** nothing here has run on the phone build (VM unreachable);
  `phone_play` census after wiring.
- **Gap-5 geometry:** NETFED / PROVING / SANDLOT have lighting specs and
  nothing else — no geometry, no renders, no arena files.
- **Labyrinth gaps:** 4-vs-7 gatekeepers unassigned, layer names/keys UNKNOWN,
  Dynasty accent/capacity GAP (`#ff7a1a` flagged placeholder); WM20 slot
  unknown, WM30 no profile, Colosseum slot blank; 19-field showprofile schema
  unverified against repo parser; Book 4 `.txt` grep still owed.
- **VM-only follow-ups:** `.cak` extraction, `.mcd`→GLB for 806 props, binary
  git pushes, append + `phone_play`, Tier 0 decodes, Book 4 grep.

## 8. Files

- This record: `~/workspace/bannon-arenas-show-worthy-lighting.md`
- Audit: `~/workspace/bannon-arenas-audit.md`
- Lighting build: `~/workspace/bannon-arenas-lighting-build.md` —
  code `bannon-rings-6-8/viewer/render.html` (`ARENA_RIGS`, `arenaRig`,
  `shinobiRig` wrapper), shooter `bannon-rings-6-8/shoot_lit.py`,
  renders `bannon-rings-6-8/renders/*_lit.png` (39 files, 1280×720)
- Wiring: `~/workspace/bannon-created-arenas-shows-wiring.md` +
  `~/workspace/bannon-created-arenas-shows/` (16 arena specs, 53 PropsSets,
  37-profile map, 11 showprofiles, picker + lighting bricks, deploy
  additions, PR pack)
- Pattern source: `~/workspace/bannon-shinobi-lighting-crowd.md`
