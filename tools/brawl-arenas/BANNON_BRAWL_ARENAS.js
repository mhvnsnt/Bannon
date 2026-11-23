'use strict';
/**
 * BANNON_BRAWL_ARENAS — selectable Brawl Arena picker brick.
 * Owner order 2026-11-22: every brawl setting must be CHOOSABLE as an
 * arena/stage. No setting is refused.
 *
 * Dependency-free. Headless: no DOM, no GL, no network, no file reads.
 * Run: node --check BANNON_BRAWL_ARENAS.js
 *
 * Honesty rules (baked into the data, enforced by tests):
 *  - No 2K26 file path is invented. Every entry has glbPath: null and
 *    glb: null — no verified 2K26 arena GLB is in hand for any brawl
 *    setting in this brick. Do not add a path without verifying it.
 *  - geometryKind is 'stand-in' for every entry except:
 *      'canon-spec' — The Pit: canon_the_pit.json is IN HAND per
 *        bannon-story-mode-all-combat.md (B5-A23). That is a canon spec,
 *        not a GLB; the playable stage is still built from primitives.
 *      'island-spec' — locker-room / parking-lot / street: named in the
 *        Island brick's 30 walkable zones (bannon-2k26-show-universe-island.md,
 *        PR #196, in hand, NOT live). Playable stage still primitives.
 *      'transition-only' — backstage / hallway: only the 2K26 backstage ->
 *        parking lot -> crowd transition system is recorded as existing
 *        (bannon-comebacks-multiman-caveats.md C08). No arena file in hand.
 *  - isStandIn is true for ALL 48 entries: every playable stage here is a
 *    procedural stand-in built from primitives + lighting + collision
 *    bounds. The label is in the data, not hidden in prose.
 *  - source.file is always 'bannon-story-mode-all-combat.md' (the book
 *    combat inventory) or the owner order itself. source.book/ref are the
 *    book chapter / inventory row where the setting is fought; where a
 *    setting is owner-ordered with no single book row, ref says so.
 *
 * Modes: Story, Career, Universe, Exhibition. Every arena allows all four.
 * Exhibition does NOT persist changes — enforced in playBrawl/exhibitionBrawl
 * even if the caller asks for persistence.
 */
const VERSION = '1.0.0';
const MODES = ['Story', 'Career', 'Universe', 'Exhibition'];
const PERSISTENT_MODES = ['Story', 'Career', 'Universe'];

