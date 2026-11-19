#!/usr/bin/env node
// export_web_arenas.cjs — preserves every custom arena the legacy web build constructs as an Unreal
// arena-creator definition (unreal/Content/Data/Arenas/<id>.json, schema = FBannonArenaSpec in
// unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h).
//
// Source of truth for the legacy values is BANNON_v150.html itself: ARENA_PRESETS, PROMO_VIBES, ARENAS,
// BANNON_ENVIRONMENTS ENVS and the Universe economy VENUES are read straight out of the file and
// evaluated, so the JSON can be regenerated if the web arenas change. Real-world sizes (cm) come from
// the tables below; each one cites its source in docs/arenas/ARENA_CREATOR_DESIGN.md.
//   node tools/arenas/export_web_arenas.cjs            (writes the JSON)
//   node tools/arenas/export_web_arenas.cjs --check    (exits 1 if the committed JSON is stale)
const fs = require('fs'); const path = require('path'); const vm = require('vm');
const ROOT = path.resolve(__dirname, '..', '..');
const HTML = fs.readFileSync(path.join(ROOT, 'BANNON_v150.html'), 'utf8');
const OUT = path.join(ROOT, 'unreal', 'Content', 'Data', 'Arenas');
const CHECK = process.argv.includes('--check');

function grabObject(startMarker){
  const i = HTML.indexOf(startMarker); if (i < 0) throw new Error('marker not found: ' + startMarker);
  const open = HTML.indexOf('{', i + startMarker.length - 1);
  let depth = 0, j = open, inStr = null;
  for (; j < HTML.length; j++){
    const c = HTML[j];
    if (inStr){ if (c === '\\'){ j++; continue; } if (c === inStr) inStr = null; continue; }
    if (c === '"' || c === "'" || c === '`'){ inStr = c; continue; }
    if (c === '/' && HTML[j+1] === '/'){ j = HTML.indexOf('\n', j); continue; }
    if (c === '{') depth++; else if (c === '}'){ depth--; if (depth === 0) break; }
  }
  return vm.runInNewContext('(' + HTML.slice(open, j + 1) + ')');
}
function grabArray(re){ const m = HTML.match(re); if (!m) throw new Error('array not found ' + re); return vm.runInNewContext(m[1]); }

const PRESETS = grabObject('window.ARENA_PRESETS = window.ARENA_PRESETS || {');
const VIBES   = grabObject('window.PROMO_VIBES = window.PROMO_VIBES || {');
const THEMES  = grabArray(/const ARENAS = (\[[^\]]*\]);/);
const ENVS    = grabArray(/const ENVS = (\[[\s\S]*?\n  \]);/);
const VENUES  = grabArray(/const VENUES=(\[ *\{name:[\s\S]*?\} *\]);/);
const hex = n => '#' + ('000000' + (n >>> 0).toString(16)).slice(-6);

