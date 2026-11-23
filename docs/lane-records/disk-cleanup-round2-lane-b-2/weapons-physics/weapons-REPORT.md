# WEAPONS Lane — REPORT

**Lane:** Bannon weapons-physics / weapons (subagent, depth 2/2)
**Date:** 2026-11-21 (work ~09:30–12:00 EST)
**Base:** repo `mhvnsnt/Bannon`, branch `muse/web-upgrade` @ `2bf2c80e`
**Status: DELIVERED with extraction blocked.** The brick, the 59-weapon data
JSON, the harness (63/63 PASS), and the interim chair are done and in
`payload/`. The real 2K26 weapon `.mcd` extraction did NOT run in this lane's
lifetime: the VM's only unarc slot was held all morning by the FitGirl unpack
lane's fg-02 test, and VM disk spent most of the morning below the pull gates
(3.3M–8.8G free; 13G at last check ~11:57). The pull scripts + selections are
staged on the VM and the resume is a two-command job — see §9.

**Do NOT push / branch / PR from this lane** — the parent assembles all three
lanes into one branch (`muse/weapons-physics`) + one PR.

---

## 1. What was delivered

| # | Deliverable | Path in payload | Status |
|---|-------------|-----------------|--------|
| 1 | Weapon data JSON — 59 weapons, provenance-labeled | `assets/data/weapons-2k26.json` | DONE, valid JSON, `missing=[]` |
| 2 | Brick `BANNON_WEAPONS_2K` (562 lines) | `src/modules/BANNON_WEAPONS_2K.js` | DONE, `node --check` clean |
| 3 | Manifest update (brick registered after `BANNON_EDITOR`) | `src/modules/manifest.json` | DONE, valid JSON |
| 4 | Harness (node vm, stubbed THREE/scene/fighters) | `tools/weapons-2k26/harness.cjs` | DONE, **63/63 PASS** |
| 5 | Interim chair GLB (real 2K26 Arena_Chair geometry) + gate record | `assets/models/2k26/weapons/arena-chair-interim.glb` (+ `.glb.gate.json`) | DONE, gate PASS |
| 6 | Real 2K26 weapon GLBs (59) | — | **BLOCKED** — extraction never ran (see §8/§9) |
| 7 | Real break numbers (PropConfig / BreakSettings decode) | — | **BLOCKED** — needs the extracted files; placeholders labeled |

## 2. Sources with evidence

### 2.1 The 21 Island weapon props — identified 21/21

Source: `registries.json` (`~/workspace/bannon-decrypted/island-jsfb/landing/assets/data/godwithin/island/registries.json`,
360K; decoded 2026-11-21 from bf02 Orion/CASPartsRegistry +
WeaponPropRegistry.jsfb). The props arrive as raw hashes with `prop_f2`
numeric IDs. Identification was a **direct catalog join** (prop_f2 → the
`Props/<id>_` folder ID in the bf01/bf03 catalogs) — NOT a hash join, so no
duplication of the SDB name-pass lane's hash work (that lane was still testing
hash functions when checked; no joins produced yet).

| prop_f2 | 2K26 prop (catalog) | CAK |
|--------|---------------------|-----|
| 4 | `0004_Dent_able_Chair_Black` | bf01 |
| 21 | `0021_Bat` | bf01 |
| 102 | `0102_Sledgehammer` | bf01 |
| 4112 | `4112_Kendo_Stick` | bf01 |
| 4001 | `4001_Tribal_Skull_Staff` | bf03 |
| 4002 | `4002_JackO_Lantern_Staff` | bf03 |
| 4007 | `4007_Crash_Dummy_Bat` | bf03 |
| 4022 | `4022_Aggro_Bat` | bf03 |
| 4033 | `4033_Shock_Bat` | bf03 |
| 4108 | `4108_Fish_Pole_Stick` | bf03 |
| 4109 | `4109_Light_Stick` | bf03 |
| 4111 | `4111_Battery_Stick` | bf03 |
| 4210 | `4210_JackHammer` | bf03 |
| 4213 | `4213_Tribal_Hammer` | bf03 |
| 4217 | `4217_Debris_Hammer` | bf03 |
| 4219 | `4219_Engine_Hammer` | bf03 |
| 4220 | `4220_Boom_Box_Hammer` | bf03 |
| 4313 | `4313_Motorcycle_Chair` | bf03 |
| 4314 | `4314_Cassette_Tape` | bf03 |
| 9149 | `9149_Cyber_Calculator` | bf03 |
| 9150 | `9150_Game_Box` | bf03 |

17/21 are referenced by OrionRewards type-11 rows. The Island props are
weapon **skins** over base types: 16 of the 17 have no PropConfig of their own
(they inherit base-type config); only 4108 Fish Pole Stick has one in bf03.

### 2.2 CAK catalogs (PR #174)

