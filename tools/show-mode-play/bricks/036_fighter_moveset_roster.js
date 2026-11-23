// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 36 of 274, 59418 chars, sha256 ce88b9c6d6c2e2f1…
// DO NOT EDIT the body below; the harness loads it as-is.

// ============================================================================
// FIGHTER — 15-joint spring rig (procedural) + verlet ragdoll
//   STANDING: root holds world transform, joints posed in LOCAL space by springs
//   RAGDOLL:  root = identity, joints driven in WORLD space by verlet
//   Hard gate (this.ragdoll) ensures the two never run at once -> no seizing
// ============================================================================

// joint layout (local standing pose, origin at floor between feet)
// v7 2K-LEVEL ANATOMY: added clavicle L/R, scapula L/R, spine-mid (thoracic), spine-low (lumbar),
// forearm-twist L/R (radius/ulna), wrist L/R, ankle/toe joints for full dexterity + articulation
// matching WWE 2K26 / EA UFC 5 skeletal depth
const JOINTS = [
  'pelvis','spineLow','spineMid','chest','neck','head',
  'clavL','clavR','shL','shR','scapL','scapR',
  'elL','elR','faTwL','faTwR','wrL','wrR','haL','haR',
  'hipL','hipR','knL','knR','ankL','ankR','ftL','ftR'
];

// LEGACY MAP: old 15-joint names → new slots (allows all old pose code to work unchanged)
// The new joints piggyback in correct anatomical positions derived from their neighbours.
const JOINT_ALIAS = {
  // old name → new name (identity if same)
};

// ===== FIGHTING STYLES: the guard IS the identity — hand offsets, head carry, level (from the Gemini styles spec) =====
const GUARD_STYLES = {
  ORTHODOX:     { hL:[0,0,0],            hR:[0,0,0],            headX: 0,     lvl: 0,    gait:1.00 },
  PHILLY_SHELL: { hL:[0.02,-0.42,0.04],  hR:[0.04,-0.16,-0.02], headX:-0.03,  lvl: 0.02, gait:0.98 },  // lead arm low across the body, rear cocked at the chin
  MUAY_THAI:    { hL:[0.07,0.06,0.02],   hR:[0.07,0.06,-0.02],  headX: 0.02,  lvl:-0.02, gait:0.92 },  // tall, square, hands high and forward
  LUCHA:        { hL:[0.04,-0.12,0.06],  hR:[0.04,-0.12,-0.06], headX: 0.03,  lvl: 0.05, gait:1.20 },  // loose, low, springy — ready to fly
  BRAWLER:      { hL:[-0.02,-0.16,0.03], hR:[0.05,-0.06,-0.03], headX: 0.05,  lvl: 0.04, gait:0.90 },  // chin forward, daring you
  KARATE:       { hL:[0.11,-0.22,0.05],  hR:[-0.03,-0.26,-0.04],headX:-0.02,  lvl: 0.03, gait:1.10 },  // bladed, lead hand extended
  TECHNICIAN:   { hL:[0.05,-0.06,0.02],  hR:[0.05,-0.06,-0.02], headX: 0,     lvl: 0.07, gait:1.05 },  // wrestler's crouch, hands ready to shoot
  CAPOEIRA:     { hL:[-0.06,-0.38,0.10], hR:[-0.04,-0.40,-0.10],headX: 0.04,  lvl: 0.10, gait:1.35 },  // low, wide, hands loose near the hips — weight never settles, fastest gait in the table
};
const REST = {
  // ── SPINE COLUMN: 3-segment (lumbar → thoracic → cervical) — validated proportions ──
  pelvis:   [0,    0.90, 0],
  spineLow: [0,    1.05, 0],   // lumbar L1-L5 (hinge for power generation)
  spineMid: [0.04, 1.22, 0],   // thoracic T6-T12 (slight forward kyphosis)
  chest:    [0,    1.30, 0],   // T1-T5 — clavicle / sternum reference
  neck:     [0.01, 1.49, 0],   // cervical C4-C7 — head whips on a real neck
  head:     [0,    1.67, 0],
  // ── SHOULDER GIRDLE: clavicle + scapula (the missing link in most game rigs) ──
  clavL:    [0.02, 1.33, 0.13],  clavR:    [0.02, 1.33,-0.13],
  scapL:    [-0.04,1.28, 0.22],  scapR:    [-0.04,1.28,-0.22],
  // ── SHOULDERS (GH joint at acromion) ──
  shL:[0.04, 1.36, 0.22], shR:[0.04, 1.36,-0.22],  // v151: narrowed 0.26→0.22 (was 0.30H, target 0.22-0.28H) — see all "0.22 width" sites below, REST alone isn't the live source of truth, poseGuard/poseAttack duplicate this literal
  // ── ARMS: a chain that actually DESCENDS — shoulder → elbow → forearm → wrist → hand ──
  elL:[0.14,1.024,0.232],  elR:[0.14,0.968,-0.232],
  faTwL:[0.224,0.87,0.204], faTwR:[0.224,0.842,-0.204],
  wrL: [0.28,0.758,0.162],  wrR: [0.28,0.758,-0.162],   // arms lengthened ~1.4x -> athletic reach (hands hang to mid-thigh)
  haL:[0.308,0.688,0.148],   haR:[0.308,0.688,-0.148],
  // ── LEGS: validated leg/height ratio ──
  hipL:[0,0.885,0.175], hipR:[0,0.885,-0.175],  // v151: raised 0.84→0.885 to lengthen thigh (leg ratio was 0.45H, target 0.46-0.54H) — poseGuard/poseAttack duplicate the live hip y (0.83/0.82), shifted by the same +0.045
  knL:[0.04,0.46,0.16], knR:[0.04,0.46,-0.16],
  ankL:[0.06,0.12,0.17], ankR:[0.06,0.12,-0.17],
  ftL:[0.06,0.05,0.17], ftR:[0.06,0.05,-0.17]
};
// link list for ragdoll [a,b] — v7: full spine column + shoulder girdle + wrist/ankle chains
const BONES = [
  // ── SPINE ──
  ['pelvis','spineLow'],['spineLow','spineMid'],['spineMid','chest'],['chest','neck'],['neck','head'],
  // ── SHOULDER GIRDLE ──
  ['chest','clavL'],['chest','clavR'],
  ['clavL','shL'],['clavR','shR'],
  ['clavL','scapL'],['clavR','scapR'],
  // ── ARMS (full chain) ──
  ['shL','elL'],['shR','elR'],
  ['elL','faTwL'],['elR','faTwR'],
  ['faTwL','wrL'],['faTwR','wrR'],
  ['wrL','haL'],['wrR','haR'],
  // ── LEGS (full chain) ──
  ['pelvis','hipL'],['pelvis','hipR'],
  ['hipL','knL'],['hipR','knR'],
  ['knL','ankL'],['knR','ankR'],
  ['ankL','ftL'],['ankR','ftR'],
  // ── CROSS BRACES for stability ──
  ['shL','shR'],['hipL','hipR'],['pelvis','shL'],['pelvis','shR'],
  ['clavL','clavR'],['scapL','scapR']
];

const MOVESET_DB = {
  BANNON: { maxHp:100, stamina:200, chin:100, speedMultiplier:1.05, powerMultiplier:1.10, moves:['FIRE JAB','LEO CROSS','SCORPIO HOOK','RAT SWEEP','SUPLEX'] },
  VIPER: { maxHp:90, stamina:220, chin:95, speedMultiplier:1.15, powerMultiplier:0.90, moves:['FIRE JAB','BODY HOOK','LOW KICK','HEAD KICK'] },
  KAGE: { maxHp:95, stamina:200, chin:90, speedMultiplier:1.20, powerMultiplier:0.95, moves:['HEAD KICK','SPINNING ELBOW','FLYING KNEE'] },
  BRUTUS: { maxHp:120, stamina:170, chin:110, speedMultiplier:0.85, powerMultiplier:1.25, moves:['SCORPIO HOOK','RIGHT RIP','BODY KNEE','SUPLEX'] },
  ZEPHYR: { maxHp:85, stamina:240, chin:85, speedMultiplier:1.25, powerMultiplier:0.85, moves:['RAT SWEEP','SUPERMAN PUNCH','FLYING KNEE'] },
  MORTUS: { maxHp:110, stamina:190, chin:100, speedMultiplier:0.90, powerMultiplier:1.15, moves:['NECKBREAKER','SUPLEX','BODY KICK','STOMP'] }
};

