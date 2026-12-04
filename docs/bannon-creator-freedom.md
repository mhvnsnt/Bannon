# Bannon — arena/show creator freedom vs WWE 2K26, 100%

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357, 2026-11-22)
- Date: 2026-11-22
- Method: GitHub read tools only + public web research. No local clone, no code changes.
- Companions: `bannon-steps-placement.md` (steps default + moveability), `bannon-ottr-promotions-arenas.md` (7 books, 17 promotion presets + missing arenas).
- Status labels used throughout: **UE spec** (written in `BannonArenaDefinition.h` / builder, never compiled — UE 5.8 not installed), **UI-flow spec** (written in `docs/arenas/ARENA_SUITE_UI_FLOW.md`, not implemented), **web live** (actually in `src/components/ArenaCustomizer.tsx` / the in-engine bricks in `BANNON_v150.html`), **2K26 confirmed** (official 2K Ringside Report or patch notes), **2K carried** (2K24/2K25 public sources, no 2K26-specific source found saying it changed).

## Owner decisions this file locks in

1. **Steps default — CONFIRMED.** Two staircases, 3 treads each, stage side, one per corner: one on the **left corner when walking toward the ring from the ramp** (entry corner), one on the **right far corner near the announce table**. That is the default. See §4 for coordinates in one frame.
2. **Other steps placements are starter defaults, not deleted.** Web Blender +X centred 1 staircase, and procedural +Z entrance 2-tread, are saved as other starter placement options. The user can start from any of them and move from there.
3. **Creator freedom — the brief.** Move and place **anything** freely, scale the ring bigger/smaller, customize everything. Give the WWE 2K26 arena and show creator **way more freedom than it already has, but get everything from it 100%**. That means: every 2K26 creator feature lands, then Bannon goes beyond it — never the reverse (never drop a 2K feature to make room for a Bannon one).

## 0. The three Bannon layers — read this first, or the gap table lies

Bannon does not have one creator. It has three, at three different stages of done:

| Layer | What it is | Status 2026-11-22 |
|---|---|---|
| **UE data model** (`unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h`, `Private/Arena/BannonArenaBuilder.cpp`, `unreal/Content/Data/Arenas/*.json`) | `FBannonArenaSpec`: venue, stage, titantron, mini-trons, ramp, ring, ringside, lighting, crowd, signage, props[128], branding, canon. Every surface is an `FBannonArenaPart` with `OffsetCm` / `Rotation` / `SizeCm` / colour / image / LED / movie. | **Spec written, never compiled, never rendered.** UE 5.8 not installed. `Validate()` enforces ring 14–20 ft, ropes ascending, barricade ≥ 6 ft / ≥ 42 in, props ≤ 128. |
| **Web creator** (`src/components/ArenaCustomizer.tsx`, live in the React app) | 11 tabs: templates, visuals, ring, tables, barricades, stage, lighting, venue, logos, reskin, effects. Saves one object under `customArena`. | **Live, but shallow.** See §2. No ring size/shape picker, no crowd tab, no signage tab, no Movie tab, stage parts capped at 20, logos capped at 20. |
| **In-engine bricks** (appended to `BANNON_v150.html` / `BANNON_v150.src.html`) | `BANNON_CREATE_ARENA_2K26`: 37 real 2K26 `.arenaprofile` presets, Create-A-Arena editor, `.arenaprofile` import/export, six-sided rings. `BANNON_CREATE_SHOW_2K26`: Create-A-Show editor on 2K26's real show structure. `BANNON_ARENA_2K`: 4 real 2K19 GLB arena sets. | **Live in the game build, branch `muse/2k26-arena-show`, PR vs `muse/web-upgrade`, no merges — owner reviews first.** 2K26 arenas render through 2K19 GLB sets (35/37) or procedurally (2) because `.cak` geometry is disk-blocked. |

The common trap: the UE spec and the UI-flow spec describe a creator that is **more complete than the one a player can actually open today**. The gap table in §3 keeps the three layers separate for exactly that reason.

## 1. What WWE 2K26's arena + show creator does — 100%, as far as public sources go

### 1a. Create-an-Arena — the categories

Path in game: Options → Creations → Arena, pick a custom template. The category list below is from `docs/arenas/ARENA_CREATOR_DESIGN.md` §1 (2K24 public sources: dgpWEB review, r/WWEGames CAA report, 2K Support) plus the 2K26 Ringside Report. The 2K22 guide structure (template → venue → crowd → time of day → menu image → stage → ring → ringside → name, via `docs/2K26_ARENAS.md`) matches it.

| 2K category | What it controls in 2K | 2K26 change? |
|---|---|---|
| **Venue** | ~10 building shells of different size and capacity | No 2K26-specific change found |
| **Crowd** | Audience look, chair back/seat images, crowd-side weapons | No 2K26-specific change found |
| **Movie** | Per-surface video: titantron separate from stage (wall / mini / header); LED display options (movie / always custom / entrance custom / off) | No 2K26-specific change found |
| **Arena Lighting** | Ceiling, Ring and Stage lighting; Visual Condition (Hue, Fog, Contrast, Saturation); match vs construction lighting toggle | No 2K26-specific change found |
| **Arena Props** | Own menu, **128 prop points, placeable anywhere except the ramp, the ring and most of ringside** | No 2K26-specific change found; 1.07 patch fixed control prompts disappearing while moving props, and copying props after a reverted change |
| **Stage** | Template, Construction (header → walls, stage panels, titantron, mini-trons), **Move Part** (2K24 lets the giant screen go anywhere, including above the ring and the seats), LED Display Options | No 2K26-specific change found; 2K Support thread documents titantron/mini-tron placement being hard to place |
| **Ring** | LED apron, ring posts (inner LED posts editable **per post** since 2K25 1.07), aprons labelled Camera/Crowd and Stage/Announce, mat, **steel steps**, ropes by side (Ringside / Cameraside / Announceside / Crowdside) and by tier, turnbuckle pads by tier | **2K26: built-in library of past-event apron graphics and announce-table tops** (r/WWEGames 2K26 breakdown, cited in the design doc). 1.10 patch: LED ring-post edits appearing blocked in Movie Display fixed; LED corner posts added to the LED-supported parts list |
| **Ring Side** | Announce table (1 or 2; cover and base separately), barricade (style, images, colour; **climbable since 2K25**), fence, floor mat (colour/image/pattern), ringside layout (table + timekeeper / square no timekeeper / square with timekeeper) | **2K26: LED barricades** (official Ringside Report: "Create-an-Arena now supports LED barricades, new announcer table styles, and gives new customization options for ring mat, aprons, and announcer table covers") |
| **Ribbons / signage** | Ribbon boards and guardrails take entrance video in Create-an-Entrance | No 2K26-specific change found |
| **Image canvases** | Titantron, mini-tron, wall, stage panel 1024×512; header, apron/LED apron, announce table 1024×256; electronic billboard, stage other 1024×128 (2K23 community list) | 1.07 patch: scale limiter on images reduced so all arena images may reach larger sizes |
| **Menu image** | 12 menu-image options (2K22 guide) | Carried in `.arenaprofile` field [26], values 1/6/12 observed |

