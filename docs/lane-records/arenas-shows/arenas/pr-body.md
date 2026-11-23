# Bannon's 26 arenas from 2K26 pieces (BANNON_ARENAS_2K26)

Fills each Bannon arena slot with the WWE arena it was based on, then RESKINS it
so it is no longer a WWE arena (Mars's 2026-11-18 directive). Real 2K-based
arenas become the default; the procedural 3JS arenas move to legacy options in
the picker (NOT deleted — kept as reference, per Mars 2026-11-18).

## Base: PR #188 (merge AFTER #188, or merge this — same SHAs)

This branch is built ON TOP of `muse/2k26-arena-show` (PR #188 head
`e3cec610`). It contains #188's commits plus this lane's own commits, so it
merges cleanly whether #188 lands first or not (same SHAs — no duplication in
history). The brick is appended BELOW the three #188 bricks in both HTMLs and
depends on `BANNON_ARENA_2K` (GLB sets) + `BANNON_CREATE_ARENA_2K26` (profiles)
+ `BANNON_CREATE_SHOW_2K26` (K26 mapping). With #188 unmerged, the presets
register and render procedurally with Bannon branding (graceful degradation);
the reskin poller no-ops.

## What this adds

- **`BANNON_ARENAS_2K26` brick** (appended byte-identically to
  `BANNON_v150.html` + `BANNON_v150.src.html`; standalone copy at
  `tools/wwe2k26/bricks/BANNON_ARENAS_2K26.html`):
  - 18 new preset keys `*_2K` (17 promotion presets + canon-only THE_PIT_2K —
    Jack Slade's promotion, Industrial Zone Sector 3, King of the Pit).
    Procedural keys (BUC…SHINOBI) untouched as legacy options.
  - Boot default: BUC_2K (Bannon's flagship). Picker cycle reordered: Bannon
    2K first, then 2K19 WWE sets, then K26, then hex, then legacy procedural last.
  - Reskin pass (v3.1, verified by eye on the AWE_2K smoke shots + a GLB/texmap
    audit of all four sets + 8 probe rounds): replaces the baked WWE branding
    in the WM set — `wm31_logo.png` (WrestleMania 31 + WWE logo) with the
    show's real `logo.png` drawn on the 2:1 canvas, `wmlogo_02_i.png`
    ("WRESTLEMANIA" fascia strips) with the show's real `apron.png`, and the
    48 m stage-header "WRESTLEMANIA" letters — which are GEOMETRY in THREE
    coplanar layers, not a texture: `0000_sub00_yPBR` (3D extruded,
    `ent_letters.png`), `0322_sub01_yModelMovie` (flat letters + octagon +
    strut — a screen mesh by material, so v2 retargeted it to the titantron
    and its letters rendered as a dark mosaic), and `0022_sub00_yIllumination`
    (flat letters, emissive white via `movie_mask01.png` — the bright-white
    letters behind the mosaic). v2 hid only the first layer and the letters
    stayed (caught by the own-eyes look-check); v3 hides ALL THREE on Bannon
    WM presets (gated on set `WM` — NXT's same-named `0322_sub01` is a small
    plain screen, never hidden) and dark-swaps the two `ent_letters` side
    panels. WM reskin counts after v3: logo 1, strip 4, screen 17,
    lettersHidden 3, lettersDark 2. All other `yModelMovie` screens get the
    show's real titantron image (PR #208), with canvas label + tagline
    fallback everywhere. Tagged meshes are RESTORED to originals (and hidden
    meshes un-hidden) when a non-Bannon 2K key is selected, so a Bannon logo
    never leaks onto a WWE set.
  - Env visibility (v3.1): the attached 2K stage is hidden
    (`visible=false`, not detach — the reskin stays intact) whenever the
    player is in BACKSTAGE/PARKING/CITY/JAIL/GYM, and re-shown on return to
    the arena — the base brick never hears about env switches, so without
    this the arena stage loomed behind the parking lot (caught by the env
    look-check vs the contact sheet).
  - Kill switch: `BANNON_ARENAS_2K26.setEnabled(false)` (localStorage
    `bannon_arenas_2k26`) — 2K Bannon presets fall back to their procedural
    originals (THE_PIT_2K → BUC).
- **Show images** (PR #208, byte-identical blobs): 57 raster images under
  `assets/images/shows/<show>/` — 17 titantron + 17 `logo.png` + 17
  `apron.png` + 6 `floor.png` (flagships). Floors are staged, not wired in
  this brick (no reliable floor-mesh identifier in the shared `arfloor00062` GLB).
  Walls + `logo.svg` files stay with #208 (walls have no mesh in the web engine).
- **Reconcile (commit 1)**: `BANNON_v150.src.html` reconciled against the
  committed dist (three-way merge from 58ed2fd1, 5 conflicts resolved to DIST
  after inspection, resolved dist byte-identical to the committed dist,
  +0/−0; src +2,750/−115). `build_web.cjs --check` green.
- **Mapping doc + JSON**: `docs/arenas/BANNON_ARENAS_2K26.md`,
  `docs/arenas/2k-base-mapping.json` — per-arena 2K26 profile (slot #) →
  2K19 GLB set, with `why` per arena.
- **Capture harness**: `tools/harness/capture_bannon_arenas.cjs` (50 shots).
- **Evidence**: `docs/arenas/img-2k26-bannon/` — 50 JPEGs + checkpoint JSON.

## Mapping (Bannon arena → 2K26 profile → 2K19 set)

| Bannon arena | 2K26 profile (slot) | 2K19 set |
|---|---|---|
| BUC_2K | RAW 2026 MSG (188) | RAW |
| BANNON_2K | RAW 2026 NG (186) | RAW |
| JPCW_2K | SMACKDOWN 2026 MSG (189) | SD |
| AWE_2K | WM42 SAT NIGHT (991) | WM |
| NWC_2K | WCW HALLOWEEN HAVOC 98 (819) | WM |
| LUCHA_2K | WRESTLEMANIA 3 (803) | WM |
| OCTAGON_2K | ELIMINATION CHAMBER 2026 (183) | WM |
| STICKUP_2K | WCW HALLOWEEN HAVOC 99 (820) | WM |
| HOLLYWOOD_2K | WM42 SUNDAY NIGHT (992) | WM |
| SHINOBI_2K | COLLISION IN KOREA 95 (824) | WM |
| THE_PIT_2K | WCW WORLD WAR 3 (818) | WM |
| RISING_2K | RAW 93 (822) | NXT |
| MAPLE_2K | WCW MGM (816) | NXT |
| IRONDOJO_2K | NWA ON TBS (813) | NXT |
| LEGACY_2K | WCW SATURDAY NIGHT 94 (814) | NXT |
| PROVING_2K | SMACKDOWN 2026 RTW (182) | NXT |
| SANDLOT_2K | GM CONSTRUCT (no show) | procedural v1 |
| NETFED_2K | JCW LUNACY (MAIN EVENT) | procedural v1 |

Themes: FIRE PIT pairs with BUC_2K (RAW family); ICE CAGE pairs with JPCW_2K
(SD family); VOID DOJO keeps its procedural void as the pure form (no WWE base
exists for a stageless/crowdless void). Environments (BACKSTAGE, PARKING, CITY,
JAIL, GYM): procedural retained, no 2K base in hand — see .cak queue.

## Honest gaps (stated plainly, like PR #188 did)

- **SANDLOT_2K + NETFED_2K are procedural v1**: their 2K26 profiles have no
  show/template mapping to a 2K19 set (GM CONSTRUCT has no show; JCW LUNACY is
  MAIN EVENT → procedural per the K26 rule). They carry real profile fields +
  Bannon branding and pick up real .cak geometry when it lands (queue below).
- **Baked texture colours**: the 2K19 GLB textures carry their baked WWE
  colour schemes (e.g. RAW red, SD blue) — the reskin replaces branding and
  screens, not the baked shell colours. Full recolouring waits on .cak geometry.
- **Crowd**: captures show the build's procedural crowd; the real 2K crowd is
  the real-crowd-arena lane's Job 1, not this PR.
- **Iron Citadel — no arena yet**: Iron's book location is the NWC Warehouse /
  Iron Directorate HQ, but the contact sheet has no Citadel arena
  (`ARENA_CATALOG.md`: "the Citadel, The Gallery and The Noise have no arena
  yet"). The only `warehouse` venue type in the sheet is NETFED (the wrong
  promotion's indie warehouse). Iron's show (PR #214) points at `IRONDOJO_2K`
  (Samurai Temple dojo) as the closest available. A dedicated Iron Citadel
  arena is a 27th-arena follow-up needing its own reference + build — flagged
  here, not silently left on the dojo.
- **Walls / floors / apron / Pit logos**: wall textures (PR #208, 6 flagships)
  have no mesh in the web engine; floors exist for 6 flagships only and floor
  wiring is deferred (no reliable mesh identifier in `arfloor00062`); the
  engine's apron already prints the preset label, so no apron override in this
  brick (#208's wireup covers designed aprons when merged); `THE_PIT_2K` has
  no show images yet (canvas branding only).
- **Known base-brick artifacts (PR #188's, not this PR's)**: the big
  trapezoid stage screen stays BLACK on RAW/SD/NXT sets (it is not one of
  the `yModelMovie` screens the reskin wires — the base brick's `screen:null`
  gap, crowd lane's known gap #1), and the crumpled-white stage shapes flank
  the stage on those sets (also visible in the crowd lane's own
  `2k_smackdown_2k_wide.png`). Both are pre-existing base-brick rendering,
  stated plainly like PR #188 did.

## Per-arena verdicts (own-eyes look-check vs the contact sheet)

50/50 shots captured + look-checked by eye. WM wides were FAIL on v2 (dark
WRESTLEMANIA letters) and are PASS on v3.1 (all 8 re-shot after the fix —
letters gone, clean header roof + sunburst disc in each preset's accent).

| Arena | 2K26 base → 2K19 set | Reskin | Shots | Verdict |
|---|---|---|---|---|
| BUC_2K | RAW 2026 MSG (188) → RAW | done (screen 8) | wide + ring | PASS — gold accents, BUC tron/apron |
| BANNON_2K | RAW 2026 NG (186) → RAW | done (screen 8) | wide + ring | PASS |
| JPCW_2K | SMACKDOWN 2026 MSG (189) → SD | done (screen 8) | wide + ring | PASS |
| AWE_2K | WM42 SAT NIGHT (991) → WM | done v3.1 (1/4/17/3/2) | wide + ring | PASS v3.1 — letters gone, brown accent |
| NWC_2K | WCW HALLOWEEN HAVOC 98 (819) → WM | done v3.1 | wide + ring | PASS v3.1 — dark green accent |
| LUCHA_2K | WRESTLEMANIA 3 (803) → WM | done v3.1 | wide + ring | PASS v3.1 — orange-red accent |
| OCTAGON_2K | ELIMINATION CHAMBER 2026 (183) → WM | done v3.1 | wide + ring | PASS v3.1 — dark blue accent, procedural cage kept |
| STICKUP_2K | WCW HALLOWEEN HAVOC 99 (820) → WM | done v3.1 | wide + ring | PASS v3.1 — dark red accent, red tron |
| HOLLYWOOD_2K | WM42 SUNDAY NIGHT (992) → WM | done v3.1 | wide + ring | PASS v3.1 — gold-olive accent |
| SHINOBI_2K | COLLISION IN KOREA 95 (824) → WM | done v3.1 | wide + ring | PASS v3.1 — green accent |
| THE_PIT_2K | WCW WORLD WAR 3 (818) → WM | done v3.1 (canvas-only) | wide + ring | PASS v3.1 — worst case (bright orange panel), letters gone |
| RISING_2K | RAW 93 (822) → NXT | done (screen 19) | wide + ring | PASS |
| MAPLE_2K | WCW MGM (816) → NXT | done (screen 19) | wide + ring | PASS |
| IRONDOJO_2K | NWA ON TBS (813) → NXT | done (screen 19) | wide + ring | PASS — closest available to Iron Citadel (see gap) |
| LEGACY_2K | WCW SATURDAY NIGHT 94 (814) → NXT | done (screen 19) | wide + ring | PASS |
| PROVING_2K | SMACKDOWN 2026 RTW (182) → NXT | done (screen 19) | wide + ring | PASS |
| SANDLOT_2K | GM CONSTRUCT → procedural v1 | profile-linked | wide + ring | PASS — correct SANDLOT tron; real geometry queued (.cak #1) |
| NETFED_2K | JCW LUNACY → procedural v1 | profile-linked | wide + ring | PASS — correct NETFED tron; real geometry queued (.cak #2) |

Counts are `logo/strip/screen/lettersHidden/lettersDark` from the
reconstructed checkpoint (`docs/arenas/img-2k26-bannon/capture_bannon_arenas.json` —
50 entries, 0 page errors: the final `all` pass structure plus per-shot
counts from the newest `[shot]` line per shot across the run logs, since
concurrent capture runs clobbered the live checkpoint files).

**Themes:** FIRE PIT + BUC_2K PASS; ICE CAGE + JPCW_2K PASS (blue pairing,
crowd ring); VOID DOJO + BUC_2K PASS (pure purple void, BANNON mat —
theme+2K combos work). **Environments:** BACKSTAGE / PARKING / CITY / JAIL /
GYM all PASS — stageless fog rooms matching the contact sheet (each with its
own fog tint). v3.1 hides the attached 2K stage in envs; under v3 the arena
stage loomed behind the parking lot (caught by the look-check, fixed, envs
re-shot). Real 2K26 env geometry is .cak queue #5.
**Checks:** boot default is BUC_2K PASS; kill-switch fallback PASS
(`AWE` procedural, `enabled:false`); WWE-restore PASS (`WRESTLEMANIA_2K`
restored, no Bannon logo leaks onto the WWE set).

**Known artifacts — NOT this lane's defects (base-brick artifacts from the
crowd lane's capture):** the black trapezoid main screen (the crowd lane's
known gap #1 — base brick `screen:null`, the big stage screen is not one of
the `yModelMovie` screens this reskin wires) and the crumpled-white stage
shapes (the crowd lane's own `2k_smackdown_2k_wide.png` shows the identical
shapes). Both appear in this lane's RAW/SD/NXT wides because the base brick
puts them there; neither is branding, and neither blocks this PR.

## .cak upgrade queue (disk-blocked)

1. `gm_construct.cak` (24 MB, in hand) → SANDLOT_2K real geometry.
   Owner: real-crowd-arena lane Job 3; needs VM disk relief for Wine extraction.
2. JCW Lunacy.cak (T-MAX pack 2.15 GB, in hand) → NETFED_2K real geometry.
   After gm_construct.
3. ERAS 2K26 (127 MB) + Arenas Free Pack #1 (120 MB) .caks (in hand; RAR v5 —
   use 7z) → true 2K26 geometry for 13 ERAS-based + 7 Free-Pack-based arenas.
4. WM42_MF.caks (42 MB) + WM20 (55 MB, truncated — needs full re-download) +
   The Colosseum (54/263 MB truncated — needs full re-download) → true 2K26
   WM42 geometry for AWE_2K + HOLLYWOOD_2K.
5. 2K26 backstage/parking/gym/street.caks (stock game) → 2K26 versions of the
   5 environments. BLOCKED on VM disk (/data/2k).
6. 2K26 cage/octagon.cak → real cage for OCTAGON_2K. No source — no public mod
   exists (the hunt stands).

## Verification

- Brick JS extracted + `node --check` passed; harness `node --check` passed.
- Gitleaks v8.18.4 on the payload: no real secrets — 76 `generic-api-key`
  findings, all false positives on internal identifier strings already in the
  committed engine (`K26_*` arena-profile keys, `brickNN.*` feature flags,
  `combat.*` keys).
- HTML blobs SHA-verified vs local `git hash-object`.
- 50/50 shots captured + look-checked against
  `docs/arenas/img/` (contact sheet). Reskin state `done` per preset
  (logo/strip/screen/letters counts in the checkpoint JSON — 50 entries,
  0 page errors, written live by the final `all` capture pass).
- src/dist contract: commit 1 reconciles the desynced base pair (resolved dist
  byte-identical to the committed dist, +0/−0; `build_web.cjs --check` green);
  commit 2 appends the brick byte-identically to both mirrors (same pattern as
  PR #188's three bricks). Landed tree diffed against fresh local
  `git hash-object` SHAs before reporting done.

## Proof

Evidence: `docs/arenas/img-2k26-bannon/` — 50 JPEGs + the checkpoint JSON
(50 entries, 0 page errors). Key shots: `bannon_the_pit_2k_wide.jpg` (worst-case WM
letters fix, bright orange panel — letters gone), `bannon_awe_2k_wide.jpg`
(WM42 flagship), `bannon_buc_2k_wide.jpg` (boot default), `boot_default_wide.jpg`
(boot proof), `check_killswitch_fallback.jpg` + `check_restore_wm2k_wide.jpg`
(kill switch + WWE restore), `theme_ice_cage_jpcw_2k_wide.jpg` (ICE CAGE),
`theme_void_dojo_buc_2k_ring.jpg` (VOID DOJO), `env_backstage.jpg` (env
regression).
