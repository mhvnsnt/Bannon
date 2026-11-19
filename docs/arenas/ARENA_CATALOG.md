# Bannon arena catalog

Every arena and venue in the repo as of 2026-11-19, what the legacy web build constructs for each one, and where its Unreal arena-creator definition now lives. This is the record of what is being preserved. The Unreal rebuild design is in [ARENA_CREATOR_DESIGN.md](ARENA_CREATOR_DESIGN.md).

## How the screenshots were made

`tools/harness/arena_catalog_capture.cjs` is built on the same harness as `hud_presentation_capture.cjs`: it serves the repo root, runs headless system Chrome (`/usr/bin/google-chrome`, SwiftShader), waits for `gameState === 'menu'`, starts STICK_UP vs GOLEM and rings the bell. Then it calls the game's own `setArenaPreset()`, `buildArena()` and `CURRENT_ENV` switches, hides the DOM overlays, and pins the camera just before each render. It never edits the game.

- **wide**: hard-cam side looking up the ramp at the stage and titantron (`[0, 5.2, 9.5] → [0, 2.2, -8]`, metres)
- **ring**: three-quarter ringside view of ring, ropes, apron and barricades (`[6.5, 3.2, 6.5] → [0, 0.4, 0]`)
- **env**: close view (`[0, 2.4, 5.5] → [0, 1, -3]`), because environment fog closes in fast

To re-run:

```
node tools/harness/arena_catalog_capture.cjs <outDir>        # all arenas
node tools/harness/arena_catalog_capture.cjs <outDir> env    # environments only
```

Playwright comes from the harness's usual install (`PW=<path to playwright>` to override). Raw shot metadata (preset, env, arenaIdx, mesh counts) is in `img/arena_capture.json` and `img/arena_capture_env.json`. The shots are 1280x720 JPEGs.

## Where arenas live in the web build

| Layer | Code (`BANNON_v150.html`, mirrored in `.src.html`) | What it controls |
|---|---|---|
| Base ring themes | `const ARENAS = ['FIRE PIT','ICE CAGE','VOID DOJO']` → `arenaIdx` → `buildArena()` | floor, mat, ring accent, fog/background, crowd; VOID skips the stage and crowd |
| Promotion arena presets | `window.ARENA_PRESETS` (17 keys) + `window.PROMO_VIBES` → `buildArenaStage()` | stage, ramp, titantron, mini-trons, centre-hung tron, truss, moving lights, barricades, apron skirt, mood |
| Environments | `window.BANNON_ENVIRONMENTS.ENVS` → `buildCurrent()` | free-roam spaces: Backstage, Parking Lot, City Streets, The Yard (Jail), Training Gym |
| Universe venue list | `BANNON_SEASON` `venueList()` = base themes + ENVS/BANNON_WORLD locations matching `VENUE_RX` | where a booked show happens |
| Universe economy venues | `const VENUES=[…]` in the Universe module | capacity/gate only: The Armory 2,500 · Civic Center 8,000 · The Dome 42,000 · Backlot Yard 600 · Grand Arena 18,000 · Underground Club 400 |
| Ring model | `loadRing3D()` / `switchArena()` | would load `RING_GLB_B64` / `OCTAGON_GLB_B64`, but **neither is embedded in the current file**, so every arena runs the procedural ring (the "octagon" switch falls back to the ring too) |

Shared parts every promotion preset builds (from `buildArena` + `buildArenaStage`):