**What 2K does NOT let you do (its own gaps — Bannon already records these):**
- **No rope type** (cable vs rope), no rope thickness, no tension, no turnbuckle-pad style (r/WWEGames request, cited in the design doc). Canon needs steel cable for The Pit — Bannon's schema adds `ropeType`, `ropeDiameterCm`, `bSingleCornerPad` for this.
- **No ring size/shape picker found in any public source.** No 2K26 source says the player picks 20 ft vs 18 ft vs six-sided in Create-an-Arena; size/shape come from the template. Bannon's size/shape picker (§3) is therefore already a beyond-2K feature, not a 2K feature to copy. Flagged as unverified rather than asserted.
- **No Move Part for Ring.** Move Part is a Stage feature; steps are a fixed Ring part (pick a style / enable). Letting the user move steps anywhere is a Bannon extension — see §4.
- **Manual camera** did not engage in CAA during part/image customisation until 2K25 1.07 fixed it. Bannon's UI-flow spec keeps orbit + zoom live in every section.
- **Venue features** (crowd signs, LED wristbands, tron loop, ramp lights, smoke, confetti) are toggleable from every screen since 2K25 1.07, and entering the Ring section auto-hides venue features that block the mat.

### 1b. Create-a-Show — there is no standalone "Create a Show" creator in 2K26's Creation Suite