- **bf01** (`~/workspace/bannon-2k26-boltin/coverage/bakedfile01-catalog.json.gz`,
  41,298 entries): top-level `Props/` folder, 4,772 entries, 793 distinct prop
  IDs; 237 props have BOTH PropConfig.jsfb + .mcd. Key break-logic files:
  `MoveData/AttackData.jsfb` (473 KB), `MoveData/Havok/PropsData_BreakSettings.jsfb`
  (12,316 B — **the** break-settings file), `MoveData/DamageLevelPresets.jsfb`,
  `MoveData/HPDamagePresets.jsfb`, `Gameplay/GameplayData.jsfb` (533 KB).
  Also `Animation/animbanks/ingame/general_purpose/weapons.clips` (22.5 MB —
  weapon animations, NOT pulled; animation decode is the animit lane's job).
- **bf03** (`~/workspace/bannon-2k26-boltin/pull-tiers/bakedfile03-catalog.json.gz`,
  7,800 entries): 211 Props/ entries, 71 prop IDs; only 7 with both PropConfig
  + .mcd. Core weapons' PropConfigs live in bf03 while their .mcds live in
  bf01 (0004, 0005, 0011, 0013, 0033, 0161, 4406, 4410, 4412, 4418 — configs in
  bf03, models in bf01; both copies pulled for comparison since bf03 copies can
  differ from bf01's). bf03's `Gameplay/GameplayData.jsfb` (535 KB) differs in
  size from bf01's.
- **bf02** (197 entries): 1 Props/ entry, 0 prop IDs. bf52 subset on VM has a
  `Props/` dir but only 4 costume-ish entries — skipped.

### 2.3 SDB strings (PR #227 branch, verified live)

Local copies at `~/workspace/bannon-sdb-namepass/inputs/sdb/`:
`ENG.strings.json` (112,310 entries) + `ENG_Orion.strings.json` (6,679).
Weapon-term search confirmed: "Weapon Skin" (161306590), "Equip new Weapon
Skins to use in Island Matches" (1404044272), "STEEL CHAIR" (209978695),
"BLACK BASEBALL BAT" (209088196), "LADDER (CUSTOM)" (19402643), "Break a Table
in %d Featured Matches" (119359529), "Use the Baseball Bat %d times"
(22992628), "Land %d Chair attack" (Orion 70526438), "Land Steel Steps Attack"
(Orion 1628169059), "The Silly Sledgehammer..." (27740955).

PRs verified live via `gh api` (2026-11-21): #221 open (`muse/wave3c-huntc` @
`391d1a26`); #227 open (`muse/sdb-decrypted-strings` @ `6f97f9e2`, "714,104
strings, all 12 .sdb files"); #226 open (`muse/island-jsfb-content` @
`ee88f9df`). #190/#196/#201 all CLOSED-UNMERGED — their bricks live only on
head branches, NOT on `muse/web-upgrade`.

### 2.4 Community research (web, 2026-11-21)

2K26 new weapons confirmed by public coverage (Windows Central, Beebom,
WrestleTalk, RealSport101, ThePawn02 hands-on): **Thumbtacks** (pour on mat,
slam damage + bleed), **Shopping Cart** (fully interactive: drag opponents in,
whip into it, strike while trapped, push around), tables **stackable two-high**,
title belts usable as weapons in championship matches, discarded weapons now
have collision value, **cinderblock breaks under a whipped body**. Catalog
confirms: `9426_Thumbtack`, `9431_Thumbtacks_Pouch`, `0013_Cart`,
`4410_Stackable_Table`, `4418_Dynamic_Table`, `4330_Cinderblock` all in bf01.

### 2.5 Converter (PR #221 branch `muse/wave3c-huntc`, fetched + hashed)

`mcd.py` 24,335 B sha256 `d89c0048a704b74a…` (DIFFERS from the local
`~/workspace/bannon-2k26-models/tools/mcd.py` 21,173 B — branch version is
canonical/newer); `mcd2glb.py` 18,091 B `35550df205607275` (identical to local);
`verify_gate.py` 26,577 B `5c431f437269c05f`; `dds_load.py` 2,218 B
`f7d958d217c75d77`; `texture_glbs.py` 17,102 B `0de812c32ab5e4ba`;
`render_fixed.py` 4,401 B `92b8d6d7420f0fe4`. Files in `scratch/converter/`.
`mcd2glb.py` emits ONE white material and drops textures; textures are added by
a separate DDS→JPEG q88 embed step (same technique as `texture_glbs.py`);
COLOR_0 is stripped (greyscale mask, not colour); normal maps NOT wired
(DXT5nm needs swizzle — follow-up, same as characters).

### 2.6 Engine study (sparse clone of `muse/web-upgrade` @ `2bf2c80e`)

`BANNON_v150.src.html` (62,394 lines, 4.15 MB). Build contract
(`scripts/build_web.cjs`): `BANNON_v150.html` = `.src.html` with the
`<!--@BANNON_MODULES@-->` marker (line 43047, between BANNON_BUCKLES and
BANNON_RULES) replaced by `src/modules/*.js` concatenated in `manifest.json`
order. Modules are injected RAW (not wrapped in `<script>`) — they share
lexical scope with the surrounding block. A `.js` on disk but not in the
manifest = build error.