// [id, name, setting, book, ref, ring, crowd, weapons, lightingRig, bounds[x,z,h], hazards, props, geometryKind, sourceNote]
const ROWS = [
  // ---- 24 owner-named settings (2026-11-22) ----
  ['backstage', 'Backstage', 'backstage', 'Book 1 / Book 3', 'B1-N4; B3-N5', false, false, ['steel chair', 'equipment case', 'cable spool'], 'fluorescent-corridor', [24, 10, 4], ['low ceiling', 'narrow corridor'], ['road cases', 'cable runs', 'water tank set piece'], 'transition-only', '2K26 backstage -> parking lot -> crowd transitions exist (C08); quarters/corridor geometry UNKNOWN — stand-in stage.'],
  ['warehouse', 'Sector 3 Warehouse', 'warehouse', 'Book 5', 'B5-A04; B5-A05; B5-A37', false, false, ['wooden pallet', 'steel pipe', 'crate lid', 'forklift pallet'], 'sodium-highbay', [40, 30, 9], ['shelving collapse zones'], ['racking', 'crates', 'pallets', 'forklift'], 'stand-in', 'Sector 3 Warehouse / Sector 5 Citadel warehouse — UNKNOWN in records checked.'],
  ['parking-lot', 'Parking Lot', 'parking lot', 'Book 5 / Book 3', 'B5-A10; B3-N3', false, false, ['car door', 'hubcap', 'traffic cone', 'tire iron'], 'sodium-floodlight-night', [50, 36, 6], ['parked cars (solid)', 'oil slick (slippery)'], ['parked cars', 'light poles', 'dumpster'], 'island-spec', 'Island 30-zone list includes parking lot (in hand, NOT live); lot geometry UNKNOWN — stand-in stage.'],
  ['locker-room', 'Locker Room', 'locker room', 'Book 2 / Book 5', 'B2 Ch.13; B5-N4', false, false, ['locker door', 'bench', 'towel rail', 'steel chair'], 'fluorescent-locker', [18, 12, 4], ['wet floor', 'locker bank (solid)'], ['lockers', 'benches', 'showers (off-stage)'], 'island-spec', 'Island 30-zone list includes locker room (in hand, NOT live); room geometry UNKNOWN — stand-in stage.'],
  ['desert', 'Interstate 10 Desert', 'desert', 'Book 6', 'B6-A02', false, false, ['cactus rib', 'rock', 'hubcap', 'signpost'], 'harsh-sun-day', [60, 60, 8], ['heat shimmer (visual only)', 'uneven sand'], ['rocks', 'cactus', 'abandoned car', 'highway sign'], 'stand-in', 'Interstate 10, Arizona Desert — UNKNOWN in records checked.'],
  ['strip-club', 'Club Onyx', 'strip club', 'Book 6', 'B6-A01', false, true, ['bar stool', 'bottle', 'pole (fixed)', 'ashtray'], 'neon-pink-club', [22, 16, 5], ['pole (fixed, solid)', 'wet bar floor'], ['stage pole', 'bar', 'booths', 'neon signs'], 'stand-in', 'Club Onyx strip club, Miami — UNKNOWN in records checked.'],
  ['barroom', 'Doomsday Saloon', 'barroom', 'Book 6', 'B6-B03', false, true, ['bar stool', 'bottle', 'pool cue', 'bar table'], 'warm-tungsten-bar', [20, 14, 5], ['broken glass (visual)', 'bar counter (solid)'], ['bar counter', 'tables', 'pool table', 'jukebox'], 'stand-in', 'Doomsday Saloon, Lower Wacker Drive, Chicago — UNKNOWN in records checked.'],
  ['swamp', 'Louisiana Bayou / Black Swamp', 'swamp', 'Book 6 / Book 5', 'B6-A03; B6-B04; B5-B11', false, false, ['cypress branch', 'gator jaw (prop)', 'mud clod', 'oar'], 'murky-green-dusk', [55, 55, 7], ['knee-deep water (slow)', 'sinking mud patches'], ['cypress trees', 'stagnant water', 'moss', 'shack'], 'stand-in', 'Louisiana Bayou ("The Devil\'s Armpit") / Black Swamp, Sector 7 — UNKNOWN in records checked.'],
  ['boiler-room', 'Boiler Room', 'boiler room', 'Book 5', 'B5-A27; B5-C29', false, false, ['steam pipe', 'wrench', 'valve wheel', 'chain'], 'orange-furnace-glow', [20, 14, 6], ['steam jets (timed hazard)', 'hot pipes'], ['boilers', 'pipes', 'valves', 'catwalk'], 'stand-in', 'Boiler room — UNKNOWN in records checked; gauntlet segment B5-C29 fights up through it.'],
  ['oval-office', 'Oval Office', 'office / Oval Office', 'Book 5', 'B5-A35', false, false, ['Resolute Desk (fixed)', 'desk lamp', 'flagpole', 'chair'], 'warm-presidential', [16, 12, 5], ['Resolute Desk (solid, breakable in Story)'], ['Resolute Desk', 'flags', 'portraits', 'rug'], 'stand-in', 'Oval Office, White House Replica, Sector 10 — UNKNOWN in records checked. Binah Driver through the Resolute Desk is the book finish.'],
  ['white-house-lawn', 'White House Lawn', 'White House lawn', 'Book 5', 'B5-C24; B5-C25', false, false, ['fountain coping', 'rose thorn (visual)', 'flagpole', 'riot shield'], 'daylight-lawn', [70, 50, 8], ['fountain (water, solid rim)', 'rose garden beds'], ['fountain', 'rose garden', 'lawn', 'fence'], 'stand-in', 'White House Replica North Lawn, Sector 10 — UNKNOWN in records checked.'],
  ['lobby', 'Slump Tower Lobby', 'lobby', 'Book 5', 'B5-C21; B5-C23', false, false, ['lobby chair', 'planter', 'directory board', 'stanchion'], 'marble-lobby-bright', [30, 22, 8], ['marble floor (slippery)', 'revolving door (solid)'], ['reception desk', 'marble columns', 'elevators', 'chandeliers'], 'stand-in', 'Slump Tower 2 lobby — UNKNOWN in records checked.'],
  ['hallway', 'JPCW HQ Hallway', 'hallway', 'Book 3 / Book 5', 'B3-N4; B5-C22', false, false, ['fire extinguisher', 'door panel', 'wall sconce', 'gurney'], 'fluorescent-corridor', [30, 6, 4], ['narrow corridor', 'doorways (solid frames)'], ['doors', 'exit signs', 'gurney', 'wall panels'], 'transition-only', 'JPCW HQ 5th floor / Slump Tower 2 hallway — 2K26 base transitions exist (C08); hallway geometry UNKNOWN — stand-in stage.'],
  ['casino-roof', 'Sky-Pad Casino Roof', 'casino roof', 'Book 6', 'B6-B07', false, true, ['rooftop antenna', 'chip tray', 'deck chair', 'skylight panel'], 'neon-night-roof', [36, 26, 7], ['roof edge fall-off', 'skylight (breakable, visual)'], ['helipad markings', 'AC units', 'neon signage', 'skylight'], 'stand-in', 'Sky-Pad Casino roof, Las Vegas, 60 stories — UNKNOWN in records checked.'],
  ['dungeon', 'Hart Dungeon', 'dungeon', 'Book 6', 'B6-A05', false, false, ['chain', 'turnbuckle hook', 'wooden beam', 'mat'], 'cold-basement-dim', [18, 14, 4], ['low ceiling', 'damp floor'], ['mats', 'chains', 'beams', 'support posts'], 'stand-in', 'Hart Dungeon, Toronto — UNKNOWN in records checked.'],
  ['temple', 'JPCW Temple', 'temple', 'Book 5 / Book 6', 'B5-A03; B6-B01', false, false, ['incense burner', 'wooden staff', 'offering bowl', 'temple bell'], 'candle-temple-warm', [26, 20, 8], ['raised altar (solid)', 'braziers (heat visual)'], ['altar', 'pillars', 'braziers', 'banners'], 'stand-in', 'JPCW Temple / Dojo; Temple, Boyle Heights Ruins, Mexico — UNKNOWN in records checked.'],
  ['banyan-ring', 'Banyan Ring', 'banyan ring', 'Book 6 / Book 5', 'B6-C01; B5-A36', true, false, ['banyan root', 'mud clod', 'vine', 'stone'], 'jungle-canopy-dappled', [30, 30, 10], ['exposed roots (trip)', 'mud (slow)'], ['ring', 'banyan tree', 'roots', 'mud pit'], 'stand-in', 'Banyan Ring, Sector 7 — NO ARENA, BUILD NEW per combat file. Ring is present: this is a ringed brawl setting.'],
  ['museum', 'Museum of Death', 'museum', 'Book 4', 'B4-24', false, true, ['spray paint can', 'picture frame', 'clay bust', 'metal sculpture "The Spire"'], 'gallery-spotlight', [32, 22, 7], ['display plinths (solid)', 'glass cases (breakable, visual)'], ['plinths', 'frames', 'sculptures', 'velvet ropes'], 'stand-in', 'Museum of Death (UNLOCKED arena dressed as museum) — UNKNOWN in records checked. Weapons are the book\'s "Art Supplies".'],
  ['ruins', 'Boyle Heights Ruins', 'ruins', 'Book 6', 'B6-B01', false, false, ['broken column', 'rubble stone', 'rebar', 'fallen lintel'], 'sun-bleached-ruins', [44, 36, 9], ['unstable rubble', 'collapsed walls (solid)'], ['broken columns', 'rubble', 'arch', 'overgrowth'], 'stand-in', 'Temple, Boyle Heights Ruins, Mexico — UNKNOWN in records checked.'],
  ['bridge', 'USS Liberty Bridge', 'bridge', 'Book 5', 'B5-I14; B5-I16', false, false, ['wheel (fixed)', 'chart tube', 'fire axe', 'window pane'], 'nav-bridge-night', [20, 12, 5], ['bridge windows (breakable, visual)', 'narrow deck'], ['helm', 'consoles', 'windows', 'brig door'], 'stand-in', 'Bridge & Brig of the USS Liberty (Federal Destroyer) — breakout brawl setting.'],
  ['graveyard', 'Sector 6 Graveyard', 'graveyard', 'Book 5', 'B5-I02', false, false, ['tombstone', 'shovel', 'wrought-iron fence', 'coffin lid'], 'moonlit-fog', [40, 30, 7], ['open graves (fall-in visual)', 'fog (low visibility)'], ['tombstones', 'mausoleum', 'fence', 'dead trees'], 'stand-in', 'Sector 6 Graveyard / Slaughterhouse — "It wasn\'t a match. It was a slaughter."'],
  ['scaffold-crane', 'Crane of Chaos / Scaffold', 'scaffold / crane', 'Book 2 / Book 5', 'B2 Ch.25; B5-C15', false, false, ['rebar', 'steel beam', 'cable', 'hard hat'], 'construction-floodlight-night', [12, 40, 6], ['FALL-OFF: 200 ft drop at platform edges', 'narrow boom'], ['crane boom', 'scaffold', 'rebar', 'cables'], 'stand-in', 'Crane boom, 200 feet up; scaffold platform, Tower of Babel. Rebar is the book weapon; impalement is the book finish.'],
  ['street', 'Shibuya Crossing', 'street', 'Book 6 / Book 3', 'B6-C03; B3-N10', false, true, ['lamppost (fixed)', 'traffic cone', 'newspaper stand', 'net-gun (prop)'], 'neon-street-night', [46, 30, 8], ['traffic (visual, off-lane)', 'wet asphalt'], ['crosswalk', 'lampposts', 'storefronts', 'billboards'], 'island-spec', 'Shibuya Crossing; East Atlanta street tour. Island 30-zone list includes street (in hand, NOT live) — stand-in stage.'],
  ['parking-garage', 'Core HQ Parking Garage', 'parking garage', 'Book 3', 'B3-N2', false, false, ['tire iron', 'concrete chunk', 'chain', 'car mirror'], 'concrete-fluorescent-dim', [44, 30, 4], ['low ceiling', 'concrete pillars (solid)'], ['pillars', 'parked cars', 'ramps', 'pipes'], 'stand-in', 'Underground garage, Core HQ — UNKNOWN in records checked.'],
  // ---- 24 more from bannon-story-mode-all-combat.md / all-matches.md ----
  ['sewer-pit', 'Sewer Pit', 'sewer', 'Book 5', 'B5-A01; B5-C09', false, false, ['pipe wrench', 'rusted grate', 'chain', 'sewer lid'], 'sewer-green-dim', [26, 18, 5], ['standing water (slow)', 'tear gas (B5-C09, visual)'], ['pipes', 'grates', 'walkway', 'water channel'], 'stand-in', 'Sewer Pit; Sewer Street Fight — UNKNOWN in records checked.'],
  ['steel-mill', 'Steel Mill', 'steel mill', 'Book 5', 'B5-A06; B5-A07; B5-B03; B5-B04', false, false, ['steel beam', 'sledgehammer', 'molten slag (visual)', 'chain'], 'molten-orange-industrial', [42, 30, 10], ['furnace heat zones (visual)', 'catwalks (solid)'], ['furnaces', 'cranes', 'molten channels', 'catwalks'], 'stand-in', 'Steel Mill / Industrial Zone (JUSTICE PLE) — setting in book, geometry not in hand.'],
  ['jungle', 'Sector 1 Jungle', 'jungle', 'Book 5 / Book 4', 'B5-B07; B5-C11; B4-N12', false, false, ['vine', 'river rock', 'machete (prop)', 'fallen branch'], 'jungle-canopy-dappled', [55, 55, 9], ['riverbank (water, slow)', 'dense foliage (visual cover)'], ['trees', 'river', 'vines', 'clearing'], 'stand-in', 'Sector 1 jungle; Island Jungle, Green Zone riverbank — needs building per combat file.'],
  ['concrete-catacombs', 'Concrete Catacombs', 'concrete catacombs', 'Book 2', 'B2-M9', false, false, ['concrete chunk', 'rebar', 'steel girder', 'chain'], 'catacomb-torch-dim', [30, 22, 6], ['low arches', 'damp floor'], ['arches', 'pillars', 'rubble', 'torches'], 'stand-in', 'Concrete Catacombs (unsanctioned industrial location) — arena needs building, UNKNOWN in records checked.'],
  ['tower-of-babel', 'Tower of Babel Apex', 'tower of Babel', 'Book 2', 'B2 Ch.29-30', true, false, ['steel cable', 'scaffold plank', 'ladder', 'chair'], 'storm-apex-floodlight', [20, 20, 12], ['FALL-OFF: apex platform edges, hundreds of feet', 'collapsing structure (Story scripted)'], ['apex platform', 'scaffold', 'ladders', 'ring (suspended)'], 'stand-in', 'Tower of Babel unresolved in records checked (bannon-missing-arenas.md); final scaffold platform at the absolute apex. Ring is present (suspended).'],
  ['hotel-suite', 'Hotel Suite', 'hotel suite', 'Book 1', 'B1-N7', false, false, ['lamp', 'suitcase', 'bottle', 'chair'], 'dim-hotel-warm', [14, 10, 4], ['furniture (solid)', 'small room'], ['bed', 'desk', 'lamps', 'minibar'], 'stand-in', 'Secluded, dimly lit hotel suite — UNKNOWN in records checked.'],
  ['hospital-room', 'Hospital Room', 'hospital room', 'Book 1', 'B1-N6', false, false, ['IV stand', 'bed rail', 'chart clipboard', 'chair'], 'clinical-fluorescent', [12, 9, 4], ['hospital bed (solid)', 'small room'], ['bed', 'IV stand', 'monitors (visual)', 'curtain'], 'stand-in', 'Hospital room (Stick Up in a neck brace) — UNKNOWN in records checked.'],
  ['server-farm', 'Server Farm', 'server farm', 'Book 7', 'B7-I04', false, false, ['server rack panel', 'cable bundle', 'cooling unit door', 'keyboard'], 'server-aisle-cold-blue', [28, 12, 5], ['server racks (solid rows)', 'cooling unit (solid)'], ['server racks', 'cooling units', 'cables', 'aisle lights'], 'stand-in', 'Server farm aisle — UNKNOWN in records checked.'],
  ['boardroom', 'Boardroom', 'boardroom', 'Book 7', 'B7-I03', false, false, ['glass pitcher', 'flat-screen monitor', 'boardroom chair', 'mahogany table (fixed)'], 'corporate-boardroom-bright', [18, 12, 5], ['mahogany table (solid)', 'glass wall (visual)'], ['mahogany table', 'chairs', 'monitor', 'pitcher'], 'stand-in', 'Boardroom, mahogany table — UNKNOWN in records checked. Glass pitcher + monitor are the book weapons.'],
  ['vip-skybox', 'VIP Skybox', 'VIP skybox', 'Book 7', 'B7-I05', false, true, ['champagne bottle', 'skybox chair', 'glass panel (fixed)', 'remote'], 'skybox-spotlight-dark', [16, 12, 6], ['reinforced glass (solid)', 'arena drop below (visual)'], ['glass wall', 'seats', 'bar', 'monitor wall'], 'stand-in', 'VIP Skybox — UNKNOWN in records checked.'],
  ['loading-dock', 'Arena Loading Dock', 'loading dock', 'Book 5', 'B5-I23; B3-N5', false, false, ['forklift pallet', 'crate', 'dolly', 'chain'], 'dock-sodium-night', [34, 22, 7], ['forklift (solid, parked)', 'dock edge drop (1.2 m)'], ['dock doors', 'crates', 'forklift', 'trucks'], 'stand-in', 'Arena loading dock / corridors — backstage elimination brawl route; dock geometry UNKNOWN.'],
  ['basement-fight-club', 'East Atlanta Basement Fight Club', 'basement fight club', 'Book 3', 'B3-N10', false, true, ['folding chair', 'bottle', 'chain', 'bare bulb (fixed)'], 'basement-bare-bulb', [18, 14, 4], ['low ceiling', 'crowd ring (standing, solid edge)'], ['crowd ring', 'chairs', 'pipes', 'bare bulbs'], 'stand-in', 'East Atlanta basement fight club (also parking lots/dive bars) — UNKNOWN in records checked.'],
  ['highway', 'Arizona Border Highway', 'highway', 'Book 6', 'B6-B02', false, false, ['limo door', 'windshield shard (visual)', 'traffic cone', 'hubcap'], 'desert-highway-dusk', [60, 20, 7], ['moving traffic lanes (visual, off-play)', 'limo (solid)'], ['limo', 'highway', 'signs', 'barriers'], 'stand-in', 'Arizona / Mexico border highway — UNKNOWN in records checked. Ford AA through the limo windshield is the book spot.'],
  ['the-pit', 'The Pit (Cooling Tower)', 'cooling tower pit', 'Book 5', 'B5-A23; B5-A24; B5-A25; B5-A26', false, true, ['chain-link panel', 'dirt clod', 'steel pipe', 'cargo hook'], 'pit-floodlight-night', [30, 30, 14], ['cooling-tower wall (solid ring)', 'dirt circle (soft ground)'], ['cooling tower wall', 'dirt circle', 'chain-link fence', 'cargo crates'], 'canon-spec', 'The Pit = Cooling Tower — IN HAND (canon_the_pit.json per combat file). Canon spec, NOT a GLB; playable stage still primitives.'],
  ['rooftop-helipad', 'Layer 7 Roof / Helipad', 'rooftop / helipad', 'Book 5', 'B5-B01', false, false, ['helipad cone', 'antenna', 'roof vent', 'cable'], 'rooftop-night-city', [36, 26, 7], ['FALL-OFF: roof edges', 'helipad markings (visual)'], ['helipad', 'vents', 'antenna', 'roof edge'], 'stand-in', 'Layer 7 Roof / Helipad — UNKNOWN in records checked.'],
  ['stairs', 'Slump Tower Stairs', 'stairs', 'Book 5', 'B5-C20', false, false, ['handrail (fixed)', 'stair tread', 'fire extinguisher', 'sign'], 'stairwell-fluorescent', [10, 24, 8], ['stairs (tiered floor)', 'handrails (solid)'], ['stair flights', 'landings', 'handrails', 'exit signs'], 'stand-in', 'Slump Tower 2 stairs (Lobby War) — UNKNOWN in records checked.'],
  ['courtyard', 'Citadel Courtyard', 'courtyard', 'Book 5', 'B5-C31', false, true, ['courtyard stone', 'bench', 'banner pole', 'torch'], 'courtyard-day', [36, 28, 8], ['stone walls (solid perimeter)', 'fountain (visual)'], ['walls', 'benches', 'banners', 'fountain'], 'stand-in', 'Citadel Courtyard — UNKNOWN in records checked.'],
  ['dojo', 'JPCW Penthouse Dojo', 'dojo', 'Book 6', 'B6-C04', false, false, ['bokken', 'training dummy', 'tatami edge', 'staff'], 'dojo-natural-warm', [22, 16, 6], ['tatami (soft ground)', 'shoji screens (breakable, visual)'], ['tatami', 'shoji screens', 'dummies', 'weapons rack'], 'stand-in', 'JPCW Penthouse Dojo — UNKNOWN in records checked.'],
  ['waterfall-basin', 'Waterfall Basin', 'waterfall basin', 'Book 5', 'B5-C11', false, false, ['river rock', 'fallen branch', 'water jug', 'vine'], 'waterfall-mist-day', [44, 36, 9], ['waterfall pool (water, slow)', 'slippery rocks'], ['waterfall', 'pool', 'rocks', 'jungle edge'], 'stand-in', 'Waterfall Basin, Sector 1 — UNKNOWN in records checked.'],
  ['minefield', 'Central Arena Minefield', 'minefield', 'Book 4', 'B4-N14', false, false, ['sandbag', 'marker flag', 'rock', 'wire spool'], 'minefield-dusk', [50, 40, 7], ['landmines (one safe path — Story scripted)', 'perimeter fence (solid)'], ['mine markers', 'fence', 'safe path', 'rocks'], 'stand-in', 'Minefield, Central Arena perimeter (landmines, one safe path) — needs building per combat file.'],
  ['sea-cave', 'Sea Cave (Sector B)', 'sea cave', 'Book 4', 'B4-N16', false, false, ['bone shank (prop)', 'cave rock', 'driftwood', 'rope'], 'sea-cave-torch', [28, 20, 7], ['cave walls (solid)', 'tide pool (water, slow)'], ['cave walls', 'tide pool', 'stalactites', 'torches'], 'stand-in', 'Sea Cave (Sector B) — needs building per combat file.'],
  ['executive-vault', 'Executive Vault', 'executive vault', 'Book 5', 'B5-I12', false, false, ['gold bar (prop)', 'vault door (fixed)', 'briefcase', 'shotgun (prop, Directorate)'], 'vault-pitch-black-emp', [20, 14, 5], ['pitch black after EMP (Story lighting event)', 'vault door (solid)'], ['vault door', 'shelves', 'gold stacks', 'EMP blackout'], 'stand-in', 'Executive Vault, pitch black after EMP — Analog Brawl setting.'],
  ['msg-sub-basement', 'MSG Sub-Basement', 'MSG sub-basement', 'Book 6', 'B6-B05', false, false, ['pipe', 'crate', 'chain', 'medallion plinth (fixed)'], 'sub-basement-dim', [26, 18, 5], ['low ceiling', 'support columns (solid)'], ['columns', 'pipes', 'crates', 'spirit altar'], 'stand-in', 'MSG Sub-Basement — UNKNOWN in records checked. 500-lb Spirit of the Giant boss setting.'],
  ['radio-tower', 'Radio Tower', 'radio tower', 'Book 5', 'B5-I10', false, false, ['antenna mast (fixed)', 'cable', 'transmitter box', 'wrench'], 'tower-night-beacon', [16, 16, 10], ['FALL-OFF: tower platform edges', 'guy-wires (solid)'], ['mast', 'platform', 'guy-wires', 'transmitter'], 'stand-in', 'Radio Tower — ambush / brawl setting (Jager vs Ronye).'],
];