- **Ring:** 7.0 x 5.0 m deck, 0.85 m off the floor; posts at ±3.35 / ±2.35 m, 2.2 m tall, chrome; 3 verlet ropes at 0.65 / 1.11 / 1.57 m above the mat (radius 0.055 m, instanced); 12 turnbuckle pads; canvas mat texture with a BANNON/FIGHTER centre logo, seams and scuffs; pleated apron skirt plus a printed promotion-name band.
- **Stage:** 11 x 1.1 x 4.2 m deck at z = −(ARENA_HALF_Z + 8.5); glowing entrance-portal pillars.
- **Ramp:** 2.6 m wide and about 7.5 m long, with LED edge strips.
- **Screens:** titantron 8.4 x 4.2 m at y 5.6 with a frame; two 3.0 x 1.7 m mini-trons at x ±6.2; a 4-sided centre-hung tron (3.2 x 1.8 m faces) with a torus frame and banner ring at y 8.7.
- **Rigging:** X+Z lighting truss at y 9.4 with 5 cans, and 4 sweeping moving heads.
- **Barricades:** a square run at HZ + 5 m in 1.5 m segments with quarter-circle corners of radius 2.0 m. Corners break; straight runs tilt and spring back. Broadcast style is a padded panel with an LED top. Guardrail style is two posts and three steel bars, 0.86 m tall.
- **Lighting:** ambient, hemisphere, a key with 2048 shadow, 3 rims, an overhead spot, camera fill, warm bounce, apron glow and crowd fill. The PROMO_VIBES mood retints the ambient light and fog.
- **Crowd:** KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill. KayKit set-dressing props (`assets/models/arena_props`) appear around ringside.

## Base ring themes

### FIRE PIT (`arenaIdx 0`, default)
Accent `#ff4500`, floor `#2a1a14`, mat base `#2c2420`, fog `#0a0503`. Shown under the default BUC preset. Unreal: `unreal/Content/Data/Arenas/theme_fire_pit.json`.

![FIRE PIT wide](img/theme_0_fire_pit_wide.jpg)
![FIRE PIT ring](img/theme_0_fire_pit_ring.jpg)

### ICE CAGE (`arenaIdx 1`)
Accent `#00bbff`, floor `#223344`, mat base `#1e2830`, fog `#05101a`; colder key light and a blue counter-rim. Unreal: `theme_ice_cage.json`.

![ICE CAGE wide](img/theme_1_ice_cage_wide.jpg)
![ICE CAGE ring](img/theme_1_ice_cage_ring.jpg)

### VOID DOJO (`arenaIdx 2`)
Accent `#9966ff`, floor `#111122`, fog `#05030f`. `buildArenaStage` is skipped, so there is no stage, ramp, tron or barricades. The ring is the bare elevated deck with no ropes or posts, and floating emissive cubes replace the crowd. Unreal: `theme_void_dojo.json` (stage, ramp, crowd and ropes disabled).

![VOID DOJO wide](img/theme_2_void_dojo_wide.jpg)
![VOID DOJO ring](img/theme_2_void_dojo_ring.jpg)

## Promotion arenas (ARENA_PRESETS + PROMO_VIBES)

Each row lists the preset's own fields; the shared parts above apply to all of them. "Canon source" points into the book summaries in `canon/`.

### BANNON Underground Championship (`BUC`)

| | |
|---|---|
| Canon source | Bannon home promotion; Maime's "Underground" (canon/05a_book5_level99_part1.md:30) |
| Real-world parallel (web comment) | gold-on-black flagship (owner mapping 2026-07-20) |
| Web venue type | `underground` → Unreal shell **Arena** |
| Branding | label `BUC`, tagline `UNDERGROUND`, accent `#ffcf33`, tron `#ffcf33`, mood `underground`, background `#0b0a06` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `BUC` |
| Ramp / stage | ramp colour `#0e0c08` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `assets/ring/bannon_mat_logo.png`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#141210`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `underground` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/buc.json` — ring 609.6 cm (FourSided), mat 101.6 cm |

![BANNON Underground Championship wide](img/preset_buc_wide.jpg)
![BANNON Underground Championship ring](img/preset_buc_ring.jpg)

### BANNON (`BANNON`)