// ── real-world dimension tables (cm) ─────────────────────────────────────────────────────────────
// 20ft ring: 609.6 inside ropes, 30.5 apron, 101.6 mat, ropes 18in apart with the top rope 8ft off the
// floor → 50.8 / 96.5 / 142.2 above the mat. 18ft ring (WCW/ECW/ROH/Impact): 548.6, 36in mat, top rope
// 7ft off the floor, 16in spacing → 40.8 / 81.4 / 122.0. 16ft: the WWE tent-tour ring.
const RING = {
  20: { insideRopesCm: 609.6, matHeightCm: 101.6, ropeHeightsCm: [50.8, 96.5, 142.2], postHeightAboveMatCm: 152.0 },
  18: { insideRopesCm: 548.6, matHeightCm: 91.4,  ropeHeightsCm: [40.8, 81.4, 122.0], postHeightAboveMatCm: 132.0 },
  16: { insideRopesCm: 487.7, matHeightCm: 76.2,  ropeHeightsCm: [40.8, 81.4, 122.0], postHeightAboveMatCm: 132.0 },
};
// Venue shell classes. Stadium stage = WrestleMania 26 (120ft wide, 8ft high); Arena stage = the 2012
// WWE live-event set (40ft wide x 20ft tall); smaller classes scale down. Design values are marked so in
// the design doc.
const SHELL = {
  Stadium:   { cap: 42000, floor: [9000, 7000], ceil: 4500, deck: [3658, 244, 1200], dist: 3600, tron: [1676, 762], tronZ: 500, mini: 4, miniSz: [800, 450], miniLat: 1300, rampW: 488, hung: true,  ceilLights: 12, tiers: 5, ribbons: true },
  Arena:     { cap: 15000, floor: [6000, 4500], ceil: 3000, deck: [1219, 122, 610],  dist: 2400, tron: [1067, 600], tronZ: 400, mini: 2, miniSz: [600, 340], miniLat: 900,  rampW: 366, hung: true,  ceilLights: 8,  tiers: 3, ribbons: true },
  Hall:      { cap: 2500,  floor: [3600, 2800], ceil: 1400, deck: [900, 91, 450],    dist: 1600, tron: [600, 340],  tronZ: 300, mini: 2, miniSz: [300, 170], miniLat: 620,  rampW: 300, hung: false, ceilLights: 4,  tiers: 2, ribbons: false },
  Dojo:      { cap: 600,   floor: [2400, 2000], ceil: 900,  deck: [600, 46, 300],    dist: 1100, tron: [420, 236],  tronZ: 220, mini: 2, miniSz: [240, 135], miniLat: 450,  rampW: 240, hung: false, ceilLights: 2,  tiers: 1, ribbons: false },
  Gym:       { cap: 800,   floor: [2600, 2200], ceil: 1000, deck: [600, 61, 300],    dist: 1100, tron: [420, 236],  tronZ: 220, mini: 2, miniSz: [240, 135], miniLat: 450,  rampW: 240, hung: false, ceilLights: 3,  tiers: 1, ribbons: false },
  Club:      { cap: 400,   floor: [2200, 1800], ceil: 700,  deck: [600, 61, 300],    dist: 1000, tron: [400, 225],  tronZ: 200, mini: 2, miniSz: [240, 135], miniLat: 420,  rampW: 240, hung: false, ceilLights: 2,  tiers: 1, ribbons: false },
  Warehouse: { cap: 800,   floor: [3000, 2400], ceil: 1100, deck: [700, 61, 350],    dist: 1200, tron: [480, 270],  tronZ: 240, mini: 2, miniSz: [240, 135], miniLat: 480,  rampW: 260, hung: false, ceilLights: 3,  tiers: 1, ribbons: false },
  Cathedral: { cap: 900,   floor: [3200, 2200], ceil: 1800, deck: [800, 91, 400],    dist: 1400, tron: [500, 280],  tronZ: 350, mini: 2, miniSz: [240, 135], miniLat: 520,  rampW: 280, hung: false, ceilLights: 2,  tiers: 1, ribbons: false },
  Backyard:  { cap: 600,   floor: [4000, 3000], ceil: 0,    deck: [500, 46, 250],    dist: 1000, tron: [360, 200],  tronZ: 180, mini: 2, miniSz: [200, 112], miniLat: 380,  rampW: 200, hung: false, ceilLights: 0,  tiers: 0, ribbons: false },
  Cage:      { cap: 15000, floor: [6000, 4500], ceil: 3000, deck: [1219, 122, 610],  dist: 2400, tron: [1067, 600], tronZ: 400, mini: 2, miniSz: [600, 340], miniLat: 900,  rampW: 300, hung: true,  ceilLights: 8,  tiers: 3, ribbons: true },
  Neon:      { cap: 3000,  floor: [3600, 2800], ceil: 1600, deck: [900, 91, 450],    dist: 1600, tron: [700, 394],  tronZ: 300, mini: 4, miniSz: [300, 170], miniLat: 600,  rampW: 300, hung: true,  ceilLights: 6,  tiers: 2, ribbons: true },
  Void:      { cap: 0,     floor: [2600, 2000], ceil: 0,    deck: [0, 0, 0],         dist: 0,    tron: [0, 0],      tronZ: 0,   mini: 0, miniSz: [0, 0],     miniLat: 0,    rampW: 0,   hung: false, ceilLights: 0,  tiers: 0, ribbons: false },
  Outdoor:   { cap: 0,     floor: [10000, 10000], ceil: 0,  deck: [0, 0, 0],         dist: 0,    tron: [0, 0],      tronZ: 0,   mini: 0, miniSz: [0, 0],     miniLat: 0,    rampW: 0,   hung: false, ceilLights: 0,  tiers: 0, ribbons: false },
};
// web preset.venue string → shell class
const VENUE_CLASS = { underground: 'Club', arena: 'Arena', stadium: 'Stadium', hall: 'Hall', dojo: 'Dojo', backyard: 'Backyard', cage: 'Cage', warehouse: 'Warehouse', gym: 'Gym', neon: 'Neon' };
const BARRICADE = { broadcast: 'Broadcast', guardrail: 'Guardrail', cage: 'Cage' };
const MOOD = { underground: 'Underground', arena: 'Arena', broadcast: 'Broadcast', strongstyle: 'StrongStyle', hijacked: 'Hijacked', festival: 'Festival', cold: 'Cold', shoot: 'Shoot', backyard: 'Backyard', mma: 'MMA', smoky: 'Smoky', indie: 'Indie', developmental: 'Developmental', cathedral: 'Cathedral', glam: 'Glam', neon: 'Neon' };

