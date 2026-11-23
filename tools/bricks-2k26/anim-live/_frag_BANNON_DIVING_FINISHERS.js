
(function(){
'use strict';

/* ------------------------------------------------------------------ */
/* 0. Guards. A refused call is a result, not a crash. The single     */
/*    most important rule in this brick: a finisher trigger from a    */
/*    launch spot NEVER falls back to a generic dive. If the          */
/*    finisher cannot be resolved, the call refuses and the caller    */
/*    must hold / prompt / cancel — it must not play a generic dive.  */
/* ------------------------------------------------------------------ */
function refuse(reason){ return { ok:false, live:false, reason:reason }; }
function need(value, name){
  if (value === null || value === undefined)
    return 'blocked: ' + name + ' pending-decode — no value invented';
  return null;
}
/* Every 2K26 value this brick needs but does not have. One table, so
   the A1 / clip-decode lane can clear slots one at a time via
   applyDecodedRules() / applyDecodedClips() without editing logic. */
var PENDING_2K26 = {
  clipIds: null,        /* per-archetype 2K26 clip IDs — search the 4,829-clip
                           banks for Ladder* / Cage* / Cell* / Chamber* /
                           Dive* / Superplex* / OMG* names, then decode hits.
                           No ladder/cage finisher clip is in hand yet. */
  heightsM: null,       /* launch height per spot, metres — derived from the
                           extracted GLB / live ring at load, never hardcoded */
  fallDurationSec: null,/* launch -> impact, per spot+archetype */
  impactFrame: null,    /* clip frame the hit lands on (engine attack timing) */
  damage: null,         /* attacker/target damage + self-damage, per archetype */
  tableBreakThreshold: null, /* what breaks a table vs bounces off it */
  pinWindowSec: null,   /* pin-prompt window after a diving finisher lands */
  springboardRules: null,/* springboard dive gating, MatchCreatorTables.jsfb */
  chamberPodRules: null,/* pod-top / pod-breakout gating, MatchCreatorTables */
  cageTopFinisher: null, /* cage-top finisher CHOICE: NOT in 2K (owner correction 2026-11-22) — 2K forces a generic body splash off cage top. Bannon must wire free choice; no 2K clip earns it yet. */
  chamberPodFinisher: null, /* Chamber-pod finisher CHOICE: NOT in 2K — 2K forces a generic body splash / diving attack off the pod (attack button). Same correction. */
  cellTopFinisher: null, /* HIAC cell-top finisher CHOICE: NOT free in 2K — off the cell it is whatever move is on the attack button; the Ledge Finisher is a narrow per-wrestler R2+X prompt, not free choice. */
  announceTableRules: null, /* announce-table finisher gating: in 2K26 only moves with an '(Announce Table Finisher)' variant assigned in the moveset can do it; otherwise the finisher button does a generic move. Bannon: any finisher, any launch spot. */
  ladderSurfaceRules: null, /* finisher onto an opponent LAID ON a ladder (placement verb + ladder-as-target-surface). No 2K clip in hand. */
  springboardFinisherRules: null /* springboard finisher gating: in 2K25/26 springboard is fired by strike buttons (X/Square/Circle) after Lean To Ropes (Tap L1+LS), NOT by the finisher button; super heavyweights cannot springboard at all. Bannon: finisher button during springboard routes to YOUR finisher. */
};

/* ------------------------------------------------------------------ */
/* 1. Launch-spot registry.                                           */
/*    heightM: null everywhere — derived from the extracted GLB /     */
/*    live ring at load (see PENDING_2K26.heightsM). geometry: where  */
/*    the spot's geometry lives, or 'extract-pending'. climb: which   */
/*    existing climb system puts the attacker on the spot (or null    */
/*    if no climb system exists yet). throughTable: the spot CAN put  */
/*    someone through a table (target/table check decides whether it  */
/*    DOES — see §3). finisherOnly: true = a finisher trigger here   */
/*    must resolve a finisher, never a generic dive.                  */
/* ------------------------------------------------------------------ */
var LAUNCH_SPOTS = {
  ladder: {
    name:'Ladder (top)', source:'L2 — diving finisher off ladder, returned 2K25',
    geometry:'extract-pending — ladder_stock in BANNON_WEAPONS_2K26 (bakedfiles bf01/02/03); TLC 2009 .cak (BANNON_CAGES)',
    climb:'ladder-climb (BANNON_CAGES tlc / BANNON_MITB ladderGrabCheck shape; live climb blocked on multi-man)',
    matchTypes:['mitb_ladder','table','tlc','extreme_rules','falls_count_anywhere'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Owner spot #1. Swanton / Frog Splash / Super Stomp / RKO off the ladder, incl. through a table. Paired on-ladder finisher (L3) is a different move — not this spot\'s dive.'
  },
  turnbuckle: {
    name:'Turnbuckle (top)', source:'Owner spot #2; L14 Outside/Apron Superplex family',
    geometry:'live — BANNON_RING_2K ring kit (PR #351); turnbuckle position from the live ring at load',
    climb:'turnbuckle-climb (engine: climb to top turnbuckle; live state pending the playMatch tick hook)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:false,
    notes:'Off the turnbuckle as a finisher. Includes top-turnbuckle dives onto a grounded opponent inside the ring and onto an opponent at ringside (apron superplex family, L14).'
  },
  top_rope: {
    name:'Top Rope', source:'Owner spot #3',
    geometry:'live — BANNON_RING_2K ring kit; rope height from the live ring at load',
    climb:'rope-climb (engine: climb to top rope)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Off the top rope as a finisher. Through-table only when the target is on/over a table at ringside (see §3 table-break check) — a top-rope dive inside the ring is not a through-table spot by itself.'
  },
  middle_rope: {
    name:'Middle Rope', source:'Owner spot #4',
    geometry:'live — BANNON_RING_2K ring kit; rope height from the live ring at load',
    climb:'rope-climb (engine: climb to middle rope)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Off the middle rope as a finisher. Same through-table rule as top_rope: only when the target/table geometry actually lines up.'
  },
  springboard: {
    name:'Springboard (through the ropes)', source:'Owner spot #5 — dive through springboard',
    geometry:'live — BANNON_RING_2K ring kit (ropes); springboard state is engine-side',
    climb:'springboard (engine: run + spring off the ropes; no climb — a run-up)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Dive THROUGH the springboard (off the ropes, over the top rope to ringside). Gating pending MatchCreatorTables decode (PENDING_2K26.springboardRules). A springboard dive that lands on a table is a through-table candidate — the table check decides.'
  },
  springboard_running: {
    name:'Springboard — running', source:'Owner 2026-11-22 springboard finisher; 2K25 How to Springboard (RealSport101): run (L2/LT) to ropes, then strike button',
    geometry:'live — BANNON_RING_2K ring kit (ropes); springboard state is engine-side',
    climb:'springboard-running (engine: run-up + spring off the ropes; no climb)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Running springboard finisher. In 2K the springboard fires on a STRIKE button (X/Square/Circle), never on the finisher button — so a finisher trigger during a running springboard defaults to a generic springboard attack. Bannon routes the finisher button here to YOUR finisher (resolveFinisher, never generic). Through-table / onto announce table when the target/table line up.'
  },
  springboard_standing: {
    name:'Springboard — standing (rope grab)', source:'Owner springboard finisher; 2K25: stand at ropes, Tap L1/LB to grab, then strike button',
    geometry:'live — BANNON_RING_2K ring kit (ropes)',
    climb:'springboard-standing (engine: lean/grab ropes, Tap L1+LS)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Standing springboard finisher — same 2K default-generic trap as running: strike-button move, not your finisher. Bannon: finisher button routes to YOUR finisher.'
  },
  springboard_corner: {
    name:'Springboard — corner', source:'Owner springboard finisher; 2K25: near corner, Tap L1/LB, then strike button',
    geometry:'live — BANNON_RING_2K ring kit (ropes/corner)',
    climb:'springboard-corner (engine: corner lean + spring)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Corner springboard finisher. In 2K the corner springboard is the least reliable of the four (community: botches / does not fire). Bannon: same finisher routing as the other springboards.'
  },
  springboard_apron: {
    name:'Springboard — apron', source:'Owner springboard finisher; 2K25: from the apron, grab rope (L1/LB), then strike button — dive to outside',
    geometry:'live — BANNON_RING_2K ring kit (apron + ropes)',
    climb:'springboard-apron (engine: apron -> rope grab -> spring over the top rope to ringside)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Apron springboard finisher to the outside — onto an opponent on the floor, on a table, or on the announce table. This is the springboard-to-announce-table route.'
  },
  turnbuckle_to_announce_table: {
    name:'Turnbuckle / corner post -> announce table', source:'OWNER SPOT, 2026-11-22: Swanton from the ring corner post to the announce table — NOT a moonsault, NOT an elbow drop',
    geometry:'live — BANNON_RING_2K ring kit (turnbuckle) + announce table (0006/0007, extract-pending for the mesh; 0005_table GLB in hand)',
    climb:'turnbuckle-climb (engine)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'THE owner example. In 2K26, from the turnbuckle with an opponent on the announce table, the finisher button gives you a moonsault or an elbow drop (the move on that button) — NOT your Swanton. Bannon: resolveFinisher() routes to YOUR finisher slot (Swanton if that is your finisher), through the announce table, tableBreakCheck decides the break. Requires the opponent to be LAID on the announce table first (placement verb, §3b).'
  },
  top_rope_to_announce_table: {
    name:'Top rope -> announce table', source:'Owner; 2K25 announce-table guide: climb turnbuckle, R2+X finisher through the table — only if a table finisher is assigned',
    geometry:'live — ring kit + announce table',
    climb:'rope-climb (engine)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Top-rope finisher onto an opponent laid on the announce table, through it. Same 2K trap: only fires if the moveset has a table/announce-table finisher assigned; otherwise generic.'
  },
  ladder_to_announce_table: {
    name:'Ladder top -> announce table / table below', source:'Owner; 2K26 ladder-Swanton-through-table workaround (Coltttv): game does not allow it directly — climb ladder twice until the prompt appears; works only with a top-rope finisher',
    geometry:'extract-pending — ladder_stock; announce table 0006/0007',
    climb:'ladder-climb (BANNON_CAGES tlc)',
    matchTypes:['mitb_ladder','table','tlc','extreme_rules','falls_count_anywhere'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Ladder-top finisher through a table / announce table below. In 2K26 this is NOT direct: it needs the carry-throw-onto-table + climb-twice workaround, and even then the table can stay intact (MainEventMinute: Swanton lands, table does not break — SmackDown! Shut Your Mouth allowed it). Bannon: direct, and the table BREAKS (tableBreakCheck + break threshold, pending-decode).'
  },
  cell_top_to_announce_table: {
    name:'HIAC cell top -> announce table', source:'Owner correction 2026-11-22; L8 Ledge Finisher family',
    geometry:'extract-pending — HIAC 2009 .cak (profile slot 905)',
    climb:'cell-climb (BANNON_CAGES climb-cell / fight-on-top)',
    matchTypes:['hell_in_a_cell'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Cell-top finisher through the announce table — YOUR finisher, by choice. In 2K the dive off the cell is the attack button (X/A, 2K19 controls: Dive From Cell = attack button) and the Ledge Finisher is a narrow per-wrestler R2+X prompt at the edge. Bannon removes both gates.'
  },
  cage_top_to_announce_table: {
    name:'Steel cage top -> announce table / floor below', source:'Owner correction 2026-11-22',
    geometry:'extract-pending — steel cage stock in bakedfiles',
    climb:'cage-climb (BANNON_CAGES climb-out / fight-on-top)',
    matchTypes:['steel_cage','wargames'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Cage-top finisher onto a target below (announce table / floor / table). In 2K this is a forced generic body splash on the attack button — NOT your finisher. Bannon: free choice.'
  },
  apron_to_announce_table: {
    name:'Apron -> announce table / floor', source:'Owner; L14 Outside/Apron Superplex family; 2K26 Top Announce Table Finishers clips (apron jump onto prone opponent)',
    geometry:'live — ring kit apron + announce table',
    climb:'apron-climb (engine)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Apron finisher onto an opponent laid on the announce table or the floor — e.g. apron Swanton / apron superplex through the table. In 2K this is a per-move Announce Table Finisher variant or a generic apron dive; Bannon routes to YOUR finisher.'
  },
  stage_top: {
    name:'Entrance stage / ramp top -> table below', source:'Owner catch-all; SmackDown! Shut Your Mouth: climb the entrance stage, Swanton through a table (cited in the 2K26 no-Swanton-through-tables comparison, 2026-07-26)',
    geometry:'extract-pending — stage geometry from arena profiles / 2K26 kit stage',
    climb:'stage-climb (engine; pending arena stage geometry)',
    matchTypes:['falls_count_anywhere','extreme_rules','table'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Stage-top finisher through a table below — the old-games freedom 2K26 is criticised for losing. Bannon: same routing as ladder_to_announce_table.'
  },
  chamber_pod_top: {
    name:'Elimination Chamber — pod top', source:'Owner spot #6; L16 Pod People family',
    geometry:'extract-pending — BANNON_CAGES elimination_chamber (Rev_Free_Pack_2026.cak, 532,799,912 B, profile slot 183)',
    climb:'chamber-climb (pod climb; pod doors via BANNON_CAGES chamberPodOpen)',
    matchTypes:['elimination_chamber'],
    heightM:null, finisherOnly:true, throughTable:false,
    notes:'Finisher off a Chamber pod. Pod People (spear through a pod, L16) is the paired/pod-breakout cousin — same geometry, different move; it is not this spot\'s dive.'
  },
  chamber_top: {
    name:'Elimination Chamber — chamber top / structure top', source:'Owner spot #6 (Chamber pod/top)',
    geometry:'extract-pending — BANNON_CAGES elimination_chamber (same .cak as chamber_pod_top)',
    climb:'chamber-climb (structure climb; needs extracted Chamber GLB first)',
    matchTypes:['elimination_chamber'],
    heightM:null, finisherOnly:true, throughTable:false,
    notes:'Finisher off the top of the Chamber structure itself — YOUR finisher, by choice. Same correction as chamber_pod_top: in 2K the dive is the attack-button generic. Kept separate from chamber_pod_top: different launch height, different climb, same pending geometry.'
  },
  cage_top: {
    name:'Steel Cage — top', source:'Owner spot #7; L10 cage-top dive / finisher throw',
    geometry:'extract-pending — BANNON_CAGES steel_cage (stock cage in bakedfiles bf01/02/03, no file in hand)',
    climb:'cage-climb (BANNON_CAGES climb-out / fight-on-top; live climb blocked on extracted geometry + multi-man)',
    matchTypes:['steel_cage','wargames'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Finisher off the top of the cage, into people — YOUR finisher, by choice. CORRECTION 2026-11-22: in 2K this is a forced generic body splash on the attack button (2K17 skill Steel Cage Daredevil = diving attack gated by Top Rope Diver, not a finisher slot). PENDING_2K26.cageTopFinisher stays null until a Bannon clip/decode earns it. Through-table when the target is on a table below (announce-table line, L8 family).'
  },
  cell_top: {
    name:'Hell in a Cell — cell top', source:'L8 Ledge Finisher / L9 dive off cell',
    geometry:'extract-pending — BANNON_CAGES hell_in_a_cell (RedWolf_5_HIAC09.cak, 75,634,723 B, profile slot 905)',
    climb:'cell-climb (BANNON_CAGES climb-cell / fight-on-top; needs extracted cell GLB)',
    matchTypes:['hell_in_a_cell'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Finisher / throw off the top of the cell, incl. through the announce table — YOUR finisher, by choice. CORRECTION 2026-11-22: in 2K the dive off the cell is the attack button (2K19 controls: Dive From Cell = X/A) and the Ledge Finisher is a narrow per-wrestler R2+X prompt at the edge, not free choice. Put-opp.-through-cell-roof (L9) is a different spot outcome — same geometry, recorded here so it is not conflated with the dive.'
  },
  apron: {
    name:'Apron', source:'L14 Outside / Apron Superplex',
    geometry:'live — BANNON_RING_2K ring kit (apron from the live ring)',
    climb:'apron-climb (engine: climb to the apron; superplex family)',
    matchTypes:['all'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Apron superplex / apron dive as a finisher — through a table if one is placed at ringside (L14, verified 2K23). The table check (§3) decides; the apron alone does not imply a table.'
  },
  barricade: {
    name:'Barricade / ringside barrier', source:'Owner catch-all — dive into people at ringside',
    geometry:'extracted — barricade_modern_led.glb, 10,537,400 B / 48,448 tris (bakedfile01.cak), via BANNON_WEAPONS_2K26 EXTRACTED_DONE',
    climb:'barricade-climb (engine: climb / stand on the barricade; live state pending the playMatch tick hook)',
    matchTypes:['falls_count_anywhere','extreme_rules','table'],
    heightM:null, finisherOnly:true, throughTable:true,
    notes:'Dive off the barricade into people at ringside. Through-table when a table is set between barricade and target — table check decides.'
  },
  ladder_bridge: {
    name:'Ladder bridge', source:'L5 Ladder bridge + Ladder Bridge Powerbomb (bridge verified 2K25; Powerbomb verified 2K23)',
    geometry:'extract-pending — ladder_stock + ring geometry (bridge = ladder laid across ring/apron)',
    climb:'ladder-climb (bridge placement via the ladder weapon entry)',
    matchTypes:['mitb_ladder','table','tlc','extreme_rules'],
    heightM:null, finisherOnly:true, throughTable:false,
    notes:'Bridge spot, not a plain ladder spot: the launch surface is a ladder laid as a bridge. Ladder Bridge Powerbomb is the paired move here — a diving finisher off the bridge is the same registry entry with a different archetype.'
  }
};
/* "Anything else not named also counts" (§7): the registry is open.
   A spot the owner names later is added with registerLaunchSpot() —
   it is never silently mapped onto the nearest named spot, and a
   finisher from an unregistered spot still routes to the finisher
   (see resolveFinisher), it just records unregistered_spot:true so
   the geometry/climb gap is visible instead of hidden. */
function registerLaunchSpot(id, def){
  if (!id || LAUNCH_SPOTS[id]) return refuse('spot ' + id + ' already registered or invalid id');
  if (!def || !def.name) return refuse('registerLaunchSpot needs at least a name');
  LAUNCH_SPOTS[id] = {
    name:def.name, source:def.source || 'owner-added (unregistered spot, geometry pending)',
    geometry:def.geometry || 'extract-pending', climb:def.climb || null,
    matchTypes:def.matchTypes || ['all'],
    heightM:null, finisherOnly:true, throughTable:!!def.throughTable,
    notes:def.notes || ''
  };
  return { ok:true, spot:id };
}
function listLaunchSpots(){
  return Object.keys(LAUNCH_SPOTS).map(function(k){
    var s = LAUNCH_SPOTS[k];
    return { id:k, name:s.name, geometry:s.geometry, climb:s.climb,
      heightM:s.heightM, finisherOnly:s.finisherOnly, throughTable:s.throughTable };
  });
}

/* ------------------------------------------------------------------ */
/* 1b. Target surfaces — WHERE the opponent is laid. A finisher is    */
/*     launch spot x target surface, not launch spot alone. In 2K the  */
/*     target surface is what gates you: an opponent must be LAID on  */
/*     a table / announce table / ladder before the prompt appears,    */
/*     and the prompt only fires if your moveset has that exact       */
/*     surface-variant assigned. Bannon keeps the placement verb      */
/*     (carry / drag / whip / RS-up to lay them on it) and drops the  */
/*     moveset-variant gate: any finisher, any launch spot, any       */
/*     surface it can physically reach.                               */
/* ------------------------------------------------------------------ */
var TARGET_SURFACES = {
  mat:            { name:'Ring mat (inside)', placement:'none — opponent down in the ring', breakable:false },
  table:          { name:'Table (regular, in ring or ringside)', placement:'set table (X), lift opponent onto it (RS up), or whip into it', breakable:true, mesh:'0005_table GLB in hand' },
  announce_table: { name:'Announce table (ringside desk)', placement:'clear table (L1/LB), carry/drag/whip opponent to it, RS up to lay them flat; climb on top (R1/RB) for a standing table finisher', breakable:true, mesh:'0006_Announcer_Table + 0007_Cover .mcd, extract-pending' },
  ladder:         { name:'Ladder (opponent LAID ON a ladder, outside / in ring)', placement:'set ladder, carry/drag opponent, lay them across it — the owner spot: finisher ONTO them while they lie on the ladder', breakable:false, mesh:'ladder_stock, extract-pending' },
  ladder_bridge:  { name:'Ladder bridge (ladder laid apron -> barricade)', placement:'set up ladder bridge (L1+R1 in 2K25 controls)', breakable:false },
  barricade:      { name:'Barricade / ringside barrier', placement:'whip / carry opponent to the barricade', breakable:true },
  floor:          { name:'Ringside floor / arena floor', placement:'throw / whip opponent out of the ring', breakable:false },
  steel_steps:    { name:'Steel steps', placement:'opponent on / against the steps', breakable:false },
  apron:          { name:'Ring apron', placement:'opponent on the apron', breakable:false },
  crowd:          { name:'Crowd / ringside barrier area', placement:'brawl to ringside (crowd brawling, 2K26)', breakable:false },
  cell_roof:      { name:'HIAC cell roof (opponent on the roof)', placement:'climb cell, opponent on the roof', breakable:true },
  chamber_pod:    { name:'Chamber pod (opponent in / on a pod)', placement:'pod door open, opponent in pod', breakable:true },
  stage:          { name:'Entrance stage / ramp', placement:'brawl to the stage', breakable:false }
};
function listTargetSurfaces(){
  return Object.keys(TARGET_SURFACES).map(function(k){
    return { id:k, name:TARGET_SURFACES[k].name, placement:TARGET_SURFACES[k].placement, breakable:TARGET_SURFACES[k].breakable };
  });
}
/* Placement check: is the target actually LAID on the named surface?
   This is the placement verb 2K keeps (and Bannon keeps) — it is NOT
   a moveset gate. target.onSurface must equal the surface id. */
function targetOnSurface(target, surfaceId){
  if (!target) return refuse('no target for the surface check');
  if (!TARGET_SURFACES[surfaceId]) return refuse('unknown target surface ' + surfaceId);
  if (target.onSurface !== surfaceId)
    return { ok:false, live:false, reason:'target is not laid on ' + surfaceId + ' (onSurface=' + (target.onSurface || 'none') + ') — place them there first (carry/drag/whip/RS up), then trigger the finisher', fallback:'none' };
  return { ok:true, surface:surfaceId, breakable:TARGET_SURFACES[surfaceId].breakable };
}

/* ------------------------------------------------------------------ */
/* 2. Finisher routing — the core guarantee.                           */
/*    attacker: { id, finisherSlot, finisherClipId, finisherStocks,   */
/*    archetype }. finisherSlot is the attacker's OWN finisher slot   */
/*    (their moveset finisher, not a universal dive). finisherClipId  */
/*    is the decoded 2K26 clip for that finisher from this spot —     */
/*    null until the bank search + decode lands it.                   */
/*    NEVER default to a generic move: if the finisher cannot be      */
/*    resolved, this returns ok:false with fallback:'none' and the    */
/*    caller must NOT play a generic dive. genericDive() exists as a  */
/*    separate, explicitly-called function for NON-finisher dives     */
/*    (L4 Ladder Daredevil) and is never called from this path.       */
/* ------------------------------------------------------------------ */
var FINISHER_ARCHETYPES = {
  swanton:       { name:'Swanton Bomb', source:'Owner spot #1; L2 ladder-diving finisher family', clipId:null },
  frog_splash:   { name:'Frog Splash', source:'L2 ladder-diving finisher family', clipId:null },
  super_stomp:   { name:'Super Stomp / Double Foot Stomp', source:'L2 ladder-diving finisher family', clipId:null },
  rko_catch:     { name:'RKO (catching finisher, incl. off ladder)', source:'L2; L17 Catching Finisher (RKO outta nowhere)', clipId:null, catchType:true },
  elbow_drop:    { name:'Diving Elbow Drop', source:'Diving-finisher family (archetype label, clip pending)', clipId:null },
  senton:        { name:'Senton / Swanton variant', source:'Diving-finisher family (archetype label, clip pending)', clipId:null },
  moonsault:     { name:'Moonsault / 450 / Shooting Star family', source:'Diving-finisher family (archetype label, clip pending)', clipId:null },
  springboard_450:   { name:'Springboard 450 Splash', source:'2K26 new moves: Springboard 450 2 — springboard finisher archetype, clip pending', clipId:null },
  springboard_codebreaker:{ name:'Springboard Codebreaker', source:'2K26 new moves: Springboard Codebreaker — springboard finisher archetype, clip pending', clipId:null },
  springboard_moonsault:{ name:'Springboard Moonsault / Double Spring Moonsault', source:'2K26 new moves: Double Spring Moonsault 3/4 — springboard finisher archetype, clip pending', clipId:null },
  springboard_poison_rana:{ name:"Springboard Poison Rana", source:'2K26 new moves: Running Springboard Poison Rana 2 — springboard finisher archetype, clip pending', clipId:null },
  springboard_headbutt:{ name:'Springboard Headbutt', source:'2K26 new moves: Running Springboard Headbutt 2 / Springboard Headbutt 2 — springboard finisher archetype, clip pending', clipId:null },
  springboard_cutter:{ name:'Springboard Cutter / Springboard Stunner', source:'Springboard finisher family (archetype label, clip pending)', clipId:null },
  coast_to_coast:{ name:'Coast to Coast', source:'L17, verified 2K23', clipId:null },
  superplex_finisher:{ name:'Superplex as finisher (apron / cage / cell)', source:'L14/L15 family; Ring Breaker variant is super-heavyweight-only', clipId:null },
  ledge_finisher:{ name:'Ledge Finisher (off HIAC top, incl. through announce table)', source:'L8, verified 2K25', clipId:null }
};

function resolveFinisher(attacker, spotId, opts){
  opts = opts || {};
  var spot = LAUNCH_SPOTS[spotId];
  var unregistered = !spot;
  if (unregistered) {
    /* Anything else not named also counts: route it anyway, flag it. */
    spot = { name:spotId, finisherOnly:true, throughTable:false, matchTypes:['all'] };
  }
  if (!attacker || !attacker.id) return refuse('no attacker');
  /* The finisher slot is the attacker's own — a missing slot is a
     refusal, never a reason to borrow a generic dive. */
  if (!attacker.finisherSlot)
    return { ok:false, live:false, reason:'attacker has no finisher slot for this spot — refusing, NOT falling back to a generic dive', fallback:'none', spot:spotId, unregisteredSpot:unregistered };
  if (attacker.finisherStocks !== undefined && attacker.finisherStocks !== null && attacker.finisherStocks <= 0)
    return { ok:false, live:false, reason:'no finisher stock left — refusing, NOT falling back to a generic dive', fallback:'none', spot:spotId, unregisteredSpot:unregistered };
  /* Clip: the decoded 2K26 clip for THIS finisher from THIS spot.
     An archetype label is not a clip. Null clip = refuse, not a
     stand-in animation. */
  var clipId = attacker.finisherClipId || null;
  if (clipId === null) {
    var blocked = need(null, 'finisher clipId for ' + attacker.finisherSlot + ' from ' + spotId + ' (bank search + decode, PENDING_2K26.clipIds)');
    return { ok:false, live:false, reason:blocked, fallback:'none', spot:spotId, unregisteredSpot:unregistered,
      note:'No ladder/cage finisher clip is in hand yet — see bannon-removed-features.md §3' };
  }
  /* Target surface (new in this revision): if the caller names one,
     the target must actually be laid on it — placement, not a
     moveset gate. A missing/wrong surface is a refusal to PLACE them
     first, never a reason to play a generic move. */
  var targetSurface = opts.targetSurface || null;
  if (targetSurface && !TARGET_SURFACES[targetSurface])
    return { ok:false, live:false, reason:'unknown target surface ' + targetSurface, fallback:'none', spot:spotId, unregisteredSpot:unregistered };
  return { ok:true, live:false, sim:true, spot:spotId, unregisteredSpot:unregistered,
    attacker:attacker.id, finisherSlot:attacker.finisherSlot, clipId:clipId,
    archetype:opts.archetype || attacker.archetype || null,
    targetSurface:targetSurface,
    note:'SIM shape only until the live playMatch tick hook + decoded clip land' };
}
/* Convenience wrapper: resolve a finisher for a launch spot AND a
   target surface in one call (e.g. turnbuckle -> announce_table,
   springboard_apron -> table, ladder -> ladder). Same refusal rules. */
function resolveFinisherToSurface(attacker, spotId, surfaceId, opts){
  opts = opts || {};
  opts.targetSurface = surfaceId;
  var surfaceCheck = targetOnSurface(opts.target || null, surfaceId);
  if (opts.target && !surfaceCheck.ok) return surfaceCheck;
  return resolveFinisher(attacker, spotId, opts);
}

/* Generic dives are a separate, explicitly-called path (L4 Ladder
   Daredevil / Nosebleed Daredevil, non-finisher). It is never the
   fallback of resolveFinisher(). A caller that wants a generic dive
   must call this by name, with isFinisher:false stated. */
function genericDive(attacker, spotId){
  if (!attacker || !attacker.id) return refuse('no attacker');
  if (!LAUNCH_SPOTS[spotId]) return refuse('unknown spot ' + spotId + ' for a generic dive');
  return { ok:true, live:false, sim:true, generic:true, isFinisher:false,
    spot:spotId, attacker:attacker.id,
    note:'Generic (non-finisher) dive only — never call this from a finisher trigger' };
}

/* ------------------------------------------------------------------ */
/* 3. Target selection + table-break check.                            */
/*    fighters: [{id, position:{x,z}, state:'grounded'|'airborne'|   */
/*    'down'|'standing', onTable:bool, team}]. Attacker position is   */
/*    the launch spot's projected landing point {x,z} (horizontal    */
/*    only — vertical/height check is pending-decode, PENDING_2K26.  */
/*    heightsM, so it is NOT faked with a guessed height).            */
/*    Preference, in order (old-games behaviour — dive INTO people):  */
/*      1. grounded opponent under/nearest the landing point;         */
/*      2. grounded opponent nearest the landing point;               */
/*      3. airborne opponent in the flight path — ONLY for a catch-   */
/*         type archetype (rko_catch, L17); otherwise refused.        */
/*    No target in range = refuse. Never dive into empty space and    */
/*    call it a finisher.                                              */
/*    Table check: tables: [{id, kind:'table'|'announce_table'|      */
/*    'door'|'lighttube_table', set:bool, broken:bool}]. throughTable */
/*    is true only when the selected target is on/over a set table    */
/*    AND the spot allows it (LAUNCH_SPOTS[spot].throughTable). The   */
/*    break itself is pending-decode (threshold null) — the check      */
/*    reports the FLAG, the engine resolves the break once the        */
/*    threshold is decoded.                                            */
/* ------------------------------------------------------------------ */
function horizontalDistance(a, b){
  if (!a || !b) return Infinity;
  var dx = (a.x || 0) - (b.x || 0), dz = (a.z || 0) - (b.z || 0);
  return Math.sqrt(dx * dx + dz * dz);
}
function selectTarget(attacker, opponents, landingPoint, opts){
  opts = opts || {};
  if (!attacker || !attacker.id) return refuse('no attacker');
  if (!opponents || !opponents.length) return refuse('no opponents to dive into — refusing to dive into empty space');
  if (!landingPoint) return refuse('no landing point (launch-spot projected landing {x,z})');
  var self = attacker.id;
  var candidates = opponents.filter(function(o){ return o.id !== self; });
  if (!candidates.length) return refuse('no opponents to dive into');
  /* 1-2: grounded first, nearest first. 'down' counts as grounded. */
  var grounded = candidates.filter(function(o){
    return o.state === 'grounded' || o.state === 'down' || o.state === 'standing';
  }).sort(function(a, b){
    return horizontalDistance(a.position, landingPoint) - horizontalDistance(b.position, landingPoint);
  });
  if (grounded.length) {
    return { ok:true, target:grounded[0], how:'grounded-nearest',
      distance:horizontalDistance(grounded[0].position, landingPoint),
      heightCheck:'pending-decode (PENDING_2K26.heightsM — horizontal distance only)' };
  }
  /* 3: airborne — catch-type archetypes only. */
  var airborne = candidates.filter(function(o){ return o.state === 'airborne'; })
    .sort(function(a, b){
      return horizontalDistance(a.position, landingPoint) - horizontalDistance(b.position, landingPoint);
    });
  if (airborne.length) {
    var archetype = opts.archetype || attacker.archetype || null;
    var isCatch = archetype && FINISHER_ARCHETYPES[archetype] && FINISHER_ARCHETYPES[archetype].catchType;
    if (!isCatch)
      return { ok:false, live:false, reason:'only airborne opponent in range and archetype ' + (archetype || 'none') + ' is not a catching finisher (L17) — refusing', fallback:'none' };
    return { ok:true, target:airborne[0], how:'airborne-catch',
      distance:horizontalDistance(airborne[0].position, landingPoint),
      heightCheck:'pending-decode (PENDING_2K26.heightsM — horizontal distance only)' };
  }
  return refuse('no target in range for this spot');
}
function tableBreakCheck(target, tables, spotId){
  var spot = LAUNCH_SPOTS[spotId];
  if (!spot) return refuse('unknown spot ' + spotId);
  if (!spot.throughTable)
    return { ok:true, throughTable:false, reason:'spot ' + spotId + ' is not a through-table spot' };
  if (!target) return refuse('no target for the table check');
  if (!tables || !tables.length)
    return { ok:true, throughTable:false, reason:'no table set up' };
  var onTable = tables.filter(function(t){ return t.set && !t.broken; });
  var targetOnTable = !!target.onTable;
  if (!targetOnTable || !onTable.length)
    return { ok:true, throughTable:false, reason:'target is not on/over a set table' };
  return { ok:true, throughTable:true, table:onTable[0],
    breakResolved:false,
    reason:'through-table FLAG only — break threshold pending-decode (PENDING_2K26.tableBreakThreshold); the engine resolves the break once decoded. Table mesh in hand: 0005_table (BANNON_WEAPONS_2K26, 8,871,252 B .mcd).' };
}

/* ------------------------------------------------------------------ */
/* 4. Fall / impact / damage — shape only, all values pending.        */
/*    Phases: launch -> airborne -> impact -> landing -> pinPrompt.    */
/*    Nothing here invents a number: damage, fall duration and impact */
/*    frame are all null until decoded. impact() returns the phase    */
/*    record with those fields marked pending, so the caller can      */
/*    drive HUD / camera / pin prompt off the PHASES without ever     */
/*    reading a fake damage number.                                    */
/* ------------------------------------------------------------------ */
var DIVE_PHASES = ['launch','airborne','impact','landing','pinPrompt'];
function divePhases(){ return DIVE_PHASES.slice(); }
function impact(resolvedFinisher, targetSel, tableCheck, opts){
  opts = opts || {};
  if (!resolvedFinisher || !resolvedFinisher.ok)
    return refuse('no resolved finisher — impact() refuses without resolveFinisher() first (never impact a generic dive as a finisher)');
  if (!targetSel || !targetSel.ok)
    return refuse('no selected target — impact() refuses without selectTarget() first');
  return { ok:true, live:false, sim:true,
    phases:DIVE_PHASES.slice(),
    attacker:resolvedFinisher.attacker, target:targetSel.target.id,
    spot:resolvedFinisher.spot, clipId:resolvedFinisher.clipId,
    throughTable:!!(tableCheck && tableCheck.throughTable),
    table:tableCheck && tableCheck.table ? tableCheck.table.id : null,
    /* All pending-decode — read PENDING_2K26, never a number here. */
    damage:null, selfDamage:null, fallDurationSec:null, impactFrame:null,
    heightM:null, pinWindowSec:null,
    pending:['damage','selfDamage','fallDurationSec','impactFrame','heightM','pinWindowSec'],
    note:'SIM shape only. Damage/height/frame are null until the clip + MatchCreatorTables decodes land (Batch A1 + bank search).' };
}

/* ------------------------------------------------------------------ */
/* 5. Win-check hooks. Called AFTER impact() lands. Delegates to the  */
/*    existing win checks — it does not re-implement pin/submission.   */
/*    matchType: the 2K26 match-type id from BANNON_2K26_MATCHTYPES.   */
/*      - Table match + throughTable => TableBreak win (ObjectWin      */
/*        breakAttempt in BANNON_MATCH_ENGINES is the live check).     */
/*      - PinSubmission types => pin prompt after the dive (pin check  */
/*        itself lives in the live engine / BANNON_MATCH_ENGINES).     */
/*      - Finisher Match => the dive only counts if it WAS a finisher */
/*        (finisherGate in BANNON_MATCH_ENGINES) — this brick always   */
/*        is, by construction; a generic dive would fail the gate.     */
/*      - LMS / KO / Cage-escape / Chamber types => delegate to the    */
/*        matching BANNON_MATCH_ENGINES check; this hook only reports  */
/*        that a diving finisher landed, it does not decide the win.   */
/* ------------------------------------------------------------------ */
function afterDiveWinCheck(matchType, impactRecord, opts){
  opts = opts || {};
  if (!impactRecord || !impactRecord.ok)
    return refuse('no landed impact — win check refuses without impact() first');
  var throughTable = !!impactRecord.throughTable;
  if (matchType === 'table' && throughTable)
    return { ok:true, win:impactRecord.attacker, winCondition:'TableBreak',
      via:'BANNON_MATCH_ENGINES.breakAttempt (table break) — break itself pending tableBreakThreshold decode',
      pinPrompt:false };
  if (matchType === 'finisher_match')
    return { ok:true, win:null, winCondition:'FinisherMatch', counts:true,
      via:'BANNON_MATCH_ENGINES.finisherGate — this dive WAS a finisher, so it counts; pin/sub resolution is the live engine\'s',
      pinPrompt:true };
  /* Default for PinSubmission and everything else: a diving finisher
     earns a pin attempt, it does not itself end the match. */
  return { ok:true, win:null, winCondition:null, pinPrompt:true,
    pinWindowSec:null /* pending-decode (PENDING_2K26.pinWindowSec) */,
    via:'live engine pin check (BANNON_MATCH_ENGINES WinChecks) — prompt only, no win invented',
    note:'Cage-escape / Chamber / LMS / KO wins are decided by their own checks in BANNON_MATCH_ENGINES, not here.' };
}
function pinAfterDive(matchType, impactRecord){
  var hook = afterDiveWinCheck(matchType, impactRecord);
  if (!hook.ok) return hook;
  return { ok:true, pinPrompt:hook.pinPrompt, win:hook.win || null,
    winCondition:hook.winCondition || null, pinWindowSec:null,
    reason:'pin window pending-decode (PENDING_2K26.pinWindowSec)' };
}

/* ------------------------------------------------------------------ */
/* 6. Decoded-value intake (A1 / bank-search landing lane). Only     */
/*    fills slots the decode actually earns; unknown keys ignored.    */
/*    Clip intake is per-archetype: { swanton:'<clipId>', ... } —    */
/*    a clipId is a decoded 2K26 clip identifier, never a guess.      */
/* ------------------------------------------------------------------ */
function applyDecodedRules(decoded){
  if (!decoded || typeof decoded !== 'object') return PENDING_2K26;
  Object.keys(PENDING_2K26).forEach(function(k){
    if (decoded[k] !== undefined) PENDING_2K26[k] = decoded[k];
  });
  return PENDING_2K26;
}
function applyDecodedClips(clips){
  if (!clips || typeof clips !== 'object') return FINISHER_ARCHETYPES;
  Object.keys(clips).forEach(function(k){
    if (FINISHER_ARCHETYPES[k] && clips[k]) FINISHER_ARCHETYPES[k].clipId = clips[k];
  });
  return FINISHER_ARCHETYPES;
}
function applyDecodedHeights(heights){
  /* heights: { ladder:<metres>, turnbuckle:<metres>, ... } — derived
     from the extracted GLB / live ring, with the source recorded by
     the landing lane. A height with no source is not accepted here;
     the landing lane records it in the spec, not in this function. */
  if (!heights || typeof heights !== 'object') return LAUNCH_SPOTS;
  Object.keys(heights).forEach(function(k){
    if (LAUNCH_SPOTS[k] && heights[k] !== null && heights[k] !== undefined)
      LAUNCH_SPOTS[k].heightM = heights[k];
  });
  return LAUNCH_SPOTS;
}

/* ------------------------------------------------------------------ */
/* 7. Status / enable.                                                 */
/* ------------------------------------------------------------------ */
var LS_ENABLED = 'bannon_diving_finishers_enabled';
var enabled = false;
try { enabled = localStorage.getItem(LS_ENABLED) !== '0'; } catch (e) {}
function setEnabled(on){
  enabled = !!on;
  try { localStorage.setItem(LS_ENABLED, enabled ? '1' : '0'); } catch (e) {}
  return enabled;
}
function status(){
  var spots = listLaunchSpots();
  var clipsDecoded = 0;
  Object.keys(FINISHER_ARCHETYPES).forEach(function(k){
    if (FINISHER_ARCHETYPES[k].clipId) clipsDecoded++;
  });
  return { enabled:enabled, live:false, simOnly:true,
    launchSpots:spots.length, spotIds:spots.map(function(s){ return s.id; }),
    archetypes:Object.keys(FINISHER_ARCHETYPES).length,
    clipsDecoded:clipsDecoded,
    pending:PENDING_2K26,
    blockers:[
      'No diving-finisher clip decoded yet (bank search + decode, PENDING_2K26.clipIds)',
      'No launch height decoded/measured yet (PENDING_2K26.heightsM)',
      'Live playMatch tick hook not landed (live multi-man engine, BANNON_MATCH_ENGINES §1)',
      'Cage/Chamber/cell geometry extract-pending (BANNON_CAGES)',
      'MatchCreatorTables.jsfb undecoded (Batch A1, Tier 0)',
      'Cage-top / Chamber-pod finisher CHOICE not in 2K — Bannon must wire free choice (owner correction 2026-11-22)',
      'Announce-table / ladder-surface finisher clips not decoded yet (PENDING_2K26.announceTableRules / ladderSurfaceRules / springboardFinisherRules)'
    ] };
}

window.BANNON_DIVING_FINISHERS = {
  LAUNCH_SPOTS: LAUNCH_SPOTS, FINISHER_ARCHETYPES: FINISHER_ARCHETYPES,
  PENDING_2K26: PENDING_2K26, DIVE_PHASES: DIVE_PHASES,
  listLaunchSpots: listLaunchSpots, registerLaunchSpot: registerLaunchSpot,
  TARGET_SURFACES: TARGET_SURFACES, listTargetSurfaces: listTargetSurfaces, targetOnSurface: targetOnSurface,
  resolveFinisher: resolveFinisher, resolveFinisherToSurface: resolveFinisherToSurface, genericDive: genericDive,
  selectTarget: selectTarget, tableBreakCheck: tableBreakCheck,
  divePhases: divePhases, impact: impact,
  afterDiveWinCheck: afterDiveWinCheck, pinAfterDive: pinAfterDive,
  applyDecodedRules: applyDecodedRules, applyDecodedClips: applyDecodedClips,
  applyDecodedHeights: applyDecodedHeights,
  setEnabled: setEnabled, status: status
};
})();