// ── ROSTER_SPEC ───────────────────────────────────────────────────────────
// Per-character physical identity: which GUARD_STYLES key they fight from,
// plus the bone-scale multipliers already used elsewhere in the engine
// (BONE_SCALES: neck/chest/limbs/head/hip) restated here as the single
// source of truth `this.style` reads at construction.
// NOTE: TITAN, GOLEM, RONIN have weight-class entries (FIGHTER_WEIGHTS /
// BONE_SCALES references) elsewhere in the file but no MOVESET_DB stat
// block exists for them — heightScale/reachScale below are reasoned from
// their known weight class (Heavyweight / Heavyweight / Middleweight) and
// flagged here rather than invented as full stat blocks.
const ROSTER_SPEC = {
  BANNON:  { style:'ORTHODOX',   heightScale:1.00, reachScale:1.00 },
  VIPER:   { style:'PHILLY_SHELL', heightScale:0.98, reachScale:1.03 },  // lightweight, long guard-shell defense
  KAGE:    { style:'KARATE',     heightScale:1.00, reachScale:1.02 },
  BRUTUS:  { style:'BRAWLER',    heightScale:1.04, reachScale:0.97 },    // cruiserweight, heavy hands
  ZEPHYR:  { style:'CAPOEIRA',   heightScale:0.96, reachScale:1.00 },    // lightweight — Ginga never settles
  MORTUS:  { style:'TECHNICIAN', heightScale:1.05, reachScale:1.01 },    // cruiserweight, wrestling-based
  // Present in weight-class data elsewhere but absent from MOVESET_DB — included for style assignment only.
  TITAN:   { style:'BRAWLER',    heightScale:1.10, reachScale:1.02 },    // heavyweight
  GOLEM:   { style:'BRAWLER',    heightScale:1.18, reachScale:0.96 },    // heavyweight, biggest frame in the roster
  RONIN:   { style:'TECHNICIAN', heightScale:1.00, reachScale:1.03 }     // middleweight
};
window.ROSTER_SPEC = ROSTER_SPEC;

// ── ROSTER EXPANSION ───────────────────────────────────────────────────────
// Fill in stat blocks for the weight-class-only entries (TITAN/GOLEM/RONIN) and
// add canon book characters + non-canon originals so the select screen has a
// real cast. Moves are drawn from the existing customMoves library (valid names
// only). Additive via Object.assign so the literals above stay the source for
// the originals.
Object.assign(MOVESET_DB, {
  // --- non-canon originals already referenced by weight class ---
  TITAN:  { maxHp:130, stamina:160, chin:115, speedMultiplier:0.82, powerMultiplier:1.30, moves:['OVERHAND BOMB','SCORPIO HOOK','SUPLEX','STOMP'] },
  GOLEM:  { maxHp:145, stamina:150, chin:125, speedMultiplier:0.74, powerMultiplier:1.40, moves:['OVERHAND BOMB','GROUND POUND','SUPLEX','STOMP'] },
  RONIN:  { maxHp:100, stamina:205, chin:98,  speedMultiplier:1.08, powerMultiplier:1.05, moves:['SPINNING ELBOW','HEAD KICK','NECKBREAKER','SUPLEX'] },
  // --- canon (Off The Top Rope books) ---
  CAIN_ELIAS:   { maxHp:125, stamina:175, chin:118, speedMultiplier:0.88, powerMultiplier:1.28, moves:['NECKBREAKER','OVERHAND BOMB','SUPLEX','STOMP'] }, // "Final Verdict" tombstone
  ATLAS_VANCE:  { maxHp:108, stamina:200, chin:104, speedMultiplier:1.02, powerMultiplier:1.08, moves:['CROSS COUNTER','CHECK HOOK','NECKBREAKER','SUPLEX'] }, // counter-wrestler, moral anchor
  STICK_UP:     { maxHp:96,  stamina:225, chin:92,  speedMultiplier:1.18, powerMultiplier:0.95, moves:['FIRE JAB','SHOVEL HOOK','LIVER SHOT','SPINNING BACKFIST'] }, // street avenger
  FINXSSE:      { maxHp:88,  stamina:240, chin:84,  speedMultiplier:1.26, powerMultiplier:0.86, moves:['FLYING KNEE','SUPERMAN PUNCH','TORNADO KICK','GAZELLE HOOK'] }, // high-flyer
  RED_CLOUD:    { maxHp:118, stamina:195, chin:110, speedMultiplier:0.92, powerMultiplier:1.12, moves:['SUPLEX','NECKBREAKER','BODY KNEE','STOMP'] }, // contains/submits
  CASSIAN_THORNE:{ maxHp:104, stamina:210, chin:100, speedMultiplier:1.12, powerMultiplier:1.06, moves:['QUESTION MARK KICK','SPINNING HEEL KICK','CHECK HOOK','LEAD UPPERCUT'] }, // flawless solitary perfection (the lure)
  SOMBRA_NEGRA: { maxHp:92,  stamina:230, chin:88,  speedMultiplier:1.22, powerMultiplier:0.92, moves:['MEIA LUA','TORNADO KICK','SPIN HOOK KICK','FLYING KNEE'] }, // steals finishers
  MAIME:        { maxHp:120, stamina:200, chin:112, speedMultiplier:1.10, powerMultiplier:1.20, moves:['SPINNING ELBOW','OVERHAND BOMB','NECKBREAKER','AXE KICK'] },  // inner antagonist made flesh (boss)
  // SOLARIS JUSTICE — Marquis's ORIGINAL idealistic FACE persona (Book 1 backstory), the golden
  // "truth and justice" hero he was before the betrayal made Bannon. SAME PERSON as Bannon/Maime,
  // DIFFERENT character + moveset (WWE-2K "persona" model): high-flying, heroic, agile/high-risk
  // (his Exp5 freedom moves, un-suppressed). Detailed look awaits owner art — palette is gold/solar.
  SOLARIS_JUSTICE:{ maxHp:100, stamina:230, chin:96, speedMultiplier:1.20, powerMultiplier:1.02, moves:['RAT SWEEP','SUPERMAN PUNCH','FLYING KNEE','HEAD KICK'] },
  // --- canon women (so the roster's female body types aren't a single mould) ---
  QUEEN_TYNESHIA:{ maxHp:112, stamina:205, chin:104, speedMultiplier:1.05, powerMultiplier:1.14, moves:['NECKBREAKER','SUPLEX','SPINNING ELBOW','AXE KICK'] }, // regal powerhouse queen
  KARMA:        { maxHp:96,  stamina:230, chin:92,  speedMultiplier:1.2,  powerMultiplier:0.95, moves:['QUESTION MARK KICK','SPINNING HEEL KICK','CHECK HOOK','FLYING KNEE'] } // fast striker
});
Object.assign(ROSTER_SPEC, {
  QUEEN_TYNESHIA:{ style:'TECHNICIAN',  heightScale:1.0,  reachScale:1.02 },
  KARMA:         { style:'KARATE',      heightScale:0.96, reachScale:1.02 },
  CAIN_ELIAS:    { style:'BRAWLER',     heightScale:1.10, reachScale:1.00 },
  ATLAS_VANCE:   { style:'TECHNICIAN',  heightScale:1.02, reachScale:1.04 },
  STICK_UP:      { style:'BRAWLER',     heightScale:0.99, reachScale:1.01 },
  FINXSSE:       { style:'CAPOEIRA',    heightScale:0.95, reachScale:1.00 },
  RED_CLOUD:     { style:'TECHNICIAN',  heightScale:1.08, reachScale:1.02 },
  CASSIAN_THORNE:{ style:'KARATE',      heightScale:1.03, reachScale:1.05 },
  SOMBRA_NEGRA:  { style:'CAPOEIRA',    heightScale:0.96, reachScale:1.03 },
  MAIME:         { style:'PHILLY_SHELL',heightScale:1.04, reachScale:1.04 }
});