// ── per-arena design decisions: canon source, real-world parallel (from the PROMO_VIBES comments),
// ring size, overrides. Canon line refs point into canon/*.md (the book summaries).
const DESIGN = {
  BUC:      { ring: 20, shellOverride: 'Arena', canon: 'Bannon home promotion; Maime\'s "Underground" (canon/05a_book5_level99_part1.md:30)', parallel: 'gold-on-black flagship (owner mapping 2026-07-20)' },
  BANNON:   { ring: 20, canon: 'Core, Bannon\'s promotion (canon/04_book4_core_unlocked.md:49)', parallel: 'Bannon brand arena' },
  AWE:      { ring: 20, canon: 'AWE — Apex Wrestling Entertainment, Edwin J. Kennedy\'s promotion (canon/00_cast_and_world.md:114)', parallel: 'WWE + AEW mainstream apex' },
  JPCW:     { ring: 20, canon: 'JPCW — Japan Proresu Championship Wrestling, Stan "Honey" Combs (canon/00_cast_and_world.md:115)', parallel: 'NJPW — clean, prestige, tournament' },
  NWC:      { ring: 18, canon: 'NWC — The Vandal and Cassian Thorne (canon/03_book3_war_of_warped_corruption.md:31)', parallel: 'nWo Souled Out — dark, renegade' },
  LUCHA:    { ring: 20, canon: 'Lucha Libre circuit (canon/00_cast_and_world.md:116); El Jefe\'s underground lucha arena, Temple tag match (canon/06_book6_kayfabe_is_real.md:117)', parallel: 'AAA/CMLL — bright, masks, chaos' },
  RISING:   { ring: 20, canon: 'Strong Style; Masato Iida "The Shogun" (canon/05a_book5_level99_part1.md:13)', parallel: 'AJPW/NOAH — grueling epics' },
  MAPLE:    { ring: 20, canon: 'no direct book venue; Canadian JPCW assets (canon/00_cast_and_world.md:43,87)', parallel: 'Stampede — cold chain-wrestling' },
  IRONDOJO: { ring: 18, canon: 'Samurai Temple dojo, Territory Era (canon/05a_book5_level99_part1.md:40)', parallel: 'UWFi/Bloodsport — minimalist, no-frills' },
  SANDLOT:  { ring: 16, canon: 'no direct book venue', parallel: 'backyard — outdoor grass/dirt DIY' },
  OCTAGON:  { ring: 'octagon', canon: 'Jager\'s teenage MMA cage fights (canon/05a_book5_level99_part1.md:12)', parallel: 'UFC/Pride — the cage' },
  LEGACY:   { ring: 18, canon: 'Territory Era (canon/05a_book5_level99_part1.md:78)', parallel: 'NWA/Crockett — 80s smoky southern' },
  NETFED:   { ring: 18, canon: 'no direct book venue', parallel: 'GCW/internet indies — chaotic spot-fests' },
  PROVING:  { ring: 20, canon: 'no direct book venue', parallel: 'NXT/OVW — developmental drill' },
  STICKUP:  { ring: 18, shellOverride: 'Cathedral', canon: 'Stick-Up\'s Slaughterhouse cult (canon/05a_book5_level99_part1.md:24)', parallel: 'ECW-in-a-cathedral — grunge, cult heat' },
  HOLLYWOOD:{ ring: 20, canon: 'The Hollywood Wars (canon/05b_book5_level99_part2.md:4)', parallel: 'celebrity crossover spectacle' },
  SHINOBI:  { ring: 20, canon: 'Neon Olympus, Shinobi\'s Island (canon/05a_book5_level99_part1.md:5,44); Book 5 "Level 99"', parallel: 'FMW/Michinoku — neon deathmatch' },
};

// ── legacy measurements the web builders use (metres, web scale) — copied from buildArena /
// buildArenaStage so the rebuild can be compared against the original.
const WEB_SIZES = {
  ringDeck_m: '7.0 x 5.0 (BoxGeometry), deck height 0.85', ringPosts_m: 'RX 3.35 / RZ 2.35, post height 2.20',
  ropeHeights_m: '0.65 / 1.11 / 1.57 above mat (0.65 + h*0.46)', ropeRadius_m: '0.055',
  stage_m: '11 x 1.1 x 4.2 at z = -(ARENA_HALF_Z + 8.5)', titantron_m: '8.4 x 4.2 at y 5.6', miniTrons_m: '3.0 x 1.7 at x ±6.2, y 3.6',
  ramp_m: '2.6 wide, 7.5 long, LED edge strips', barricade_m: 'ring at HZ+5.0, 1.5 segments, corner radius 2.0, height 0.86',
  centerHungTron_m: '4 faces 3.2 x 1.8 at y 8.7 + torus frame r 2.4', truss_m: 'X+Z cross 15 long at y 9.4, 5 light cans',
  movingLights: '4 spot heads (accent, white, accent, #88aaff), sweep animated',
};

