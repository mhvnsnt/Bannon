# Measured geometry — real 2K25/2K26 Create-A-Moveset screens

**What this is:** the panel positions and sizes the v7 layout is built
from, measured from the real reference screenshots in `refs/` with
bounding-box measurement (visual grounding, normalized 0–1000 = % of
screen). Every number below is a MEASUREMENT, not a source value —
see "Source status" for why no real 2K26 layout numbers exist in hand.

## Source status (2026-11-20, verified — not assumed)

- `CAS_Screens.jsfb` (159,872 B, the only extracted 2K26 UI file in
  hand, `sources/` + `~/workspace/bannon-2k26-ui/research/`): parsed
  for strings — **ZERO "moveset" content**. It is the Create-A-Superstar
  screen file (`create_button_list`, `create_body_height_weight`,
  `create_paybacks`, `2K23_CASFaceTextureSelect`, ...). It contains NO
  create_moveset layouts and no usable positions for this editor.
- The 13 real create_moveset layout files
  (`UI/Projects/2K21_CREATE/create_moveset/*.jsfb` — `moveset_mainmenu`,
  `moveset_swap_moves_select`, `moveset_swap_moves_replace`,
  `moveset_preview_moves`, `moveset_superstar_nameplate_placement`,
  `moveset_combo_select`, `moveset_copy_from_superstar`,
  `moveset_ai_select`, `moveset_help`, `moveset_practice_match_options`,
  `moveset_mainmenu_combo`, `CAM_attributes`, `CAM_ai_attributes`) are
  **catalogued paths only** (`ui_paths_all.txt`, 8,073 paths) — NOT
  extracted anywhere. Workspace-wide search: MISSING (all 13) —
  confirmed 2026-11-20 ~19:30 by a full workspace inventory of every
  `*.jsfb` file (200+ found, zero of the 13). Related moveset DATA
  files DO exist (`CAMMoveData.jsfb`, `CharMoveSetDataTable.jsfb`,
  `MoveSetComboLinkersTable.jsfb`, `MoveSetPatch.jsfb`,
  `MovesStylelistTemplateDataTable.jsfb`, `InvalidMovesetMoves.jsfb`,
  `CAMoveSet_Blocker.jsfb`) — but those hold move data, not screen
  layouts, so they give no positions. VM search (`/data`,
  `/home/ubuntu`): no `*moveset*.jsfb` anywhere.
  They live inside `bakedfile01.cak`, which is **12.7% present**
  (521 MB on disk of 4.1 GB apparent — sparse, gutted); the
  create_moveset payload spans are holes. The UI lane's catalog states
  it outright: "CATALOGUED, not extracted (VM disk 2.2G free). Only
  bakedfile02/UI/Screens/CAS/CAS_Screens.jsfb is extracted."
- Re-completion path (what it needs — no step started in this lane):
  1. VM disk relief first (1.5 GB free as of 2026-11-20 ~18:00, 100%
     full — the PPP runner refilled it again; TeraBox move of /data/2k
     is the durable fix, QR login still waiting on Mars).
  2. Then ONE of: (a) re-download the missing ~87% of bakedfile01.cak
     (~3.6 GB) from the GameDrive source + extract the 13 files with
     the cak-reader; or (b) unpack the FitGirl repack (108 GB bins,
     99.7% downloaded, 327 MB left, **0 seeds / 0 peers** — stalled;
     unpack needs ~115 GB free disk).
  3. Then parse the 13 .jsfb files (FlatBuffers, no schema — the
     `jsfb_walk.py` walker in `sources/` is the starting point) and
     replace the measured numbers below with real source values.
- Ring/arena source status: NO complete real 2K ring geometry exists
  in hand — `bannon_ring.glb` is a Blender-built procedural ring
  (Khronos glTF Blender I/O v4.0.44, hand-named nodes). Real arena
  geometry in hand: 2K19 stadium + floor GLBs (see below) — WIRED in
  v7. Real 2K26 arena geometry: none (2K26 arenas are .cak,
  disk-blocked). Real 2K crowd people: none in hand (the real-crowd
  lane is hunting them).

## Measured 2K geometry (16:9 landscape, % of screen)

Measured with bounding boxes on the reference screenshots. All five
screens share the same skeleton: menu panel(s) left at ~26% width,
nameplate top-right, footer at the bottom, preview everywhere else.

### MOVES — `2k25-category-list-alex-shelley.jpg` (Custom Move-Set / Normal Edit)
| Element | x | y | w | h |
|---|---|---|---|---|
| Main menu panel (MOVES list) | 4.9–31.2% | 13.1–82.5% | 26.3% | 69.4% |
| Sub-panel (FRONT/REAR/CARRY/...) | 31.5–56.6% | 17.5–43.0% | 25.1% | 25.5% |
| Ring | 31.3–81.9% | 45.8–80.0% | 50.6% | 34.2% |
| Nameplate (ALEX SHELLEY) | 79.5–95.4% | 8.4–13.2% | 15.9% | 4.8% |
| Footer prompts | 4.7–34.9% | 92.4–95.4% | 30.2% | 3.0% |