| | |
|---|---|
| Canon source | Core, Bannon's promotion (canon/04_book4_core_unlocked.md:49) |
| Real-world parallel (web comment) | Bannon brand arena |
| Web venue type | `arena` → Unreal shell **Arena** |
| Branding | label `BANNON`, tagline `THE ARCHITECT`, accent `#ff7a1a`, tron `#ff7a1a`, mood `arena`, background `#0c0a10` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `BANNON` |
| Ramp / stage | ramp colour `#14100c` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `assets/ring/bannon_mat_logo.png`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `broadcast`, colour `#1a1a22`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `arena` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/bannon.json` — ring 609.6 cm (FourSided), mat 101.6 cm |

![BANNON wide](img/preset_bannon_wide.jpg)
![BANNON ring](img/preset_bannon_ring.jpg)

### AWE (`AWE`)

| | |
|---|---|
| Canon source | AWE — Apex Wrestling Entertainment, Edwin J. Kennedy's promotion (canon/00_cast_and_world.md:114) |
| Real-world parallel (web comment) | WWE + AEW mainstream apex |
| Web venue type | `stadium` → Unreal shell **Stadium** |
| Branding | label `AWE`, tagline `GLOBAL SPECTACLE`, accent `#ffcc33`, tron `#ffcc33`, mood `broadcast`, background `#0a0e16` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `AWE` |
| Ramp / stage | ramp colour `#0c0c10` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `broadcast`, colour `#101820`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `broadcast` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/awe.json` — ring 609.6 cm (FourSided), mat 101.6 cm |

![AWE wide](img/preset_awe_wide.jpg)
![AWE ring](img/preset_awe_ring.jpg)

### JPCW (`JPCW`)

| | |
|---|---|
| Canon source | JPCW — Japan Proresu Championship Wrestling, Stan "Honey" Combs (canon/00_cast_and_world.md:115) |
| Real-world parallel (web comment) | NJPW — clean, prestige, tournament |
| Web venue type | `arena` → Unreal shell **Arena** |
| Branding | label `JPCW`, tagline `STRONG STYLE`, accent `#33ccff`, tron `#33ccff`, mood `strongstyle`, background `#0c1016` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `JPCW` |
| Ramp / stage | ramp colour `#0a0e14` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#0a1420`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `strongstyle` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/jpcw.json` — ring 609.6 cm (FourSided), mat 101.6 cm |

![JPCW wide](img/preset_jpcw_wide.jpg)
![JPCW ring](img/preset_jpcw_ring.jpg)

### NWC (`NWC`)

| | |
|---|---|
| Canon source | NWC — The Vandal and Cassian Thorne (canon/03_book3_war_of_warped_corruption.md:31) |
| Real-world parallel (web comment) | nWo Souled Out — dark, renegade |
| Web venue type | `arena` → Unreal shell **Arena** |
| Branding | label `NWC`, tagline `HOSTILE TAKEOVER`, accent `#22ff88`, tron `#22ff88`, mood `hijacked`, background `#050705` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `NWC` |
| Ramp / stage | ramp colour `#0a140c` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#0a1a10`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `hijacked` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/nwc.json` — ring 548.6 cm (FourSided), mat 91.4 cm |

![NWC wide](img/preset_nwc_wide.jpg)
![NWC ring](img/preset_nwc_ring.jpg)

### Lucha Eternal (`LUCHA`)

| | |
|---|---|
| Canon source | Lucha Libre circuit (canon/00_cast_and_world.md:116); El Jefe's underground lucha arena, Temple tag match (canon/06_book6_kayfabe_is_real.md:117) |
| Real-world parallel (web comment) | AAA/CMLL — bright, masks, chaos |
| Web venue type | `arena` → Unreal shell **Arena** |
| Branding | label `LUCHA ETERNAL`, tagline `LUCHA ETERNAL`, accent `#e67e22`, tron `#ffd24a`, mood `festival`, background `#140a04` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `LUCHA ETERNAL` |
| Ramp / stage | ramp colour `#1a0e04` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#2a1206`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `festival` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/lucha.json` — ring 609.6 cm (FourSided), mat 101.6 cm |

![Lucha Eternal wide](img/preset_lucha_wide.jpg)
![Lucha Eternal ring](img/preset_lucha_ring.jpg)

### Rising Sun Circuit (`RISING`)

| | |
|---|---|
| Canon source | Strong Style; Masato Iida "The Shogun" (canon/05a_book5_level99_part1.md:13) |
| Real-world parallel (web comment) | AJPW/NOAH — grueling epics |
| Web venue type | `hall` → Unreal shell **Hall** |
| Branding | label `RISING SUN`, tagline `KING'S ROAD`, accent `#ff3b3b`, tron `#ffffff`, mood `strongstyle`, background `#100608` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `RISING SUN` |
| Ramp / stage | ramp colour `#120608` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#14060a`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `strongstyle` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/rising.json` — ring 609.6 cm (FourSided), mat 101.6 cm |

![Rising Sun Circuit wide](img/preset_rising_wide.jpg)
![Rising Sun Circuit ring](img/preset_rising_ring.jpg)

