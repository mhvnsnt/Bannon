# WWE 2K26 Arenas + Create-A-Arena in Bannon

**Branch:** `muse/2k26-arena-show` (PR vs `muse/web-upgrade`, no merges — Mars reviews first).
The arenas lane's own branch (`muse/2k26-arenas`) was never created; this
arena-show PR is the vehicle that lands the arenas work too (brick reskinned to
the K2 look, logic untouched — see `docs/2K26_SHOWS.md`).
**What this is:** the Create-A-Arena system itself plus real WWE 2K26 arena data,
wired into Bannon's arena creator — 37 real 2K26 arena profiles, an in-engine
Create-A-Arena editor that reads and writes real `.arenaprofile` files, and two
six-sided rings (a pre-made one from the Def Jam Vendetta recomp + Bannon's own
TNA-dimension ring).

**What this is NOT:** the 2K arena lane that was already running (BRIEF at
`~/workspace/bannon-2k-arena/BRIEF.md`, three lanes ROPES / ARENA / CROWD)
covers 2K rope physics, 2K19 GLB arenas in the web engine, and a 2K-style
instanced crowd. This lane does not redo any of that. What it adds:

| Already covered by the running arena lane | Added by this lane |
|---|---|
| 2K19 arena GLBs (RAW / SmackDown / WrestleMania / NXT) as `*_2K` presets | 37 real **2K26** arena profiles (`.arenaprofile`) as `K26_*` presets |
| 2K rope physics (Verlet + Rapier) | **Create-A-Arena editor** — the system itself: pick a profile, build a custom arena, export/import real `.arenaprofile` files |
| 2K-style instanced crowd | **Six-sided rings** — Face Club (Def Jam Vendetta recomp, pre-made part) + Bannon TNA ring (PR #146), with hexagonal rope physics |
| — | `.arenaprofile` format decoded + a Python parser and a JS parser/writer |

## The brick: `BANNON_CREATE_ARENA_2K26`

Appended (byte-identical) to both `BANNON_v150.html` and `BANNON_v150.src.html`,
as a new brick at the end of the file — no refactoring of the engine. Kill switch:
`localStorage bannon_2k26_arenas = '0'`, or `BANNON_CREATE_ARENA_2K26.setEnabled(false)`
— a disabled 2K26 arena falls back to the BUC preset. Public API on
`window.BANNON_CREATE_ARENA_2K26`: `PROFILES`, `rowObj`, `RING_SPECS`,
`hexGeometry` / `hexNearest` / `hexSideOf` / `hexRopeHit`, `parseArenaProfile` /
`writeArenaProfile`, `open` / `close`, `applyProfile` / `applyCustom`, `isK26`,
`isHexActive`, `hexActive`, `isEnabled` / `setEnabled`, `status()`.

### How the 2K26 arenas render (v1)

The `.cak` geometry for the 2K26 arenas is disk-blocked (Oracle VM at 2.2 GB free
when this lane ran — see "Blocked on disk" below), so v1 renders the 2K26 arenas
through Bannon's own procedural arena, driven by the real profile fields: the
show drives the accent colour (RAW red, SmackDown blue, WrestleMania gold, PPV
purple, Main Event green), GOLDEN ERA drives a gold accent, LARGE VENUE drives
the backdrop, the announcer/logo/era/menu-image fields are carried in the preset
and shown in the editor. When the `.cak` geometry lands, the same presets pick
it up — the profile keys and the editor don't change.

### The 37 profiles

Recovered from 5 mod packs (ERAS 2K26, Arenas Free Pack #1 byRev, WrestleMania 42
by MF, JCW Lunacy by T-MAX, GM Construct). The ERAS and WM42 profiles were
0-byte in the first extraction attempt (a RAR v5 tool failure) and were
re-extracted cleanly — all 37 are real now. Raw files:
`assets/reference/wwe2k26/arenas/` (pack subfolders preserved); parsed catalog:
`assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json`.

| Slot | Arena | Pack | Template | Show | Venue | Announcer | Variant of |
|---:|---|---|---|---|---|---|---:|
| 181 | RAW 2026 RTW | 2K26 FREE PACK byRev | SMALL VENUE | RAW | NORMAL | ALICIA TAYLOR | — |
| 182 | SMACKDOWN 2026 RTW | 2K26 FREE PACK byRev | NXT | SMACKDOWN | NORMAL | ALICIA TAYLOR | — |
| 183 | ELIMINATION CHAMBER 2026 | 2K26 FREE PACK byRev | DEFAULT | PPV | NORMAL | ALICIA TAYLOR | — |
| 186 | RAW 2026 NG | 2K26 FREE PACK byRev | SMALL VENUE | RAW | NORMAL | ALICIA TAYLOR | — |
| 187 | SMACKDOWN 2026 NG | 2K26 FREE PACK byRev | DEFAULT | SMACKDOWN | NORMAL | ALICIA TAYLOR | — |
| 188 | RAW 2026 MSG | 2K26 FREE PACK byRev | DEFAULT | RAW | LARGE VENUE | ALICIA TAYLOR | — |
| 189 | SMACKDOWN 2026 MSG | 2K26 FREE PACK byRev | DEFAULT | SMACKDOWN | LARGE VENUE | ALICIA TAYLOR | — |
| 801 | WRESTLEMANIA 1 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 802 | WRESTLEMANIA 2 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 803 | WRESTLEMANIA 3 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 804 | WRESTLEMANIA 4 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 805 | WRESTLEMANIA 5 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 806 | WRESTLEMANIA 6 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 807 | WRESTLEMANIA 7 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 808 | WRESTLEMANIA 8 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 809 | WRESTLEMANIA 9 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 810 | WRESTLEMANIA 10 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 811 | WRESTLEMANIA 11 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 812 | WRESTLEMANIA 12 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 813 | NWA ON TBS | ERAS 26 V4 | NXT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 814 | WCW SATURDAY NIGHT 94 | ERAS 26 V4 | NXT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 815 | WCW SATURDAY NIGHT 95 | ERAS 26 V4 | NXT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 816 | WCW MGM | ERAS 26 V4 | NXT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 817 | WCW BASH AT THE BEACH 95 | ERAS 26 V4 | NXT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 818 | WCW WORLD WAR 3 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 819 | WCW HALLOWEEN HAVOC 98 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 820 | WCW HALLOWEEN HAVOC 99 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 821 | WCW STARRCADE 93 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 822 | RAW 93 | ERAS 26 V4 | NXT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 823 | BOSTON GARDEN 88 | ERAS 26 V4 | DEFAULT | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| 824 | COLLISION IN KOREA 95 | ERAS 26 V4 | GM METLIFE | WRESTLEMANIA | NORMAL | MIKE ROME | — |
| — | JCW LUNACY | T-MAX JCW_Lunacy_2K26_arena_ShowAssets_and_weapons | SMALL VENUE | MAIN EVENT | NORMAL | DISABLED | — |
| 990 | WRESTLEMANIA 42 SATURDAY AFTERNOON | WRESTLEMANIA_42_MF | GM METLIFE | WRESTLEMANIA | LARGE VENUE | ALICIA TAYLOR | — |
| 991 | WRESTLEMANIA 42 SATURDAY NIGHT | WRESTLEMANIA_42_MF | GM METLIFE | WRESTLEMANIA | LARGE VENUE | ALICIA TAYLOR | 990 |
| 992 | WRESTLEMANIA 42 SUNDAY NIGHT | WRESTLEMANIA_42_MF | GM METLIFE | WRESTLEMANIA | LARGE VENUE | ALICIA TAYLOR | 993 |
| 993 | WRESTLEMANIA 42 SUNDAY AFTERNOON | WRESTLEMANIA_42_MF | GM METLIFE | WRESTLEMANIA | LARGE VENUE | ALICIA TAYLOR | — |
| — | GM CONSTRUCT | gm_construct_2k26 | SMALL VENUE | — | NORMAL | MIKE ROME | 670 |

19 of the 37 are pre-registered as `K26_*` presets (the hub button cycles
`ARENA_PRESETS`, so the full set stays out of the cycle): the 7 Free Pack arenas,
the 4 WrestleMania 42 arenas, WrestleMania 1/3/10, Halloween Havoc 98, Bash at
the Beach 95, RAW 93, JCW Lunacy, GM Construct. The other 18 are one tap away in
the editor picker, which registers any profile on demand.

Two packs were checked and closed cleanly with no profile: **WM20** — its
archive contains only a `.propmaps` file and a truncated `.cak`, no
`.arenaprofile` exists in the mod at all; **The Colosseum** — its archive is
truncated at 54 of 263 MB and any profile would sit after the truncated `.cak`,
so it is unreachable without a full re-download (see "Blocked on disk").

## The `.arenaprofile` format (decoded)

No public parser exists (checked GitHub + the web, 2026-11-20 — CakeView and
Tribute are Patreon-gated installers, Genesis is 2K19-only). The format below
was decoded from the 37 files themselves. Single-line CSV, `ProfileStart,<fields...>`,
CRLF line ending, `;` terminator. 58 fields; the WM42 pack has 56 (omits the
last two). Parser: `tools/wwe2k26/arenaprofile_parser.py`; the brick carries a
matching JS parser/writer (`parseArenaProfile` / `writeArenaProfile`).

| Fields | Meaning | Confidence |
|---|---|---|
| [0] | Magic: `ProfileStart` | certain |
| [1] | Arena slot id (181–189 byRev, 801–824 ERAS, 990–993 WM42; empty = unslotted) | certain |
| [2] | Base template: `DEFAULT` / `NXT` / `SMALL VENUE` / `GM METLIFE` | certain |
| [3] | Arena name — a literal string, or a u32 string-table id (ERAS/WM42 use ids; display names in the catalog come from the filenames) | certain-ish, id unresolved |
| [4]–[10] | Seven u64 asset hashes, opaque (FNV-1a64/FNV-1-64 tested against 3,826 candidate 2K19 part names — 0 hits) | opaque |
| [11]–[25] | Six part slots as (slot, hash) pairs; slot 1 carries a 2nd hash [13]; slot 6 followed by 2 extra hashes [24][25]. ERAS shares block 12000–12005, Free Pack uses NNN01–NNN06, WM42 uses 12264–12269, JCW/GM empty | structure certain |
| [26] | Menu image index, 1–12 (values observed: 1, 6, 12) | likely — the 2K22 Create-A-Arena guide lists 12 menu images |
| [27] | Announcer: MIKE ROME (25) / ALICIA TAYLOR (11) / DISABLED (1) | certain |
| [28]–[32] | Five booleans ([28] always true; JCW all true) | unknown |
| [33] | Logo: NONE / CLASSIC WWE LOGO (24, all ERAS) / CURRENT WWE LOGO | certain |
| [34] | Show: WRESTLEMANIA (28) / RAW (3) / SMACKDOWN (3) / PPV / MAIN EVENT | certain |
| [35] | Venue size: NORMAL (31) / LARGE VENUE (6) | certain |
| [36] | Era: GOLDEN ERA (24, all ERAS) / NONE | likely |
| [37] | Boolean (JCW true) | unknown |
| [38] | Logo position: NONE (25) / TOP RIGHT (12) | likely |
| [39]–[41] | Booleans ([41] true on NG/RTW/WM42/GM) | unknown |
| [42] | **Variant-of slot — confirmed:** SATURDAY NIGHT (991) → 990 (SATURDAY AFTERNOON), SUNDAY NIGHT (992) → 993 (SUNDAY AFTERNOON); GM CONSTRUCT → 670; 0 = standalone | confirmed |
| [43], [46] | Empty | unknown |
| [44]–[45] | False | unknown |
| [47] | Boolean (true: EC2026, GM) | unknown |
| [48] | Shared u64 hash (present in 6 byRev + ERAS; `8091133708028862293` shared by 6 byRev profiles) | opaque |
| [49]–[55] | Booleans ([54] true on NG/RTW/WM42) | unknown |
| [56] | Number: ERAS=55, JCW=44, else 0 (absent in WM42) | unknown |
| [57] | Final boolean (GM true, else false) + `;` terminator (absent in WM42) | unknown |

Name-hash note: field [3] values like 4294957742 (= 2³²−9554) are sequential
negative string-table ids (range N=9524–9554), not FNV-1a32/FNV-1-32/CRC32 of the
obvious names (tested, no hits). WM2–WM12 use scattered u32s. The u64 part
hashes and the boolean flags are recorded as unknown in the parser, not guessed.

The 2K22 Create-A-Arena guide (revelleution.com) confirms the system structure
the format implies: template → venue → crowd → time of day → menu image (12
options) → stage → ring → ringside → name.

## The Create-A-Arena editor

A floating **CREATE-A-ARENA** button (bottom-right) opens a panel styled on
Bannon's in-engine `BANNON_ENTRANCE_EDITOR` (fixed panel, orange-on-dark, same
z-index layer). The engine had no arena creator — the separate `ArenaCustomizer`
in the `wwe2k-wireup` project is a different app; this is the in-engine one.