function part(id, color, extra){ return Object.assign({ partId: id, bEnabled: true, primaryColor: color }, extra || {}); }
function img(source, w, h){ return { source, nativeResolution: { x: w, y: h } }; }

function arenaFromPreset(key){
  const P = PRESETS[key], V = VIBES[key] || {}, D = DESIGN[key] || { ring: 20, canon: '', parallel: '' };
  const cls = D.shellOverride || VENUE_CLASS[P.venue] || 'Arena';
  const sh = SHELL[cls];
  const isCage = D.ring === 'octagon';
  const R = isCage ? null : RING[D.ring];
  const mood = MOOD[V.mood] || 'Arena';
  const bright = ['backyard', 'festival', 'glam'].includes(V.mood), dark = ['hijacked', 'cathedral', 'underground', 'smoky'].includes(V.mood);
  const acc = hex(P.accent), tron = hex(P.tron);
  const id = key.toLowerCase();
  return {
    _comment: `Generated by tools/arenas/export_web_arenas.cjs from BANNON_v150.html ARENA_PRESETS.${key} + PROMO_VIBES.${key}. Sizes in cm (real world).`,
    schemaVersion: 1,
    arenaId: id,
    displayName: P.name,
    branding: { promotionKey: key, label: P.label, tagline: V.tagline || '', accent: acc, tron, barricade: hex(P.barricade), ramp: hex(P.ramp), background: hex(V.bg != null ? V.bg : 0x0a0a10), realWorldParallel: D.parallel },
    canon: { source: D.canon, notes: '', bCanonOnly: false },
    venue: { size: cls, shellId: cls.toLowerCase(), capacity: sh.cap, floorSizeCm: { x: sh.floor[0], y: sh.floor[1] }, ceilingHeightCm: sh.ceil, floorColor: '#2a1a14', backgroundColor: hex(V.bg != null ? V.bg : 0x0a0a10), bIndoor: cls !== 'Backyard' },
    stage: { bEnabled: true, templateId: `${cls.toLowerCase()}_${id}`, deckSizeCm: { x: sh.deck[0], y: sh.deck[1], z: sh.deck[2] }, distanceFromRingCm: sh.dist,
      header: part('header', acc, { image: img(`gen:apron(${P.label})`, 1024, 256), emissive: 0.3 }),
      walls: [part('wall_l', '#0a0a0e', { image: img(`gen:tron(${P.label},${V.tagline || ''})`, 1024, 512), led: 'AlwaysCustom' }), part('wall_r', '#0a0a0e', { image: img(`gen:tron(${P.label},${V.tagline || ''})`, 1024, 512), led: 'AlwaysCustom' })],
      panels: [], entrancePortal: part('portal_pillars', acc, { emissive: 1.2 }), deck: part('deck', hex(P.ramp)) },
    titantron: { bEnabled: true, screenSizeCm: { x: sh.tron[0], y: sh.tron[1] }, bottomHeightCm: sh.tronZ,
      screen: part('titantron', tron, { image: img(P.screen || `gen:tron(${P.label},${V.tagline || ''})`, 1024, 512), led: 'ShowMovie' }), frame: part('frame', '#0a0a0e', { emissive: 0.15 }), label: P.label, tagline: V.tagline || '' },
    miniTrons: { count: sh.mini, screenSizeCm: { x: sh.miniSz[0], y: sh.miniSz[1] }, lateralOffsetCm: sh.miniLat, bottomHeightCm: Math.round(sh.tronZ * 0.6),
      screen: part('minitron', tron, { image: img(`gen:tron(${P.label},${V.tagline || ''})`, 1024, 512), led: 'ShowMovie' }), bCenterHung: sh.hung, centerHungFaceCm: { x: 640, y: 360 }, centerHungHeightCm: 1500 },
    ramp: { bEnabled: true, widthCm: sh.rampW, heightAtStageCm: sh.deck[1], heightAtRingCm: 30, gapToApronCm: 180,
      surface: part('ramp', hex(P.ramp)), ledEdges: part('ramp_led', acc, { emissive: 1.2 }), sideParts: [] },
    ring: isCage ? {
      shape: 'Octagon', insideRopesCm: 914.4, apronWidthCm: 0, matHeightCm: 91.4, ropeHeightsCm: [], ropeType: 'Fence', fenceHeightCm: 175.3, postDiameterCm: 15.2, postHeightAboveMatCm: 175.3,
      posts: part('cage_posts', '#1a1d22', { secondaryColor: acc }), mat: part('mat', '#d8d8d4', { image: img('gen:mat(OCTAGON)', 1024, 1024) }),
      aprons: { Stage: part('apron_stage', '#07070b', { image: img(`gen:apron(${P.label})`, 1024, 256) }), Hardcam: part('apron_hardcam', '#07070b', { image: img(`gen:apron(${P.label})`, 1024, 256) }), Announce: part('apron_announce', '#07070b'), Crowd: part('apron_crowd', '#07070b') },
      steelSteps: part('steps', '#5a5f66'), turnbucklePads: part('pads', acc, { bEnabled: false }), ledApron: part('led_apron', acc, { bEnabled: false }), postLed: part('post_led', acc, { bEnabled: false })
    } : {
      shape: 'FourSided', insideRopesCm: R.insideRopesCm, apronWidthCm: 30.5, matHeightCm: R.matHeightCm, ropeHeightsCm: R.ropeHeightsCm, ropeDiameterCm: 3.2, ropeType: 'TapedRope',
      ropeColorBySide: { Stage: acc, Hardcam: acc, Announce: acc, Crowd: acc }, ropeColorByTier: [],
      postDiameterCm: 15.2, postHeightAboveMatCm: R.postHeightAboveMatCm,
      posts: part('posts', '#888894'), postLed: part('post_led', acc, { emissive: 0.6, led: 'AlwaysCustom' }), turnbucklePads: part('pads', acc), bSingleCornerPad: false,
      mat: part('mat', '#2c2420', { secondaryColor: acc, image: img('assets/ring/bannon_mat_logo.png', 1024, 1024) }),
      aprons: { Stage: part('apron_stage', '#07070b', { secondaryColor: acc, image: img(`gen:apron(${P.label})`, 1024, 256) }), Hardcam: part('apron_hardcam', '#07070b', { secondaryColor: acc, image: img(`gen:apron(${P.label})`, 1024, 256) }), Announce: part('apron_announce', '#07070b', { secondaryColor: acc, image: img(`gen:apron(${P.label})`, 1024, 256) }), Crowd: part('apron_crowd', '#07070b', { secondaryColor: acc, image: img(`gen:apron(${P.label})`, 1024, 256) }) },
      ledApron: part('led_apron', acc, { emissive: 0.05 }), steelSteps: part('steps', '#5a5f66'), fenceHeightCm: 0
    },
    ringside: { barricadeStyle: BARRICADE[P.barricadeStyle] || 'Broadcast', barricadeDistanceFromRingCm: 244, barricadeHeightCm: P.barricadeStyle === 'cage' ? 183 : 107, barricadeCornerRadiusCm: 200, barricadeSegmentCm: 150, bBreakableCorners: true,
      barricade: part('barricade', hex(P.barricade), { secondaryColor: acc }), barricadeLed: part('barricade_led', acc, { bEnabled: P.barricadeStyle === 'broadcast', emissive: 1.0 }),
      floorMat: part('floor_mat', '#141418'), layout: cls === 'Backyard' ? 'None' : 'AnnounceAndTimekeeper', announceTableCount: cls === 'Stadium' ? 2 : 1,
      announceTable: part('announce_table', '#16161a'), announceTableCover: part('announce_cover', acc, { image: img(`gen:apron(${P.label})`, 1024, 256) }), fence: part('fence', '#20242a', { bEnabled: false }) },
    lighting: { mood,
      ceiling: { color: '#fff5e0', intensityLumens: 40000, count: sh.ceilLights, heightCm: Math.max(sh.ceil - 100, 600), coneDeg: 40, bMoving: false, bCastShadows: false },
      ring:    { color: '#fff5e0', intensityLumens: 60000, count: 5, heightCm: Math.min(Math.max(sh.ceil - 300, 900), 1400), coneDeg: 28, bMoving: false, bCastShadows: true },
      stage:   { color: acc, intensityLumens: 30000, count: 1, heightCm: 800, coneDeg: 30, bMoving: false, bCastShadows: false },
      rim:     { color: acc, intensityLumens: 25000, count: 4, heightCm: 900, coneDeg: 20, bMoving: true, bCastShadows: false },
      bLightingTruss: cls !== 'Backyard',
      hueShift: 0, fog: cls === 'Backyard' ? 0.05 : (dark ? 0.45 : 0.2), contrast: dark ? 1.15 : 1.0, saturation: V.mood === 'festival' || V.mood === 'neon' ? 1.2 : 1.0,
      ambientIntensity: bright ? 0.85 : dark ? 0.32 : 0.55, ambientColor: V.mood === 'cathedral' ? '#552222' : V.mood === 'backyard' ? '#bfd0a0' : '#ffffff',
      fogColor: hex(V.bg != null ? V.bg : 0x0a0a10), mobileDynamicLightBudget: 4 },
    crowd: { bEnabled: true, density: 0.85, seatingTiers: sh.tiers, firstRowDistanceFromBarricadeCm: 122,
      palette: ['#9a1a1a','#1a3a8a','#7a5a10','#1a1a2a','#5a1a5a','#1a5a3a','#6a3a10','#2a2a6a','#aa2222','#224488','#886600','#228844'],
      signFrequency: 0.1, phoneLightFrequency: 0.05, crowdWeapons: ['chair', 'sign'], bStanding: ['Club', 'Backyard', 'Warehouse'].includes(cls) },
    signage: { bRibbonBoards: sh.ribbons, ribbonHeightCm: 90, ribbon: part('ribbon', acc, { image: img(`gen:ribbon(${P.label})`, 1024, 128), led: 'AlwaysCustom' }), banners: [], apronSkirtText: P.label },
    props: [],
    legacyWeb: { file: 'BANNON_v150.html', builder: 'buildArena + buildArenaStage', presetKey: key, themeIndex: 0, screenshot: `docs/arenas/img/preset_${id}_wide.jpg`,
      values: Object.assign({ name: P.name, accent: hex(P.accent), tron: hex(P.tron), barricade: hex(P.barricade), ramp: hex(P.ramp), screen: String(P.screen), label: P.label, barricadeStyle: P.barricadeStyle, venue: P.venue,
        tagline: String(V.tagline || ''), mood: String(V.mood || ''), bg: hex(V.bg || 0), ringScreenshot: `docs/arenas/img/preset_${id}_ring.jpg` }, WEB_SIZES) },
  };
}

