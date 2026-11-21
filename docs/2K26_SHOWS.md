# WWE 2K26 Create-A-Show + Arena/Show Creation Suite in Bannon

**Branch:** `muse/2k26-arena-show` (PR vs `muse/web-upgrade`, no merges — Mars reviews first).
**What this is:** the full creation suite, wired in — the 2K26 Create-A-Arena editor
(K2 reskin, right-sheet so the arena previews live), the 2K19 arena geometry
composed underneath the 2K26 profiles, and the new Create-A-Show editor built on
2K26's real show structure.

## The three bricks (append order matters)

Appended byte-identically to both `BANNON_v150.html` and `BANNON_v150.src.html`,
in this order — each later brick wraps/uses the earlier ones:

1. **`BANNON_ARENA_2K`** (WWE 2K19 geometry, 2K arena lane — byte-identical to its
   staged brick): 4 presets (`RAW_2K`, `SMACKDOWN_2K`, `WRESTLEMANIA_2K`, `NXT_2K`)
   loading the real 2K19 GLB arena sets + textures. Its `PRESETS` table is exposed
   publicly (`BANNON_ARENA_2K.PRESETS`, by reference) — that is the composition hook.
2. **`BANNON_CREATE_ARENA_2K26`** (2K26 arenas lane — logic byte-identical to its
   staged brick; **panel + FAB reskinned only** to the K2 look by the arena-show
   lane, see below): 37 real 2K26 `.arenaprofile` arenas, the Create-A-Arena editor,
   `.arenaprofile` import/export, six-sided rings.
3. **`BANNON_CREATE_SHOW_2K26`** (new, this lane): the K26→2K19 geometry mapping +
   the Create-A-Show editor.

Kill switches: `BANNON_ARENA_2K.setEnabled(false)` (`localStorage bannon_2k_arena`),
`BANNON_CREATE_ARENA_2K26.setEnabled(false)` (`bannon_2k26_arenas`),
`BANNON_CREATE_SHOW_2K26.setEnabled(false)` (`bannon_2k26_shows` — hides the
CREATE-A-SHOW button + panel).

## Composition: 2K26 arenas on 2K19 geometry

The 2K26 `.cak` arena geometry is disk-blocked (Oracle VM at 2.2 GB free), so v1
renders 2K26 arenas through Bannon's procedural arena — except where a matching
2K19 set exists. This lane maps **35 of the 37** K26 profiles onto the 2K19 GLB
sets, by the profile's real fields:

| Profile field | 2K19 set | GLBs |
|---|---|---|
| template `NXT` | NXT | `arentrance00018` + `arfloor00062` |
| show `RAW` | RAW | `arstadium00029` + `arfloor00062` |
| show `SMACKDOWN` | SMACKDOWN | `arstadium00022` + `arfloor00062` |
| show `WRESTLEMANIA` or `PPV` | WRESTLEMANIA | `arstadium00011` + `arentrance00105` + `arceilinglight00007` |
| show `MAIN EVENT` / none (JCW Lunacy, GM Construct) | — | procedural (fits them) |
| six-sided presets | — | never mapped (hex ring + bowl untested) |

The mapping is registered in the 2K19 brick's own `PRESETS` table, so a mapped
K26 arena goes through the 2K19 brick's exact code path: GLB load, real 2K19
textures via `texmap.json`, procedural stage/floor hidden only once the set
attaches, fog thinned, camera far extended. No duplicate GLB loading, no fork of
the 2K19 brick. The accent colour for screens/fallbacks comes from the K26
profile (show/era), not the 2K19 set. `BANNON_CREATE_SHOW_2K26.mapping` holds
the table; `status()` reports the count (35).

When the `.cak` geometry lands, the same K26 preset keys pick it up — the mapping
table is then the fallback, not the source of truth.

## The K2 reskin (arena editor)

