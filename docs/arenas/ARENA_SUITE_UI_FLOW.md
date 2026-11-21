# Arena / ring creation suite — UI flow spec

How the arena creator's remaining 2K sections flow, in the K2 pattern.
Written 2026-11-19 by Lane G (arena suite). This spec covers the
sections the web creator does not have yet (see `ARENA_SUITE_WIRING.md`
§2); it does not re-spec the tabs that already exist (templates,
visuals, ring, tables, barricades, stage, lighting, venue, logos,
reskin, effects).

## 0. The frame (unchanged — K2 kit)

Every creator screen uses `K2Shell`: dark navy-black background,
`BANNON Creations / ARENA` breadcrumb top-left, the arena name card
top-right, the working list on the left (~440px), the live preview on
the right, the counters box bottom-right above the prompt bar, and the
coloured prompts along the very bottom (green = confirm, red = back,
blue = extra action, yellow = save, white = neutral).

The arena creator's left list is the section list (`K2CategoryList`):
Venue, Crowd, Movie, Arena Lighting, Arena Props, Stage, Ring, Ring
Side, Signage, Templates, Reskin, Saved. Each row shows the section
name + a one-line summary of the current pick (e.g. Ring:
"20ft · taped rope · red"). Sections with a search box use
`K2SearchSort` (2K's lists have no sorting and players hate that —
every Bannon list gets search + sort + filter, per `CREATORS_2K.md`).

**Counters box** (bottom-right): Parts (placed / 128), Images
(used / 2,000 — the 2K26 image pool), Layers (n/a for arenas — the
box shows Parts / Images only).

**Prompts** (bottom bar): `A Select` (green) · `B Back` (red) ·
`X Preview` (blue — toggles the preview camera: wide / ring / top) ·
`Y Save Arena` (yellow) · `RS Rotate` (white — orbit the preview).

**Preview:** the live 3D arena (the web build's `buildArena` /
`buildArenaStage` render). Camera presets match the catalog shots in
`docs/arenas/img/`: **wide** (hard-cam side looking up the ramp at
the stage and tron) and **ring** (three-quarter ringside view).
Switching sections moves the camera to the part being edited (2K does
this — picking ropes zooms to the ropes).

**Manual camera:** 2K25 1.07 fixed the manual camera not engaging in
CAA during part/image customisation. Bannon's preview keeps orbit +
zoom live in every section — never lock the camera while a part is
selected.

## 1. Section flows

### 1.1 Venue

1. Pick a shell from the 12 size classes (Club → Stadium + Cage,
   Cathedral, Neon, Outdoor, Void). Each row shows capacity + floor
   size + a thumbnail (the venue-shell JSONs + catalog screenshots).
2. Shell settings: indoor/outdoor, floor colour, background colour,
   ceiling height (read-only per shell, with the real number shown).
3. Venue features (existing toggles): crowd signs, LED wristbands,
   tron video loop, ramp lights, smoke machines, confetti cannons.
   Toggleable from every screen (2K25 1.07 behaviour) — the toggles
   also appear as a row of quick chips at the top of every section.
4. Entering the Ring section auto-hides venue features that block the
   mat; leaving restores them (2K25 1.07 behaviour).

### 1.2 Crowd (new tab)

1. Density slider (0–100%), seating tiers (1–5), first-row distance
   (≥ 4ft from the barricade — the validator warns below it).
2. Shirt palette: the 12-colour palette, editable per slot
   (tap a swatch → colour picker).
3. Sign frequency + phone-light frequency sliders.
4. Chair back / chair seat image pickers (from the Image Creator's
   groups; canvas 1024x256 — shown in the picker hint).
5. Crowd weapons: checklist (chair, sign, ...). Standing-room toggle
   (club/backyard).
6. Preview: the crowd fills in behind the barricade as density moves.

### 1.3 Movie (per-surface video)

1. A list of screens: Titantron, Mini-trons, Stage walls, Stage
   header, Ramp, Apron, Ring posts, Barricades, Ribbon boards.
2. Each screen: LED mode picker — Off / Show Movie / Always Custom /
   Entrance Custom / Superstar (the 2K LED display options).
3. Show Movie → movie picker (built-in movies + Video Creator plans).
   Always Custom / Entrance Custom → image-group picker (Image
   Creator groups). The canvas size for the surface is shown in the
   picker (1024x512 tron, 1024x256 apron/header/table, 1024x128
   ribbon).
4. Preview: the screen shows the picked movie/image still.

### 1.4 Arena Lighting

1. Three groups (Ceiling / Ring / Stage) + Rim: colour, intensity,
   count, height, cone, moving toggle, shadows toggle. The ring key
   is the only light with shadows on by default (mobile budget).
2. Visual Condition: Hue shift, Fog, Contrast, Saturation sliders +
   ambient colour/intensity + fog colour.
3. Match / construction toggle: construction = flat work light for
   building; match = the show look. The toggle sits in the section
   header, always visible.
4. Mobile budget readout: "4 dynamic lights" — the count of movable
   lights, with a warning when the rig exceeds the budget.

### 1.5 Arena Props

1. Prop catalog: KayKit arena props + MDickie props + (later) 2K
   props. Search + filter by kind (barrier, banner, furniture,
   light, hazard).