- **Existing `window.BANNON_WEAPONS`** (lines 40420–40659): DB of 10 weapons
  `{url, label, mass, reach, integrity}` or `{prop:'table'/'ladder'}`:
  STEEL_CHAIR (3.5kg, 0.75m, integrity 120), BARBWIRE_BAT, BASEBALL_BAT,
  SHOVEL, TABLE, LADDER, STEEL_STEPS (6.0kg, integrity 400), ANNOUNCE_DESK,
  WOOD_CRATE, CARDBOARD_BOX. Pickup G key + floating chip (nearest within
  0.9m); throw T key; swing hook wraps `Fighter.prototype.startAttack`
  (power `min(100, mv.power*(1+mass*0.16)*CL.pow)`, stamina tax
  `mass*swingVel*1.15`, integrity −`swingVel*mass*0.4*wear` per connected hit;
  at ≤0 → broken, mesh hidden — **no intermediate states; this lane's brick
  adds them**). WCLASS: blunt {pow 1.00, wear 1.0, knock 1.25}, edged {0.85,
  0.6, bleed}, shatter {1.45, wear 99, stun 0.9}, firearm {1.15, 2.2, reach
  5.5}, sport {0.45, 0.4}, furniture {1.20, 0.8, knock 1.45}, misc {1.00,
  1.0}. TLC: table shatter at **350N** (`force=100*min(3.8,-vy)` when a body
  falls onto the table top; victim takes `force*0.9` damage; table collapses
  rotation.z=0.5, y−=0.28). Per-frame 50ms tick; carried weapon tracks the
  `haR` hand joint.
- **Existing `window.BANNON_PROPS`** (~39588–39660): prop framework —
  `register(type,x,z,opts)`, states (chair open/closed, ladder
  upright/leaned/closed, table standing/leaned/stacked/onFire), `STAND_H`
  {chair 0.55, steps 0.9, ladder 2.4, ladder_leaned 1.4, table 1.0,
  table_stacked 1.9, cellroof 2.75}, `climb` (ladder = ON THE RUNGS
  mid-height), `reach` (grab meter → `declareWinner`), `standTop`, `vault`,
  `diveOff`, `interact`, `setObjective(type)` (belt/briefcase at y=6.2).
  Ladder climb + ladder-match win logic ALREADY EXIST — the brick wires 2K26
  ladders into this, it does not reinvent it.
- **Legacy `window.BANNON_ITEMS`** (~43155 + duplicate ~43635): salvaged data
  module, wrong coordinate scale (d<50, 40×reach), no 3D, effectively dead.
  NOT touched.
- **MDickie weaponize pattern** (~45299–45400): `weaponize()` registers props
  into `BANNON_WEAPONS.db` as `{url, label, mass, reach, integrity, bleed,
  _md, _cls}`; `spawnWeapon(key,x,z)` loads via GLTFLoader with CDN fallback,
  auto-scales to `(reach+0.35)/span`, pushes `{key, spec, g, holder,
  integrity, broken, home}` to `WP.items`. The new brick follows this exact
  pattern with `_2k: true`.

## 3. The 59-weapon roster

`payload/assets/data/weapons-2k26.json` — 38 bf01 + 21 bf03, `missing=[]`.
Every record carries: key (`K2K_*`), propId, name2k, label, source {cak, dir,
provenance}, files {mcd, mcdBytes, mtls, configs[] with cak, havok[],
textures[]}, glb path, cls, massKg, reachM, bleed, prop, islandSkinOf,
integrity (+ provenance), targetHitsToBreak, damageAt50 (+ formula note),
breakStates[], hasDestructionTexture, notes.

**bf01 core (38):** Ring Bell (3), Steel Chair (4), Table (5), Announce Table
(6), Ladder (11), Shopping Cart (13), Bat (21), Steel Steps (32), Brass
Knuckles (72), Shinai (88), Sledgehammer (102), 2x4 (151), Ladder 12ft (161),
Trash Can (167), Boss Man Nightstick (2671), Singapore Cane (2741), Guitar
(2953), Baseball Bat (4029), Nightstick (4038), Kendo Stick (4112), Shovel
(4113), Hockey Stick (4114), Crutch (4115), Light Tube (4116), Barbed Wire Bat
(4118), Stop Sign (4322), Steel Chair (Mocap) (4323), Trash Can Lid (4326),
Royal Rumble Chair (4328), Cinderblock (4330), Stackable Table (4410),
Breakable Door (4412), Dynamic Table (4418), Chainsaw (6072), Cane (6083),
Guitar (Elias) (6333), Thumbtack (9426), Thumbtacks Pouch (9431).

**bf03 (21):** the 17 Island skins (§2.1) + Sledgehammer (HHH) (2989),
Carnival Hammer (4127), Steam Punk Pipe (9016), Ladder (Orange) (9326).

**Bug found + fixed during generation:** two nightsticks (2671 + 4038) both
derived the key `K2K_NIGHTSTICK` and one overwrote the other (58 weapons).
Fixed by renaming 2671 to "BOSS MAN NIGHTSTICK" and adding a duplicate-key
guard that fails loudly. Output is now 59 weapons.

## 4. BREAK LOGIC — what is real vs placeholder

### 4.1 REAL (from game data): the break variants exist

Havok physics files (`.hkt`) ship per prop in the catalogs. Suffixes: `_o`
original, `_d` damaged, `_b` broken, `_bb` badly broken, `_v2019` version tag
(ignored).