This matters for the "100%" claim, so state it plainly: in 2K26, custom shows are made **inside Universe mode**, not in Creations. The structure (from TheGamer's *Complete Guide to Universe Mode in WWE 2K26*, search-verified 2026-11-20, as recorded in `docs/2K26_SHOWS.md`) is:

| 2K26 show section | What it holds |
|---|---|
| **Show Details** | Show name, arena, theme song, graphics, slogan, colours, graphics theme, day of week |
| **General Manager** | The person who represents the show in the draft |
| **Participants** | The superstars who compete on the show |
| **Number of Matches** | Matches per show |
| **Match Table** | Match types auto-generated + how often |
| **Edit Championships and MITB** | Championships the roster competes for, incl. MITB briefcases |
| **Edit Divisions** | Each championship has its own division; which superstar fits where |
| **Edit Power Rankings** | How everyone is ranked; those near the top get an attribute boost |
| **Day** | Day of the week the show takes place |

Around it, Universe 2K26 adds: **Universe Wizard** (choose weekly shows + PLEs, assign superstars + champions, choose start month), **Add New Show** (import a downloaded/created show or build a new one from scratch; edit RAW/SmackDown rosters, championships, divisions), **WWE Draft** (trade superstars between shows over a week; max 8 drafted per playthrough; draft rules/timeslot customisable or removable), **Watch Show mode**, improved MITB cash-ins, more promo types (Self-Promos: turn hero/heel, switch division, set challenges, leave a show; Call-Out/Interrupt: challenger picks match type or title, champion picks a show for title matches), matchmaking sliders (card sorting, scoring, title-match/rivalry/match-type bonuses), blank-canvas option (remove all default rivalries). Each show supports **up to 8 championships** (men's/women's, tag, intergender) and **2 MITB briefcases**. There is **no `.showprofile` file format** in the game or the mod community — 2K keeps custom shows in save data, not portable profile files like `.arenaprofile`. Bannon's `.showprofile` (19 fields, `ShowProfileStart`, in `docs/2K26_SHOWS.md`) is Bannon-defined, modelled on `.arenaprofile`.

MyGM 2K26 (adjacent, not the show creator): 50-week default season, 10 new match rules, 8 new match types, 11 new PLEs, intergender matches, 5/6/8-way + multi-man tags, Power Cards for PvP (toggleable), 3 new playable GMs, custom championships online, roster ~20–35 per brand.

### 1c. Suite-wide 2K26 numbers (the "100%" includes these)

- **Create-a-Superstar slots: 200** (doubled from 100). **Create-an-Image slots: 2,000** (doubled from 1,000). Body morphing, two-tone hair colour, head/body/attire from separate pools (60 attire layers + 40 head/body, 40+ body templates).
- **Create-an-Entrance:** advanced timeline for all entrance motions (champion, double champion, MITB, default, teams); Quad and Quint-sized stables supported in entrance/victory.
- **Create-a-Championship / MITB:** expanded championship parts, refreshed menu.
- **Community Creations:** cross-platform on Switch 2 (Image Uploader + mouse controls there).

## 2. What Bannon's creator does TODAY

### 2a. UE spec — the most complete layer, and the least real

`FBannonArenaSpec` (`BannonArenaDefinition.h`) already fields **every 2K category** (§1a) plus Bannon-only ones, all as data:

- Venue: 12 size classes (Club → Stadium + Cage, Cathedral, Neon, Outdoor, Void), capacity, floor/ceiling, shell level. Ring: `Shape` (FourSided/SixSided/Octagon/None), `InsideRopesCm` (default 609.6 = 20 ft), `ApronWidthCm`, `MatHeightCm`, `RopeHeightsCm` (50.8/96.5/142.2), `RopeDiameterCm`, `RopeType`, `RopeColorBySide` + `RopeColorByTier`, posts (diameter/height, `PostLed`), `TurnbucklePads`, `bSingleCornerPad`, `Mat`, `Aprons` per side, `LedApron`, `SteelSteps`, `FenceHeightCm`.
- Ringside: barricade style (Broadcast/Guardrail/LED/Cage/Rope/None), distance (244 cm), height, corner radius, segment length, breakable corners, `BarricadeLed`, floor mat, layout, announce-table count + table + cover, fence.
- Stage/titantron/mini-trons/ramp: deck size, distance from ring, header, walls[], panels[], entrance portal, tron screen size + bottom height + frame + label/tagline, mini-trons count/size/lateral offset + centre-hung 4-face tron, ramp width/heights/gap/LED edges/side parts.
- Lighting: Ceiling/Ring/Stage/Rim groups (colour, intensity, count, height, cone, moving, shadows), truss, Hue/Fog/Contrast/Saturation, ambient, fog colour, **mobile dynamic-light budget (default 4)**.
- Crowd: density, tiers, first-row distance, palette, sign/phone-light frequency, chair back/seat images, crowd weapons, standing room.
- Signage: ribbon boards + height + ribbon part, banners[], apron skirt text. Props: `Props[]` up to **128**, each with mesh/GLB source, `LocationCm`, `YawDeg`, `Scale`, physics flag.
- Branding/canon: promotion key, label, tagline, accent/tron/barricade/ramp/background colours, book source, `bCanonOnly`.
- **Every part is an `FBannonArenaPart` with `OffsetCm` / `Rotation` / `SizeCm` (0 = slot default) / colours / image / LED / movie.** `AddPiece()` applies offset + rotation + size. So the *data model* can already move/scale anything — the builder and the UI are what don't use it yet.
- **But:** never compiled, never rendered, UE 5.8 not installed. `BannonArenaBuilder::BuildRing()` derives everything from `InsideRopesCm` (Half, Deck, posts, ropes) — ring scaling is in the builder math — but steps are hard-coded in the same function (§4), and no shipped arena JSON sets any offset (all 26 have only `{partId, bEnabled, primaryColor}` for steps).

### 2b. Web creator — what a player can actually open today

`src/components/ArenaCustomizer.tsx` (11 tabs, saves one object under `customArena`):

| Tab | What it actually does today |
|---|---|
| Templates | 6 templates (Bannon Home, Cold, Void, King's Road, Backyard Brawl, Stick Up Stage) — fills mat/ropes/lighting/soundtrack. **Not** the 26 UE arenas (wiring doc §2.6: adding them is the cheapest high-value wiring, not done). |
| Visuals | Interactive constructor copy ("swap materials, adjust geometry scales") — the tab text promises more than the fields below deliver; no venue shell picker. |
| Ring | Ring model (GLB vs legacy procedural), real rope physics toggle (Rapier on/off), mat texture (4) + mat colour, **one rope colour**, apron design (plain/branded/logo) + skirt colour + apron logo, LED ring-post colours per post (4, NE/SE/NW/SW), ring-parts list (posts/ropes/pads/mat/apron/steel steps — display-only, "Bannon GLB" source). **No size picker, no shape picker, no rope type/diameter, no turnbuckle-pad colours, no mat logo slot, no steps control at all.** |
| Tables | Announce tables 1–3, cover colour + cover logo, base colour (cover/base separate, 2K25 1.07 behaviour). |
| Barricades | Barricade style (steel_barrier / protective_padding / classic_wooden) — **no LED barricade** (2K26 content, shown-but-disabled in the UI-flow spec; not in the live tab), no distance/height/corner controls in the live tab. |
| Stage | Ramp length (no_ramp / standard / extended_runway — 3 presets, not a length/height/gap editor), titantron scale **0.8–1.5 slider**, side-tron count (0/2/4/6), titantron logo. Stage parts: 6 kinds (tron_screen, led_pillar, pyro_rig, banner, ramp_panel, spotlight), **cap 20** (not 128), placed by **x/y % sliders** (not drag-to-move in 3D), each with label + image. |
| Lighting | Lighting rig style (neon_grid / concert_spotlights / classic_ambient), colour, intensity. **No per-group Ceiling/Ring/Stage/Rim controls, no Visual Condition sliders, no match/construction toggle, no mobile budget readout.** |
| Venue | Feature toggles only (crowd signs, LED wristbands, tron loop, ramp lights, smoke, confetti — per wiring doc). **No shell size/capacity picker** (wiring doc G8). |
| Logos | Upload logos, **cap 20** (not 2K26's 2,000). Images live in localStorage (~5 MB total — see `docs/CREATORS_2K.md`). |
| Reskin | Source WWE slot → Bannon target → palette → swap names/logos/trim → preview plan → apply; plan stamped on the save. A slot is only pickable once its asset is actually in the repo. **Nothing ships looking like WWE** — the reskin rule, enforced here and in the UE wiring doc §3.3. |
| Effects | Pyro launchers toggle + soundtrack pick (3 tracks). |

**No tabs at all in the live web creator:** Crowd, Movie (per-surface video/LED modes — movies live in EntranceEditor instead), Signage (apron skirt text only, via branding). The UI-flow spec (`ARENA_SUITE_UI_FLOW.md` §1) specs all three as new tabs — spec, not code.

### 2c. In-engine bricks — the closest thing to 2K26's creator that Bannon has live

- **`BANNON_CREATE_ARENA_2K26`** (`tools/wwe2k26/bricks/BANNON_CREATE_ARENA_2K26.html`): 37 real 2K26 profiles grouped by pack, pick-to-apply, six-sided quick buttons (FACE CLUB Def Jam / BANNON TNA), create form with the real 2K fields (template, venue, show, announcer, logo, era, ring shape 4-sided / 6-sided DJV / 6-sided TNA, accent colour), `.arenaprofile` export/import (58-field round-trip verified), saved customs in localStorage. **What it does not do:** no per-part editing (no ropes-by-side, no lighting, no props, no barricade images, no mat parts) — those are profile fields, not editor screens (`docs/2K26_SHOWS.md` honest gaps). Six-sided rings render procedurally, scaled ×1.20 (DJV) / ×1.75 (TNA) to contain Bannon's 7×5 m gameplay rect.
- **`BANNON_CREATE_SHOW_2K26`**: mirrors 2K26's show sections one-for-one (Show Details, GM, Participants, Number of Matches, Match Table, Championships + MITB, Divisions, Power Rankings, Day) + Saved + card (type, two wrestlers, optional title, main-event flag). RUN SHOW plays match 1 live through the real fight engine; PLAY MATCH runs one match; SIM SHOW resolves through the Universe sim. **Limits:** live tag/multi-way play is follow-up (engine `playMatch` is 1v1); show graphics are a theme select, not per-screen pickers; no real 2K26 show data file exists — the structure is from public docs, not extracted game files.
- **`ShowCreator.tsx`** (React, `bannon_show_v1`): Details (name + slogan), Music (JUKEBOX theme), Locations (towns/arenas toured), Bumpers (movies between segments), Graphics (colours + logo from image groups), Saved. **No roster/participants, no championships, no divisions, no power rankings, no match table, no GM, no day-of-week** — the 2K26 show sections live in the in-engine brick, not in this component. The two show creators are not merged; `.showprofile` saves upsert a compat entry in `bannon_show_v1` so the React creator lists them.
- **2K19 geometry brick** (`BANNON_ARENA_2K`): RAW/SmackDown/WrestleMania/NXT real GLB sets + textures; 35/37 K26 profiles map onto them.

## 3. The gap table — 2K26 vs Bannon, feature by feature

"Target" is the owner's brief: **100% of 2K26 + more freedom**. "More" means: free move (position), free rotate (yaw), free scale (size), free customise (colour/image/movie/LED) — on **every** part, not just the ones 2K lets you move.

| # | Feature | 2K26 | Bannon UE spec | Bannon web live | Target (beyond 2K) |
|---|---|---|---|---|---|
| A1 | Venue shell (size/capacity) | ~10 shells, pick | 12 size classes, capacity, floor/ceiling | Toggles only, no picker | Picker + free scale of the shell (floor size, ceiling height editable, not read-only per shell) |
| A2 | Crowd (density/tiers/first row/palette/signs/phone lights/chair images/weapons/standing) | Yes | Full `FBannonCrowdSlot` | **No tab** | Full tab + free placement of crowd sections (move a stand, change a tier's distance) |
| A3 | Movie per surface + LED modes (Off / Show Movie / Always Custom / Entrance Custom / Superstar) | Yes | `Movie` + `Led` on every part | Split: movies in EntranceEditor only | Movie/LED picker on **every** screen in the arena creator (tron, walls, header, ramp, apron, posts, barricades, ribbons) |
| A4 | Arena Lighting groups + Visual Condition + match/construction toggle | Yes | Full slot + mobile budget 4 | Rig style + colour + intensity only | Per-group controls + Visual Condition sliders + budget readout + free placement of light rigs |
| A5 | Props, 128 points, anywhere except ramp/ring/most of ringside | 128, drag-to-move | `Props[]` 128, Location/Yaw/Scale/physics | **20 stage parts, stage-only, x/y % sliders, 6 kinds** | 128 props, **drag-to-move in 3D** (not sliders), rotate, scale, any kind (KayKit + MDickie + 2K props), physics per prop — and the ringside ban lifted for parts that belong there (steps, barricade pieces) |
| A6 | Stage: template, construction, Move Part, LED options | Template + construction + Move Part (giant screen anywhere, incl. above ring/seats) | Template, deck, header, walls[], panels[], portal, distance from ring | Template-ish (ramp presets + tron scale + side trons + 20 stage parts) | Move Part on **every** stage part (not just the screen), free position/rotation/scale, snap-to-apron toggle |
| A7 | Titantron + mini-trons (size, bottom height, frame, label) | Yes | Full slots + centre-hung 4-face tron | Titantron scale 0.8–1.5 + side-tron count only | Free move/scale/rotate of tron + mini-trons, incl. centre-hung, with hard-cam blocking warning |
| A8 | Ramp (width, heights, gap, surface, LED edges) | Yes (part of Stage) | Full slot | Length preset only (none/standard/extended) | Free ramp length/width/height/gap editor + free placement (ramp angle, side parts) |
| A9 | **Ring size — bigger/smaller** | **Not found in any public source — size comes from the template** | `InsideRopesCm`, Validate 426.7–610.6 cm (14–20 ft); octagon max 915.4 cm | **One 7.0 × 5.0 m ring for every arena; no picker** | **Free ring scaling: 14–20 ft presets (16/18/20) + free scale slider within the validated range, mat height following (30/36/40 in).** See §5 for what scaling must move with it |
| A10 | **Ring shape — 4 / 6 / octagon / none** | Not found as a picker (template-driven) | `Shape` enum, builder handles 4/6/octagon/none | No picker; hex only via the in-engine brick's quick buttons | Shape picker in the Ring tab + hex geometry from the brick (DJV ×1.20 / TNA ×1.75 containment) + full hex physics follow-up (corner climbs, dives, turnbuckle logic — already flagged as follow-up in `docs/2K26_ARENAS.md`) |
| A11 | Ropes by side × tier (colour) | 4 sides × 3 tiers | `RopeColorBySide` + `RopeColorByTier` | **One rope colour** | 4×3 colour grid + "all sides / all tiers" quick-fill (UI-flow spec §1.7) |
| A12 | Rope type / diameter / tension | **2K has none** | `RopeType` (Taped/Cable/Barbed/Fence/None) + `RopeDiameterCm` 2.5–3.8 + heights array | None | Already beyond 2K in spec — wire it into the live tab: type picker + diameter slider + per-tier heights |
| A13 | Posts (diameter/height, LED per post) | Per-post LED since 2K25 1.07 | Posts + `PostLed` (single part — wiring doc §3.2: per-post colours proposed as `PostLedColorByPost`, not implemented) | LED colour per post (4) — **ahead of the UE spec here** | Per-post LED + per-post diameter/height + free post placement (posts move with the ring scale, §5) |
| A14 | Turnbuckle pads by tier + single corner pad | By tier | One `TurnbucklePads` part (per-tier colours proposed, not implemented) | Display-only ("Bannon GLB") | Colour per tier + single-corner-pad toggle + free pad placement |
| A15 | Mat (texture, colour, centre logo) | Yes, 2K26 expanded options | `Mat` part + logo image slot | Texture (4) + colour; **no logo slot** | Mat logo image slot (1024×1024) + free logo position/scale on the mat |
| A16 | Aprons per side + LED apron | Labelled Camera/Crowd, Stage/Announce; 2K26 past-event apron library | `Aprons` per side + `LedApron` | One apron design + skirt colour + one logo | Per-side apron (colour + image 1024×256 + LED mode) + past-event apron library equivalent (Bannon canon graphics) |
| A17 | **Steel steps** | Fixed Ring part: enable/style only | One shared `SteelSteps` part; builder hard-codes 2 staircases | **No steps control in the live tab** (ring-parts list only) | **§4: free move/rotate/side/count + starter defaults** |
| A18 | Announce tables (1–2, cover/base separate) | 1–2, cover/base separate; 2K26 new table styles | Count + table + cover parts | Count 1–3, cover colour + logo, base colour | Count 1–2 (2K) + free placement (position/rotation) + cover/base + new styles |
| A19 | Barricade (style/images/colour, LED, climbable) | Style/images/colour; **LED barricades new in 2K26**; climbable since 2K25 | Style enum + `BarricadeLed` part + distance/height/corner/segment/breakable | Style (3, no LED) | LED barricade (needs the 2K26 parts to land — Steam-gated, wiring doc) + free barricade placement (distance/height/corner radius/segment length) + corner images movable left/right |
| A20 | Fence + floor mat (colour/image/pattern) | Yes | `Fence` + `FloorMat` parts | No fence/floor-mat controls in the live tab | Both, with free placement |
| A21 | Ringside layout (table+timekeeper / square / square+timekeeper) | Yes | `Layout` enum | No layout picker in the live tab | Layout picker + free table/timekeeper placement |
| A22 | Ribbons / signage (ribbon boards, banners, skirt text) | Ribbon boards take entrance video | Ribbon boards + height + ribbon part, banners[], skirt text | **No tab** (skirt text via branding only) | Full Signage tab: ribbon on/off/height/image/LED, banners (image + position, free move), skirt text |
| A23 | Templates (26 UE arenas as starting points) | Custom templates | 26 JSONs exist | 6 templates only | Offer all 26 UE arenas + all 37 K26 profiles + 4 2K19 sets as templates in the web creator |
| A24 | Reskin (WWE → Bannon, nothing ships looking like WWE) | N/A (Bannon-only) | Data-only (new JSON with Bannon branding; `ReskinPlan` struct is follow-up) | **Live** (source → target → palette → names/logos/trim → preview → apply) | Same rule on the UE side + reskin for every pulled-in branded ring (see the branded-rings rebrand plan) |
| A25 | Image slots | **2,000** (2K26, doubled) | Canvas sizes per surface | **Cap 20 logos** | Raise the cap toward 2,000 (storage: localStorage ~5 MB today — moving images to real file storage is the follow-up in `docs/CREATORS_2K.md`) |
| A26 | Manual camera while customising | Fixed in 2K25 1.07 | N/A | Orbit + zoom in the preview (per UI-flow spec) | Keep orbit + zoom live in every section — never lock the camera while a part is selected |
| A27 | Search / sort / filter on lists | **2K lists have no sorting** | N/A | Search + sort + filter on templates (K2 kit) | **Already beyond 2K:** every Bannon list gets search + sort + filter (`docs/CREATORS_2K.md`) |
| A28 | Counters (parts / images) | Parts 128, images 2,000 | Validate props ≤ 128 | Counters show parts / 20, images / 20 | Counters show parts / 128, images / 2,000 |
| S1 | **Show: Details** (name, arena, theme, slogan, colours, graphics, day) | Yes (Universe) | N/A (show is not an arena spec) | ShowCreator: name + slogan only; brick: full Details | Merge the two show creators: one editor with all 2K26 sections |
| S2 | **Show: GM** | Yes | — | **Neither** creator has a GM field in the React component; brick has GM pick | Add GM pick (roster) to the merged editor |
| S3 | **Show: Participants** | Yes | — | ShowCreator: none; brick: multi-select from `ROSTER_ALL()` | Participants multi-select in the merged editor |
| S4 | **Show: Number of Matches + Match Table** | Yes (1–8 in the brick; weights 0–5 per type) | — | ShowCreator: none; brick: 1–8 + per-type weights + GENERATE CARD | Keep in the merged editor; card generation drives `BANNON_SEASON` |
| S5 | **Show: Championships + MITB** | Yes (up to 8 titles, 2 MITB) | — | ShowCreator: none; brick: title + champion rows, MITB holder, APPLY TO UNIVERSE | Same, in the merged editor |
| S6 | **Show: Divisions** | Yes | — | ShowCreator: none; brick: per-title participant chips | Same, in the merged editor |
| S7 | **Show: Power Rankings** | Yes | — | ShowCreator: none; brick: ranked list ↑/↓, top 3 sim boost | Same, in the merged editor |
| S8 | **Show: Day of week** | Yes | — | ShowCreator: none (locations = towns/arenas toured); brick: Day in Details | Day picker in the merged editor |
| S9 | **Universe Wizard + Draft + Watch Show** | Yes (2K26 new) | — | **None in Bannon** (Universe module has venues capacity/gate only; `BANNON_SEASON.venueList()` is where a booked show happens) | Universe Wizard equivalent: pick weekly shows + PLEs, assign superstars + champions, choose start month; Draft equivalent; Watch Show mode — all follow-up, none exists today |
| S10 | **Show: theme song / bumpers / graphics** | Theme song, graphics theme | — | ShowCreator: JUKEBOX theme + bumper movies + colours/logo | Keep; add per-screen show graphics (match-up screen, transition, replay, overlay — theme select only in the brick today) |

## 4. Steps — the confirmed default + the other starters

### 4a. The default (owner-confirmed 2026-11-22)

**Two staircases, 3 treads each, stage side, one per corner.** Walking toward the ring from the ramp: one staircase on the **left corner** (entry corner); the other on the **right far corner near the announce table**. This matches the UE builder's placement (`BannonArenaBuilder.cpp` 248–260: loop `Sy : {1, -1}`, stage side −X, both corners) — and the owner has now confirmed that placement as the correct default, which resolves the "placement unverified" flag in Wave 5 for the *default* (the 2K26 extracted coordinate is still open — see §4c).

Coordinates, in the **UE frame** (1 UU = 1 cm, ring centre origin, floor Z = 0, entrance −X, hardcam +Y, announce −Y), for the **20 ft ring as shipped** (InsideRopes 609.6, Apron 30.5, Deck 670.6, Half 335.3, MatZ 101.6):

| Tread | Height H | X (centre) | Y (centre) | Size (X×Y×Z) | Top |
|---|---|---|---|---|---|
| Low | 33.9 | −440.3 | ±275.3 | 30 × 90 × 33.9 | 33.9 |
| Mid | 67.7 | −410.3 | ±275.3 | 30 × 90 × 67.7 | 67.7 |
| Top | 101.6 | −380.3 | ±275.3 | 30 × 90 × 101.6 | 101.6 = mat top |

Which corner is which: Y +275.3 is the **hardcam corner**; Y −275.3 is the **announce corner**. Walking from the ramp (stage, −X) toward the ring, the entry/left corner is the one the owner means by "left corner" — in UE terms that is the hardcam-side stage corner (Y+), and the far/right corner near the announce table is Y−. **Owner to confirm the left/right mapping against the hardcam view before the UI labels them "Left (entry)" / "Right (announce)"** — the geometry is fixed; only the label mapping needs one look at the hardcam camera. Do not relabel until that check.

Re-based onto 2K26 square geometry (posts ±294.3 cm, mat top 106.7 cm): X −403 / −373 / −343, Y ±234, H 35.6 / 71.1 / 106.7, size 30 × 90 × H (from `bannon-steps-placement.md` §4a). Use the 2K26 table when the ring goes to 2K26 square geometry; use the 20 ft table until then. Do not mix them.

### 4b. The other starters (saved, not deleted)

| Starter | Source | Placement (native frame) | Notes |
|---|---|---|---|
| **Default — Stage Corners** | UE builder, owner-confirmed | §4a above: 2 sets × 3 treads, stage side, corners | The default every new arena starts from |
| **Starter B — Crowd Centre** | Web Blender `tools/blender/build_bannon_ring.py` 170–175 | 1 set × 3 treads, +X side, centred z +0.9 m; centres (4.55,−0.71,0.9) / (4.20,−0.43,0.9) / (3.85,−0.145,0.9) m; box 0.40 × 0.28 × 0.55 m; deck 7.0 × 5.0 m, floor y −0.85, mat y 0 | The only placement actually in a shipped web GLB (`assets/ring/bannon_ring.glb`). Convert to UE frame on import (its +X is the crowd side). |
| **Starter C — Entrance South** | Procedural `tools/generative/world/arena_generator.py` 145–147 (legacy) | 1 set × **2 treads**, +Z / entrance side, (1.8,0.175,4.6) / (1.8,0.35,5.3) m; size 1.2 × 0.35/0.7 × 0.9 m; canvas y 1.0 | **Fix on save as a starter:** top tread is 0.70 m vs canvas 1.0 m — it does not reach the mat. Add a third tread (top = mat) when promoting it to a starter, and record that the fix was applied. Do not ship the 2-tread version as a starter. |

Starter switching rule: picking a starter fills the per-staircase placements (§4d); moving a staircase after that does not change which starter was picked — the arena just has custom placements from then on.

### 4c. What is still NOT a 2K26 measurement

The confirmed default is **Bannon's shipped placement, confirmed by the owner as correct** — it is not a coordinate measured from a 2K26 steps part. That extraction is still open: find the steps part in `bakedfileXX.cak` (AuroraForge listing, inner path TBD), extract it, measure AABB + placement, resolve the arena-profile `part_slots` hashes. If the extracted part turns out to be a single staircase, or on the hardcam side, the measured placement replaces the §4a default and the change is recorded — the owner-confirmed default is the default *until* that measurement lands, not instead of it. Do not present §4a as "measured from 2K26" in the UI.

### 4d. Making steps (and everything) freely moveable — the concrete change

This is the same change the steps plan specified (§5 there), generalised to the whole creator — because the mechanism is identical for every part:

1. **Data:** split `FBannonRingSlot.SteelSteps` from one shared `FBannonArenaPart` into **one entry per staircase**, each with its own `OffsetCm` / `Rotation` / `SizeCm` / `Mesh` / `bEnabled` / colour, plus `Side` (Stage/Hardcam/Announce/Crowd) and `Count` (0–2). Keep a single-part fallback so the 26 shipped JSONs still load (old object → set 1 at the §4a default). The same split applies wherever one part is shared by multiple placed copies — the pattern, not just steps.
2. **Builder:** `BannonArenaBuilder::BuildRing()` — replace the hard-coded `Sy` loop with a loop over the per-staircase array; each entry places 3 treads at its stored position, defaulting to §4a when `OffsetCm` is zero. Tread heights stay `MatZ×(k+1)/3` so the top tread always meets the mat, whatever the position. Same for `build_bannon_ring.py` (steps are baked into the web GLB today — either rebuild the GLB from parameters, or take steps out of the baked GLB and place them from the arena spec at runtime, preferred). Add steps to `tools/ring/BANNON_RING_2K.html` — the 2K web brick currently places **no steps at all**.
3. **UI (Ring tab):** replace "Steel steps: enable + colour" with: enable + colour (as today) + **Move Part for steps** — select a staircase → drag to move (floor X/Y), rotate yaw, pick side, pick count (0/1/2), snap-to-apron toggle, starter-default picker (§4b), list view per staircase (side, position, rotation — tap to select, trash to remove). Same interaction as Props (§1.5 in the UI-flow spec: drag-to-move) and Stage Move Part (§1.6).
4. **Validator (warnings, not hard errors — except the ramp/ring rules):** base on the arena floor; top tread meets the mat top (±2 cm); not on the ramp; not inside the ring (inside the rope square); not blocking the hard cam; steps are **exempt** from the props "not in ringside" ban — steps belong in ringside.
5. **Verification:** `export_web_arenas.cjs --check` + `validate_arena_json.cjs` (new keys, ranges) → UE compile once UE 5.8 is installed → screenshot before/after → `phone_play` census (steps are 6 boxes, negligible tris) → live climb-in test from the stage side **and** from a user-moved set on another side — collision must follow the moved steps (trimesh pass bakes from the placed meshes).

## 5. Ring scaling — bigger/smaller, and everything that must move with it

The owner asked specifically: "you can make the ring bigger or smaller, you can scale it up or down." The scaling control is the easy part; the follow-through is the work.

**The control (target):** Ring tab, Size row: 20 ft / 18 ft / 16 ft / Octagon (30 ft cage) / None — as specced in UI-flow §1.7 — **plus a free scale slider** within the validated range (UE `Validate()`: 426.7–610.6 cm inside ropes for a ring, 14–20 ft; octagon max 915.4 cm). Mat height follows the size (40 in / 36 in / 30 in for 20/18/16 ft). Shape row: FourSided / SixSided / Octagon / None. The web build today has **no** size control — one 7.0 × 5.0 m rectangular ring for every arena (`build_bannon_ring.py`: `DECK = (7.0, 0.24, 5.0)`), and the UE JSONs carry per-promotion sizes (20 ft default; 18 ft for NWC/LEGACY/NETFED/STICKUP/IRONDOJO; 16 ft for SANDLOT) that the web build ignores (`legacyWeb.values` records the web value).

**What must scale/move with the ring (the checklist — a scale control that only resizes the deck is a bug):**

| System | What follows the scale | Where it lives today |
|---|---|---|
| Visual ring | Deck, apron, mat, posts, turnbuckle pads, ropes (heights + span), steps top-tread height (§4d: heights are `MatZ×(k+1)/3`) | UE builder derives all of it from `InsideRopesCm`; web GLB is baked at fixed 7×5 m and must be rebuilt from parameters or replaced by runtime placement |
| Rope physics | Rope chains, `__ringRopes`, `coupleRopes`, `_ropeEdge`, `ropeHit`, `POSTS()` virtual posts (`__ringRX`/`__ringRZ`) | Hex brick already does this pattern: it sets `__ringRX`/`__ringRZ` to the hex bounding box and wraps the rope functions; a user scale must do the same, then `RP.rebuild()` |
| Collision | Rapier trimesh colliders baked from the placed meshes (`BPHYS.buildRingModel` bakes every mesh in arenaGroup, ignores visibility, skips InstancedMesh and `rope_*`) | Rebuild colliders on scale change; a scaled ring with stale colliders lets fighters fall through the apron or get stuck on phantom posts |
| Barricade / crowd / floor | Barricade distance is measured **from the ring** (≥ 6 ft / 182.9 cm; Bannon default 244 cm); first row ≥ 4 ft from the barricade; floor-mat and stage distance (`DistanceFromRingCm` 2400) | If the ring grows and the barricade does not move, the clearance rule breaks — the validator must warn and offer "move barricade out to keep 6 ft" |
| Steps | Top tread must still meet the mat; staircase X/Y are measured from the deck edge (§4a: top tread centre = deck edge + 45 cm) | Recompute staircase anchors from the new deck half-extent on scale change, unless the user has moved that staircase by hand (then keep the hand placement and warn if the top tread no longer meets the mat) |
| Camera | Titantron scale (0.8–1.5) already "alters the vertical camera bounds"; wide/ring preview cameras are framed on the ring | Reframe preview + match cameras on the scaled ring; a 16 ft ring shot with a 20 ft camera framing looks lost, a 20 ft ring in a 16 ft frame clips the posts |
| Hex rings | DJV ×1.20 / TNA ×1.75 fixed scales exist to contain the 7×5 m rect — those scales are **derived from the rect**, so they must be recomputed when the rect scales | `test_brick_logic.cjs` verifies rect-corner containment + ropeHit; re-run it for any new scale |
| Presets / saves | Per-promotion sizes are already in the UE JSONs; the web `customArena` has no size field | Add `insideRopesCm` (+ shape) to `ArenaSuite2KFields` / `arena_spec_bridge.ts` (already defined there as the §2 extension fields) so a scaled ring survives save → export → UE |

**Limits (owner decisions, §7):** minimum/maximum ring size for the free slider (UE validator already says 14–20 ft — keep that, or the owner raises it); whether a scaled ring is allowed to break the 2K26 `.arenaprofile` round-trip (a custom size has no field in the 58-field profile — it would export as a Bannon custom, not a 2K profile); whether scaling is per-arena or per-promotion default.

## 6. "More freedom than 2K26" — the beyond-2K list

Features Bannon already has (spec or live) that 2K26 does not, plus the new ones this brief adds. This is the list that makes "way more freedom" concrete instead of a slogan:

| Beyond-2K feature | Status |
|---|---|
| Ring size + shape picker (A9/A10) | UE spec yes; web live **no** — build it |
| Rope type / diameter / per-tier heights (A12) | UE spec yes; web live **no** — build it |
| Free move/rotate/scale on **every** part, not just Stage (A5/A6/A17, §4d) | UE data model yes (`OffsetCm`/`Rotation`/`SizeCm` on every part); builder/UI **no** — build it |
| Props 128 with drag-to-move in 3D, physics per prop | UE spec 128; web live 20, sliders — raise to 128 + drag |
| Search + sort + filter on every list (2K lists have no sorting) | Live on templates (K2 kit); extend to every creator list |
| Reskin pipeline (WWE → Bannon canon, nothing ships looking like WWE) | Web live; UE data-only — finish the UE side |
| Canon arenas/shows: 17 OTTR promotion presets + 3 themes + canon-only Pit + 6 economy venue shells + 5 environments, all from the books | Live in UE JSONs; web build offers only a subset (see `bannon-ottr-promotions-arenas.md` §5) |
| Six-sided rings in the creator (Face Club DJV + Bannon TNA) with hex rope physics | Live in the in-engine brick; UE JSON `modhunt_six_sided_ring.json` exists; full hex physics (corner climbs/dives) is follow-up |
| Steel cable ropes (The Pit), barbed wire, fence — rope types 2K does not have | UE spec yes; web live no |
| Single corner pad, per-post LED colours, per-side/per-tier rope colours | Spec yes (per-post LED live in the web tab, ahead of the UE spec); wire the rest into the live tab |
| `.arenaprofile` import/export (real 2K26 files) + `.showprofile` (Bannon-defined, modelled on it) | Live in the bricks; not in the React creators — unify |
| 2K19 real GLB arena sets under 2K26 profiles (35/37 mapped) | Live in the bricks |
| Mobile-first: dynamic-light budget, instanced barricade/crowd, phone census gate (`phone_play`) | Spec + harness; the web build is the one that has to survive it |

## 7. Build order (phases — each phase is a branch → PR, CHECKPOINT first, no force)

1. **Phase 0 — gate.** Fresh `phone_play` census on main (blocked in this environment — needs a VM checkout + Playwright + hosted build). Nothing merges on a local census alone; the deploy tree only ships literally-named/listed folders.
2. **Phase 1 — wire the specs that already exist into the live web creator.** Ring tab: size/shape/type/diameter/pads-by-tier/mat logo (wiring doc §2.1). Crowd tab (§2.2), Movie/LED per screen (§2.3), props 20 → 128 (§2.4), venue shell picker (§2.5), 26 UE arenas as templates (§2.6). This is the "100% of 2K26" phase for the arena side — no new research, the fields are already defined in `ArenaSuite2KFields`.
3. **Phase 2 — free move/scale.** Per-part `OffsetCm`/`Rotation`/`SizeCm` surfaced in the UI for every part (starting with steps, §4d), ring scale slider with the §5 checklist (physics + colliders + barricade + camera + steps re-anchor), drag-to-move in 3D for props and steps. UE compile once UE 5.8 is installed (never compiled yet).
4. **Phase 3 — show creator merge.** One editor holding all 2K26 show sections (S1–S8) — merge `ShowCreator.tsx` and `BANNON_CREATE_SHOW_2K26`, keep `.showprofile` round-trip, then Universe Wizard / Draft / Watch Show equivalents (S9) as follow-up.
5. **Phase 4 — 2K26 parts landing.** LED barricades + past-event apron/table library + per-post LED in the UE spec (`PostLedColorByPost`, `PadColorByTier` — wiring doc §3.2) when the 2K26 parts land from Steam/CAK extraction; `.cak` arena geometry replaces the 2K19 mapping when disk allows. Until then those options stay shown-but-disabled with the plain-language reason ("LED barricades come from WWE 2K26 — not in the repo yet").
6. **Phase 5 — prove it.** Every phase proven by `phone_play` on the hosted build + screenshot before/after from the catalog cameras + a live match in a scaled/moved arena (climb-in via moved steps, rope bounce on a scaled ring, barricade dive at the new distance).

## 8. Owner decisions still needed (do not guess these)

1. **Steps left/right label mapping** (§4a): confirm which UE corner (Y+ hardcam / Y− announce) is "left" walking from the ramp, before the UI labels the staircases "Left (entry)" / "Right (announce)".
2. **Ring scale limits:** keep the UE validator's 14–20 ft for the free slider, or allow wider? And does a custom size break `.arenaprofile` export (Bannon custom only) or get rounded to the nearest 2K size?
3. **Free-move limits:** is there anything that may *not* be moved freely (e.g. the ring centre itself, the stage portal, the hardcam)? The brief says "anything" — confirm there is no exception list, or name it.
4. **Collision following moved parts:** confirm the rule is "collision always follows the placed mesh" (trimesh rebake on every move) even if it costs a rebuild hitch in the creator — versus a cheaper "move in the creator, rebake on save" rule.
5. **Weekly show names** for AWE/JPCW/NWC/BUC etc. (from the OTTR plan — the books name supercards, not weeklies).
6. **Which promotion(s), if any, get the six-sided ring** (from the OTTR plan — no book documents one).
7. **Book 7** file location/title + canon summary, before mapping its promotions/arenas.

## Sources

- Repo, head `eb352e4`: `docs/arenas/ARENA_CREATOR_DESIGN.md` (§1 2K categories + sources, §2 dimensions, §3 UE layout + slots, §4 web mapping, §6 next steps); `docs/arenas/ARENA_SUITE_UI_FLOW.md` (§0 frame/counters/prompts, §1.1–1.12 section flows, §2 validation, §3 exclusions); `docs/arenas/ARENA_SUITE_WIRING.md` (§1 2K→Bannon map + web gaps G8, §2.1–2.7 web additions, §3.2 proposed per-post/per-tier fields, §4 bridge); `docs/arenas/ARENA_CATALOG.md` (26 arenas + shells + environments); `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h` (all slot fields cited in §2a/§3); `unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp` (`BuildRing`, steps loop 248–260, `AddPiece` offset handling); `src/components/ArenaCustomizer.tsx` (11 tabs, `MAX_STAGE_PARTS = 20`, `MAX_LOGOS = 20`, single `ropeColor`, no size/shape picker); `src/components/wwe2k/ShowCreator.tsx` (6 sections, `bannon_show_v1`); `docs/CREATORS_2K.md` (12 creators, storage keys, image localStorage ~5 MB); `docs/2K26_ARENAS.md` (37 profiles, `.arenaprofile` format, hex rings + scales ×1.20/×1.75, blocked on disk); `docs/2K26_SHOWS.md` (show sections, `.showprofile` 19 fields, honest gaps); `tools/blender/build_bannon_ring.py` (`DECK = (7.0, 0.24, 5.0)`, steps at +X); `tools/generative/world/arena_generator.py` (legacy +Z 2-tread steps); `bannon-steps-placement.md` §4a (re-based default); `bannon-ottr-promotions-arenas.md` (§2 six-sided, §3 promotions, §6 build list).
- Web, 2026-11-22: 2K official Ringside Report — Universe and Community Creations (https://2k.com/games/wwe-2k/wwe-2k26/ringside-report/universe-and-community-creations/#creations — LED barricades, apron/table options, 200/2,000 slots, body morphing, advanced entrance timeline, Universe Wizard, Draft); The SmackDown Hotel 2K26 features page; Windows Central MyGM/Universe/Creation Suite report; Insider Gaming Universe Wizard report; 2K26 patch notes 1.07 (https://support.wwe2k.com/hc/en-us/articles/50324135069203-WWE-2K26-Patch-Notes-1-07 — LED apron/post fixes, prop copy/move prompts, image scale limiter) and 1.10 (https://support.wwe2k.com/hc/en-us/articles/51670852721683-WWE-2K26-Patch-Notes-1-10 — LED corner posts in LED list, metallic shine fix).
- Not verified: the r/WWEGames 2K26 Create-an-Arena breakdown post could not be opened here (reddit.com blocked by policy in this environment) — its claims are used only where the repo's design doc already cites them (past-event apron library, no rope type). No 2K26 source was found stating ring size/shape is a picker in Create-an-Arena; that is flagged as unverified in §1a, not asserted.