### Maple Chain (`MAPLE`)

| | |
|---|---|
| Canon source | no direct book venue; Canadian JPCW assets (canon/00_cast_and_world.md:43,87) |
| Real-world parallel (web comment) | Stampede — cold chain-wrestling |
| Web venue type | `hall` → Unreal shell **Hall** |
| Branding | label `MAPLE CHAIN`, tagline `THE DUNGEON`, accent `#16a085`, tron `#16a085`, mood `cold`, background `#06100c` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `MAPLE CHAIN` |
| Ramp / stage | ramp colour `#08120c` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#08160f`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `cold` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/maple.json` — ring 609.6 cm (FourSided), mat 101.6 cm |

![Maple Chain wide](img/preset_maple_wide.jpg)
![Maple Chain ring](img/preset_maple_ring.jpg)

### Iron Dojo (`IRONDOJO`)

| | |
|---|---|
| Canon source | Samurai Temple dojo, Territory Era (canon/05a_book5_level99_part1.md:40) |
| Real-world parallel (web comment) | UWFi/Bloodsport — minimalist, no-frills |
| Web venue type | `dojo` → Unreal shell **Dojo** |
| Branding | label `IRON DOJO`, tagline `SHOOT-STYLE`, accent `#8895a5`, tron `#8895a5`, mood `shoot`, background `#0a0c10` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `IRON DOJO` |
| Ramp / stage | ramp colour `#0a0c10` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#101216`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `shoot` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/irondojo.json` — ring 548.6 cm (FourSided), mat 91.4 cm |

![Iron Dojo wide](img/preset_irondojo_wide.jpg)
![Iron Dojo ring](img/preset_irondojo_ring.jpg)

### Sandlot (`SANDLOT`)

| | |
|---|---|
| Canon source | no direct book venue |
| Real-world parallel (web comment) | backyard — outdoor grass/dirt DIY |
| Web venue type | `backyard` → Unreal shell **Backyard** |
| Branding | label `SANDLOT`, tagline `BACKYARD WARFARE`, accent `#b8862f`, tron `#8a6a2a`, mood `backyard`, background `#87a04a` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `SANDLOT` |
| Ramp / stage | ramp colour `#1c1408` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#241a0e`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `backyard` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/sandlot.json` — ring 487.7 cm (FourSided), mat 76.2 cm |

![Sandlot wide](img/preset_sandlot_wide.jpg)
![Sandlot ring](img/preset_sandlot_ring.jpg)

### Octagon League (`OCTAGON`)

| | |
|---|---|
| Canon source | Jager's teenage MMA cage fights (canon/05a_book5_level99_part1.md:12) |
| Real-world parallel (web comment) | UFC/Pride — the cage |
| Web venue type | `cage` → Unreal shell **Cage** |
| Branding | label `OCTAGON`, tagline `NO ESCAPE`, accent `#11cfff`, tron `#11cfff`, mood `mma`, background `#06080c` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `OCTAGON` |
| Ramp / stage | ramp colour `#08090e` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `cage`, colour `#0a0c12`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `mma` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/octagon.json` — ring 914.4 cm (Octagon), mat 91.4 cm |

![Octagon League wide](img/preset_octagon_wide.jpg)
![Octagon League ring](img/preset_octagon_ring.jpg)

### Legacy Territories (`LEGACY`)

| | |
|---|---|
| Canon source | Territory Era (canon/05a_book5_level99_part1.md:78) |
| Real-world parallel (web comment) | NWA/Crockett — 80s smoky southern |
| Web venue type | `hall` → Unreal shell **Hall** |
| Branding | label `LEGACY`, tagline `TERRITORY DAYS`, accent `#b8912f`, tron `#d9b84a`, mood `smoky`, background `#120e08` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `LEGACY` |
| Ramp / stage | ramp colour `#120c06` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#161008`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `smoky` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/legacy.json` — ring 548.6 cm (FourSided), mat 91.4 cm |

![Legacy Territories wide](img/preset_legacy_wide.jpg)
![Legacy Territories ring](img/preset_legacy_ring.jpg)

### NetFed (`NETFED`)

