# Bannon's own 26 arenas on 2K26 pieces

**Brick:** `BANNON_ARENAS_2K26` (appended byte-identically to `BANNON_v150.html`
and `BANNON_v150.src.html`, 4th in append order after `BANNON_ARENA_2K`,
`BANNON_CREATE_ARENA_2K26`, `BANNON_CREATE_SHOW_2K26`). Source:
`tools/wwe2k26/bricks/BANNON_ARENAS_2K26.html`.
**Machine-readable mapping:** `docs/arenas/2k-base-mapping.json`.
**Captures:** `docs/arenas/img-2k26-bannon/` (harness:
`tools/harness/capture_bannon_arenas.cjs`).

## What this is

Every Bannon arena from the contact sheet (`docs/arenas/`, 26 arenas: 3 base
ring themes + 17 promotion presets + 5 environments + canon-only The Pit),
rebuilt from WWE 2K26 arena pieces per Mars's 2026-11-18 directive: fill each
slot with the WWE arena it was based on, then RESKIN it so it is no longer a
WWE arena. The base is a real 2K26 `.arenaprofile` (from PR #188's 37);
v1 renders it through the real 2K19 GLB set that profile maps to (same rule as
`BANNON_CREATE_SHOW_2K26.mapping`); when the `.cak` geometry lands, the same
preset keys pick it up.

The procedural 3JS arenas are NOT deleted — they are the legacy options (last
in the picker cycle, reachable any time, and the kill-switch fallback).
Mars 2026-11-18: save all old procedural stuff as reference.

## The mapping

| Bannon arena | Key | 2K26 profile (slot) | 2K19 set | Reskin |
|---|---|---|---|---|
| BANNON Underground Championship | `BUC_2K` | RAW 2026 MSG (188) | RAW | yes |
| BANNON | `BANNON_2K` | RAW 2026 NG (186) | RAW | yes |
| AWE | `AWE_2K` | WRESTLEMANIA 42 SATURDAY NIGHT (991) | WM | yes |
| JPCW | `JPCW_2K` | SMACKDOWN 2026 MSG (189) | SD | yes |
| NWC | `NWC_2K` | WCW HALLOWEEN HAVOC 98 (819) | WM | yes |
| Lucha Eternal | `LUCHA_2K` | WRESTLEMANIA 3 (803) | WM | yes |
| Rising Sun Circuit | `RISING_2K` | RAW 93 (822) | NXT | yes |
| Maple Chain | `MAPLE_2K` | WCW MGM (816) | NXT | yes |
| Iron Dojo | `IRONDOJO_2K` | NWA ON TBS (813) | NXT | yes |
| Sandlot | `SANDLOT_2K` | GM CONSTRUCT (—) | procedural v1 | profile-linked |
| Octagon League | `OCTAGON_2K` | ELIMINATION CHAMBER 2026 (183) | WM | yes |
| Legacy Territories | `LEGACY_2K` | WCW SATURDAY NIGHT 94 (814) | NXT | yes |
| NetFed | `NETFED_2K` | JCW LUNACY (—) | procedural v1 | profile-linked |
| The Proving Ground | `PROVING_2K` | SMACKDOWN 2026 RTW (182) | NXT | yes |
| Stick-Up Cult | `STICKUP_2K` | WCW HALLOWEEN HAVOC 99 (820) | WM | yes |
| Hollywood | `HOLLYWOOD_2K` | WRESTLEMANIA 42 SUNDAY NIGHT (992) | WM | yes |
| Shinobi 99 | `SHINOBI_2K` | COLLISION IN KOREA 95 (824) | WM | yes |
| The Pit (canon-only, NEW) | `THE_PIT_2K` | WCW WORLD WAR 3 (818) | WM | yes |

Why each profile: see `2k-base-mapping.json` (`why` per arena). In short: the
flagship gets MSG, the apex gets WrestleMania 42, the territories get the ERAS
classics, the small halls get the NXT-template profiles, the indies get JCW
Lunacy, the backyard gets GM Construct.

### Themes (ring/fog colour axis, not presets)

| Theme | 2K pairing | Note |
|---|---|---|
| FIRE PIT | `BUC_2K` (RAW set) | Fire-pit ring colours inside the 2K bowl. |
| ICE CAGE | `JPCW_2K` (SD set) | Blue pairing. |
| VOID DOJO | procedural retained (pure void) | No WWE base exists for a stageless, crowdless void — the pure void stays procedural by design. The VOID + `BUC_2K` pairing is captured to prove theme+2K combos work. |

### Environments (free-roam, no ring)

BACKSTAGE, PARKING, CITY, JAIL, GYM — procedural retained, no 2K base in hand.
Captured once each as a regression check. 2K26 backstage/parking/gym/street
`.cak` geometry is queued (see below). v3.1: the attached 2K stage is hidden
(`visible=false`, not detach — the reskin stays intact) whenever the player
is in an environment, and re-shown on return to the arena — the base brick
never hears about env switches, so without this the arena stage loomed behind
the parking lot (caught by the env look-check vs the contact sheet, whose
envs are fog-obscured and stageless).

## The reskin (what makes it Bannon's, not WWE's)

Verified by eye on the actual textures + a GLB/texmap audit of all four sets
— the baked WWE branding in the 2K19 set is three things, all in the
WrestleMania set:

- `wm31_logo.png` — WrestleMania 31 logo + WWE logo (emissive, entrance
  `0027_sub00_yIllumination`) → the show's real `logo.png` (PR #208) drawn
  onto the 2:1 logo canvas; canvas label + tagline if the image fails.
- `wmlogo_02_i.png` — "WRESTLEMANIA" text (emissive, stadium
  `0036/0037/0038/0039_sub00_yIllumination`, the upper fascia boards) → the
  show's real `apron.png` (PR #208, exact 1024×128 aspect); canvas strip if
  the image fails.
- `ent_letters.png` + header-letter GEOMETRY — the 48 m stage-header
  "WRESTLEMANIA" letters are geometry in THREE coplanar layers (v3 fix,
  2026-11-21 — v2 hid only the first and the letters stayed, caught by the
  own-eyes look-check; probe 8 + `vert_plot.cjs` proved all three): mesh
  `0000_sub00_yPBR` (3D extruded, 1825 verts, `ent_letters.png` map),
  `0322_sub01_yModelMovie` (flat letters + octagon + strut — a screen mesh
  by material, so v2 retargeted it to the titantron and its letters rendered
  as a dark mosaic), and `0022_sub00_yIllumination` (flat letters, emissive
  white via `movie_mask01.png` — the bright-white letters behind the mosaic).
  ALL THREE are HIDDEN on Bannon WM presets (restored on non-Bannon keys);
  the two side panels (`0000_sub01/02`) are dark-swapped with their
  normalMap nulled so no letter relief shows. The `0322`/`0022` hide is
  gated on the preset's set being WM: NXT's `arentrance00018` has a
  same-named `0322_sub01` that is a small plain screen (40 verts), not
  letters. WM reskin counts after v3: logo 1, strip 4, screen 17,
  lettersHidden 3, lettersDark 2.

Checked and CLEAR (generic surfaces, no text): `logo_white.png`,
`raw_slope01.png`, `nxt_ceiling.png`, `wm29_sheet.png`, `logo_02_bla3.png`,
`baddblood3_3.png`, `msg_score0.png`, `28_raw02.png`, `28_raw02_ti.png`,
`led_display.png`, `mlight_nxt.png`.

Plus, for every 2K-backed arena:

- The 38 `yModelMovie` screen meshes (39 minus `0322_sub01`, which is
  letters, not a screen — v3) get the show's real titantron image
  (PR #208 — `.jpg` for the 6 flagships, `.png` for the other 11) instead of
  the base brick's generic "BANNON / 2K ARENA" screen; canvas label + tagline
  fallback if the image fails. `THE_PIT_2K` is canvas-only (no show images
  yet — see gaps).
- The Bannon procedural ring + apron (prints the preset label), barricades
  (including OCTAGON's cage), lights and crowd are kept — the 2K GLBs are the
  arena shell, Bannon's ring is the ring.
- Accent/mood/fog come from the catalog values per arena (the `PRESETS`
  accent is the TRON colour — STICKUP's accent is near-black, its tron is red).
- The reskin RESTORES the originals when a non-Bannon 2K key is selected
  (the base brick re-parents shared GLB scenes, so a Bannon logo must not leak
  onto a WWE set — verified by the `check_restore_wm2k_wide` capture; hidden
  meshes are un-hidden too).

What the reskin does NOT do (honest gap): the baked 2K19 surface textures
keep their colours (e.g. the RAW set's red LED frames stay red under BUC's
gold). Only the branding (two logo textures + the header-letter geometry) and
the screens are re-authored per arena. A full per-arena texture re-author is
follow-up work for the texture lane.

## Show images (PR #208, byte-identical)

57 raster images under `assets/images/shows/<show>/`: 17 titantron + 17
`logo.png` + 17 `apron.png` + 6 `floor.png` (flagships: BUC, BANNON, AWE,
SHINOBI, STICKUP, LUCHA). The brick hardcodes the path pattern + the
titantron extension split (`.jpg` flagships, `.png` the rest) — the registry
file (`bannon_show_images.json`) stays with PR #208. Floors are staged, not
wired in this brick (no reliable floor-mesh identifier in the shared `arfloor00062`
GLB — follow-up). Walls (6) and `logo.svg` files are NOT in this PR (walls
have no mesh in the web engine).

## Gaps (flagged, not silent)

- **Iron Citadel — no arena yet.** Iron's book location is the NWC Warehouse
  / Iron Directorate HQ, but the contact sheet has no Citadel arena
  (`ARENA_CATALOG.md`: "the Citadel, The Gallery and The Noise have no arena
  yet"). The only `warehouse` venue type in the sheet is NETFED (the wrong
  promotion's indie warehouse). Iron's show (PR #214) points at `IRONDOJO_2K`
  (Samurai Temple dojo) as the closest available. A dedicated Iron Citadel
  arena is a 27th-arena follow-up needing its own reference + build.
- **Walls** (PR #208, 6 flagships) have no mesh in the web engine — not
  rendered by this brick. **Floors** for the other 11 shows don't exist yet,
  and floor wiring itself is deferred. **Apron override**: the engine's apron
  already prints the preset label correctly; the designed aprons are covered
  by #208's wireup when merged. **Pit logos**: `THE_PIT_2K` has no show
  images yet.

## Picker + boot (procedural-last)

- The hub arena button (`btnHubArenaEd`) cycles `ARENA_PRESETS` in key order.
  The brick reorders the cycle (same object, delete + re-add): Bannon 2K
  arenas first, then the 2K19 WWE sets, then K26 profiles, then hex rings,
  then legacy procedural last.
- Boot default is `BUC_2K` (Bannon's flagship) whenever 2K arenas are enabled
  — the base brick's `RAW_2K` default is overridden at load.
- Kill switch: `BANNON_ARENAS_2K26.setEnabled(false)` (localStorage
  `bannon_arenas_2k26`) — 2K Bannon presets fall back to their procedural
  originals (`THE_PIT_2K` falls back to `BUC`, it has no procedural original).

## Captures

`tools/harness/capture_bannon_arenas.cjs <outDir> [group]` — 50 shots:
18 presets × ring+wide, 3 theme pairings × ring+wide, 5 environments, boot
proof, kill-switch fallback, WWE-restore check. Every shot is look-checked
against its contact-sheet counterpart (`docs/arenas/img/`). See
`capture_bannon_arenas.json` in the shot directory for per-shot status
(preset, reskin state + counts, fog, far, mesh counts).

## The .cak upgrade queue

2K26 `.cak` arena geometry is disk-blocked (extraction waits on the raw push +
`/data/2k` clearing on the Oracle VM). When each CAK lands, the same preset
keys pick the geometry up — the mapping table becomes the fallback.

| # | CAK | Unlocks | Status |
|---|---|---|---|
| 1 | `gm_construct.cak` (24 MB, in hand) | `SANDLOT_2K` real geometry | Queued — real-crowd-arena lane Job 3 (scoped); needs VM disk relief for the Wine CAK extraction |
| 2 | JCW Lunacy `.cak` (T-MAX pack, 2.15 GB incl. ShowAssets + weapons, in hand) | `NETFED_2K` real geometry | Queued — after gm_construct |
| 3 | ERAS 2K26 (127 MB) + Arenas Free Pack #1 (120 MB) `.caks` (in hand; RAR v5 — use 7z) | True 2K26 geometry for the 13 ERAS-based + 7 Free-Pack-based arenas | Queued |
| 4 | WRESTLEMANIA_42_MF `.caks` (42 MB) + WM20 (55 MB, truncated — needs full re-download) + The Colosseum (54/263 MB truncated — needs full re-download) | True 2K26 WM42 geometry for `AWE_2K` + `HOLLYWOOD_2K`; WM20/Colosseum are future Bannon arena candidates | Queued |
| 5 | 2K26 backstage / parking / gym / street `.caks` (stock game CAKs) | 2K26-based versions of the 5 environments | Blocked on disk (Oracle VM `/data/2k`) |
| 6 | 2K26 cage/octagon `.cak` | A real 2K26 cage for `OCTAGON_2K` (v1 keeps Bannon's procedural cage barricade inside the WM set) | No source — no public mod exists (the hunt stands) |

## Verification

- Brick JS v3.1: extracted (34,135 bytes) + `node --check` — pass. WM counts:
  logo 1, strip 4, screen 17, lettersHidden 3, lettersDark 2. Mirrors
  rebuilt from v3.1 (`landing_dist.html` 4,478,472 B, `landing_src.html`
  4,476,625 B); `build_web.cjs --check` green in `reconcile/verify4/`
  (BUILD UP TO DATE, 1 module, 67,671 lines); rebuilt dist diffed against
  the committed dist — brick append only.
- Harness: `node --check` — pass.
- Reconcile: `BANNON_v150.src.html` reconciled against the committed dist
  (three-way merge from 58ed2fd1, conflicts resolved to DIST after inspection,
  resolved dist byte-identical to the committed dist, +0/−0);
  `build_web.cjs --check` green (BUILD UP TO DATE, 1 module).
- In-Bannon captures: all 50 shots, look-checked by eye against the contact
  sheet (see the PR body for the per-arena verdicts).
- Graceful degradation: with PR #188 unmerged (no 2K bricks), the presets
  register and render procedurally with Bannon branding; the reskin poller
  no-ops; the boot stays on `BUC`. Nothing breaks.