function makeArena(row) {
  const [id, name, setting, book, ref, ring, crowd, weapons, lightingRig, bounds, hazards, props, geometryKind, sourceNote] = row;
  const [x, z, h] = bounds;
  return {
    id, name, setting, ring, crowd,
    source: { book, ref, file: 'bannon-story-mode-all-combat.md', note: sourceNote },
    geometryKind,
    isStandIn: true,
    glb: null,
    glbPath: null,
    realGeometry: false,
    weapons: [...weapons],
    lighting: { rig: lightingRig, fixtures: lightingFixtures(lightingRig), fog: fogFor(lightingRig) },
    collision: {
      bounds: { min: [-x / 2, 0, -z / 2], max: [x / 2, h, z / 2] },
      floorY: 0, playableWidth: x, playableDepth: z, ceilingHeight: h,
      fallOff: hazards.some((hz) => /FALL-OFF/i.test(hz)),
      hazards: [...hazards],
    },
    stage: { kind: 'procedural-stand-in', props: [...props], primitiveCount: 4 + props.length * 2 },
    modesAllowed: [...MODES],
  };
}

function lightingFixtures(rig) {
  if (/night|dark|dim|black|murky|moonlit|fog/i.test(rig)) return ['key-spot', 'fill-dim', 'rim-accent'];
  if (/neon|club|casino|street-night/i.test(rig)) return ['neon-key', 'spot-fill', 'practical-neon'];
  if (/sun|day|daylight/i.test(rig)) return ['sun-key', 'sky-fill', 'bounce'];
  return ['key-spot', 'fill', 'rim'];
}
function fogFor(rig) {
  if (/fog|murky|mist|swamp|sea-cave/i.test(rig)) return 'heavy';
  if (/night|dim|dark/i.test(rig)) return 'light';
  return 'none';
}