| | |
|---|---|
| Canon source | no direct book venue |
| Real-world parallel (web comment) | GCW/internet indies — chaotic spot-fests |
| Web venue type | `warehouse` → Unreal shell **Warehouse** |
| Branding | label `NETFED`, tagline `GONE VIRAL`, accent `#2980f0`, tron `#2980f0`, mood `indie`, background `#080c14` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `NETFED` |
| Ramp / stage | ramp colour `#080c18` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#0a1020`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `indie` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/netfed.json` — ring 548.6 cm (FourSided), mat 91.4 cm |

![NetFed wide](img/preset_netfed_wide.jpg)
![NetFed ring](img/preset_netfed_ring.jpg)

### The Proving Ground (`PROVING`)

| | |
|---|---|
| Canon source | no direct book venue |
| Real-world parallel (web comment) | NXT/OVW — developmental drill |
| Web venue type | `gym` → Unreal shell **Gym** |
| Branding | label `PROVING GROUND`, tagline `PROVE IT`, accent `#7f8c8d`, tron `#9aa7a8`, mood `developmental`, background `#0c0e10` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `PROVING GROUND` |
| Ramp / stage | ramp colour `#101216` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#14161a`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `developmental` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/proving.json` — ring 609.6 cm (FourSided), mat 101.6 cm |

![The Proving Ground wide](img/preset_proving_wide.jpg)
![The Proving Ground ring](img/preset_proving_ring.jpg)

### Stick-Up Cult (`STICKUP`)

| | |
|---|---|
| Canon source | Stick-Up's Slaughterhouse cult (canon/05a_book5_level99_part1.md:24) |
| Real-world parallel (web comment) | ECW-in-a-cathedral — grunge, cult heat |
| Web venue type | `underground` → Unreal shell **Cathedral** |
| Branding | label `THE CULT`, tagline `THE CONGREGATION`, accent `#2a2a2a`, tron `#ff2222`, mood `cathedral`, background `#0a0403` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `THE CULT` |
| Ramp / stage | ramp colour `#080808` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#0c0c0c`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `cathedral` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/stickup.json` — ring 548.6 cm (FourSided), mat 91.4 cm |

![Stick-Up Cult wide](img/preset_stickup_wide.jpg)
![Stick-Up Cult ring](img/preset_stickup_ring.jpg)

### Hollywood (`HOLLYWOOD`)

| | |
|---|---|
| Canon source | The Hollywood Wars (canon/05b_book5_level99_part2.md:4) |
| Real-world parallel (web comment) | celebrity crossover spectacle |
| Web venue type | `stadium` → Unreal shell **Stadium** |
| Branding | label `HOLLYWOOD`, tagline `BOX OFFICE`, accent `#d4af37`, tron `#ffe08a`, mood `glam`, background `#140f04` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `HOLLYWOOD` |
| Ramp / stage | ramp colour `#14100a` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `broadcast`, colour `#1a1608`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `glam` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/hollywood.json` — ring 609.6 cm (FourSided), mat 101.6 cm |

![Hollywood wide](img/preset_hollywood_wide.jpg)
![Hollywood ring](img/preset_hollywood_ring.jpg)

### Shinobi 99 (`SHINOBI`)

| | |
|---|---|
| Canon source | Neon Olympus, Shinobi's Island (canon/05a_book5_level99_part1.md:5,44); Book 5 "Level 99" |
| Real-world parallel (web comment) | FMW/Michinoku — neon deathmatch |
| Web venue type | `neon` → Unreal shell **Neon** |
| Branding | label `SHINOBI 99`, tagline `LEVEL 99`, accent `#39ff14`, tron `#39ff14`, mood `neon`, background `#030a06` |
| Ring (web) | procedural 7.0 x 5.0 m deck, ropes 0.65/1.11/1.57 m, chrome posts, accent ropes + 12 turnbuckle pads, canvas mat with BANNON logo, apron skirt printing `SHINOBI 99` |
| Ramp / stage | ramp colour `#040e08` with LED edge strips; stage deck 11 x 1.1 x 4.2 m, entrance portal pillars |
| Titantron | 8.4 x 4.2 m, screen `generated label + tagline canvas`; 2 mini-trons; 4-sided centre-hung tron + torus frame |
| Barricades | `guardrail`, colour `#06120a`, rounded breakable corners |
| Crowd | KayKit fantasy figures (`assets/models/crowd/*.glb`) plus tiered fill, 12-colour shirt palette |
| Lighting | key + 3 rims + overhead spot + fills, lighting truss, 4 moving heads; mood `neon` sets ambient/fog |
| Unreal definition | `unreal/Content/Data/Arenas/shinobi.json` — ring 609.6 cm (FourSided), mat 101.6 cm |