### SLOTS — `2k25-front-rear-slots-veronica.jpg` (Standing / Front)
| Element | x | y | w | h |
|---|---|---|---|---|
| Slot list panel (2nd column) | 31.7–58.0% | 17.5–84.2% | 26.3% | 66.7% |
| Ring | 25.0–82.0% | 46.3–79.7% | 57.0% | 33.4% |
| Nameplate | 79.4–95.4% | 4.8–13.4% | 16.0% | 8.6% |
| Footer prompts | 4.0–35.0% | 92.0–95.3% | 31.0% | 3.3% |

(Left subcategory column per REFERENCE.md §5: ~22% wide.)

### FINISHERS — `2k25-finishers-adam-cole.jpg`
| Element | x | y | w | h |
|---|---|---|---|---|
| Finishers panel | 2.5–28.3% | 17.9–76.1% | 25.8% | 58.2% |
| Nameplate | 81.8–97.4% | 6.1–12.3% | 15.6% | 6.2% |
| Footer prompts | 2.4–66.0% | 92.8–97.5% | 63.6% | 4.7% |

### MOVE BROWSER — `2k26-finisher-browser-leaping-stomp.webp` (2K26)
| Element | x | y | w | h |
|---|---|---|---|---|
| Browser list panel | 4.8–31.2% | 12.2–90.5% | 26.4% | 78.3% |
| Wrestler performing move | 46.4–76.1% | 7.5–74.6% | 29.7% | 67.1% |
| Nameplate | 79.9–97.2% | 12.0–17.4% | 17.3% | 5.4% |
| Footer prompts | 4.5–63.4% | 92.5–95.4% | 58.9% | 2.9% |

### ROSTER (Select Superstar) — `2k25-roster-select-john-cena-03.png`
| Element | x | y | w | h |
|---|---|---|---|---|
| Name list | 2.4–30.8% | 17.1–88.8% | 28.4% | 71.7% |
| Detail panel + model zone | 30.7–99.8% | 9.4–88.8% | 69.1% | 79.4% |
| Full-body 3D model | 64.2–99.6% | 3.8–100% | 35.4% | 96.2% |

Image-to-text ratio on the roster screen: the model alone is ~36% of
screen width × ~96% of height; the name list is ~28% wide. The screen
is ~70% image/preview, ~28% menu — the opposite of our old all-words
roster.

## Portrait adaptation (phone 390×844)

2K is landscape-only; there is no portrait reference. The adaptation
preserves what matters: (1) the preview fills the screen behind
everything, (2) each panel keeps roughly its fraction of screen AREA
(2K's main panel ≈ 26% × 69% ≈ 18% of screen area), (3) panels stay
small floating windows, never full-width stacked blocks, (4) text is
the smallest readable size (~12–13px rows). A 26%-of-width panel on a
390px phone would be 101px wide — unreadable — so widths grow in %
terms while AREA and hierarchy are preserved:

| v7 panel | Position (portrait %) | 2K source panel |
|---|---|---|
| `.fp-moves` | left 2%, top 8.5%, w 54%, max-h 65% | MOVES list 26% × 69% |
| `.fp-sub` | left 58%, top 8.5%, w 40%, max-h 40% | Sub-panel 25% × 26% |
| `.fp-slots-sub` | left 2%, top 8.5%, w 28%, max-h 60% | Subcat column ~22% |
| `.fp-slots` | left 32%, top 8.5%, w 40%, max-height 78% | Slot panel 26% × 67% |
| `.fp-slots-wide` | left 2%, top 8.5%, w 54%, max-h 78% | Slot panel (no subcats) |
| `.fp-fin` | left 2%, top 8.5%, w 56%, max-h 66% | Finishers 26% × 58% |
| `.fp-roster` | left 2%, top 8.5%, w 50%, max-h 62% | Name list 28% × 72% |
| `.fp-detail` | left/right 2%, bottom 7.5%, max-h 19% | Detail panel (bottom on portrait so the render keeps the right side) |
| Browser list | left 2%, top 22%, w 56%, bottom 27% | Browser list 26% × 78% |
| Browser compare cards | left/right 2%, bottom 9.5% | ADD/REPLACE cards bottom-centre |

## What is real 2K in v7 vs still placeholder

- REAL: 2K19 arena geometry — `arstadium00029.glb` (216 meshes,
  162,604 tris) + `arfloor00062.glb` (75 meshes, 78,380 tris) + 42
  real textures via `texmap2k.json` (from the arena lane's
  `BANNON_ARENA_2K` brick, same files). 2K19, not 2K26.
- REAL: 2K26 moveset DATA (55,410 slots filled, 68,113 moves, 34,929
  clip-linked) and the 2K26 category/subcategory structure.
- REAL: the 12 full-body roster renders (VPW2 hidden-25 set).
- PLACEHOLDER (named, not hidden): the ring itself
  (`bannon_ring.glb`, Blender-built procedural — no real 2K ring
  geometry exists in hand); the procedural arena (only shows if the
  2K19 GLBs fail to load); the Bannon model as the default preview
  model (the one model in hand — per-wrestler models land separately);
  move previews (no retarget pipeline yet — the browser shows Bannon
  standing, not the move being performed); renders for 197/209
  wrestlers; headshot portraits for the nameplate.