// The three base ring themes (ARENAS[] → arenaIdx). They are the ring look under whichever preset is
// active (default BUC); preserved as their own arenas because the Universe venue list uses them.
const THEME_DEF = [
  { id: 'fire_pit',  accent: 0xff4500, floor: 0x2a1a14, mat: '#2c2420', fog: 0x0a0503, bg: 0x080402, mood: 'Fire', size: 'Arena' },
  { id: 'ice_cage',  accent: 0x00bbff, floor: 0x223344, mat: '#1e2830', fog: 0x05101a, bg: 0x040c14, mood: 'Ice',  size: 'Arena' },
  { id: 'void_dojo', accent: 0x9966ff, floor: 0x111122, mat: '#0c0a18', fog: 0x05030f, bg: 0x04020a, mood: 'Void', size: 'Void' },
];
function arenaFromTheme(i){
  const T = THEME_DEF[i], name = THEMES[i];
  const base = arenaFromPreset('BUC');
  const acc = hex(T.accent);
  base._comment = `Generated by tools/arenas/export_web_arenas.cjs from BANNON_v150.html ARENAS[${i}] ('${name}') — buildArena() theme ${i}, under the default BUC preset. Sizes in cm.`;
  base.arenaId = 'theme_' + T.id; base.displayName = name;
  base.branding = Object.assign({}, base.branding, { promotionKey: 'BUC', accent: acc, background: hex(T.bg), realWorldParallel: 'Bannon base ring theme' });
  base.canon = { source: 'web build base stage (no book venue)', notes: 'Universe BASE venue ' + i, bCanonOnly: false };
  base.venue.floorColor = hex(T.floor); base.venue.backgroundColor = hex(T.bg);
  base.ring.mat.primaryColor = T.mat; base.ring.mat.secondaryColor = acc; base.ring.turnbucklePads.primaryColor = acc;
  Object.keys(base.ring.ropeColorBySide).forEach(k => base.ring.ropeColorBySide[k] = acc);
  base.lighting.mood = T.mood; base.lighting.fogColor = hex(T.fog); base.lighting.rim.color = acc;
  base.legacyWeb = { file: 'BANNON_v150.html', builder: 'buildArena', presetKey: 'BUC', themeIndex: i, screenshot: `docs/arenas/img/theme_${i}_${T.id}_wide.jpg`,
    values: Object.assign({ theme: name, accentCol: acc, floorCol: hex(T.floor), matBase: T.mat, fog: hex(T.fog), background: hex(T.bg), ringScreenshot: `docs/arenas/img/theme_${i}_${T.id}_ring.jpg` }, WEB_SIZES) };
  if (T.id === 'void_dojo'){
    // voidd: buildArenaStage is skipped, the ring GLB is not loaded, floating cubes replace the crowd
    base.venue.size = 'Void'; base.venue.shellId = 'void'; base.venue.capacity = 0; base.venue.bIndoor = false;
    base.stage.bEnabled = false; base.titantron.bEnabled = false; base.miniTrons.count = 0; base.miniTrons.bCenterHung = false; base.ramp.bEnabled = false;
    base.ringside.barricadeStyle = 'None'; base.ringside.layout = 'None'; base.crowd.bEnabled = false; base.signage.bRibbonBoards = false; base.lighting.bLightingTruss = false;
    base.lighting.ambientIntensity = 0.35;
    // the void ring is the bare elevated deck: no ropes, posts or turnbuckles are visible in the web build
    base.ring.ropeType = 'None'; base.ring.ropeHeightsCm = []; base.ring.ropeColorBySide = {};
    base.ring.posts.bEnabled = false; base.ring.postLed.bEnabled = false; base.ring.turnbucklePads.bEnabled = false; base.ring.steelSteps.bEnabled = false;
    base.props = [];
    base.legacyWeb.values.voidNotes = 'buildArenaStage skipped; loadRing3D returns for arenaIdx 2; floating emissive cubes animate in crowdMeshes';
  }
  return base;
}