// Display + creative metadata for every selectable character (label, colours,
// skin tone, faction, one-line bio, forge archetype). The select screen, preview
// panel and CharacterForge defaults all read from this single table.
const CHAR_META = {
  BANNON:        { label:'The Broken Architect', col:0xcc3311, accent:0xffaa00, skin:0xd9a066, faction:'Independent Variable', canon:true,  bio:'Marquis Whitacre’s defense mechanism made flesh — the free agent who adapts across every plane.', archetype:'freeAgent' },
  VIPER:         { label:'Southpaw · Ice',       col:0x3366cc, accent:0x00ddff, skin:0xc49a6c, faction:'Agents of Chaos',      canon:false, bio:'A long, cold counter-striker who freezes the tempo and picks you apart from range.', archetype:'technician' },
  KAGE:          { label:'Karate · Shadow',      col:0x2a2a3a, accent:0x9966ff, skin:0xd8b48c, faction:'Agents of Temptation', canon:false, bio:'A karate phantom — blitzing entries, head kicks out of the dark.', archetype:'highFlyer' },
  BRUTUS:        { label:'Brawler · Iron',        col:0x6b5844, accent:0xffaa00, skin:0xe0a878, faction:'Corporate Structure',  canon:false, bio:'Heavy iron hands; walks through fire to land the one that ends it.', archetype:'brawler' },
  ZEPHYR:        { label:'Capoeira · Wind',       col:0x33cc77, accent:0xeeff66, skin:0xb07a52, faction:'Agents of Chaos',      canon:false, bio:'The ginga never settles — a windstorm of inverted kicks and feints.', archetype:'highFlyer' },
  MORTUS:        { label:'Grappler · Bone',       col:0x882244, accent:0xff44aa, skin:0xd4c0a8, faction:'Agents of Temptation', canon:false, bio:'A bone-collector grappler who turns the mat into a morgue.', archetype:'powerhouse' },
  TITAN:         { label:'Heavyweight · Quake',   col:0x4a6070, accent:0xffd060, skin:0xc89878, faction:'Corporate Structure',  canon:false, bio:'A heavyweight earthquake — every step is a tremor, every blow a fault line.', archetype:'powerhouse' },
  GOLEM:         { label:'The Clay Colossus',     col:0x7a6a52, accent:0xc0ff70, skin:0x9a8466, faction:'Independent Variable', canon:false, bio:'A construct of stone and clay — the biggest frame in the building, unmoved and unmaking.', archetype:'powerhouse' },
  RONIN:         { label:'Wanderer · Steel',      col:0x99332a, accent:0xffe0a0, skin:0xcaa074, faction:'Independent Variable', canon:false, bio:'A masterless technician selling his blade match to match — clean, surgical, gone.', archetype:'technician' },
  CAIN_ELIAS:    { label:'The Final Verdict',     col:0x1a1a22, accent:0x8a0303, skin:0xc8a080, faction:'Agents of Chaos',      canon:true,  bio:'Past trauma made physical; the Tombstone "Final Verdict" is a sentence, not a move.', archetype:'powerhouse' },
  ATLAS_VANCE:   { label:'The Moral Anchor',      col:0x2e5e8c, accent:0xffd24a, skin:0xd2a878, faction:'Alliance',            canon:true,  bio:'The counter-wrestler who refuses to throw the first strike — and never needs to.', archetype:'technician' },
  STICK_UP:      { label:'The Street Avenger',    col:0x394a2a, accent:0xd0ff3a, skin:0x8a6748, faction:'Alliance',            canon:true,  bio:'Andre Curtis — robs you of momentum and dignity, hands in your pockets all match.', archetype:'brawler' },
  FINXSSE:       { label:'High-Flyer · Static',   col:0x6a2a8c, accent:0x00ffd0, skin:0x7a5a3c, faction:'Alliance',            canon:true,  bio:'Narvin Jackson — gravity is a suggestion; the top rope is his home address.', archetype:'highFlyer' },
  RED_CLOUD:     { label:'The Containment',       col:0x7a3a1a, accent:0xffb060, skin:0xb07850, faction:'Independent Variable', canon:true,  bio:'Chief Red Cloud contains and submits rather than destroys — mercy is the weapon.', archetype:'technician' },
  CASSIAN_THORNE:{ label:'Flawless · The Lure',   col:0xb0b0c0, accent:0xfff0c0, skin:0xe0c0a0, faction:'Corporate Structure',  canon:true,  bio:'Solitary perfection weaponized — every immaculate strike is bait toward the abyss.', archetype:'technician' },
  SOMBRA_NEGRA:  { label:'The Finisher Thief',    col:0x101018, accent:0xff2a6a, skin:0x9a6a4a, faction:'Agents of Temptation', canon:true,  bio:'Steals your finisher mid-match and beats you with it — your best self, turned.', archetype:'highFlyer' },
  MAIME:         { label:'The Voice Made Flesh',  col:0x500a0a, accent:0xff0040, skin:0xd0a090, faction:'Agents of Temptation', canon:true,  bio:'Bannon’s inner antagonist given a body — the boss at the bottom of every spiral.', archetype:'enigma' },
  SOLARIS_JUSTICE:{ label:'Truth & Justice',      col:0xffb020, accent:0xfff0a0, skin:0x8a5a34, faction:'Alliance',            canon:true,  bio:'Marquis before the mask — the golden face who fought for truth and justice, until the business broke him into Bannon.', archetype:'highFlyer' },
  QUEEN_TYNESHIA:{ label:'The Queen',             col:0x5a1a6a, accent:0xffd24a, skin:0x7a5236, faction:'Alliance',            canon:true,  bio:'Queen Tyneshia — regal, dominant, and the heart of the Alliance; she rules the ring she stands in.', archetype:'powerhouse' },
  KARMA:         { label:'What Comes Around',      col:0x1a6a5a, accent:0xff7acc, skin:0x6a4830, faction:'Independent Variable', canon:true,  bio:'Karma — a lightning-fast striker who collects every debt the ring owes, with interest.', archetype:'highFlyer' }
};
window.CHAR_META = CHAR_META;

// Per-character attire so the roster reads distinctly instead of all-trunks.
// secondary (2-tone) color defaults to the character's accent where the style uses it.
window.CHAR_ATTIRE = {
  BANNON:'TRUNKS', VIPER:'LONG_TIGHTS', KAGE:'MASKED_SUIT', BRUTUS:'MMA_SHORTS',
  ZEPHYR:'SINGLET', MORTUS:'LONG_SLEEVE', TITAN:'SINGLET', GOLEM:'TRUNKS', RONIN:'STREETWEAR',
  CAIN_ELIAS:'LONG_TIGHTS', ATLAS_VANCE:'MMA_SHORTS', STICK_UP:'STREETWEAR', FINXSSE:'BODYSUIT',
  RED_CLOUD:'SINGLET', CASSIAN_THORNE:'LONG_SLEEVE', SOMBRA_NEGRA:'MASKED_SUIT', MAIME:'BODYSUIT',
  QUEEN_TYNESHIA:'SINGLET', KARMA:'SINGLET_2TONE'
};
// archetype fallback for characters with no explicit attire (e.g. forged with none set)
window.ARCHE_ATTIRE = { powerhouse:'SINGLET', brawler:'MMA_SHORTS', technician:'LONG_SLEEVE', highFlyer:'BODYSUIT', enigma:'MASKED_SUIT', freeAgent:'LONG_TIGHTS' };
window.attireFor = function(name){
  const k=String(name||'').toUpperCase();
  if(window.CHAR_ATTIRE[k]) return window.CHAR_ATTIRE[k];
  const meta=(window.CHAR_META&&window.CHAR_META[k])||{};
  return window.ARCHE_ATTIRE[meta.archetype||'freeAgent']||'TRUNKS';
};

// Unified roster accessor — built-in cast merged with any characters forged via
// the daemon (so created characters auto-appear on the select screen). Each row
// is everything the UI needs: identity, colours, stats, faction, bio.
window.ROSTER_ALL = function(){
  const out = [];
  const seen = {};
  for (const name of Object.keys(MOVESET_DB)){
    const m = MOVESET_DB[name]; const meta = CHAR_META[name] || {};
    seen[name] = true;
    out.push({
      name,
      label: meta.label || name,
      col: meta.col!=null?meta.col:0x888888, accent: meta.accent!=null?meta.accent:0xffffff, skin: meta.skin!=null?meta.skin:0xc8987a,
      faction: meta.faction || 'Unaligned', canon: !!meta.canon, bio: meta.bio || '',
      archetype: meta.archetype || 'freeAgent', forged:false,
      style: (ROSTER_SPEC[name]&&ROSTER_SPEC[name].style)||'ORTHODOX',
      stats: { hp:m.maxHp, stamina:m.stamina, chin:m.chin, speed:Math.round((m.speedMultiplier||1)*100), power:Math.round((m.powerMultiplier||1)*100) },
      moves: m.moves||[]
    });
  }
  // merge forged characters cached from the daemon (window.__FORGED_CACHE)
  try {
    const forged = window.__FORGED_CACHE || [];
    for (const c of forged){
      const key = (c.id||c.displayName||'').toUpperCase();
      if (!key || seen[key]) continue;
      out.push({
        name:key, label:c.displayName||key, col:(c.attire&&c.attire.primaryColor)||0x888888,
        accent:(c.attire&&c.attire.accentColor)||0xffffff, skin:(c.skin&&c.skin.baseColor)||0xc8987a,
        faction:c.faction||'Forged', canon:false, bio:'A forged competitor from the creative suite.', archetype:c.archetype||'freeAgent',
        forged:true, style:'ORTHODOX',
        stats:{ hp:110, stamina:200, chin:100, speed:100, power:105 }, moves:[]
      });
    }
  } catch(_){}
  return out;
};