const ARENAS = ROWS.map(makeArena);
const BY_ID = new Map(ARENAS.map((a) => [a.id, a]));

function listArenas() { return ARENAS.map((a) => ({ ...a, weapons: [...a.weapons], modesAllowed: [...a.modesAllowed] })); }
function getArena(id) {
  if (typeof id !== 'string') throw new Error('getArena: arena id must be a string');
  const key = id.trim().toLowerCase().replace(/[\s_]+/g, '-');
  const arena = BY_ID.get(key);
  if (!arena) throw new Error(`Unknown brawl arena id: ${id}. Choosable ids: ${ARENAS.map((a) => a.id).join(', ')}`);
  return arena;
}
function isChoosable(id) { try { getArena(id); return true; } catch { return false; } }
function arenasForMode(mode) {
  if (!MODES.includes(mode)) throw new Error(`Unknown mode: ${mode}. Modes: ${MODES.join(', ')}`);
  return listArenas();
}
function searchArenas(query) {
  const q = String(query || '').trim().toLowerCase();
  if (!q) return listArenas();
  return ARENAS.filter((a) => [a.id, a.name, a.setting, a.source.book, a.source.ref, a.source.note, ...a.weapons].join(' ').toLowerCase().includes(q));
}
function validateArena(a) {
  const errors = [];
  if (!a || typeof a !== 'object') return ['arena is not an object'];
  for (const f of ['id', 'name', 'setting', 'source', 'ring', 'crowd', 'weapons', 'lighting', 'collision', 'modesAllowed']) if (!(f in a)) errors.push(`missing field: ${f}`);
  if (a.glb !== null || a.glbPath !== null) errors.push('glb/glbPath must be null — no verified GLB in hand');
  if (a.isStandIn !== true) errors.push('isStandIn must be true');
  if (!Array.isArray(a.modesAllowed) || MODES.some((m) => !a.modesAllowed.includes(m))) errors.push('modesAllowed must include all four modes');
  if (!Array.isArray(a.weapons) || a.weapons.length === 0) errors.push('weapons must be a non-empty list');
  const b = a.collision && a.collision.bounds;
  if (b && !(b.min[0] < b.max[0] && b.min[1] < b.max[1] && b.min[2] < b.max[2])) errors.push('collision bounds invalid: min must be < max on every axis');
  if (!a.lighting || !a.lighting.rig) errors.push('lighting rig missing');
  return errors;
}
function validateAll() {
  const errors = [];
  const ids = new Set();
  for (const a of ARENAS) {
    if (ids.has(a.id)) errors.push(`duplicate id: ${a.id}`);
    ids.add(a.id);
    for (const e of validateArena(a)) errors.push(`${a.id}: ${e}`);
  }
  return errors;
}