// Non-arena environments (BANNON_ENVIRONMENTS.ENVS) — roam spaces the Universe can book a show into
// (VENUE_RX matches GYM / LOT / YARD). No ring in the web build; preserved with ring.shape None.
function arenaFromEnv(E){
  const id = 'env_' + E.id.toLowerCase();
  const props = (E.props || []).map((p, k) => ({ propId: `${p[0]}_${k}`, source: `assets/models/env/mdickie/city_props/${p[0]}.glb`, locationCm: { x: Math.round(p[2] * 100), y: Math.round(p[1] * 100), z: 0 }, yawDeg: 0, scale: 1, bPhysics: false }));
  (E.glbTiles || []).forEach((t, k) => { if (E.glb) props.push({ propId: `tile_${k}`, source: E.glb, locationCm: { x: Math.round(t[2] * 100), y: Math.round(t[0] * 100), z: 0 }, yawDeg: 0, scale: 1, bPhysics: false }); });
  const off = part('none', '#000000', { bEnabled: false });
  return {
    _comment: `Generated by tools/arenas/export_web_arenas.cjs from BANNON_v150.html BANNON_ENVIRONMENTS.ENVS '${E.id}'. Free-roam environment, no ring in the web build.`,
    schemaVersion: 1, arenaId: id, displayName: E.name,
    branding: { promotionKey: 'NONE', label: E.name.toUpperCase(), tagline: '', accent: '#ffffff', tron: '#ffffff', barricade: '#000000', ramp: '#000000', background: hex(E.wall || 0), realWorldParallel: 'MDickie-style roam environment' },
    canon: { source: E.id === 'JAIL' ? 'prison break / jailbreak (canon/04_book4_core_unlocked.md:38)' : 'web build environment', notes: '', bCanonOnly: false },
    venue: { size: E.id === 'GYM' || E.id === 'BACKSTAGE' || E.id === 'JAIL' ? (E.id === 'GYM' ? 'Gym' : 'Hall') : 'Outdoor', shellId: id, capacity: 0, floorSizeCm: { x: 10000, y: 10000 }, ceilingHeightCm: 0, floorColor: hex(E.color || 0x222222), backgroundColor: hex(E.wall || 0), bIndoor: ['GYM', 'BACKSTAGE', 'JAIL'].includes(E.id) },
    stage: { bEnabled: false }, titantron: { bEnabled: false }, miniTrons: { count: 0, bCenterHung: false }, ramp: { bEnabled: false },
    ring: { shape: 'None', ropeHeightsCm: [] },
    ringside: { barricadeStyle: 'None', layout: 'None', announceTableCount: 0, floorMat: off },
    lighting: { mood: 'Industrial', ceiling: { color: '#fff5e0', intensityLumens: 20000, count: 2, heightCm: 600, coneDeg: 50 }, ring: { color: '#fff5e0', intensityLumens: 20000, count: 1, heightCm: 900, coneDeg: 60 }, stage: { count: 0 }, rim: { count: 0 },
      bLightingTruss: false, fog: 0.3, ambientIntensity: 0.55, fogColor: hex(E.wall || 0), mobileDynamicLightBudget: 4 },
    crowd: { bEnabled: false }, signage: { bRibbonBoards: false, apronSkirtText: '' },
    props,
    legacyWeb: { file: 'BANNON_v150.html', builder: 'BANNON_ENVIRONMENTS.buildCurrent', presetKey: E.id, themeIndex: 0, screenshot: `docs/arenas/img/env_${E.id.toLowerCase()}.jpg`,
      values: { name: E.name, color: hex(E.color || 0), wall: hex(E.wall || 0), glb: String(E.glb || ''), glbScale: String(E.glbScale || ''), floor_m: '100 x 100 plane at y 0' } },
  };
}