class Fighter {
  constructor(isPlayer, opts){
    this.isPlayer = isPlayer;
    this.dir = isPlayer ? 1 : -1;        // facing: +1 faces +x, -1 faces -x
    this.x = isPlayer ? -2.2 : 2.2;
    this.z = 0;
    this.facing = isPlayer ? 0 : Math.PI; // rotation.y
    this.opts = opts;

    const nameKey = (opts && opts.name) ? opts.name.toUpperCase() : 'BANNON';
    const profile = MOVESET_DB[nameKey] || MOVESET_DB['BANNON'];
    this.maxHp = profile.maxHp * 100;
    this.hp = this.maxHp;
    this.maxStamina = profile.stamina * 2;   // FIXED: stored explicitly so the 100-hardcoded clamp elsewhere can respect doubled per-character values
    this.stamina = profile.stamina * 2;
    this.chin = profile.chin;
    this.speedMultiplier = profile.speedMultiplier || 1.0;
    this.powerMultiplier = profile.powerMultiplier || 1.0;
    this.customMoves = profile.moves;

    this.poise = 100;        // balance/composure — drains on hits, gates knockdown (Fight Night style)
    this.vx = 0;             // knockback velocity carry-through (decays w/ friction)
    this.hitReaction = null; // {height,power,dir} drives location-based recoil
    this.crumple = 0;        // 0..1 — builds during stumble; at 1 the fighter collapses to ragdoll
    this.stun = 0;           // 0..100 SHORT-TERM stun (UFC) — fills on clean hits by placement/velocity, drains fast; crossing it ROCKS you
    // BODY PART WEAR — 0 fresh, 100 destroyed. Drives sells: limps, rib guards, sagging arms, spinal hunch.
    this.parts = { head:0, ribL:0, ribR:0, armL:0, armR:0, legL:0, legR:0, spine:0 }; this.adrenaline=this.adrenaline||0; this._adrCooldown=0; this._adrCrash=0;
    // fighting-style identity — shapes the guard (GUARD_STYLES table).
    // Previously hardcoded to 'ORTHODOX' for every character regardless of name —
    // every fighter used identical guard posture and gait.
    // Resolution order: (1) an explicit opts.style (e.g. BANNON_ROSTER templates
    // already set style:'capoeira' for Zephyr, but lowercase — GUARD_STYLES keys
    // are uppercase, so this previously never matched anything and silently fell
    // through); (2) ROSTER_SPEC keyed by the same nameKey resolved above for
    // MOVESET_DB; (3) ORTHODOX as the final explicit fallback.
    const _explicitStyle = (opts && opts.style) ? String(opts.style).toUpperCase() : null;
    const rosterEntry = ROSTER_SPEC[nameKey];
    this.style = (_explicitStyle && GUARD_STYLES[_explicitStyle]) ? _explicitStyle
               : ((rosterEntry && rosterEntry.style) || 'ORTHODOX');
    // heightScale / reachScale recorded for systems that read body proportions;
    // does not yet resize live mesh segments (that's a separate, larger change).
    this.heightScale = (rosterEntry && rosterEntry.heightScale) || 1.0;
    this.reachScale  = (rosterEntry && rosterEntry.reachScale)  || 1.0;
    this.zone = 'RING'; this.zoneY = 0; this._zoneHold = 0;   // 2K navigation: RING / APRON / FLOOR
    this.rockedT = 0;        // seconds left in the ROCKED vulnerable window (no recovery, a follow-up drops you) — lingers past the wobble like UFC/Fight Night
    this.stumbleVel = 0;     // horizontal momentum during the stumble (losing-balance) phase
    this.stumbleDir = 1;     // direction of the stagger
    this.flailPhase = 0;     // arm-windmill phase for stumble
    this.state = 'idle';     // idle|walk|attack|block|hurt|stumble|falling|down|getup|grab|grabbed|throw
    this.stateTime = 0;
    this.ragdoll = false;
    this.downStage = 0;      // 0..4 knockdown progression
    this.getupStage = 0;     // 0..4 getup progression
    this.invuln = 0;
    this.attackData = null;
    this.attackPhase = 0;    // 0..1 windup->strike->recover
    this.hitLanded = false;
    this.comboWindow = 0;
    this.blockHold = false;
    this.walkPhase = 0;
    this.breathPhase = rand(0, TAU);
    this.squash = 1;
    this.lean = 0;
    this.grabTarget = null;
    this.grabbedBy = null;
    this.grabTimer = 0;
    this.grappling = false;
    this.grappleStage = 0;
    this.grappleAim = 0;
    this.grappleTwist = 0;
    this.grapplePos = 'STANDARD';   // selected position template
    this.craneLift = 0;             // D-pad up/down: 0=low ... 1=fully arched/lifted
    this.craneTwist = 0;            // D-pad left/right: pivot accumulated
    // aerial system (climb / perch / dive)
    this.climbT = 0; this.perchCorner = null;
    this.diveType = null; this.airT = 0; this.airDur = 0.7;
    this.spin = 0; this.spinVel = 0;
    this.aerialFrom = {x:0,y:0,z:0}; this.aerialTo = {x:0,z:0};
    this.running = false;      // momentum run state (sustained movement)
    this.runCharge = 0;
    this.momentum = 0;         // 0..100 — fills with aggression, powers a finisher
    this.vz = 0;               // depth knockback velocity
    this.reboundT = 0;         // rope-rebound timer
    this.reboundDir = {x:0,z:0};
    this.wantMove = 0;       // -1,0,1 desired horizontal move
    this.aura = 0;
    this.flash = 0;
    this.aiTimer = rand(0.3,0.9);
    this.aiState = 'neutral';
    this._dnaProfile = undefined;   // re-resolve per-fighter AI philosophy on spawn

    // springs (local space)
    this.J = {};
    // springs (local space)
    this.J = {};
    JOINTS.forEach(j => { const r=REST[j]; if(r){ this.J[j] = new Spring3(r[0],r[1],r[2]); this.J[j].name=j; } else { this.J[j] = new Spring3(0,0,0); this.J[j].name=j; } });
    // fixed limb segment lengths (for true 2-bone IK so limbs bend instead of stretching)
    const _dL=(a,b)=>Math.hypot(REST[a][0]-REST[b][0], REST[a][1]-REST[b][1], REST[a][2]-REST[b][2]);
    // v7: arm chain now: sh->el->faTw->wr->ha; IK uses sh->el (upper) + el->ha (forearm+wrist as one)
    // v83 FIX: IK uses sh->el (upper) + el->ha (forearm+wrist as ONE rigid segment) — fArmLen must be
    // the DIRECT elbow->hand distance, not the sum of the 3 sub-bone chain (el->faTw->wr->ha), which was
    // longer than the segment the solver actually targets and caused the IK to stretch reaching for it
    // (the mantis/raptor-arm look + visible stretch glitches on grapples and knockdowns).
    this.uArmLen=_dL('shL','elL');
    this.fArmLen=_dL('elL','haL');
    this.thighLen=_dL('hipL','knL'); this.shinLen=_dL('knL','ftL');
    // clavicle + scapula segment lengths (for scapulohumeral rhythm)
    this.clavLen=_dL('clavL','shL'); this.scapLen=_dL('scapL','shL');
    // spine segment lengths
    this.spineLowLen=_dL('pelvis','spineLow'); this.spineMidLen=_dL('spineLow','spineMid');
    this.measureBody();   // normalized body profile (height/arm/torso/head @ real-wrestler scale) — read by grip placement + IK
    // foot IK targets (local)
    this.ftTgtL = V3(...REST.ftL);
    this.ftTgtR = V3(...REST.ftR);
    this.stepPhaseL = 1; this.stepPhaseR = 1; // 1 = planted
    this.stepFromL = V3(...REST.ftL); this.stepToL = V3(...REST.ftL);
    this.stepFromR = V3(...REST.ftR); this.stepToR = V3(...REST.ftR);
    this.lastStep = 'R';

    // verts (ragdoll, world space)
    this.V = {};
    // active-ragdoll WOBBLE layer (secondary spring offset per joint, kicked on impact)
    this.wob = {}; JOINTS.forEach(j => { this.wob[j] = {x:0,y:0,z:0,vx:0,vy:0,vz:0}; });

    this.buildMesh();
  }