// Deterministic stand-in stage build (no Math.random): prop i gets a fixed
// slot from its index, so the same arena always builds the same stage.
function buildStandInStage(arenaOrId) {
  const a = typeof arenaOrId === 'string' ? getArena(arenaOrId) : arenaOrId;
  const errs = validateArena(a);
  if (errs.length) throw new Error(`Cannot build stage for ${a && a.id}: ${errs.join('; ')}`);
  const { min, max } = a.collision.bounds;
  const w = max[0] - min[0]; const d = max[2] - min[2];
  const primitives = [
    { type: 'floor', shape: 'box', size: [w, 0.2, d], position: [0, -0.1, 0], material: 'stand-in-floor' },
    { type: 'bounds-wall-north', shape: 'box', size: [w, a.collision.ceilingHeight, 0.2], position: [0, a.collision.ceilingHeight / 2, max[2]], material: 'stand-in-wall' },
    { type: 'bounds-wall-south', shape: 'box', size: [w, a.collision.ceilingHeight, 0.2], position: [0, a.collision.ceilingHeight / 2, min[2]], material: 'stand-in-wall' },
    { type: 'bounds-wall-east', shape: 'box', size: [0.2, a.collision.ceilingHeight, d], position: [max[0], a.collision.ceilingHeight / 2, 0], material: 'stand-in-wall' },
    { type: 'bounds-wall-west', shape: 'box', size: [0.2, a.collision.ceilingHeight, d], position: [min[0], a.collision.ceilingHeight / 2, 0], material: 'stand-in-wall' },
  ];
  a.stage.props.forEach((prop, i) => {
    const fx = ((i * 37) % 80) / 100 - 0.4; const fz = ((i * 53) % 80) / 100 - 0.4;
    primitives.push({ type: 'prop', name: prop, shape: 'box', size: [1.2, 1.2, 1.2], position: [+(fx * w).toFixed(2), 0.6, +(fz * d).toFixed(2)], material: 'stand-in-prop' });
    primitives.push({ type: 'prop-marker', name: `${prop}-marker`, shape: 'box', size: [0.3, 0.1, 0.3], position: [+(fx * w).toFixed(2), 0.05, +(fz * d).toFixed(2)], material: 'stand-in-marker' });
  });
  if (a.ring) primitives.push({ type: 'ring', shape: 'ring', size: [6, 1, 6], position: [0, 0, 0], material: 'stand-in-ring' });
  return {
    arenaId: a.id, kind: 'procedural-stand-in', geometryKind: a.geometryKind, isStandIn: true,
    glb: null, glbPath: null,
    primitives, primitiveCount: primitives.length,
    lighting: a.lighting, collision: a.collision,
    label: `STAND-IN stage for ${a.name} — primitives + lighting + collision bounds; no real arena geometry in hand.`,
  };
}