// Canon venue from the books that the web build never built.
function canonPit(){
  const a = arenaFromPreset('NETFED');
  a._comment = 'Canon-only arena (not in the web build): The Pit, Jack Slade\'s Territory-Era promotion. Built from the NETFED warehouse baseline. Sizes in cm.';
  a.arenaId = 'canon_the_pit'; a.displayName = 'The Pit';
  a.branding = { promotionKey: 'PIT', label: 'THE PIT', tagline: 'KING OF THE PIT', accent: '#c0392b', tron: '#e67e22', barricade: '#1a1410', ramp: '#120e0a', background: '#0a0806', realWorldParallel: 'Death Valley Wrestling — pure work-rate / hardcore' };
  a.canon = { source: 'Book 5: Level 99 — Jack Slade founds The Pit in the Industrial Zone (Sector 3); King of the Pit tournament at the Cooling Tower (canon/05a_book5_level99_part1.md:35,55,82)', notes: 'Round 1: Triple X Pedigree onto the steel cable ropes (canon/05a_book5_level99_part1.md:83) → steel cable ropes.', bCanonOnly: true };
  a.venue.size = 'Warehouse'; a.venue.shellId = 'warehouse'; a.stage.templateId = 'warehouse_cooling_tower';
  a.ring.ropeType = 'SteelCable'; a.ring.ropeDiameterCm = 2.5;
  Object.keys(a.ring.ropeColorBySide).forEach(k => a.ring.ropeColorBySide[k] = '#2b2b2b');
  a.ringside.barricadeStyle = 'Guardrail'; a.lighting.mood = 'Industrial'; a.lighting.ambientIntensity = 0.32; a.lighting.fog = 0.5; a.lighting.fogColor = '#0a0806';
  a.titantron.label = 'THE PIT'; a.titantron.tagline = 'KING OF THE PIT'; a.signage.apronSkirtText = 'THE PIT';
  a.legacyWeb = { file: '', builder: 'none (canon only)', presetKey: '', themeIndex: 0, screenshot: '', values: {} };
  return a;
}