| Prop | Havok variants | Break chain (game fact: the VARIANTS exist) |
|------|---------------|----------------------------------------------|
| Chair (0004) | `Chair.hkt`, `Chair_b`, `Chair_bb`, `Chair_o` | 4-state — the ONLY prop with `_bb` |
| Kendo (4112) | `Kendo_Stick.hkt`, `_b`, `_d` | 3-state + `Destruction_color/nrm.dds` — the ONLY prop with a dedicated damaged-state texture |
| Stop Sign (4322) | base + `_d` | 3-state |
| Cinderblock (4330) | base + `cinder_b` | 3-state (visual dent) |
| Motorcycle Chair (4313) | `Chair_b`, `Chair_o` | 3-state (visual dent) |
| Cassette (4314), Calculator (9149), Game Box (9150) | base + `_b` | 3-state (visual dent) |
| Trash Lid (4326) | base only | 2-state |
| Bat (0021) | base + `Bat_v2019` | 2-state (version tag, not a break state) |
| Sledgehammer (0102) | base + `2020_v2019` | 2-state (version tag) |

Break-state rules derived from the variants: `_bb` present →
intact→dented(0.66)→broken(0.33)→shattered(0); `_d`+`_b` →
intact→damaged(0.5)→broken(0); `_d` only → same; `_b` only →
intact→dented-visual(0.5, visual only)→broken(0); base only →
intact→broken(0).

### 4.2 PLACEHOLDER (labeled, replaceable): the numbers

Integrity, break thresholds, and damage values are **stand-ins**, computed
from the engine's own swing-wear math so they are auditable, not magic:

- Engine formula (from the swing hook): each connected hit deducts
  `swingVel * mass * 0.4 * classWear` (swingVel ~3.0 average), so
  `hits-to-break ~= integrity / (1.2 * mass * classWear)`.
- `integrity = round(targetHits × 1.2 × massKg × classWear)`.
- Examples: K2K_STEEL_CHAIR integ 30 (9 hits), K2K_KENDO_STICK integ 2
  (4 hits), K2K_SLEDGEHAMMER integ 999 (unbreakable), K2K_STEEL_STEPS integ
  397 (~69 hits, matches the existing STEEL_STEPS 400), K2K_CINDERBLOCK integ
  15 (2 hits), shatter class integ 25 (engine precedent — wear 99 = 1 hit).
- Table break 350N = the **engine's** existing TLC law (not a 2K26 number).
  Ladder break 500N = placeholder.
- `damageAt50` = engine formula `min(100, 50*(1+mass*0.16)*classPow)`.

The real numbers live in each prop's `PropConfig.jsfb` +
`MoveData/Havok/PropsData_BreakSettings.jsfb` + `AttackData.jsfb` /
`DamageLevelPresets.jsfb` — all of which are IN the extraction selections
(§9). The state MACHINE is final; the THRESHOLDS are data and swap in without
touching the brick code. **Nothing placeholder is presented as a 2K26 number
anywhere in the payload** — every record carries `integrityProvenance` and
per-state `provenance` fields.

### 4.3 One honest limitation: dented/damaged visuals

The `.mcd` files carry ONE mesh per prop — the `_b`/`_bb`/`_d` `.hkt` files
are Havok physics shapes, not meshes. So there is no "bent chair" mesh to load.
The brick's dented/damaged visual is a runtime bend (group tilt + squash) —
an approximation, documented in the brick header and in §7. A true bent mesh
would need vertex deformation of the converted GLB (follow-up, physics lane).

## 5. The brick — `window.BANNON_WEAPONS_2K`

`payload/src/modules/BANNON_WEAPONS_2K.js` — 562 lines, 37,933 bytes, sha256
`4ce6f8b8921e77eb…` (full hash in `manifest.json`). IIFE, following the
`editor.js` pattern + the MDickie weaponize pattern. **It does NOT build a
parallel weapon system and does NOT modify any engine function.** It registers
2K26 weapons into the LIVE `BANNON_WEAPONS.db` (same schema + `_2k:true`,
`_cls`, `propId`, `breakStates`) and 2K26 ladders/tables into `BANNON_PROPS`,
and adds the break STATE MACHINE the live system lacks.

### 5.1 API (for the physics lane)

```js
window.BANNON_WEAPONS_2K = {
  WEAPONS:      { K2K_STEEL_CHAIR: { propId, label, glb, cls, mass, reach,
                                     integrity, bleed, prop, skinOf,
                                     states: [[name, threshold], ...] }, ... },
  SPAWNS:       [ [key, x, z], ... ],           // 12 default ringside spawns
  registerAll:  () => n,                        // registers 59 into BANNON_WEAPONS.db (idempotent)
  spawnWeapon:  (type, x, z, opts) => item,     // type = K2K_ key, label, or propId
  spawnAll:     () => n,                        // default ringside layout (runs once)
  breakWeapon:  (id, opts) => bool,             // force a break; opts.state picks the target state
  applyForce:   (item, forceN) => bool,         // table/ladder force break; true if it broke
  getWeapon:    (id) => item|null,
  listWeapons:  () => [item, ...],
  pourThumbtacks: (x, z, opts) => zone,         // deploy a tack hazard zone (r 0.8 default)
  stackTables:  (topId, bottomId) => bool,      // 2K26 stackable tables
  onBreak:      (fn) => void,                   // fn({id, key, label, from, to, at})
  stateOf:      (item) => stateName,
  resolveKey:   (type) => key|null,
  durabilityModel: { formula, classWear, classPow, tableBreakN: 350,
                     ladderBreakN: 500, provenance: 'PLACEHOLDER — ...' },
  _state:       W,                              // internal state (items, zones, listeners)
  _tick:        (dt) => void,                   // internal — drives the machine (harness uses this)
  _stop:        () => void                      // internal — clears the 50ms interval
};
```