function playBrawl(opts) {
  const o = opts || {};
  if (!o.arenaId) throw new Error('playBrawl: arenaId is required — pick any choosable arena, none is refused');
  const arena = getArena(o.arenaId);
  const mode = o.mode || 'Story';
  if (!MODES.includes(mode)) throw new Error(`playBrawl: unknown mode ${mode}. Modes: ${MODES.join(', ')}`);
  const participants = Array.isArray(o.participants) ? [...o.participants] : [];
  const persistent = PERSISTENT_MODES.includes(mode) && o.persist !== false;
  const stage = buildStandInStage(arena);
  return {
    kind: 'brawl', status: 'playable-headless', version: VERSION,
    arena: { id: arena.id, name: arena.name, setting: arena.setting, ring: arena.ring, crowd: arena.crowd, isStandIn: true, geometryKind: arena.geometryKind, glb: null, glbPath: null },
    mode, participants, segmentId: o.segmentId || null, storyRef: o.storyRef || arena.source.ref || null,
    stage, weapons: [...arena.weapons],
    persistent,
    persistedChanges: persistent ? [{ scope: mode, arenaId: arena.id, change: 'brawl-result-recorded' }] : [],
    persistenceNote: persistent ? `${mode} persists the brawl result.` : 'Exhibition does NOT persist changes.',
    playable: true, refused: false,
  };
}