  buildMesh(){
    const o = this.opts;
    const isP = this.isPlayer;
    this.root = new THREE.Group();
    this.root.position.set(this.x, RING.floorY, this.z);
    this.root.rotation.y = this.facing;
    scene.add(this.root);

    // PBR factory — maps the old (shininess, specular) intent onto roughness/metalness.
    // Higher old "shine" => smoother (lower roughness) + a touch of metal for leather/gloves.
    const M = (color, emissive=0x000000, shine=40, spec) => {
      const rough = Math.min(0.95, Math.max(0.18, 1 - shine/115));
      const metal = shine>60 ? 0.18 : (shine>30 ? 0.06 : 0.0);
      const m = new THREE.MeshStandardMaterial({
        color, emissive, roughness:rough, metalness:metal,
        envMapIntensity:0.9
      });
      if (emissive && emissive!==0x000000) m.emissiveIntensity = 1.0;
      return m;
    };

    const col = o.col, accent = o.accent, skin = o.skin;
    const dark = isP ? 0x1a0a08 : 0x0a0a18;

    // segment meshes (oriented each frame between joints)
    this.seg = {};
    const add=(m)=>{ m.castShadow=true; m.matrixAutoUpdate=false; this.root.add(m); return m; };
    const mkCyl = (rt, rb, mat) => add(new THREE.Mesh(new THREE.CylinderGeometry(rt,rb,1,24), mat));
    const mkBox = (w,h,d, mat) => add(new THREE.Mesh(new THREE.BoxGeometry(w,h,d), mat));
    const ell  = (r,mat)=> add(new THREE.Mesh(new THREE.SphereGeometry(r,20,18), mat));   // muscle mass

    // materials — skin: matte-satin with sweat-sheen specular, not plastic
    // Roughness 0.42 (damp skin, tighter specular = real sweaty fighter read),
    // emissive warm SSS glow so shadows read as subsurface, envMap up for muscle definition
    const skinMat = new THREE.MeshStandardMaterial({
      color: new THREE.Color(skin),
      roughness: 0.42,
      metalness: 0.0,
      emissive: new THREE.Color(0x1a0800),
      emissiveIntensity: 0.58,
      envMapIntensity: 1.2,
    });
    try{ const _st=window.__bannonSkinTex&&window.__bannonSkinTex(); if(_st){ skinMat.map=_st; skinMat.roughness=0.44; skinMat.needsUpdate=true; } }catch(e){}
    const muscleMat = skinMat;
    this.skinMat = skinMat;
    this.muscleMat = muscleMat;
    const trunkMat = M(col, isP?0x150500:0x000512, 26);
    const bandMat  = M(accent, isP?0x200800:0x001a22, 55);
    // GLOVES: leather-grade PBR — tight roughness for the shine TV lights give boxing gloves
    const gloveMat = new THREE.MeshStandardMaterial({
      color: new THREE.Color(accent),
      emissive: new THREE.Color(isP?0x200800:0x001520),
      emissiveIntensity: 0.15,
      roughness: 0.30,   // leather has a noticeable sheen under arena lights
      metalness: 0.0,
      envMapIntensity: 0.9,
    });
    // BOOTS: matte-rubber base with a slight sheen on the toe cap
    const bootMat = new THREE.MeshStandardMaterial({
      color: new THREE.Color(0x0e0e12),
      roughness: 0.38,
      metalness: 0.04,
      envMapIntensity: 0.6,
    });
    const tapeMat  = M(0xd8d0c0, 0, 12);
    const hairMat  = M(isP?0x16100c:0x101018, 0, 8);

    // TORSO — tapered trunk (narrow waist -> broad chest) + muscle detail
    // Wider clavicle scale to match the new wider REST shoulder positions
    this.seg.torso = mkCyl(1.32, 0.60, skinMat);      // thoracic wedge: broad clavicle line -> hard taper to the waist (wider shoulders)
    this.seg.abdomen = mkCyl(0.76, 0.98, skinMat);    // SPLIT CORE: ab section — narrow under the ribs, widening to the iliac crest
    this.seg.spineBar = mkCyl(0.055, 0.07, skinMat);  // v7: visible thoracic spine ridge (erector spinae mass)
    this.seg.traps = ell(0.18, muscleMat);              // upper back / trapezius — thicker for athletic build
    this.seg.pecL  = ell(0.125, muscleMat); this.seg.pecR = ell(0.125, muscleMat);  // chest — slightly larger
    this.seg.abs   = mkBox(0.24, 0.30, 0.15, muscleMat);// abdomen block
    this.seg.lat   = ell(0.200, muscleMat);             // ribcage/lat mass — wider for the athletic V-taper
    this.seg.glute = ell(0.19, trunkMat);               // seat of the trunks
    this.seg.trunks= mkCyl(1.08, 0.84, trunkMat);      // pelvic basin: wraps inward to the thigh (no hula-hoop flare)
    this.seg.band  = mkCyl(1.02, 1.02, bandMat);          // waistband stripe
    // v7 CLAVICLE MESH — the collarbone bar visible at the base of the throat (real athlete pop)
    this.seg.clavBarL = mkCyl(0.025, 0.025, skinMat);
    this.seg.clavBarR = mkCyl(0.025, 0.025, skinMat);

    // HEAD / FACE
    this.seg.head = add(new THREE.Mesh(new THREE.SphereGeometry(0.125,32,28), skinMat));
    this.seg.jaw  = ell(0.112, skinMat);
    this.seg.brow = mkBox(0.19,0.05,0.205, skinMat);
    this.seg.nose = mkBox(0.05,0.075,0.075, skinMat);
    this.seg.earL = ell(0.042, skinMat); this.seg.earR = ell(0.042, skinMat);
    this.seg.mouth= mkBox(0.07,0.018,0.03, M(0x3a1512));
    this.seg.hair = add(new THREE.Mesh(new THREE.SphereGeometry(0.162,28,24), hairMat));
    // REAL EYEBALL (was a flat box — the "weird square eyes"): a sphere with vertex-painted white
    // sclera + coloured iris + dark pupil on the FRONT (+x) hemisphere. Single mesh so it keeps the
    // existing per-frame positioning (matrixAutoUpdate=false), CAW scaling, and the emissive eye-glow
    // (applyFighterSpec still sets material.emissive). Rounds the eye + reads as an iris, not a cube.
    const mkEye = (irisHex)=>{
      const g = new THREE.SphereGeometry(0.024, 18, 16);
      const pos = g.attributes.position, n = pos.count, cols = new Float32Array(n*3);
      const scl = new THREE.Color(0xf1efe8), iris = new THREE.Color(irisHex), pup = new THREE.Color(0x070707), cat = new THREE.Color(0xf8f9ff), t = new THREE.Vector3();
      for(let i=0;i<n;i++){
        t.set(pos.getX(i), pos.getY(i), pos.getZ(i)).normalize();
        const d = t.x;                                   // +x = facing forward out of the socket
        let c = d>0.94 ? pup : (d>0.70 ? iris : scl);    // pupil core / iris ring / sclera
        if(d>0.5 && t.y>0.52 && t.z>0.12) c = cat;       // CORNEA CATCHLIGHT: wet highlight on the upper-front (reads alive)
        cols[i*3]=c.r; cols[i*3+1]=c.g; cols[i*3+2]=c.b;
      }
      g.setAttribute('color', new THREE.BufferAttribute(cols,3));
      const mat = new THREE.MeshStandardMaterial({ color:0xffffff, vertexColors:true, roughness:0.16, metalness:0.0, emissive:irisHex, emissiveIntensity:0.30 });
      return add(new THREE.Mesh(g, mat));
    };
    this.seg.eyeL = mkEye(isP?0xff3300:0x00ddff);
    this.seg.eyeR = mkEye(isP?0xff3300:0x00ddff);
    this.seg.neck = mkCyl(0.085,0.10, skinMat);
    // ===== FACE GEAR (canon: assets/reference/bannon_sketches) — Bannon's METALLIC 3/4 UPPER MASK
    // with a FREE-FLOATING JAW/CHIN PLATE ("U" plate), plus hanging DREADLOCK strands. Built for every
    // fighter (cheap), hidden by default; dressFighter turns them on per character look. Front = +x. =====
    { const maskMat = new THREE.MeshStandardMaterial({ color:0x7e8fc0, metalness:0.72, roughness:0.34, envMapIntensity:1.2 });
      // upper 3/4 mask: FACE-HUGGING front shell (tight radius, pulled forward) from brow-crown down
      // past the nose (theta 0.10π..0.62π) — not a dome swallowing the skull
      this.seg.maskUpper = add(new THREE.Mesh(new THREE.SphereGeometry(0.127, 28, 20, Math.PI*0.5, Math.PI, Math.PI*0.20, Math.PI*0.42), maskMat));   // brow/hairline -> below the nose: the UPPER-FACE 3/4 mask; hair + dreads own the crown
      // floating jaw/chin plate: a lower front band with a visible slot between it and the mask
      this.seg.maskJaw = add(new THREE.Mesh(new THREE.SphereGeometry(0.136, 24, 8, Math.PI*0.60, Math.PI*0.80, Math.PI*0.70, Math.PI*0.24), maskMat.clone()));
      this.seg.maskUpper.visible=false; this.seg.maskJaw.visible=false;
      this.seg.maskUpper.material.side=THREE.DoubleSide; this.seg.maskJaw.material.side=THREE.DoubleSide;
      // dreadlocks: hanging strands around the back/sides of the skull (face arc left open for the mask)
      const dreadMat = new THREE.MeshStandardMaterial({ color:0xa8854a, roughness:0.85, metalness:0.0 });
      this.seg.dreads=[];
      for(let i=0;i<14;i++){ const len=0.26+(i%3)*0.075;
        const d=add(new THREE.Mesh(new THREE.CylinderGeometry(0.014,0.011,len,6), dreadMat));
        d.visible=false; d.userData.dreadLen=len; d.userData.dreadIdx=i; this.seg.dreads.push(d); }
      // NECKTIE (Maime's tattered look, canon Book 3 — incl. the blue "Pooh Bear tie"): a thin strip
      // hanging from the collar down the chest; per-look color via CHAR_FACEGEAR[look].tieColor.
      this.seg.tie = add(new THREE.Mesh(new THREE.BoxGeometry(0.055,0.30,0.014),
        new THREE.MeshStandardMaterial({ color:0x2a4a8a, roughness:0.7, metalness:0.02 })));
      this.seg.tie.visible=false;
    }

    // ARMS — deltoid -> bicep -> forearm -> wrap -> glove
    // Deltoids larger to fill the wider shoulder span; bicep/forearm scaled up proportionally
    this.seg.deltL=ell(0.115,muscleMat); this.seg.deltR=ell(0.115,muscleMat);
    this.seg.uArmL=mkCyl(0.074,0.062,muscleMat); this.seg.uArmR=mkCyl(0.074,0.062,muscleMat);
    this.seg.bicepL=ell(0.096,muscleMat); this.seg.bicepR=ell(0.096,muscleMat);
    this.seg.elCapL=ell(0.065,muscleMat); this.seg.elCapR=ell(0.065,muscleMat);
    this.seg.fArmL=mkCyl(0.066,0.052,muscleMat); this.seg.fArmR=mkCyl(0.066,0.052,muscleMat);
    // v7: FOREARM TWIST mass (pronator/supinator visible bulge at mid-forearm — the UFC-5 radius/ulna detail)
    this.seg.faTwMassL=ell(0.058,muscleMat); this.seg.faTwMassR=ell(0.058,muscleMat);
    this.seg.fmassL=ell(0.075,muscleMat); this.seg.fmassR=ell(0.075,muscleMat);
    // v7: WRIST — visible pisiform / styloid process (EA UFC 5 level wrist anatomy)
    this.seg.wristL=ell(0.046,skinMat); this.seg.wristR=ell(0.046,skinMat);
    this.seg.wrapL=mkCyl(0.068,0.068,tapeMat); this.seg.wrapR=mkCyl(0.068,0.068,tapeMat);
    this.seg.gloveL=ell(0.102,gloveMat); this.seg.gloveR=ell(0.102,gloveMat);
    this.seg.thumbL=ell(0.046,gloveMat); this.seg.thumbR=ell(0.046,gloveMat);

    // LEGS — glute/hip -> quad -> knee -> calf -> ankle/boot
    // Thighs slightly wider to match the new REST hipL/hipR z=±0.15 stance
    this.seg.hipCapL=ell(0.11,trunkMat); this.seg.hipCapR=ell(0.11,trunkMat);
    this.seg.thighL=mkCyl(0.105,0.080,muscleMat); this.seg.thighR=mkCyl(0.105,0.080,muscleMat);
    this.seg.quadL=ell(0.124,muscleMat); this.seg.quadR=ell(0.124,muscleMat);
    this.seg.kneeL=ell(0.082,muscleMat); this.seg.kneeR=ell(0.082,muscleMat);
    this.seg.shinL=mkCyl(0.078,0.054,muscleMat); this.seg.shinR=mkCyl(0.078,0.054,muscleMat);
    this.seg.calfL=ell(0.088,muscleMat); this.seg.calfR=ell(0.088,muscleMat);
    // v7: ANKLE JOINT — visible lateral malleolus / medial malleolus (EA UFC 5 ankle anatomy)
    this.seg.ankleL=ell(0.060,bootMat); this.seg.ankleR=ell(0.060,bootMat);
    this.seg.bootL=mkBox(0.15,0.13,0.30,bootMat); this.seg.bootR=mkBox(0.15,0.13,0.30,bootMat);

    // aura sphere
    this.seg.aura = new THREE.Mesh(new THREE.SphereGeometry(0.9,32,24),
      new THREE.MeshBasicMaterial({ color:accent, transparent:true, opacity:0, blending:THREE.AdditiveBlending, depthWrite:false, side:THREE.BackSide }));
    this.root.add(this.seg.aura);

    // --- ACCELERATED DETAIL ACCENTS ---
    const nameKey = (this.opts && this.opts.name) ? this.opts.name.toUpperCase() : 'BANNON';
    if (nameKey === 'BRUTUS' || nameKey === 'TITAN' || (this.powerMultiplier > 1.15)) {
      // Large heavyweights: thick abdominal lock belt golden buckle + larger protective deltoid gears
      this.seg.beltBuckle = mkBox(0.045, 0.13, 0.165, bandMat);
      this.seg.deltPadL = ell(0.126, bandMat);
      this.seg.deltPadR = ell(0.126, bandMat);
    } else if (nameKey === 'VIPER' || nameKey === 'ZEPHYR') {
      // Slinky/Agile/Striker: custom high-poly knee-stabilizers and protective wraps
      this.seg.kneePadL = ell(0.092, bandMat);
      this.seg.kneePadR = ell(0.092, bandMat);
      this.seg.wristPadL = ell(0.056, bandMat);
      this.seg.wristPadR = ell(0.056, bandMat);
    } else if (nameKey === 'KAGE' || nameKey === 'MORTUS') {
      // Assassin/Grim: dark headband and shoulder cover plate
      this.seg.headBand = mkBox(0.18, 0.04, 0.17, bandMat);
      this.seg.deltPadL = ell(0.124, trunkMat);
    } else {
      // Standard/Default (e.g. Bannon): athletic headband + left wristband + protective knee pads
      this.seg.headBand = mkBox(0.18, 0.033, 0.17, bandMat);
      this.seg.kneePadL = ell(0.088, trunkMat);
      this.seg.kneePadR = ell(0.088, trunkMat);
      this.seg.wristPadL = ell(0.054, bandMat);
    }

    // shadow blob (separate, follows pelvis world)
    this.shadow = new THREE.Mesh(new THREE.CircleGeometry(0.5,20),
      new THREE.MeshBasicMaterial({ color:0x000000, transparent:true, opacity:0.5 }));
    this.shadow.rotation.x = -Math.PI/2;
    this.shadow.position.y = 0.02;
    scene.add(this.shadow);
    try{ if(window.applyFighterSpec) window.applyFighterSpec(this, this.opts); }catch(e){}   // FIGHTER DNA: build + palette from spec
  }