- **2K26 picker:** all 37 profiles grouped by pack; picking one applies it
  immediately (registers the preset on demand if it isn't featured).
- **Six-sided quick buttons:** FACE CLUB (Def Jam) / BANNON (TNA dims).
- **Create form:** the real 2K fields — template, venue, show, announcer, logo,
  era, ring shape (4-sided / 6-sided DJV / 6-sided TNA), accent colour. Apply
  writes a custom preset (`K26_CUSTOM`); Save stores it in localStorage
  (`bannon_create_arena_2k26_custom` / `..._saved`); saved customs list with
  load/delete.
- **Export / Import `.arenaprofile`:** export downloads a real 58-field CSV
  file in the decoded format (named fields round-trip exactly — verified by
  `tools/wwe2k26/test_brick_logic.cjs`; the opaque u64 hashes export empty
  unless the custom started from a real profile, since Bannon doesn't know
  them). Import reads a `.arenaprofile` file via FileReader and applies it.

## The six-sided rings

![Hexagon geometry](arenas/img-2k26/hexagon_geometry.png)

### The pre-made part: THE FACE CLUB SIX SIDES (Def Jam Vendetta recomp)

No public 2K26 six-sided ring mod exists (the hunt found nothing — that finding
stands). The pre-made part is the six-sided ring arena mod from the jcsix694
Def Jam Vendetta recomp (`jcsix694/def-jam-vendetta-recomp`, GPL-3.0) — see
`assets/reference/defjam-vendetta-recomp/six-sided-ring/ATTRIBUTION.md`.
`arena.json` is the gold:

```json
{"name":"THE FACE CLUB SIX SIDES","ring":{"sides":6,"rope distance":35,"mat height":10.5,
"rope heights":[24.1,19.3,14.5],"slump distance":31,"apron":{"inner":34,"line":38.5,"outer":43},
"ring side":41,"outside wall":77}}
```

Units are decimetres (×0.1 m/unit), verified three ways: mat 10.5 → 1.05 m
(real rings ~1 m); top rope 24.1 → 2.41 m above the floor = 1.36 m above the mat
(real ~1.3–1.4 m); ring size sensible. In metres: apothem (centre → rope line)
3.5 m; corner radius 3.5/cos(30°) = 4.041 m; side length 4.041 m; across the
flats 7.0 m — **exactly Bannon's deck width**, which is why this ring is the
base; across the corners 8.08 m; ropes above the mat 1.36 / 0.88 / 0.40 m;
apron inner/line/outer 3.4 / 3.85 / 4.3 m; outside wall 7.7 m.

The hexagon math is ported from `vendetta_ring.cpp` (+ the `vendetta_ring.h`
comments): corner k at angle (90 − 60k)°, position (sin, cos) × toCorner,
toCorner = ropeDistance / cos(π/sides); side k runs corner k → k+1 with its
outward normal at (90 − 60(k+0.5))°; halfSide = ropeDistance × tan(π/sides).
`sideOf` / `cornerOf` / `ropeHit` (ray-vs-ropes) are ported to JS in the brick
and exposed on the API.

`model.arena` (the game's PS2-era arena file, `DJARENA1` magic, loader in
`vendetta_arenas.cpp`) ships as reference only — converting it to GLB needs the
Windows mod kit / PS2 GS packet decoding, which is not tractable in this lane.

### Bannon's own ring (PR #146) — the fallback

The mod-content-hunt lane already built a six-sided ring from published TNA
dimensions: side 2.7432 m (9 ft), 18 ft corner-to-corner, mat 1.016 m, ropes
0.508 / 0.965 / 1.422 m above the mat, posts 1.52 m, apron 0.3048 m beyond the
ropes, flat-top orientation. It stays as `SIXSIDED_BANNON` — the fallback /
custom variant. PR #146 is an open PR, not in `muse/web-upgrade`, so the brick
rebuilds both rings procedurally from their parameters rather than depending on
that PR's GLB.

### The scale problem (and the fix)

A hexagon must **contain** Bannon's 7×5 m gameplay rect, or fighters standing in
the rect corners would be outside the ropes. Bannon's rect corner (3.35, 2.35)
sits 4.076 m out on the nearest hex edge (60° normal: 3.35×0.866 + 2.35×0.5).
The DJV ring at true size (apothem 3.5 m) does NOT contain it, so both rings are
scaled up with a clearance margin:

| Ring | True apothem | Scale | In-Bannon apothem | Corner radius | Rect-corner clearance |
|---|---|---:|---:|---:|---:|
| DJV Face Club | 3.50 m | ×1.20 | 4.20 m | 4.85 m | 0.124 m |
| Bannon TNA | 2.376 m | ×1.75 | 4.16 m | 4.80 m | 0.082 m |

Deck radii (apron outer is apothem-style in both specs, so deckR = apronOuter / cos(30°)):
DJV 4.3×1.20/cos(30°) = 5.96 m; TNA 3.095×1.75/cos(30°) = 6.25 m. Verified by
`tools/wwe2k26/test_brick_logic.cjs` (rect corner inside, ropeHit +X = cornerR,
+Z = apothem).

### How the hex ring swaps in

`ringProcGroup` in the engine contains ONLY ring pieces (deck, apron, mat,
outline, rope instanced mesh, 12 rigid ropes, pad/ring instanced meshes, 4
posts + bases + caps, skirt), so the swap hides all its children wholesale and
adds the hex group: hex deck prism + apron prism (6-segment cylinders, thetaStart
π/6 for the DJV corner orientation), hex mat (ShapeGeometry with planar UVs,
canvas texture with the hexagon border + 6 corner pads + centre logo — the Face
Club gets a **light canvas mat** like the DJV reference screenshot), hex outline,
6 posts + bases + caps, 18 pads + 18 rings (InstancedMesh), 18 rope chains
(3 heights × 6 sides, 9 Verlet nodes each) + a 144-instance rope instanced mesh
+ rigid fallback cylinders. Then `RP.rebuild()` rebuilds the Rapier colliders.

Rope physics: the Verlet updater is direction-agnostic (works on node x/y/z),
and the Rapier builder reads `window.__ringRopes` generically, so hexagonal
chains work with both solvers by replacing `__ringRopes` + the rope instanced
mesh. The brick wraps `window.coupleRopes` (hex: graduated push + rebound along
the edge normal, 6-post ragdoll smash, ragdoll hex clamp), `Fighter.prototype._ropeEdge`
(hex), and `ropeHit` / `updateRopes` (`run:'h'` handling for hex chains).
`POSTS()` is a closure that reads `window.__ringRX` / `__ringRZ`, so the brick
sets those globals to the hex bounding box after build — the virtual posts move
outside the hexagon, no phantom post smashes.

**Known v1 limitations:** corner climbs still use the rectangle; full hexagonal
physics (corner climbs, dives, turnbuckle logic) is a follow-up for the physics /
ropes lanes — the brick ports the DJV `sideOf` / `ropeHit` math and exposes it
as the hook. `updateRopes`' original axis branch runs on `'h'` chains before the
brick's wrap re-positions them (rigid fallback only, hidden when ROPE_PHYS is on).

![Face Club six-sided ring — standalone preview of the ring design](arenas/img-2k26/hexring_preview_3d.png)

*Above: standalone Three.js preview of the Face Club ring built from the same
parameters and construction as the brick (not an in-Bannon screenshot — the
in-Bannon captures are pending the go-ahead, see HANDOFF.md). The DJV reference
screenshot (`arenas/img-2k26/djv-sixsides-reference.jpg`) shows the real ring in
the recomp: light mat, 6 posts, 3 rope tiers, club crowd.*

## Verification

- **Brick syntax:** `node --check` on the extracted script body — pass
  (49 KB file, ~47.5 KB JS).
- **Logic tests** (`tools/wwe2k26/test_brick_logic.cjs`, Node + vm sandbox with
  THREE/document stubs): hex geometry numbers, rect-corner containment,
  ropeHit/sideOf, `.arenaprofile` round-trip (named fields exact, 58-field and
  56-field WM42 variants), preset registration (21 keys: 19 featured + 2 hex),
  `status()` — all pass.
- **In-Bannon captures:** `tools/harness/capture_arena_show.cjs` is the capture
  that runs for this PR (it supersedes the arenas lane's
  `capture_2k26_arenas.cjs`, which was never run): both editors, K26 arenas on
  2K19 geometry, both hex rings incl. top-down hexagon proof, a show run live,
  kill switch. Shots land in `docs/arenas/img-2k26/`.
- **Procedural-last default (Mars, 2026-11-20):** the 2K19 brick switches the
  boot arena to `RAW_2K` (real 2K19 MSG geometry) whenever 2K arenas are
  enabled and the boot preset is not a 2K preset — the player never sees a
  procedural arena first. Procedural arenas stay as a legacy opt-in (pick any
  non-2K preset, or turn 2K arenas off). The capture logs the boot preset to
  prove it.
- **Collapsed-fixture cleanup:** the 2K19 converter emits the 2710/2711/2712
  light-fixture parts with local-space vertices and identity bone joints, so
  they rendered as a dark lump at the ring centre (18 in the WM ceiling light
  alone; every arena GLB carries them — verified by scanning all 8 GLBs).
  The 2K19 brick now hides skinned meshes that are small (<3 m), near the
  ring centre (<2.5 m) and at floor level on attach. Nothing legitimate in a
  2K arena GLB sits there — the ring itself is Bannon's, not part of the GLBs.

## Blocked on disk

- **`.cak` geometry for all 2K26 arenas** — the Oracle VM was at 2.2 GB free
  (99%) when this lane ran; extracting the remaining 8 CAKs needs disk relief
  (volume expansion needs Mars's Oracle sign-in + Authenticator code, or move
  2K sources to TeraBox). Until then 35 of the 37 2K26 arenas render through the
  real 2K19 GLB sets they map to (see the show doc's composition note) and the
  remaining 2 (JCW + the unmapped one) render procedurally from the real
  profile fields; the same preset keys pick up `.cak` geometry when it lands.
- **The Colosseum `.arenaprofile`** — archive truncated at 54/263 MB; needs a
  full re-download from PWM / Google Drive (browser work).
- **`model.arena` → GLB conversion** — needs the Windows mod kit / PS2 GS
  format work; ships as reference only.

## Open questions / follow-ups

- The u64 part hashes and u32 name ids in `.arenaprofile` remain unresolved
  (not FNV/CRC of the tested candidates); the boolean flags [28]–[32], [37],
  [39]–[41], [47], [49]–[55] and fields [43], [46], [56] are undocumented —
  recorded as unknown, not guessed.
- Full hexagonal physics (corner climbs, dives, turnbuckle logic) is follow-up
  work for the physics/ropes lanes.
- A v2 editor skin on 2K26's real Create-A-Arena UI (layout files, textures,
  fonts) is possible once the UI/HUD lane lands those assets — Mars rejected a
  custom-styled moveset creator UI for not being 2K's real layout, so the same
  expectation likely applies here; v1 follows Bannon's in-engine editor pattern.
- Integration order with the ARENA lane's `muse/web-upgrade-2karena` branch
  (its brick is also unpushed, same security-notice class) is for the arena
  coordinator.
- `BANNON_v150.html` vs `BANNON_v150.src.html` already diverge by ~2,700 lines
  on `muse/web-upgrade` (pre-existing, not this lane's to fix) — the brick is
  still appended byte-identically to both.