The 2K26 arenas lane shipped its editor in Bannon's orange house style and
flagged that a v2 skin on 2K26's real Create-A-Arena UI was likely expected
(Mars rejected a custom-styled moveset creator for not being 2K's real layout).
This lane reskinned the editor to the K2 look — the same tokens as the landed
2K26 UI (`src/components/wwe2k/k2Theme.ts`, PR #170): dark navy-black gradient,
white type, 2K red `#e31837` for the accept row, K2 prompt colours
(green confirm / yellow save / blue extra / red back), the
`BANNON CREATIONS / ARENA` breadcrumb + big title, and a prompt bar
(`A` apply / `Y` save / `B` back). The editor is now a **right sheet** (700 px)
instead of a centred modal, so the arena stays visible on the left as a live
preview while you edit.

The reskin is style/markup only — verified by diff against the staged original
(every changed line is a `cssText` / `innerHTML` / label string, plus the
prompt-bar block). Logic, field map, and `.arenaprofile` round-trip are untouched;
the arenas lane's `tools/wwe2k26/test_brick_logic.cjs` still passes. Reskin
script: `tools/reskin_arena_brick.py` (in the arena-show workdir; not shipped —
the reskinned brick is the shipped artifact).

## Create-A-Show: the real 2K26 structure

No 2K26 show data file was in hand locally. What was checked:

- `bannon-2k26-models/mcd-pull/` — the `CreateShow/` + `GMMode/` + `Arena/`
  directories under `bakedfile02` are **empty**: catalogued paths only, nothing
  extracted (VM disk). The only real files are `.mcd` model samples + Aurora tooling.
- `bannon-2k26-movesets/out/` — moveset data only, no show data.
- `bannon-2k26-ui/research/` — UI paths catalogued: `UI/Screens/CreateShow/
  CreateShow_Screens.jsfb` and `UI/Projects/CreateAShow/create_show_select_theme.jsfb`
  exist in 2K26, but are **catalogued, not extracted** — only `CAS_Screens.jsfb`
  was ever pulled. No show data file (no `.showprofile`, no show definitions)
  exists in any extracted 2K26 data on disk.
- The JCW Lunacy mod pack's "ShowAssets" are an arena profile + propmaps + a
  `.cak` + an intro `.wem` — no show file.
- Web check (2026-11-20): **no `.showprofile` file format exists** in the game
  or the mod community — 2K keeps custom shows in save data, not portable
  profile files like `.arenaprofile`.

So the show creator is built on the **real 2K26 show structure from public
documentation** (TheGamer's *Complete Guide to Universe Mode in WWE 2K26*,
SEARCH-VERIFIED 2026-11-20) + the `.arenaprofile` format as the model for the
export file. 2K26's add/edit-show menu has exactly these sections, and the
editor mirrors them one-for-one:

| 2K26 section | What it holds in 2K26 | What Bannon's editor does |
|---|---|---|
| Show Details | Show name, arena, theme song, graphics, etc. | Name, brand (RAW / SmackDown / NXT / WCW Nitro / ECW / Custom — 2K26's weekly-show list; Bannon's own 16 promotion brands are added on top — see `docs/BANNON_SHOWS.md`), day of week, arena (all 37 K26 + 4 2K19 + Bannon presets), theme song (JUKEBOX tracks), slogan, colours, graphics theme |
| General Manager | The person who represents the show in the draft | GM pick from the roster |
| Participants | The superstars who compete on the show | Multi-select from `window.ROSTER_ALL()` |
| Number of Matches | Matches per show | 1–8, drives card generation |
| Match Table | Match types auto-generated + how often | Per-type weight 0–5; GENERATE CARD builds from it |
| Edit Championships and MITB | Championships the roster competes for, incl. MITB briefcases | Title + champion rows (Bannon built-ins + Universe titles + Championship Creator customs), MITB holder, APPLY TO UNIVERSE writes champions into `BANNON_UNIVERSE` |
| Edit Divisions | Each championship has its own division; which superstar fits where | Per-title participant chips |
| Edit Power Rankings | How everyone is ranked on the show; those near the top get a boost to their attributes | Ranked list with ↑/↓ reorder; top 3 get a sim boost (rank-weighted sims) + show up more on generated cards |
| Day | Day of the week the show takes place | In Show Details |

Plus a Saved section (save/load/delete/export/import) and the show card itself:
each match has a type, two wrestlers, an optional title on the line, and a main
event flag. **RUN SHOW** applies the show's arena and plays match 1 live through
the real fight engine (`BANNON_UNIVERSE.playMatch` → `MATCH_SETUP` +
`startFight`); **PLAY MATCH** runs any single match; **SIM SHOW** resolves the
card through the Universe sim (`simMatch`/`applyResult` — records, momentum and
title changes land in the Universe). Multi-way matches simulate for now — live
tag/multi-way play is follow-up work (the engine's `playMatch` takes two names).

Saved shows live in `localStorage` (`bannon_create_show_2k26_v1`); each save also
upserts a compat entry in `bannon_show_v1` so the React ShowCreator (PR #170)
lists it once that PR lands.

## `.showprofile` — Bannon-defined, modelled on `.arenaprofile`

Single-line CSV, `;` terminator, CRLF on export. 19 fields:

| # | Field | Notes |
|---|---|---|
| 0 | Magic: `ShowProfileStart` | |
| 1 | Version: `1` | |
| 2 | Show name | |
| 3 | Brand | RAW / SMACKDOWN / NXT / WCW NITRO / ECW / CUSTOM |
| 4 | Day | MONDAY–SUNDAY |
| 5 | Arena key | e.g. `K26_RAW_2026_MSG`, `RAW_2K`, `BUC` |
| 6 | Theme song id | JUKEBOX track id |
| 7 | Slogan | |
| 8–9 | Primary / secondary colour | `#rrggbb` |
| 10 | Graphics theme | DEFAULT / RAW / SMACKDOWN / NXT / WRESTLEMANIA / MAIN EVENT / CUSTOM |
| 11 | GM | roster name or empty |
| 12 | Participants | `\|`-joined roster names |
| 13 | Card | `\|`-joined `type~a~b~title~main` (main = 1/0) |
| 14 | Titles | `\|`-joined `title=champion` |
| 15 | MITB holder | roster name or empty |
| 16 | Divisions | `\|`-joined `title:member+member` |
| 17 | Match table | `\|`-joined `type=weight` |
| 18 | Power rankings | `\|`-joined roster names, rank order (v1.1 — added 2026-11-20 when the resume lane found 2K26's Edit Power Rankings section missing from v1; pre-v1.1 18-field files still parse, rankings default to participant order) |

Free text is escaped on write (`, ; | ~ = : +` → space). Python mirror:
`tools/wwe2k26/showprofile_parser.py`. JS: `parseShowProfile` / `writeShowProfile`
on `window.BANNON_CREATE_SHOW_2K26`. Round-trip is covered by
`tools/wwe2k26/test_show_logic.cjs` (48 checks, all passing).

## What is still missing (honest gaps)

- **No real 2K26 show data file** — the structure is from public docs, not from
  extracted game files. If the `CreateShow_Screens.jsfb` / `create_show_select_theme.jsfb`
  files are ever extracted (needs VM disk relief + the bakedfile02 archive), the
  editor should be checked against the real screen layout.
- **`.cak` geometry still disk-blocked** — 2K26 arenas render through 2K19 sets
  (35) or procedural (2); same presets pick up `.cak` geometry when it lands.
- **Live tag/multi-way matches** — card types exist and simulate; only singles
  play live (engine `playMatch` is 1v1).
- **Show graphics** (match-up screen, transition, replay, overlay designs from
  2K26's Show Details) are a theme select in v1, not per-screen pickers.
- **2K26 arena editor screens beyond the profile fields** (Arena Lighting,
  announcer tables, barricade images, ring-mat parts — from 2K25 patch notes)
  are not separate editor screens in v1; the profile fields cover template /
  venue / show / announcer / logo / era / ring shape.

## Captures

`tools/harness/capture_arena_show.cjs` (self-contained; Playwright + bundled
Chromium). Shots land in `docs/arenas/img-2k26/`:
`editor_create_a_arena_k2.png`, `editor_create_a_show_details.png`,
`editor_create_a_show_card.png`, `editor_create_a_show_titles.png`,
`editor_create_a_show_participants.png`, `editor_create_a_show_rankings.png`,
`k26_*_2k19_wide/ring.png`,
`k26_jcw_procedural_wide.png`, `hex_faceclub_top/ring.png`,
`runshow_raw2026msg_match.png`, plus `capture_arena_show.json` (per-shot status).

NOTE (resume lane, 2026-11-20): the boot wait must check for the bricks, not
just `gameState === 'menu'` — the engine sets `'menu'` from code at byte ~372K
but the 4.4 MB page takes ~9 min to finish parsing on this VM
(DOMContentLoaded measured 554 s) and the bricks sit at the end of the file.
An early probe that waited only for `'menu'` wrongly reported the bricks dead.