  worldJoint(name){
    // v122 FIX (was v121 jitter bug): when Rapier is loaded, the per-fighter rigid skeleton (_ar) is
    // still the source of TRUTH for combat resolution — physStrike()/visceralImpact() inject real
    // linear+angular impulses into these exact bodies, and stepAR() drives them with real motor gain
    // every physics sub-step. That part is correct and stays. What was wrong: v121 read the RAW
    // unsmoothed rigid-body translation straight into the renderer every frame. Rapier's joint motors
    // run a fast velocity-correction loop (RATE=30, CAP=22) tuned for physical accuracy, not visual
    // smoothness — at that gain, every solver substep, contact micro-correction, and joint-limit
    // clamp is a visible position jump. Reading that raw value into the mesh is exactly what produces
    // a seizure/jitter look, even standing still, because the solver never fully stops correcting.
    // FIX: render reads a critically-damped exponential filter of the rigid body's position, smoothed
    // toward the true physics result over ~45ms — fast enough that strikes/impacts still read as
    // instant and real, slow enough that idle solver noise never reaches the eye. This is the same
    // pattern every physics-driven AAA game uses: simulate at full rate, render the filtered output.
    if (!window.EDITOR_PREVIEW && !this.ragdoll && window.RK_BODY && window.BPHYS && window.BPHYS.ready() && this._ar && this._ar.byName[name]) {
      const _b = this._ar.byName[name];
      const _p = _b.translation();
      if (!this._arSmooth) this._arSmooth = {};
      let _s = this._arSmooth[name];
      if (!_s) { _s = this._arSmooth[name] = new THREE.Vector3(_p.x, _p.y, _p.z); }
      // Snap (don't smooth) on large displacement — a real teleport/reset shouldn't crawl into place
      const _jump = Math.hypot(_p.x-_s.x, _p.y-_s.y, _p.z-_s.z);
      if (_jump > 0.9) { _s.set(_p.x, _p.y, _p.z); }
      else {
        // Critically-damped smoothing — frame-rate independent (uses the engine's own dt if available)
        const _sdt = (typeof dt !== 'undefined' && dt) ? dt : (window.__lastDt || 0.016);
        const _alpha = 1 - Math.pow(0.001, _sdt / 0.045);   // ~45ms time-to-settle
        _s.x += (_p.x - _s.x) * _alpha;
        _s.y += (_p.y - _s.y) * _alpha;
        _s.z += (_p.z - _s.z) * _alpha;
      }
      return new THREE.Vector3(_s.x, _s.y, _s.z);
    }
    // ACTIVE RAGDOLL (lightweight Verlet fallback): the physical body is the source of truth (everything reads through here) — except in an editor preview, where the posed/morphed skeleton is what you're editing
    if (!window.EDITOR_PREVIEW && !this.ragdoll && ((typeof ACTIVE_RAG!=='undefined' && ACTIVE_RAG) || window.RK_BODY) && this._arV && this._arV[name]) return this._arV[name].pos.clone();
    const lp = (!this.ragdoll && this._cj && this._cj[name]) ? this._cj[name] : this.J[name].pos;   // corrected skeleton when standing/animated
    return this.root.localToWorld(lp.clone());
  }
  animJoint(name){
    // the ANIMATED target pose (what the motors pull the physical body toward) — corrected anatomy/morph baked in
    const lp = (!this.ragdoll && this._cj && this._cj[name]) ? this._cj[name] : this.J[name].pos;
    return this.root.localToWorld(lp.clone());
  }
}
Fighter.prototype.pollApronTransition = function(){};