function venueShells(){
  const m = { 'The Armory': 'Hall', 'Civic Center': 'Arena', 'The Dome': 'Stadium', 'Backlot Yard': 'Backyard', 'Grand Arena': 'Arena', 'Underground Club': 'Club' };
  return VENUES.map(v => { const cls = m[v.name] || 'Arena', sh = SHELL[cls];
    return { _comment: 'Venue shell (FBannonVenueSlot) from BANNON_v150.html Universe economy VENUES. Generated.', size: cls, shellId: v.name.toLowerCase().replace(/\W+/g, '_'), displayName: v.name, capacity: v.cap,
      floorSizeCm: { x: sh.floor[0], y: sh.floor[1] }, ceilingHeightCm: sh.ceil, bIndoor: cls !== 'Backyard' }; });
}

const files = {};
Object.keys(PRESETS).forEach(k => { files[k.toLowerCase() + '.json'] = arenaFromPreset(k); });
THEMES.forEach((_, i) => { const a = arenaFromTheme(i); files[a.arenaId + '.json'] = a; });
ENVS.filter(e => e.id !== 'ARENA').forEach(e => { const a = arenaFromEnv(e); files[a.arenaId + '.json'] = a; });
files['canon_the_pit.json'] = canonPit();
venueShells().forEach(v => { files['venues/' + v.shellId + '.json'] = v; });
const index = { _comment: 'Index of every preserved arena. Generated by tools/arenas/export_web_arenas.cjs.', arenas: Object.keys(files).filter(f => !f.startsWith('venues/')).sort(), venues: Object.keys(files).filter(f => f.startsWith('venues/')).sort() };
files['_index.json'] = index;

let stale = 0;
for (const [rel, obj] of Object.entries(files)){
  const f = path.join(OUT, rel); const txt = JSON.stringify(obj, null, 2) + '\n';
  if (CHECK){ if (!fs.existsSync(f) || fs.readFileSync(f, 'utf8') !== txt){ console.log('stale', rel); stale++; } continue; }
  fs.mkdirSync(path.dirname(f), { recursive: true }); fs.writeFileSync(f, txt);
}
console.log(CHECK ? (stale ? `${stale} stale` : 'arena JSON up to date') : `wrote ${Object.keys(files).length} files to ${path.relative(ROOT, OUT)}`);
process.exit(stale ? 1 : 0);