// Story Mode wiring: brawl segments call playBrawl with mode 'Story'.
// Known book brawl segments -> their arena (from bannon-story-mode-all-combat.md).
const STORY_SEGMENT_ARENAS = {
  'B1-N4': 'backstage', 'B1-N6': 'hospital-room', 'B1-N7': 'hotel-suite',
  'B2-M9': 'concrete-catacombs', 'B2-crane': 'scaffold-crane', 'B2-tower': 'tower-of-babel',
  'B3-N2': 'parking-garage', 'B3-N3': 'parking-lot', 'B3-N4': 'hallway', 'B3-N5': 'backstage', 'B3-N10': 'basement-fight-club',
  'B5-A01': 'sewer-pit', 'B5-A03': 'temple', 'B5-A04': 'warehouse', 'B5-A05': 'warehouse', 'B5-A06': 'steel-mill',
  'B5-A10': 'parking-lot', 'B5-A23': 'the-pit', 'B5-A27': 'boiler-room', 'B5-A35': 'oval-office', 'B5-A36': 'banyan-ring',
  'B5-B01': 'rooftop-helipad', 'B5-B11': 'swamp', 'B5-C09': 'sewer-pit', 'B5-C20': 'stairs', 'B5-C21': 'lobby',
  'B5-C22': 'hallway', 'B5-C23': 'lobby', 'B5-C24': 'white-house-lawn', 'B5-C29': 'boiler-room', 'B5-I02': 'graveyard',
  'B5-I12': 'executive-vault', 'B5-I23': 'loading-dock',
  'B6-A01': 'strip-club', 'B6-A02': 'desert', 'B6-A03': 'swamp', 'B6-A05': 'dungeon', 'B6-B02': 'highway',
  'B6-B03': 'barroom', 'B6-B07': 'casino-roof', 'B6-C01': 'banyan-ring', 'B6-C03': 'street',
  'B7-I03': 'boardroom', 'B7-I04': 'server-farm', 'B7-I05': 'vip-skybox',
  'B4-24': 'museum', 'B4-N14': 'minefield', 'B4-N16': 'sea-cave',
};
function storyModeBrawl(segmentId, arenaId, participants) {
  const resolved = arenaId || STORY_SEGMENT_ARENAS[segmentId];
  if (!resolved) throw new Error(`storyModeBrawl: no arena given and no mapped arena for segment ${segmentId} — pass any choosable arenaId; none is refused`);
  return playBrawl({ arenaId: resolved, mode: 'Story', segmentId, storyRef: segmentId, participants });
}
function careerBrawl(arenaId, participants) { return playBrawl({ arenaId, mode: 'Career', participants }); }
function universeBrawl(arenaId, participants) { return playBrawl({ arenaId, mode: 'Universe', participants }); }
function exhibitionBrawl(arenaId, participants) {
  // Exhibition never persists, even if a caller passes persist: true.
  const r = playBrawl({ arenaId, mode: 'Exhibition', participants, persist: true });
  r.persistent = false; r.persistedChanges = [];
  return r;
}
function pickerState(mode) {
  if (mode && !MODES.includes(mode)) throw new Error(`Unknown mode: ${mode}`);
  return { version: VERSION, mode: mode || null, total: ARENAS.length, choosable: ARENAS.length, refused: 0, arenas: listArenas().map((a) => ({ id: a.id, name: a.name, setting: a.setting, ring: a.ring, crowd: a.crowd, isStandIn: a.isStandIn, geometryKind: a.geometryKind, modesAllowed: a.modesAllowed })) };
}

module.exports = {
  VERSION, MODES, PERSISTENT_MODES, ARENAS, STORY_SEGMENT_ARENAS,
  listArenas, getArena, isChoosable, arenasForMode, searchArenas,
  validateArena, validateAll, buildStandInStage, playBrawl,
  storyModeBrawl, careerBrawl, universeBrawl, exhibitionBrawl, pickerState,
};