Item record (extends the live system's shape):
`{ id, key, _2k:true, _2kKey, _2kData, spec, g, holder, integrity,
maxIntegrity, broken, breakState, home:[x,z], _2kProp, loaded, _nogl }`.

### 5.2 How it works

- **Data:** the WEAPONS table is GENERATED from `weapons-2k26.json`
  (`scratch/gen_brick_table.py`) — the JSON is canonical, the brick's copy
  cannot drift. Regenerate with `scratch/build_weapons_json.py` +
  `scratch/gen_brick_table.py`, then splice into
  `scratch/BANNON_WEAPONS_2K.tpl.js` at the `// __WEAPONS_TABLE__` marker.
- **Registration:** `registerAll()` on the 50ms tick until `BANNON_WEAPONS.db`
  exists, then once. Every access is guarded (`WP()`/`PR()` helpers) — the
  brick degrades gracefully if either system is absent.
- **Spawn:** GLTFLoader + CDN fallback (same as MDickie `spawnWeapon`),
  auto-scale law identical to the live `loadItem` (tables 1.8, ladders 1.9,
  hand weapons `reach+0.35`). Without THREE/scene (harness/headless) it
  returns a data-only item (`_nogl:true`) — the state machine still runs on
  it. Ladders/tables also register in `BANNON_PROPS` (upright/standing) so
  climb/reach/objective work with the 2K26 models.
- **Break state machine:** the tick reads each `_2k` item's integrity (the
  live swing hook deducts it directly) and advances the state when the
  fraction crosses a threshold. **Only the FINAL state in a chain is
  terminal** (broken=true, dropped from the holder); intermediate states
  (chair 'dented' 0.66, 'broken' 0.33) are visual-only — the weapon stays
  usable until the final state. The brick NEVER un-hides a mesh the live
  system hid at integrity ≤0. At 'shattered': hide + engine dust/spark FX
  (particles, not models) + announce + `onBreak` callbacks.
- **Tables:** 2K26 tables register with `prop:'table'`, so the live `tlc()`
  350N law applies automatically. `stackTables()` piles one table on another
  (2K26 stackable tables) and sets the prop state to 'stacked'.
- **Ladders:** `applyForce(item, forceN)` breaks by force (500N placeholder).
  The brick's `ladderWatch` mirrors `tlc()`: a body falling onto a 2K26
  ladder with enough force breaks it (same `force=100*min(3.8,-vy)` law) and
  damages the victim (`force*0.9`).
- **Thumbtacks:** `pourThumbtacks(x, z)` deploys a hazard zone (r 0.8). The
  tick checks falling fighters in the zone: 18 damage + bleed
  (`applyDamage` with a THUMBTACKS move record, fallback to direct hp) +
  blood + announce, 1.5s per-fighter cooldown. Keybind **P** pours while the
  player holds the pouch (additive; no engine key remapped). The pouch is
  spent on pour.
- **Shopping cart / breakable door:** v1 scenery props (registered, spawnable,
  documented in the JSON notes). Full interactive cart (drag opponents in,
  whip into it, push around) and door-spot breaks are **physics-lane
  follow-up** — they need ragdoll/body interaction the brick does not own.
- **Interim fallback:** if the real GLB 404s, the brick tries a mapped
  interim real-geometry model before the CDN fallback, and logs an orange
  console line. Currently only `K2K_STEEL_CHAIR` →
  `assets/models/2k26/weapons/arena-chair-interim.glb` is mapped. When the
  real 0004 GLB ships, the interim is never loaded. The interim is NOT
  presented as the weapon chair anywhere — the JSON keeps `glb` pointing at
  the true `0004-dent-able-chair-black.glb` and carries a separate
  `interimGlb` + `interimNote`.

### 5.3 Bugs found by the harness (fixed in this lane)

1. **Name-shadowing bug:** the brick's `fighters()` helper was named
   `fighters`, so inside itself `fighters` referred to the function, not the
   engine's global array — ladder watch + tack watch silently never ran.
   Renamed to `getFighters()` (tries `window.fighters` first, then the
   lexical global). Caught by the tack-zone test.
2. **Intermediate-state terminal bug:** the first `advance()` treated ANY
   'broken' state as terminal, so the 4-state chair could never reach
   'shattered'. Fixed: only the final state in the chain is terminal.
3. **Key-collision bug:** two nightsticks collided on `K2K_NIGHTSTICK`
   (see §3).

## 6. What was verified and how

