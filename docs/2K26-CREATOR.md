# 2K26 Creator — Create-A-Show + Create-An-Arena (`BANNON_CREATOR`)

The working creator in the game: pick real 2K26 ring parts, set colours,
place the stage/ramp/trons, lay out the crowd, brand it with a Bannon show —
and play in the arena you built. The format is `bannon.show-arena.v1`
(schema: `data/show-arena/bannon_show_arena_schema.json`; sample:
`data/show-arena/bannon_creator_sample.showarena.json`). The 7 book shows are
built as creator output by the book-shows lane, one JSON per show+arena under
`data/show-arena/<show-id>.showarena.json`.

Brick: `tools/creator/BANNON_CREATOR.html` (appended to both engine files by
`tools/creator/apply_brick.py` — EOF append, loads last so its `buildArena`
wrap is outermost). Harness: `tools/harness/creator_truth.cjs`
(223 checks: vm-sandbox apply test, validate reject/accept matrix, catalog
vs repo GLBs, schema enum cross-check, branding guard, brick-in-both-files,
JPCW venue-ruling checks).

## What it builds on (not duplicated)

- **Ring kit** (`BANNON_RING_2K`, PR #260): the 17 real 2K26 GLBs —
  `setApron` / `setPosts` / `setBarricade` / `setMode`, `getParts()`.
- **Ring assembly** (`BANNON_RING_ASSEMBLY`, PR #312): per-show branding +
  the `_CM` colour slots (Rope/ Turnbuckle/ CornerPost/ Apron/ RingMat) and
  the resolution order (explicit show → explicit promotion → arena preset →
  its show via `arenaKey` → preset's promotion colours → BANNON default).
  The creator calls `setShow` and re-uses the assembly's own canvas
  generators for `_CM` overrides — it never touches the real 2K textures.
- **Arena presets** (`ARENA_PRESETS`, PR #218/#266): the creator registers
  its defs as presets. Book-show keys are OVERLAID (def wins on the fields
  it owns; `_bannon` / `_k26` metadata survives); custom keys are
  `CRT_<SLUG>` and get ` (Creator)` in the name.
- **Profile creators** (`BANNON_CREATE_ARENA_2K26`, `BANNON_CREATE_SHOW_2K26`):
  the 2K26 `.arenaprofile` / `.showprofile` editors still exist and are
  linked from the creator's Saved section. The creator EXPORTS both
  formats (lossy — part-level choices have no profile equivalent).
- **Crowd** (`BANNON_CROWD_2K`): `setDef` / `setCrowdMode` / `setQuality` /
  `setHeat` / `setBowlTransform`.
- **Arena systems** (`BANNON_ARENA_SYSTEMS`, PR #317): the 2K26 ceiling
  rig (`setLighting`). When that brick is absent, rig `2k26` falls back to
  `2k19` and says so in `status()`.
- **FX** (`BANNON_FX`): opening pyro on fight start
  (`ceremony` + `stagePyro` + corner-post bursts at ±2.943).

## The def — every field has an apply path

| Field | Values | Apply path |
|---|---|---|
| `arena.parts.apron` | `led` / `fabric` / `fabric_sd` | `BANNON_RING_2K.setApron` |
| `arena.parts.posts` | `led` / `classic` | `BANNON_RING_2K.setPosts` |
| `arena.parts.barricade` | `modern` / `full_a` / `full_b` | `BANNON_RING_2K.setBarricade` |
| `arena.parts.stairs` | bool | kit `stairs` group visibility |
| `arena.parts.titantron` | `2k26` / `hidden` | kit `tron` group visibility |
| `arena.colors.*` | `#rrggbb` | preset accent/tron/barricade/ramp |
| `arena.colors.rope/turnbuckle/mat/postGlow` | `#rrggbb` or null | `_CM` overrides (null = follow the show) |
| `arena.stage.set` | `RAW` / `SD` / `WM` / `NXT` / `none` | 2K19 GLB set mapped into `BANNON_ARENA_2K.PRESETS` |
| `arena.stage.rampColor` | `#rrggbb` | preset ramp |
| `arena.stage.tronArt` | `show` / `image` | show canvas art vs the branding titantron image |
| `arena.stage.pyro` | `NONE` / `STAGE` / `RINGPOST` / `FULL` | opening pyro on fight start |
| `arena.stage.lightshow` | 0–9999 or null | seeds the moving-light sweep (see below) |
| `arena.lighting.rig` | `2k26` / `2k19` / `procedural` | arena-systems rig / 2K19 ceiling GLB / engine truss |
| `arena.lighting.mood` | 17 moods | `PROMO_VIBES` mood (fog/ambient) |
| `arena.crowd.def` | `RAW` / `SMACKDOWN` / `WRESTLEMANIA` / `GENERIC_2K` | `BANNON_CROWD_2K.setDef` |
| `arena.crowd.mode` | `2k` / `2k-real` / `auto` | `setCrowdMode` (`kaykit` is not a creator value) |
| `arena.crowd.quality` | `low` / `medium` / `high` | `setQuality` |
| `arena.crowd.heat` | 0–1 | `setHeat` |
| `arena.crowd.bowlScale` | > 0 | `setBowlTransform({scale})` |
| `arena.announce.tables` | `none` / `front` / `front-left` / `front-right` / `double` | procedural desks + branded cloth (see below) |
| `arena.branding.*` | registry path or null | preset logo/apron/titantron/floor/wall |
| `arena.ringShape` | `rect` / `hex-djv` / `hex-tna` | `ringSides`/`ringSpec` (hex = CREATE_ARENA machinery) |
| `arena.venue` | 10 venues | preset `venue` — the base/fallback venue (see ruling below) |
| `arena.venueSize` | `NORMAL` / `LARGE VENUE` | `LARGE VENUE` overwrites the preset `venue` to `stadium` (see ruling below) |
| `arena.template` | `DEFAULT` / `NXT` / `SMALL VENUE` / `GM METLIFE` | stored in the preset's `_k26` profile |
| `arena.base` | preset key or null | preset to clone barricade style / vibe from (null = BUC) |
| `show.*` | CREATE_SHOW model | `BANNON_SHOWS.SHOWS` + `CREATE_SHOW.saveShow` |

## Venue ruling: `venueSize` overwrites `venue` (JPCW, ruled 2026-11-22)

The JPCW case: the `JPCW_2K` preset says `venue: 'arena'`, but its k26
profile says `venue: 'LARGE VENUE'` (2K26 arena `SMACKDOWN 2026 MSG`,
slot 189) — and the merged book-show def
`data/show-arena/bannon_jpcw.showarena.json` carries both
(`venue: 'arena'`, `venueSize: 'LARGE VENUE'`). **Ruling: `venueSize`
wins.** When a def's `venueSize` is `LARGE VENUE`, `registerPreset`
sets the applied preset's `venue` to `'stadium'`, regardless of the
def's `venue` field or the preset's stored venue. With `NORMAL`, the
def's `venue` stands untouched.

Why: the k26 profile's `venue` field IS 2K26's own size classification
— in 2K26's data the arena-size field carries values like `LARGE
VENUE`, and the merged ARENAS/CREATE_ARENA code already maps it the
same way when building presets from k26 profiles
(`venue: (p.venue === 'LARGE VENUE') ? 'stadium' : 'arena'`, storing
the raw value as `_k26.venueSize`). The preset's `'arena'` is the
legacy Bannon-side default, written before the k26 size data was
wired; the k26 profile is the authoritative 2K26 fact. The creator
brick implements the same rule in `registerPreset` (one line, applied
on BOTH the new-preset and book-show-overlay paths), so applying the
JPCW def puts JPCW in a stadium-scale venue.

The def JSON is never rewritten — the stored `venue: 'arena'` records
the preset's base venue; the override happens at apply time only. In
other words: `venue` is the base/fallback venue, `venueSize: 'LARGE
VENUE'` is the override that wins.

Fixed parts (single real part each — listed in the UI, not choosable):
RingMat (`ring_mat.glb`), Rope (`rope.glb`), Turnbuckle
(`turnbuckle.glb` + `turnbuckle_cover.glb`), Floor (`floor.glb`),
FloorMattress (`floor_mattress.glb`).

## Apply pipeline (in order)

1. `validate(def)` — full enum/hex/range checks; rejects with errors.
2. `registerShow` — upserts into `BANNON_SHOWS.SHOWS` + `CREATE_SHOW`
   store + `BANNON_ACTIVE_SHOW`.
3. `registerPreset` — new preset (or overlay for book-show keys) in
   `ARENA_PRESETS`, vibe in `PROMO_VIBES`, 2K19 set mapped by reference
   into `BANNON_ARENA_2K.PRESETS`.
4. `setArenaPreset(key)` — the engine switch; rebuilds the arena
   (the kit, crowd and assembly wraps all run inside `buildArena`).
5. Ring setters (`setApron`/`setPosts`/`setBarricade`, `setMode('2k')`
   for rect rings).
6. `BANNON_RING_ASSEMBLY.setShow(show.id)` — branding + `_CM` colours.
7. `_CM` overrides (if the def sets any) via the assembly's own
   generators; originals saved under `_creator*` keys, never the
   assembly's `_orig*` keys. `clearOverrides` re-runs the assembly apply.
8. Crowd setters + bowl scale.
9. `applyRig` — 2k26 rig on/off (fallback to 2k19 when arena systems
   is absent).
10. Post-steps (`applyPost`, retried by the `buildArena` wrap + a 1 s
    poll until the kit is ready): stairs/tron visibility, overrides,
    announce tables, lightshow seed.
11. Persist: active id + draft in localStorage.
12. `play()` — card match via `CREATE_SHOW.runMatch`, else
    `MATCH_SETUP` + `startFight`; opening pyro 900 ms after fight start.

## UI

Right sheet (740 px, 2K red/dark), opened from the main-menu hub tile
**ARENA CREATOR** (the old placeholder tile is clone-replaced and wired;
menu-only by construction — no floating UI over gameplay). Seven sections:
Show / Ring / Stage / Lighting / Crowd / Branding / Saved. Every radio row
carries its provenance line (which GLB, which game). Action bar: APPLY /
PLAY IN THIS ARENA / TEST PYRO. Export: `.showarena.json` (full),
`.showprofile` + `.arenaprofile` (lossy, labelled as such). Import reads
`.showarena.json` from a file picker.

## Honest gaps (v1)

- **Announce tables are procedural.** No 2K26 announce-table GLB exists in
  hand anywhere (checked the ring kit + 2K19 sets). Desk + show-branded
  cloth, ringside on the camera side, inside the barricade line. Visual
  only in v1 — no collider, no breakable spot.
- **Lightshow is a seed, not the chase.** The 1,179 real 2K26 chase
  numbers exist (`assets/creation/wwe2k26-lightshow-chases.json`, 0–9999
  with gaps) but their colour/timing values live inside unextracted
  `.jsfb` files. The def's chase number deterministically seeds the
  moving-light sweep pattern (phase/speed/tilt); it does not reproduce
  2K's chase.
- **No ramp length/shape.** Length follows the 2K19 set; there is no
  apply path for a custom ramp, so there is no field for one.
- **No fence, no minitron toggle, no per-surface tron movies.**
  `fence.glb` is not in hand; the kit tron shows the show art.
- **Hex rings use the CREATE_ARENA machinery**, not the 2K26 kit
  (the kit is rect-only).
- **The creator never edits a 2K texture.** Branding is a canvas texture
  swapped onto the real mesh at runtime (per `docs/2K26-RING-ASSEMBLY.md`).

## API (console)

```js
BANNON_CREATOR.open()            // open the creator panel
BANNON_CREATOR.applyDef(def)     // validate + apply a bannon.show-arena.v1 def
BANNON_CREATOR.play()            // apply the draft + start a fight in it
BANNON_CREATOR.testPyro()        // fire the draft's pyro level now
BANNON_CREATOR.blankDef()        // a validating fresh def (id 'creator_new')
BANNON_CREATOR.validate(def)     // { ok, errors }
BANNON_CREATOR.saveDef(def)      // validate + persist to localStorage
BANNON_CREATOR.listDefs()        // saved def ids
BANNON_CREATOR.status()          // version, active def/arena, rig, deps
BANNON_CREATOR.setEnabled(false) // kill switch: closes the panel, clears
                                 // overrides + tables, stops the poll
```