2. Place: tap a prop → it drops at the arena centre → drag to move
   (position), rotate (yaw), scale. The counters box shows
   `placed / 128`.
3. Placement rules (enforced, with a plain-language message when
   blocked): not on the ramp, not in the ring, not in most of
   ringside. Physics toggle per prop (breakable / pickable hazard).
4. List view: every placed prop as a row (name, position, scale) —
   tap to select in the preview, swipe/trash to remove.

### 1.6 Stage

1. Template picker (preset stages — one click fills header, walls,
   panels, tron, mini-trons).
2. Construction list: header, walls (left/right), panels, entrance
   portal, deck. Each part: enable toggle, colour, image picker,
   LED mode, emissive slider.
3. Move Part: select any placed part → move it (2K24 lets the giant
   screen go anywhere, including above the ring and the seats —
   Bannon allows the same, with the validator warning if a part
   blocks the hard cam).
4. Titantron + mini-trons live here as sub-rows (screen size, bottom
   height, frame, label, tagline) — the same fields as the UE spec.

### 1.7 Ring

1. Size row: 20ft / 18ft / 16ft / Octagon (30ft cage) / None. The
   mat height follows the size; the preview re-scales the ring.
2. Shape row: FourSided / SixSided / Octagon / None.
3. Ropes: type picker (Taped Rope / Steel Cable / Barbed Wire /
   Fence / None — Bannon-only, 2K has no rope type), diameter
   slider (2.5–3.8 cm), then the colour grid: 4 sides × 3 tiers.
   Tap a cell → colour picker. "All sides" / "All tiers" quick-fill
   buttons. (This replaces the single rope-colour row; old saves
   load their `ropeColor` into every cell.)
4. Posts: diameter + height above mat, colour, LED on/off + LED
   colour per post (4 posts, corner order NE/SE/NW/SW — the 2K25
   1.07 per-post behaviour).
5. Turnbuckle pads: colour per tier (bottom/middle/top) + the
   single-corner-pad toggle.
6. Mat: texture picker (canvas_dark / classic_blue / industrial_grid
   / kings_road), mat colour, centre logo image picker.
7. Aprons: per side (Stage / Hardcam / Announce / Crowd) — colour,
   image picker (1024x256), LED apron toggle + LED mode.
8. Steel steps: enable + colour. Fence height (octagon only).

### 1.8 Ring Side

1. Barricade: style picker (Broadcast / Guardrail / LED / Cage /
   Rope / None — LED is 2K26 content, shown but disabled until the
   2K26 parts land), colour, distance from ring (≥ 6ft — validator
   warns below), height (≥ 42in), corner radius, segment length,
   breakable-corners toggle, LED colour/mode (LED style only),
   corner image pickers (4 corners, movable left/right).
2. Floor mat: colour / image / pattern.
3. Layout: Announce + Timekeeper / Square (no timekeeper) / Square
   (with timekeeper) / None.
4. Announce tables: count (1–2), cover colour + cover image
   (1024x256), base colour — cover and base set separately (2K25
   1.07 behaviour). The commentary team appears in the preview when
   tables are present.
5. Fence: enable + colour (crowd-side fence behind the barricade).

### 1.9 Signage

1. Ribbon boards: on/off, height, ribbon image (1024x128) + LED mode.
2. Banners: list of hanging banners (image + position).
3. Apron skirt text: the promotion name printed on the skirt.

### 1.10 Templates

The 6 built-in templates + the 26 UE arenas (name, screenshot,
one-line description). Picking one fills every section, then the
creator edits from there. "Start from scratch" = the Fire defaults.

### 1.11 Reskin (existing tab, unchanged flow)

Pick source WWE slot → pick Bannon target → set palette → swap
names → swap logos → swap trim → preview plan → apply. The plan is
stamped on the save so the arena remembers what it was reskinned
from. A slot only becomes pickable once its asset is actually in the
repo (until then it shows "asset not in repo yet").

### 1.12 Saved

The live arena (`customArena`) + export: "Export arena JSON" writes
the `FBannonArenaSpec` JSON (via `arena_spec_bridge.ts`) for the UE
side; "Share" goes through Community Creations (JSON file export /
import, same as the other creators).

## 2. Validation moments (when the creator speaks up)

The creator validates live and shows plain-language warnings (never
blocks — a warning, not an error, except the prop cap):

- Ring size outside 14–20ft; ropes not ascending; barricade closer
  than 6ft or lower than 42in; first row closer than 4ft to the
  barricade; props over 128 (hard cap — the 129th placement is
  refused with "128 props is the limit").
- LED barricade picked before the 2K26 parts land: "LED barricades
  come from WWE 2K26 — not in the repo yet."
- A movie/image picked from a creator whose save is missing: "That
  video was deleted — pick another."

## 3. What this spec deliberately does NOT include

- No full-screen text during matches (Bannon presentation standard:
  move names show at most once, in one small broadcast lower-third,
  for finishers/signatures/results only). The creator is a menu, not
  a match — but the preview never draws move-name banners either.
- No drag-and-drop for movesets (owner law: tap/scroll, tap to
  assign). Props are the exception: they are placed in space, so
  drag-to-move is the interaction (same as 2K's Move Part).