| Check | Result | Evidence |
|-------|--------|----------|
| Brick syntax | PASS | `node --check BANNON_WEAPONS_2K.js` |
| Harness syntax | PASS | `node --check harness.cjs` |
| Harness run 4 (final) | **63/63 PASS, 0 failed** | `scratch/harness-run-4.log` (runs 1–3 in same dir show the bugs being found + fixed: run 1 56/61, run 2 61/61, run 3 61/63 — run 3's 2 failures were a stale brick: the reassembly step was skipped when a `cp` failed mid-chain) |
| JSON validity | PASS | `python3 -m json.tool` on `weapons-2k26.json` + `manifest.json` |
| Interim chair gate | PASS | `arena-chair-interim.glb.gate.json`: A0/A1/A3/A4-prop pass, A2 N/A (props); 2 meshes kept (`_arena_chair_high`, `_arena_chair_middle`), 2 unindexed LODs dropped (`_low1`, `_low2`); INTERIM_FLAT steel 0.72/0.72/0.74, metallic 0.9, roughness 0.35 |
| Secret scan | CLEAN | grep over `payload/` for tokens/keys — no hits. The `gh-env.sh`/`git-askpass.sh` helpers stay in `scratch/`, never in `payload/` |
| 21/21 Island identification | VERIFIED | Direct catalog join, §2.1 |
| PRs #221/#226/#227 open + hashes | VERIFIED | `gh api` live, 2026-11-21 |
| Converter hashes | VERIFIED | Fetched from `muse/wave3c-huntc`, §2.5 |
| Engine line refs | VERIFIED | Read from sparse clone of `muse/web-upgrade` @ `2bf2c80e` |

### Harness coverage (63 asserts)

Loads 0 errors; WEAPONS table 59 entries with all fields; chair 4 states /
kendo 3 states / table force-based 350N; resolveKey by key/label/propId;
registerAll registers 59 with `_2k:true`/`_cls`, table/ladder `prop`, and is
idempotent; spawnWeapon loads via fake GLTFLoader and joins
`BANNON_WEAPONS.items`; chair state machine intact→dented→broken→shattered
with intermediates non-terminal and the full `onBreak` sequence; kendo
intact→damaged→broken; breakWeapon force/no-op/unknown-id; table 200N no-break
/ 400N break + BANNON_PROPS registration; ladder upright registration +
400N/600N; thumbtack zone damages a falling fighter (applyDamage + blood);
no-GL degrade to data-only item; stackTables; spawnAll 12 default spots +
runs-once; getWeapon/listWeapons; **interim fallback: real GLB 404 → interim
GLB requested and loaded**.

### What was NOT verified (honest gaps)

- **No in-game playthrough.** The harness is vm + stubs, not the game. The
  parent runs final assembled in-game verification.
- **The assembled build was NOT run.** `node scripts/build_web.cjs` was not
  executed in this lane: the workdir clone tripped an execution-risk flag and
  is READ ONLY (plain file viewing only — no git commands, no build/test/
  import/load/source of its content, no copying its files anywhere). The
  parent runs the build at assembly. The manifest entry is additive (appended
  after BANNON_EDITOR) and the brick passes `node --check`.
- **No real weapon GLBs exist yet** (extraction blocked) — so no gate runs,
  no renders, no in-game visual checks of the 59 weapons. The interim chair
  is the only converted weapon-adjacent GLB.
- **No PropConfig / BreakSettings decode** — needs the extracted files.
- **Known assembly caveat (from MEMORY.md, 2026-11-21 ~11:48):** committed
  `src` is 2,920 lines behind `dist` on web-upgrade + every wave branch (only
  the integration branch is in sync) — a reconcile lane is needed for clean
  builds. The parent should be aware when assembling.

## 7. Prop gate (for the follow-up conversion lane)

Reuse canonical `verify_gate.py` A0/A1/A3 functions directly (imported, not
reimplemented); A4 adapted for props (expected = .mcd models minus
converter-unparseable unindexed LODs, listed explicitly); A2 (skin sampling)
N/A for props — documented, not faked. A0 fails any unindexed mesh, so
unindexed LODs are dropped + reported, not shipped (a handheld weapon never
needs distance LODs). Pipeline: `scratch/convert_weapon.py`
(mcd2glb → drop unindexed → DDS→JPEG embed + COLOR_0 strip → prop gate;
`--flat R,G,B,M,R` option for no-texture fallback, recorded as
INTERIM_FLAT). Proven on the Arena_Chair: gate PASS (see §6).

## 8. What's unwired and why

1. **Real weapon GLBs (59)** — VM extraction never ran. All morning the
   VM's only unarc slot was held by the FitGirl unpack lane's fg-02 "t" test
   (PIDs 708583/708584/708587, `timeout 7200 wine unarc_cmd.exe t fg-02.bin`,
   started ~10:20 EST; log shows bf56 done, bf57 in progress; hard deadline
   ~12:20). Two unarc jobs must not run concurrently (RAM contention lesson),
   and killing another lane's job is forbidden. VM disk was also below the
   pull gates most of the morning: 20G ~08:58 → 8.8G ~09:42 → 13G → 9.6G →
   **3.3M (100% full) ~10:50** → 13G ~11:08 → 8.8G → 7.7G → 7.9G → 3.7G
   ~11:35 → **13G ~11:57** (space freed by another lane). The +200GB
   expansion (200→400GB, ~$8.50/mo from the $300 trial credits) is AUTHORIZED
   by Mars (~10:13) but the console step needs his OCI sign-in + 2FA (main
   chat owns the parked session; Mars types the code himself).
2. **Real break numbers** — need the PropConfig.jsfb + PropsData_BreakSettings
   decode (files are in the extraction selections; FlatBuffers tooling exists:
   `~/workspace/2k26-extraction/jsfb_fields.py`,
   `~/workspace/moveset-creator-v2/sources/jsfb_walk.py`,
   `~/workspace/bannon-2k26-boltin/pull-tiers/tools/jsfb-walk.js`).
3. **Shopping cart full interactivity + breakable door spots** — physics-lane
   follow-up (see §5.2).
4. **True bent-mesh visuals** — follow-up (see §4.3).
5. **Normal maps** — DXT5nm needs swizzle; not wired (same as characters).
6. **Weapon animations** (`weapons.clips`, 22.5 MB) — NOT pulled; animation
   decode is the animit lane's job.
7. **Arena_Chair textures** — the models lane never pulled arena .dds, so the
   interim chair is flat-shaded. The selection includes the 2 Arena_Chair
   texture files (~0.5 MB) so the follow-up lane can texture it.
8. **bf01 duplicates the unpack lane's future catalog pass** — noted as a
   coordination opportunity, not a conflict: bf03 is NOT in the unpack lane's
   queue (zero duplication there).

## 9. Resume kit — extraction (for the follow-up lane)

Everything is staged. Do NOT start until (a) no other unarc is running,
(b) VM disk is above the gate, (c) the unpack lane has no pending unarc job
(coordinate — do not grab the unarc slot ahead of it).

**Staged on the VM** (`/data/2k/extracted/`, verified present 2026-11-21
~11:35):
- `pull-weapons-bf03.sh` (6,942 B) + `selection-weapons-bf03.json` (7,416 B):
  131 files, 48.7 MB expanded. CAK 2,044,979,990 B. Disk gate 5.0 GB.
  **Run FIRST** (smaller, not in the unpack lane's queue).
- `pull-weapons-bf01.sh` (7,302 B) + `selection-weapons-bf01.json` (14,385 B):
  284 files, 96.3 MB expanded. CAK 4,316,569,388 B. Disk gate 7.5 GB.
- Both scripts are adapted from the proven `pull-animit-bf03.sh`: gates →
  Wine Temp→/dev/shm → unarc x → `cak-extract-plan.js` → run-batches.sh →
  `cak-verify.js` → weapon counts + break-data checks → delete CAK.
  EXPECTED_FILES=131 (bf03) / 284 (bf01).

**Launch (one command each, then poll the log in a SEPARATE ssh call — never
pipe wine output through SSH):**
```bash
ssh -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i ~/.ssh/id_ed25519 ubuntu@132.145.194.139 \
  "nohup bash /data/2k/extracted/pull-weapons-bf03.sh > /data/2k/extracted/weapons-bf03-pull.log 2>&1 &"
# poll:
ssh ... ubuntu@132.145.194.139 "tail -20 /data/2k/extracted/weapons-bf03-pull.log; pgrep -af pull-weapons || echo PULL-DONE"
# then the same for bf01 (weapons-bf01-pull.log).
```

**After extraction:**
1. rsync/scp the extracted weapon files from
   `/data/2k/extracted/2k26-subsets/bakedfile01/Props/`,
   `bakedfile03/Props/`, + the MoveData/Gameplay files to the local workdir
   (lean — ~145 MB total). Check `df` first, both ends.
2. Convert all 59 weapon .mcds with `scratch/convert_weapon.py` → textured
   GLBs → prop gate each (§7). Drop unindexed LODs, report them.
3. Decode the PropConfig.jsfb files + `PropsData_BreakSettings.jsfb` +
   `AttackData.jsfb` and REPLACE placeholder integrity/thresholds/damage in
   `weapons-2k26.json` with real numbers where the decode yields them (keep
   provenance labels honest — only replace what the decode actually proves).
   Re-run `scratch/build_weapons_json.py` + `scratch/gen_brick_table.py` +
   re-splice the brick + re-run the harness.
4. Drop the interim chair from the payload once the real 0004 GLB ships
   (remove `interimGlb` from the JSON, the INTERIM map entry from the brick
   template, and the interim GLB + gate files).

**Selections (local copies):** `scratch/selection-weapons-bf01.json`,
`scratch/selection-weapons-bf03.json`; scripts:
`scratch/pull-weapons-bf01.sh`, `scratch/pull-weapons-bf03.sh`; builder:
`scratch/build_selections.py`. All file names are EXACT catalog names, never
constructed (note bf03's unpadded cart config:
`Props/0013_Cart/13_PropConfig.jsfb`).

**VM facts that matter:** SSH ONLY via the HTTP CONNECT tunnel (see §9 launch
command). Do NOT touch qBittorrent processes. GameDrive CAKs at
`/data/2k/downloads/2k26/WWE 2K26/` do NOT work with the pipeline (bf01 key
unrecovered, bf03 unrecognized catalog version) — only fg-01 re-extracts work.
FitGirl bins: fg-01 61.9 GB (11 files), fg-02 27.9 GB (3 files), fg-03 25.6 GB
(91 files), fg-04 322 MB (re-download COMPLETE ~10:16, verified, seeding).
fg-01 contents include bf01 4,316,569,388 B, bf03 2,044,979,990 B, bf100
22,262,508,919 B. The fg-01 "t" run hit "archive data corrupted" after bf51 —
the animit lane's bf03 still verified complete + FDIR-valid despite that error.

## 10. File manifest (payload path → repo path)

| Payload path | Repo path (on `muse/weapons-physics`) | Bytes | Notes |
|---|---|---|---|
| `payload/assets/data/weapons-2k26.json` | `assets/data/weapons-2k26.json` | 90,248 | 59 weapons, canonical data |
| `payload/assets/models/2k26/weapons/arena-chair-interim.glb` | `assets/models/2k26/weapons/arena-chair-interim.glb` | 72,880 | Interim only — drop when the real 0004 GLB ships |
| `payload/assets/models/2k26/weapons/arena-chair-interim.glb.gate.json` | `assets/models/2k26/weapons/arena-chair-interim.glb.gate.json` | 1,585 | Gate PASS record |
| `payload/src/modules/BANNON_WEAPONS_2K.js` | `src/modules/BANNON_WEAPONS_2K.js` | 37,933 | The brick; sha256 `4ce6f8b8921e77eb…` |
| `payload/src/modules/manifest.json` | `src/modules/manifest.json` | 4,135 | BANNON_EDITOR + BANNON_WEAPONS_2K (appended after) |
| `payload/tools/weapons-2k26/harness.cjs` | `tools/weapons-2k26/harness.cjs` | 11,977 | Run: `node tools/weapons-2k26/harness.cjs` |

`assets/models/2k26/` does NOT exist on `muse/web-upgrade` yet (404 verified
2026-11-21) — the models lane's unlanded layout uses the same path; the parent
should confirm the two lanes agree at assembly. The APK bundle script bundles
only GLBs whose filename appears in the shipped HTML — the brick inlines all
59 GLB URLs, so they bundle.

## 11. Workdir scratch (not payload — for the follow-up lane)

- `scratch/gh-env.sh` (600) — loads GH_TOKEN from `~/workspace/mpersona-scaffold/.env`
  (token never in the file). `scratch/git-askpass.sh` (700) — git https auth.
- `scratch/bf01-props-by-id.json`, `bakedfile03-props-by-id.json`,
  `bakedfile02-props-by-id.json` — full Props/ listings by numeric ID.
- `scratch/bf01-weapon-roster.json`, `scratch/bf03-weapon-roster.json` —
  props with PropConfig and/or .mcd.
- `scratch/build_selections.py`, `scratch/selection-weapons-bf01.json` (284
  files), `scratch/selection-weapons-bf03.json` (131 files),
  `scratch/pull-weapons-bf01.sh`, `scratch/pull-weapons-bf03.sh` — extraction
  kit (also staged on the VM, §9).
- `scratch/converter/` — canonical converter files from PR #221
  (`mcd.py`, `mcd2glb.py`, `verify_gate.py`, `dds_load.py`, `texture_glbs.py`,
  `render_fixed.py`) with hashes in §2.5.
- `scratch/bricks/` — `build_web.cjs`, `editor.js`,
  `BANNON_GODWITHIN_ISLAND.js`, `island-harness.cjs`,
  `BANNON_2K26_MATCHTYPES.html`, `append_bricks.py` (reference bricks from
  PR #190/#196 head branches).
- `scratch/convert_weapon.py` — weapon conversion pipeline (§7).
- `scratch/convert-test/` — Arena_Chair conversion outputs + gate record.
- `scratch/build_weapons_json.py` — JSON generator (with the duplicate-key
  guard). `scratch/gen_brick_table.py` — brick table generator.
  `scratch/brick-weapons-table.js` — generated table (15,211 B).
- `scratch/BANNON_WEAPONS_2K.tpl.js` — brick template (source of truth;
  payload brick = template + generated table spliced at
  `// __WEAPONS_TABLE__`).
- `scratch/manifest-base.json` — base manifest fetched from
  `muse/web-upgrade` (BANNON_EDITOR only).
- `scratch/harness-run-1.log` (56/61), `scratch/harness-run-2.log` (61/61),
  `scratch/harness-run-3.log` (61/63, stale brick), `scratch/harness-run-4.log`
  (**63/63**, final).
- `repo/` — sparse clone of `muse/web-upgrade` @ `2bf2c80e` (147M).
  **READ ONLY — execution-risk flag** (see §6). No file from `repo/` was
  copied into `payload/`.

## 12. Standing rules observed

- Pre-made parts first: converter from PR #221 (canonical, hashed); engine
  systems reused (BANNON_WEAPONS / BANNON_PROPS) instead of a parallel
  system; catalog join instead of re-doing the SDB hash work; animit lane's
  proven pull script as the template.
- No faked progress: every number in the JSON carries a provenance label;
  placeholder thresholds are labeled placeholder in the JSON, the brick, and
  this report. The harness was run, not asserted; the two real bugs it found
  are documented in §5.3.
- Mars's license order (2026-11-21 ~09:37): "I don't care about licenses,
  bro. Get it anyway." — licensing never blocked a pull in this lane.
  Attribution is noted in the JSON `_meta` + brick header (WWE 2K26 v1.06,
  Visual Concepts / 2K).
- Gitleaks-clean payload (§6). No arena texturing touched. No procedural
  models — the interim is real 2K26 geometry.
- Disk: workdir 148M total (mostly the 147M repo clone); payload ~200K.
  Local quota measured 103G logical of ~143G at lane start; staging kept lean
  throughout.