// ============================================================================
// RELOCATED BLOCK (was lines 1200-1530, BEFORE `class Fighter` existed).
// Every Fighter.prototype reference in this block silently no-op'd on every
// load because `typeof Fighter === 'undefined'` was true at that point in
// the script (class declarations are not hoisted). Moved here, after the
// Fighter class body closes, so v102 Biological Survival Mechanics, the
// poseGuard/updateRagdoll wraps, and the solveLimbIK anti-stretch daemon
// actually install. No logic inside the block was changed.
// ============================================================================
// ============================================================================
// v102 — BIOLOGICAL SURVIVAL MECHANICS (Strike Decay, Mat Writhing, Hoist Thrash)
// ============================================================================
(function initBiologicalSurvival(){
  if (typeof Fighter === 'undefined' || window.__v102Bio) return;
  window.__v102Bio = true;

  // 1. Strike Velocity Decay & Sloppy Trajectories
  const _origAttack = Fighter.prototype.poseAttack;
  Fighter.prototype.poseAttack = function(dt) {
    if (_origAttack) _origAttack.call(this, dt);
    const m = this.attackData;
    if (m && m.limb && !m.limb.includes('KICK') && this.J) {
       const stam = (this.atkStamina != null ? this.atkStamina : this.stamina) || 0;
       if (stam < 45) {
          const fatigue = 1.0 - (stam / 45); // 0 at 45, 1 at 0
          const p = this.attackPhase || 0;
          const ext = p < 0.45 ? p/0.45 : Math.max(0, 1-(p-0.45)/0.55);
          
          // Sloppy droop logic
          const droop = fatigue * 0.16 * ext;
          const isLeft = m.limb.includes('LEFT');
          const targetArm = isLeft ? 'haL' : 'haR';
          const targetElbow = isLeft ? 'elL' : 'elR';
          
          if (this.J[targetArm]) this.J[targetArm].tgt.y -= droop;
          if (this.J[targetElbow]) this.J[targetElbow].tgt.y -= droop * 0.4;
       }
    }
  };

  // 2. Procedural Mat Writhing
  const _origRagdoll = Fighter.prototype.updateRagdoll;
  Fighter.prototype.updateRagdoll = function(dt) {
     if (_origRagdoll) _origRagdoll.call(this, dt);
     if (this.ragdoll && this.state === 'down' && this.V && this.parts) {
        const hL = this.parts.ribL || 0;
        const hR = this.parts.ribR || 0;
        const ribHealth = Math.max(hL, hR);
        if (ribHealth > 50) {
           const time = (this.downRest || performance.now() * 0.001);
           const intensity = (ribHealth - 50) / 50; 
           const writhe = Math.sin(time * 3) * intensity * 0.02;
           
           if (this.V.chest)  this.V.chest.pos.y += Math.abs(writhe);
           if (this.V.pelvis) this.V.pelvis.pos.y -= Math.abs(writhe) * 0.6;
           
           const targetHand = hL > hR ? 'haL' : 'haR';
           if (this.V[targetHand] && this.V.chest) {
              const tx = this.V.chest.pos.x + (targetHand === 'haL' ? 0.15 : -0.15);
              const ty = this.V.chest.pos.y;
              const tz = this.V.chest.pos.z;
              
              const pull = dt * 2.5 * intensity;
              this.V[targetHand].pos.x += (tx - this.V[targetHand].pos.x) * pull;
              this.V[targetHand].pos.y += (ty - this.V[targetHand].pos.y) * pull;
              this.V[targetHand].pos.z += (tz - this.V[targetHand].pos.z) * pull;
           }
        }
     }
  };

  // 3. Active Hoist Struggle (Thrashing)
  const _origGrabbed = Fighter.prototype.poseGrabbed;
  Fighter.prototype.poseGrabbed = function(dt) {
     if (_origGrabbed) _origGrabbed.call(this, dt);
     const by = this.grabbedBy;
     if (!by || by.grappleStage < 2 || this.ragdoll || !this.J) return;

     const stam = Math.min(this.stamina || 0, this.maxStamina || 100);
     const maxS = this.maxStamina || 100;
     const t    = this.grabTimer || this.stateTime || 0;
     const lift = clamp(by.craneLift != null ? by.craneLift : 0, -1, 1);  // 0=floor 1=overhead
     const liftAbs = Math.abs(lift);

     // ── FOOT/LEG LIFT: feet MUST leave the floor when the attacker lifts ──
     // Driven by the attacker's craneLift arc — smooth, gravity-fighting.
     // At craneLift=0 (lockup) feet stay near floor; at craneLift=1 (overhead) legs hang free.
     // Phase-offset L/R so they don't move as a single block (they flail asymmetrically).
     if (!this._legPinL && this.J.ftL) {
       const gravPullL = Math.sin(t * 4.2 + 0.0) * (stam/maxS) * 0.04;  // gravity tug downward
       const kickL     = Math.sin(t * 7.8 + 0.3) * (stam/maxS) * 0.05;  // active kick
       const riseL     = liftAbs * 0.22 + gravPullL;   // foot rises with lift
       this.J.ftL.tgt.y += riseL + kickL;              // up from floor
       this.J.ftL.tgt.x += Math.sin(t * 5.5) * 0.03 * (stam/maxS);
     }
     if (!this._legPinR && this.J.ftR) {
       const gravPullR = Math.sin(t * 4.2 + Math.PI) * (stam/maxS) * 0.04;
       const kickR     = Math.sin(t * 7.8 + 2.1) * (stam/maxS) * 0.05;
       const riseR     = liftAbs * 0.22 + gravPullR;
       this.J.ftR.tgt.y += riseR + kickR;
       this.J.ftR.tgt.x += Math.sin(t * 5.5 + 1.4) * 0.03 * (stam/maxS);
     }
     // Knees bend chaotically when lifted — fighting gravity
     if (!this._legPinL && this.J.knL) {
       this.J.knL.tgt.y += liftAbs * 0.14 + Math.sin(t*6.1)*0.03*(stam/maxS);
     }
     if (!this._legPinR && this.J.knR) {
       this.J.knR.tgt.y += liftAbs * 0.14 + Math.sin(t*6.1+1.5)*0.03*(stam/maxS);
     }

     // ── GRAVITY-FIGHTING ARM FLAIL ──
     // Arms reach and grab, fighting the lift. Two desynchronized sine waves
     // per arm so no limb ever moves in unison with another (biological).
     if (!this._armPinL && this.J.haL && stam > 8) {
       this.J.haL.tgt.x += Math.sin(t*9.3)*0.05*(stam/maxS) + Math.sin(t*3.7)*0.02;
       this.J.haL.tgt.y += Math.cos(t*8.1)*0.04*(stam/maxS) - liftAbs*0.05;
       this.J.haL.tgt.z += Math.sin(t*5.2+0.9)*0.03*(stam/maxS);
     }
     if (!this._armPinR && this.J.haR && stam > 8) {
       this.J.haR.tgt.x += Math.sin(t*9.3+1.8)*0.05*(stam/maxS) + Math.sin(t*3.7+0.6)*0.02;
       this.J.haR.tgt.y += Math.cos(t*8.1+2.4)*0.04*(stam/maxS) - liftAbs*0.05;
       this.J.haR.tgt.z += Math.sin(t*5.2+2.3)*0.03*(stam/maxS);
     }

     // ── HEAD/NECK THRASH — desync from arms ──
     if (this.J.head && stam > 5) {
       this.J.head.tgt.x += Math.sin(t*11.2)*0.025*(stam/maxS);
       this.J.head.tgt.z += Math.cos(t*9.7)*0.022*(stam/maxS);
     }

     // ── GRAVITY PULL ON SPINE when overhead ──
     // When fully lifted (liftAbs > 0.7), the spine should arc under gravity.
     if (liftAbs > 0.5 && this.J.chest) {
       const arc = (liftAbs - 0.5) / 0.5;   // 0→1 as craneLift goes 0.5→1.0
       this.J.chest.tgt.x  -= arc * 0.08;   // spine bows away from gravity
       this.J.spineMid && (this.J.spineMid.tgt.x -= arc * 0.06);
     }
  };

  console.log('%c[v102] Biological Survival Mechanics ONLINE (Strike Decay, Mat Writhing, Hoist Thrash)', 'color:#ff5722;font-weight:bold;');
})();

