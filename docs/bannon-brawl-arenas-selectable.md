# Bannon — Brawl Arenas Selectable (no refusals)

Owner order 2026-11-22: anything that had no 3D set must NOT be refused. Every brawl/backstage setting is now a selectable arena/stage in Bannon.

## What landed

- Branch: muse/brawl-arenas-2026-11-22 (from muse/web-upgrade at fae70b2f, merge of PR #404)
- Commit: 01b9f9e4d348b156e6e6b96e081e390c8973914d — "Brawl Arenas: selectable picker brick (48 arenas, 24 owner settings, tests 22/22)"
- PR #408, "Brawl Arenas: selectable picker brick (48 arenas)", base muse/web-upgrade
- MERGED, merge commit 65c1041c6c46c0ff677d526250d40b9210153d12. Verified after merge: both files present on muse/web-upgrade (BANNON_BRAWL_ARENAS.js blob SHA 32399fa9).
- Files landed (2, new directory tools/brawl-arenas/):
  - tools/brawl-arenas/BANNON_BRAWL_ARENAS.js (31,457 B)
  - tools/brawl-arenas/BANNON_BRAWL_ARENAS.test.cjs (10,622 B)
- Note: muse/web-upgrade advanced mid-task (PR #405 merged, new head 24480739); branch merged one commit behind base, no conflicts.
- No sources inventory or selectable record was landed in that PR because neither file existed at landing time; this record is the workspace copy.

## The picker brick

- 48 arenas choosable, 0 refused. All 24 owner-named settings plus 24 more from the combat/matches files.
- Every entry: id, name, setting, book source with ref, ring true/false, weapons list, crowd on/off, lighting rig, collision bounds, all four modes allowed (Story, Career, Universe, Exhibition).
- Only banyan-ring and tower-of-babel have ring true; other 46 are ringless, as in the books.
- playBrawl returns a playable-headless result for every arena in every mode — deterministic procedural stand-in stage (floor, 4 bounds walls, 2 primitives per prop, plus a ring only where ring is true), lighting, collision bounds, weapons.
- storyModeBrawl wires 50 known book segments to their book arena (e.g. B5-A35 to oval-office, B6-A01 to strip-club, B6-A02 to desert, B5-A27 to boiler-room, B5-A36 to banyan-ring, B6-A05 to dungeon, B6-B07 to casino-roof); any choosable arena accepted as override.
- careerBrawl, universeBrawl, exhibitionBrawl wrap the same picker per mode.
- Exhibition does NOT persist changes — enforced even if persist is requested; Story, Career, Universe persist the brawl result.
- Tests: 22 pass, 0 fail (node --test, dependency-free node:test only); node --check clean.
- Files in workspace: ~/workspace/bannon-brawl-arenas/BANNON_BRAWL_ARENAS.js and BANNON_BRAWL_ARENAS.test.cjs; short record ~/workspace/bannon-brawl-arenas-brick.md.

## Honesty: stand-in vs real geometry

- Real 2K26 arena GLB in hand: 0 of 48. Every entry has glb null, glbPath null, realGeometry false, isStandIn true. No 2K26 file path was invented (a test fails the brick if one is added).
- Closest to real, still not a GLB: The Pit alone is canon-spec (canon_the_pit.json in hand per the combat file); locker-room, parking-lot and street are island-spec (named in the Island brick's 30 walkable zones, in hand, not live); backstage and hallway are transition-only (only the 2K26 backstage-to-parking-lot-to-crowd transition system is recorded as existing); other 42 are plain stand-in.
- Explicitly NOT in hand anywhere: no Tekken stage geometry, no VPW2 arena geometry, no Wrestling Empire geometry, no TNA arena GLB (topology blocked), no 2K14/2K19 arena geometry.

## Per-setting source (from ~/workspace/bannon-brawl-arenas-sources.md, 179 lines, ~60 settings)

- Backstage — 2754 Goldberg Backstage .mcd (7.70 MB, 59 textures, whole backstage room) + env_backstage preset + 2K26 C08 transitions. Exact-generic; stand-in for Bannon's private quarters.
- Backstage quarters + corridor + water tank — Goldberg room + tevy Boiler Room tank + 4412 Large Door GLB in hand. Stand-in; deep-sink variant still to build.
- Warehouse — tevy Abandoned Warehouse Interior v2 + Steel Warehouse v2 (both HEAD-verified CC0) + 2K crates/pallets/dumpster/barrels/container-doors .mcds. Exact shape class.
- Parking lot — env_parking + Island parking zone (design, PR #196) + Truck 316, SUV, Audi, sports car, sedan, limo, ambulance .mcds. Exact-generic.
- Parking garage — env_parking + garage door, elevator, parking-lot glass .mcds + vehicles. Stand-in; multi-level structure to build.
- Locker room — Island locker-room zone (design, not live) + Goldberg lockers. Stand-in until Island brick lands.
- Desert (I-10 Arizona) — Shuriken Desert Ruins kit (25 free GLBs) + Oasis Desert theme. Stand-in, low-poly style; Drop Ship pod has no source.
- Strip club (Club Onyx) — Def Jam Face Club arena GLB, 7,719 tris, 85% textured. Stand-in (nightclub, not strip club); needs pole/stage + Onyx rebrand.
- Barroom (Doomsday Saloon) — Shuriken Wild West saloon kit + 2K barstools, barrels, table, bottles. Stand-in.
- Swamp / Bayou — Oasis Wetlands theme + tevy jungle-temple dressing. Stand-in; no bayou terrain in hand.
- Boiler room — tevy Boiler Room v1 (HEAD-verified CC0, boiler + tank + pipes + catwalk + ladder). Exact shape class.
- Office / Oval Office — in-hand office kit (podcast desk, office chair, laptop, monitor, contract, US flag .mcds). Stand-in; CGTrader "Oval Office" + RigModels listings found but licence/price/login NOT verified — lead only, not claimed free.
- White House lawn — RigModels "White House" listings (unverified, login-gated) + M4 Tank .mcd (the Tank itself), flag, ambulance. Stand-in; fountain has no source.
- Lobby (Slump Tower 2) — tevy Bank Lobby kit pieces (catalogue-listed, not HEAD-checked) + elevator, bench, vending machine, arena seats, stairs .mcds. Stand-in.
- Hallway / Gorilla Position — Goldberg shell + backstage double door, doors, elevator, 0032–0034 stairs .mcds. Exact-generic.
- Casino roof (Sky-Pad, 60 stories) — Face Club arena + disco ball, light rig, fog cannon, Austin glass wall (skylight) .mcds. Stand-in; roof + casino interior to build.
- Dungeon (Hart Dungeon) — casket GLB in hand (1,030 tris), tombstone, candle wall, chain-link fence, steel cage .mcds in a dark shell. Stand-in; no dungeon room in hand.
- Temple (JPCW dojo, Mayan, Boyle Heights) — tevy Jungle Temple kit (ruin wall HEAD-verified) + Shuriken Jungle Temple kit (stepped pyramid) + medallion/throne/snake .mcds. Stand-in for dojo; exact shape class for Mayan pyramid.
- Banyan ring — NO geometry anywhere. BUILD NEW (story file says so); needs a banyan-tree GLB source + mud/root terrain.
- Museum — tevy warehouse as gallery shell + glass case, casket, throne, awards, medallion .mcds. Stand-in; "The Spire" sculpture to build.
- Ruins (Layer 2) — tevy ruin walls/columns/rubble + Shuriken Desert Ruins + brick/pallet/fence .mcds. Stand-in; flooded-ruins water plane to build.
- Bridge (chasm) — metal support scaffold, ladders, riser, fence .mcds + tevy ruin platform. Stand-in; chasm span to build.
- Graveyard — Kenney Graveyard Kit (90 models, CC0, page HEAD-verified) + tombstone, casket GLB, candle wall. Exact shape class.
- Scaffold / crane — scaffold + ladders .mcds + TLC 2009 .cak (143 MB) + GM Construct .cak (24 MB, construction site). Stand-in; 200-ft crane boom not in hand (GM Construct extraction or vinish crane truck closest).
- Street (Shibuya) — env_city + Island street zone + pedestrian sign, trash can, dumpster, SUV/Audi, safety-cone GLB. Stand-in; Shibuya markings need retexture.
- Hospital room — vinish Hospital Room kit (listing-verified) + stretcher, wheelchair, ambulance .mcds. Stand-in.
- Hotel suite — lobby/office kit + comfortable chair, bench, desk light. Stand-in; no hotel bed in hand.
- Exit ramp / ringside / Gorilla — 2K26 ring kit live + arena seats, announce tables, stretcher, stairs, light rig. Exact-generic.
- Concrete Catacombs — tevy boiler room shell + fence, steel cage, casket, candle wall. Stand-in.
- Building side — GM Construct .cak + scaffold, brick. Stand-in.
- Suspended ring / tilting platform / electrified grids — ring kit + WarGames cage, HIAC (pick one of 2065/66/67), Chamber, scaffold. Parts exact; rigging to build.
- Tower of Babel — WarGames cage + HIAC + Chamber + ladders + scaffold; arena itself has no record. BUILD NEW.
- JPCW HQ 5th floor / Archives command centre — office kit + monitors, laptops, distribution board. Stand-in.
- Loading dock / equipment closet — Goldberg shell + container doors, crates, carts, cardboard boxes, cone GLB. Stand-in; forklift has NO source in the 819.
- CEO offices / car garage — office kit + garage door, sedan, sports car, limo, SUV. Stand-in.
- Server farm — vinish Computer/server models + distribution board, monitors, laptops. Stand-in; no server-rack prop in the 819.
- VIP skybox — arena seats + Austin glass wall + light rig. Stand-in.
- Boardroom — MOB table / table GLB as mahogany table + office chairs, monitor (flat-screen), contract. Stand-in.
- Basement fight club — tevy boiler room + Fab PSX boiler-room sampler (10 free props) + fence, barrels. Stand-in.
- Sewer pit — tevy boiler-room pipes/tank + steam pipe, fence, barrels + water plane to build. Stand-in.
- Steel mill / industrial zone — Grab3D Power Plant CC0 (20,930 tris) + tevy boiler room + scaffold/pipes. Stand-in; conveyor/Crusher to build.
- VIP lounge — Face Club arena (7,719 tris) + comfortable chair, disco ball, light rig. Stand-in.
- JPCW Castle / Dojo — tevy temple kit + env_gym + gym bag. Stand-in.
- Slaughterhouse crypts/runway — Kenney crypt kit + casket GLB + Face Club as runway shell. Stand-in.
- The Pit (cooling tower) — canon_the_pit.json IN HAND in repo (Unreal, not web build) + Grab3D Cooling Tower model. Exact per canon spec; 3D to build.
- Citadel / Neon Olympus / Sanctuary — 17 presets + Rev/ERAS arena profiles + Colosseum .cak (277 MB) as large-arena shell stand-in. Profiles only until .cak extraction.
- Dynasty Tower Arena / roof / helipad — Rev profiles + WarGames cage, Chamber, scaffold, pyro/fog/light rigs. Stand-in; tower shell to build.
- The Peaks / floating arena — Colosseum shell stand-in + fog/light rigs. Stand-in.
- Waterfall basin / island jungle / sea cave / minefield — Labyrinth spec only + Shuriken/tevy jungle kits + Oasis Wetlands. Stand-in; waterfall, sea cave, mines to build (no mine prop anywhere).
- USS Liberty bridge/brig — ship wheel .mcd + monitors, laptop, door, fence + Shuriken Pirate Cove kit. Stand-in.
- Gilded Tower roof — build from Dynasty Tower shell + scaffold/light rig. Stand-in.
- Radio tower — GM Construct .cak + scaffold/light rig. Stand-in; no tower in hand.
- Executive vault — bank safe, laptop, monitor, distribution board + tevy bank-lobby pieces. Stand-in.
- Film/stunt set — Face Club stage shell + 4K cameras, production lights. Stand-in.
- Highway — env_city + SUV/Audi/limo/truck + safety-cone GLB. Stand-in.
- Slaughterhouse Philadelphia — warehouse row + crypt kit. Stand-in.
- King Fahd Stadium — Rev MSG profiles + arena seats. Stand-in; no King Fahd geometry.
- Performance Center — env_gym + ring kit + gym bag. Exact-generic.
- Boston — ERAS Boston Garden 88 arena profile. Stand-in (profile only).
- Red Carpet / Platinum Theater — Face Club shell + Hollywood star door, disco ball, limo. Stand-in; Humvee has no source.
- MSG sub-basement — tevy boiler room. Stand-in.
- Iron Citadel courtyard / God Tier / Archive — Citadel/Archives rows + benches, vending machine, medallion, throne. Stand-in.
- Jail — env_jail preset + fence, steel cage. Exact-generic.
- Gym/training — env_gym preset + gym bag, weight belt. Exact-generic.

## The other 24 arenas in the picker (from combat/matches files)

Sewer pit, steel mill, jungle, concrete catacombs, Tower of Babel apex, hotel suite, hospital room, server farm, boardroom, VIP skybox, loading dock, basement fight club, highway, The Pit, rooftop/helipad, stairs, courtyard, dojo, waterfall basin, minefield, sea cave, executive vault, MSG sub-basement, radio tower — all choosable, all stand-in, sources as above.

## Still blocked, in plain words

- No real 2K26 arena GLB in hand for any brawl setting (0 of 48). The picker is procedural stand-in geometry + lighting + collision, not real game geometry. Real geometry needs VM mcd2glb of ~25 highest-value .mcds, then measure/decimate/WebP.
- .cak extraction still pending, smallest-first: GM Construct 24 MB, HIAC 2009, Colosseum, Rev Pack, ERAS (RAR5 re-check). That unlocks GM Construct construction site, TLC 2009 scaffold, Colosseum shell, Rev/ERAS profiles.
- Banyan ring and Tower of Babel: BUILD NEW, no geometry anywhere.
- Oval Office / White House listings (CGTrader / RigModels): licence/price/login NOT verified — live-browser check needed, do not treat as free until checked. Subagent cannot browse; parent lane needed.
- Forklift, Humvee, server rack, mine prop, Drop Ship pod, fountain, hotel bed, dungeon room, casino interior, chasm span, flooded-ruins water plane, waterfall/sea-cave water: no source in hand, build-new queue.
- Binaries: none for this batch, so nothing queued for a git-authed machine/VM from this lane — but any real GLB/PNG landed later cannot go through the connector (text-only).
- /tmp on the sandbox VM is 100% full (512M tmpfs, other lanes' scratch e.g. /tmp/weapons-src 361M) — landing lane's first sync-record write failed on that; recovered by writing into ~/workspace.
- Not live/playable in the game yet: brick is merged to muse/web-upgrade, not appended to the engine, not in the playable build, not on main. Append + deploy + fresh phone census still owed.