![Shinobi 99 wide](img/preset_shinobi_wide.jpg)
![Shinobi 99 ring](img/preset_shinobi_ring.jpg)

## Environments (BANNON_ENVIRONMENTS.ENVS)

None of these has a ring in the web build. They are free-roam spaces with a 100 x 100 m floor; the Universe can book a show into GYM, LOT and YARD through `VENUE_RX`. Their Unreal files keep `ring.shape = None` and carry the GLB tiles and props as `props[]`.

| Environment | Web contents | Unreal |
|---|---|---|
| Backstage Hallways (`BACKSTAGE`) | floor `#2a2a2e`, wall `#44444a`, block walls | `env_backstage.json` |
| Parking Lot (`PARKING`) | floor `#111111`, wall `#222222` | `env_parking.json` |
| City Streets (`CITY`) | `assets/models/env/mdickie/city_block.glb` tiled 3x, plus tree / streetlight / payphone / bench / barrels props | `env_city.json` |
| The Yard (Jail) (`JAIL`) | `assets/models/env/mdickie/jail_cell.glb` tiled 3x | `env_jail.json` |
| Training Gym (`GYM`) | floor `#332b22`, wall `#554433` | `env_gym.json` |

![Backstage](img/env_backstage.jpg)
![Parking Lot](img/env_parking.jpg)
![City Streets](img/env_city.jpg)
![The Yard](img/env_jail.jpg)
![Training Gym](img/env_gym.jpg)

`BANNON_WORLD` also injects 96 banked MDickie locations from `assets/models/env/mdickie/world/venues.json` at runtime. Those are MDickie world locations, not Bannon's custom arenas, so they are not rebuilt here.

## Universe economy venues

These have no geometry; they set capacity and gate. In Unreal they become venue-shell size classes (`unreal/Content/Data/Arenas/venues/*.json`), and any arena can be dropped into any shell.

| Venue | Capacity | Unreal shell |
|---|---|---|
| Underground Club | 400 | Club |
| Backlot Yard | 600 | Backyard |
| The Armory | 2,500 | Hall |
| Civic Center | 8,000 | Arena |
| Grand Arena | 18,000 | Arena |
| The Dome | 42,000 | Stadium |

## Canon venues from the books

| Canon venue | Book source | Status |
|---|---|---|
| The Pit, Jack Slade's promotion (Industrial Zone, Sector 3; King of the Pit at the Cooling Tower; steel cable ropes) | `canon/05a_book5_level99_part1.md:35,55,82,83` | **New canon-only arena:** `canon_the_pit.json`. Not in the web build, so no screenshot. |
| Neon Olympus / The Island | `canon/05a_book5_level99_part1.md:5,44` | mapped to SHINOBI |
| Slaughterhouse cult | `canon/05a_book5_level99_part1.md:23-25` | mapped to STICKUP (cathedral) |
| El Jefe's underground lucha arena (Temple tag match) | `canon/06_book6_kayfabe_is_real.md:117` | mapped to LUCHA |
| Samurai Temple dojo (Territory Era) | `canon/05a_book5_level99_part1.md:40` | mapped to IRONDOJO |
| Core (Bannon's promotion) | `canon/04_book4_core_unlocked.md:49` | mapped to BANNON |
| AWE, JPCW, NWC | `canon/00_cast_and_world.md:114-116`, `canon/03_book3_war_of_warped_corruption.md:31` | AWE, JPCW, NWC presets |
| Territory Era (Iron Directorate/Citadel, The Gallery, The Noise/Core, The Temple, The Pit) | `canon/05a_book5_level99_part1.md:78` | LEGACY covers the territory look; the Citadel, The Gallery and The Noise have no arena yet |
| Hollywood Wars | `canon/05b_book5_level99_part2.md:4` | HOLLYWOOD |