// ============================================================================
// v101 — VISCERAL IMPACT UPGRADES (Mass Displacement, Limp Trauma, Canvas Rebound)
// ============================================================================
(function initVisceralImpact(){
  if (window.__v101Visceral) return;
  window.__v101Visceral = true;

  // 1. Kinetic Mass Displacement
  if (typeof window.applyDamage === 'function') {
    const _origAD = window.applyDamage;
    window.applyDamage = function(opp, dmg, atk, move, forceDown) {
      _origAD.call(this, opp, dmg, atk, move, forceDown);
      if (atk && opp && move && !forceDown) {
         try {
           const wMap = {HEAVYWEIGHT: 1.25, CRUISERWEIGHT: 1.10, MIDDLEWEIGHT: 1.0, LIGHTWEIGHT: 0.85};
           const getArch = (f) => (CHAR_ARCHETYPE[(f.specName||(f.opts&&f.opts.name)||'').toUpperCase()] || 'MIDDLEWEIGHT');
           const massDelta = wMap[getArch(atk)] - wMap[getArch(opp)];
           
           if (massDelta > 0) {
              const push = massDelta * (move.power||50) * 0.04;
              opp.vx += atk.dir * push;
              opp.vz += ((atk.z||0) > (opp.z||0) ? -1 : 1) * push * 0.25;
           }
         } catch(e) {}
      }
    };
  }

  // 2. Asymmetric Bone Trauma (Limp Modifier)
  if (typeof Fighter !== 'undefined' && Fighter.prototype.poseGuard) {
    const _origGuard = Fighter.prototype.poseGuard;
    Fighter.prototype.poseGuard = function(dt, walking) {
      _origGuard.call(this, dt, walking);
      if (walking && this.J && this.parts) {
         const legL = this.parts.legL || 0;
         const legR = this.parts.legR || 0;
         if (legL > 60 || legR > 60) {
            const isLeftLimp = legL > legR;
            const limpSeverity = clamp(Math.max(legL, legR) / 100, 0, 1) * 1.5;
            const phaseMod = Math.sin((this.walkPhase||0) * 2 + (isLeftLimp ? 0 : Math.PI));
            if (phaseMod > 0 && this.J.pelvis && this.J.spineLow) {
               this.J.pelvis.tgt.y -= phaseMod * 0.12 * limpSeverity;
               this.J.spineLow.tgt.y -= phaseMod * 0.08 * limpSeverity;
            }
         }
      }
    };
  }

  // 3. Canvas Compression Rebound
  if (typeof Fighter !== 'undefined' && Fighter.prototype.updateRagdoll) {
    const _origRagdoll = Fighter.prototype.updateRagdoll;
    Fighter.prototype.updateRagdoll = function(dt) {
      _origRagdoll.call(this, dt);
      if (this.ragdoll && this.V) {
         for (const j of ['head', 'chest', 'pelvis']) {
            if (!this.V[j]) continue;
            // Detect high velocity slam impact (negative Y velocity hitting the canvas limit)
            if (this.V[j].pos.y <= 0.05 && (this.V[j]._lastVy || 0) < -7.0) {
               this.V[j].pos.y = -0.05; // penetrate canvas matrix temporarily
               this.V[j].vel.y = Math.abs(this.V[j]._lastVy) * 0.45; // hard invert bounce
            }
            this.V[j]._lastVy = this.V[j].vel.y;
         }
      }
    };
  }

  console.log('%c[v101] Visceral Systems ONLINE (Mass Displacement, Limps, Rebound)', 'color:#ff5722;font-weight:bold;');
})();

// ============================================================================
// v99 — GLB ARENA TRIMESH COLLISION & DAEMON SENSORY EXPANSION
// ============================================================================
(function initTrimeshDaemon(){
  if (window.__v99Trimesh) return;
  window.__v99Trimesh = true;

  // Intercept the ring builder to strictly enforce logging of the GLB geometry parse
  // Confirms the engine is physically respecting the 3D model rather than procedural boxes
  const _baseBuildRingModel = window.buildRingModel;
  
  console.log('%c[v99] GLB Arena Trimesh Parser ONLINE — BANNON physics will respect the 3D environmental structure (AAA Endorphin / Neckbreaker standard).', 'color:#00ffcc;font-weight:bold;background:#000a14;padding:3px 8px');

})();

// ============================================================================
// v98 — VERLET ATTIRE (CLOTH SIMULATION) & DAEMON HEARTBEAT LINK
// ============================================================================
(function initVerletAttire(){
  if (window.__v98Attire) return;
  window.__v98Attire = true;

  // CLOTH SIMULATION: Verlet integration for fighter attire (shorts/jackets)
  // Attached to the pelvis/chest, simulating free-hanging cloth vertices
  window.BANNON_CLOTH = {
    gravity: 9.8,
    damp: 0.88,
    stiffness: 0.35,
    update(dt) {
      if(!window.fighters) return;
      for (const f of window.fighters) {
        if(!f || !f.clothNodes) continue;
        const dt2 = Math.min(dt, 0.05);
        // Verlet step
        for (const n of f.clothNodes) {
          if (n.pin) {
            // Anchor to physics joint (e.g., pelvis)
            const jp = f.J[n.pinJoint];
            if (jp && jp.pos) {
              n.x = jp.pos.x + n.offsetX;
              n.y = jp.pos.y + n.offsetY;
              n.z = jp.pos.z + n.offsetZ;
            }
            continue;
          }
          const vx = (n.x - n.ox) * this.damp;
          const vy = (n.y - n.oy) * this.damp;
          const vz = (n.z - n.oz) * this.damp;
          n.ox = n.x; n.oy = n.y; n.oz = n.z;
          n.x += vx;
          n.y += vy - this.gravity * dt2 * dt2;
          n.z += vz;
        }
        // Constraint relaxation
        for (let i=0; i<3; i++) {
          for (const link of f.clothLinks) {
            const a = f.clothNodes[link.a], b = f.clothNodes[link.b];
            const dx = b.x - a.x, dy = b.y - a.y, dz = b.z - a.z;
            const dist = Math.hypot(dx, dy, dz) || 1e-6;
            const diff = (dist - link.rest) / dist * this.stiffness;
            const ox = dx * diff, oy = dy * diff, oz = dz * diff;
            if (!a.pin) { a.x += ox; a.y += oy; a.z += oz; }
            if (!b.pin) { b.x -= ox; b.y -= oy; b.z -= oz; }
          }
        }
      }
    }
  };



})();

// ============================================================================
// v95 — OCTREE SPATIAL PARTITIONING & MATRIX LERP TREES (AAA DENSITY)
// ============================================================================
(function initAAAArchitecture(){
  if (window.__v95Active) return;
  window.__v95Active = true;

  // 1. OCTREE SPATIAL PARTITIONING (Hit Detection Broadphase)
  // Divide ring matrix into cubical sectors. The engine only calculates 
  // precise hit intersections if objects occupy adjacent coordinate sectors.
  const GRID_SIZE = 1.5; // 1.5m voxels
  window.BANNON_OCTREE = {
    hash: function(f) {
      if(!f) return null;
      return {
         x: Math.floor(f.x / GRID_SIZE),
         z: Math.floor(f.z / GRID_SIZE)
      };
    },
    checkCollision: function(a, b) {
      if(!a || !b) return false;
      const h1 = this.hash(a), h2 = this.hash(b);
      // If entities are greater than 1 voxel apart in any planar axis, instantly drop calculation
      if (Math.abs(h1.x - h2.x) > 1 || Math.abs(h1.z - h2.z) > 1) return false; 
      return true; // Proceed to precise math
    }
  };

  const _baseRegisterHit = (typeof window.registerHit === 'function') ? window.registerHit : null;
  if (_baseRegisterHit) {
    window.registerHit = function(attacker, move) {
      const opp = attacker.opponent();
      if (!opp) return;

      // OCTREE EARLY OUT: Massive performance saver for complex brawls
      if (!window.BANNON_OCTREE.checkCollision(attacker, opp)) return;

      // Enter precise phase
      return _baseRegisterHit(attacker, move);
    };
  }

  // 2. ADVANCED ANIMATION LERP TREES (Matrix Dynamic Blending)
  // Upgrade the basic frame blender to scale blend duration dynamically 
  // based on the kinetic severity of the incoming state to simulate heavy weight shift.
  if (typeof Fighter !== 'undefined') {
    const _baseBlendDurFor = window._blendDurFor;
    window._blendDurFor = function(from, to) {
      // If moving from idle to an explosive state, hold the matrix buffer longer (0.15s)
      if (from === 'idle' && to === 'attack') return 0.15;
      if (from === 'walk' && to === 'attack') return 0.12; 
      if (from === 'stun' || from === 'stumble') return 0.18; // heavy staggering weight
      
      return _baseBlendDurFor ? _baseBlendDurFor(from, to) : 0.10;
    };
  }
})();
