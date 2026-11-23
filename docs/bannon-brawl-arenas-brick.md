# Bannon Brawl Arenas brick — record

Date: 2026-11-22. Owner order 2026-11-22: every brawl setting must be CHOOSABLE as an arena/stage, no refusals.

## Files
- `~/workspace/bannon-brawl-arenas/BANNON_BRAWL_ARENAS.js` — dependency-free, `node --check` clean.
- `~/workspace/bannon-brawl-arenas/BANNON_BRAWL_ARENAS.test.cjs` — headless tests, node:test only.

## Result
- **48 arenas choosable, 0 refused.** 24 owner-named settings (backstage, warehouse, parking lot, locker room, desert, strip club, barroom, swamp, boiler room, Oval Office, White House lawn, lobby, hallway, casino roof, dungeon, temple, banyan ring, museum, ruins, bridge, graveyard, scaffold/crane, street, parking garage) + 24 more from `bannon-story-mode-all-combat.md` / `bannon-story-mode-all-matches.md` (sewer pit, steel mill, jungle, concrete catacombs, Tower of Babel apex, hotel suite, hospital room, server farm, boardroom, VIP skybox, loading dock, basement fight club, highway, The Pit, rooftop/helipad, stairs, courtyard, dojo, waterfall basin, minefield, sea cave, executive vault, MSG sub-basement, radio tower).
- **Tests: 22 pass, 0 fail** (`node --test BANNON_BRAWL_ARENAS.test.cjs`). The playBrawl test exercises all 48 arenas × all 4 modes headless.

## What each entry carries
id, name, setting, source {book, ref, file, note}, ring true/false, weapons list, crowd on/off, lighting rig (+ fixtures, fog), collision bounds {min, max, floorY, playableWidth/Depth, ceilingHeight, fallOff, hazards}, modesAllowed (all four), stage {procedural-stand-in props}, geometryKind, isStandIn, glb/glbPath.

## What plays headless
`playBrawl({arenaId, mode, participants})` returns a playable-headless result for every arena in every mode: deterministic stand-in stage built from primitives (floor + 4 bounds walls + 2 primitives per prop, + ring where ring=true), lighting, collision bounds, weapons. `buildStandInStage()` is deterministic (no randomness). `storyModeBrawl(segmentId, arenaId?, participants)` maps 50 known book segments (e.g. B5-A35 → oval-office, B6-A01 → strip-club, B6-A02 → desert, B5-A27 → boiler-room, B5-A36 → banyan-ring, B6-A05 → dungeon, B6-B07 → casino-roof) to their book arena, with any choosable arena accepted as an override. `careerBrawl` / `universeBrawl` / `exhibitionBrawl` wrap the same picker per mode.

## Exhibition persistence
Exhibition does NOT persist changes — enforced in `playBrawl` and re-enforced in `exhibitionBrawl` even if the caller passes `persist: true`. Story, Career and Universe persist (one `brawl-result-recorded` change each).

## Stand-in vs real geometry — honest split
- **Real 2K26 arena GLB in hand: 0 of 48.** Every entry has `glb: null`, `glbPath: null`, `realGeometry: false`. No 2K26 file path was invented; tests fail the brick if a glb path is added.
- **Stand-in (procedural primitives + lighting + collision): all 48.** `isStandIn: true` on every entry, labelled in the data and on the built stage.
- Closest to real, still not a GLB:
  - `the-pit` — `geometryKind: 'canon-spec'`: `canon_the_pit.json` is IN HAND per the combat file (B5-A23). Canon spec, not a GLB; playable stage is still primitives.
  - `locker-room`, `parking-lot`, `street` — `geometryKind: 'island-spec'`: named in the Island brick's 30 walkable zones (in hand, NOT live, PR #196). Playable stage still primitives.
  - `backstage`, `hallway` — `geometryKind: 'transition-only'`: only the 2K26 backstage → parking lot → crowd transition system is recorded as existing (C08). No arena file in hand.
  - All other 42 — `geometryKind: 'stand-in'`, source note says UNKNOWN / needs building per the combat file.
- Ring: only `banyan-ring` and `tower-of-babel` have `ring: true`; the other 46 are ringless brawl settings, as in the books.
