
(function(){
'use strict';

function refuse(reason){ return { ok:false, live:false, reason:reason }; }

/* ------------------------------------------------------------------ */
/* 1. Clip registry — measured facts only. `decoded:false` everywhere  */
/*    until registerDecoded() is called with decode proof.             */
/*    jsonPath is the LANDING path (repo), not a path that exists.     */
/* ------------------------------------------------------------------ */
var CLIP_REGISTRY = {
  coup_de_grace_2: {
    moveId: 'coup_de_grace_2', name: 'Coup De Grace 2 (Finn Balor top-rope double foot stomp)',
    source: 'bannon-mods/dexter-move-pack.zip', moveNumber: 54889,
    archetype: 'super_stomp', spots: ['top_rope', 'turnbuckle'],
    moveFile: 'Coup_de_Grâce_2.move (464 B)',
    clips: [
      { clipHash:'45139a000', file:'Clip #54889 [45139a000].clip', bytes:29888, sha256:'71c50049491674a0', tracks:73, adefFrames:345, adefValue:158.0, adefFile:'54889_0_0_0.json', role:'unverified', decoded:false },
      { clipHash:'45139a040', file:'Clip #54889 [45139a040].clip', bytes:15864, sha256:'519830ad41569d3d', tracks:26, adefFrames:227, adefValue:0.0, adefFile:'54889_50_0_0.json', role:'unverified', decoded:false },
      { clipHash:'45139a140', file:'Clip #54889 [45139a140].clip', bytes:12928, sha256:'613c40c7487598cf', tracks:26, adefFrames:186, adefValue:0.0, adefFile:'54889_140_0_0.json', role:'unverified', decoded:false },
      { clipHash:'45000b050', file:'Clip #54889 [45000b050].clip', bytes:23552, sha256:'b5fa598f90bbe848', tracks:73, adefFrames:267, adefValue:5.0, adefFile:'54889_50_1_0.json', role:'unverified', decoded:false },
      { clipHash:'45000b140', file:'Clip #54889 [45000b140].clip', bytes:17248, sha256:'786774953b4825c5', tracks:73, adefFrames:170, adefValue:0.0, adefFile:'54889_140_1_0.json', role:'unverified', decoded:false }
    ],
    /* First wired move (see wireCoupDeGrace). Attacker candidate is
       the _0_0_0 main clip 45139a000 (345f) — CANDIDATE only; FK
       decides attacker vs receiver after decode. */
    attackerCandidate: '45139a000'
  },
  rope_walk_coup_de_grace: {
    moveId: 'rope_walk_coup_de_grace', name: 'Rope Walk Coup De Grace (top-rope walk + double foot stomp)',
    source: 'bannon-mods/golden-modders-move-weapon-pack.zip', moveNumber: 40944,
    archetype: 'super_stomp', spots: ['top_rope', 'turnbuckle'],
    moveFile: 'Rope_Walking_Coup_De_Grace.move (472 B)',
    clips: [
      { clipHash:'61000a000', file:'Clip #40944 [40944a000].clip', bytes:46088, sha256:'df37714e28f66715', tracks:73, adefFrames:200, adefValue:35.0, adefFile:'40944_0_0_0.json', role:'unverified', decoded:false, mappingNote:'by elimination: payload identities leave this file as the only match for Adef clip 61000a000' },
      { clipHash:'45139a000', file:'Clip #40944 [40944a001].clip', bytes:29888, sha256:'ce5ec6183c0e2527', tracks:73, adefFrames:345, adefValue:157.0, adefFile:'40944_1_0_0.json', role:'unverified', decoded:false, mappingNote:'payload-identical to Dexter [45139a000] (same animation, different move-number header)' },
      { clipHash:'45139a030', file:'Clip #40944 [40944a030].clip', bytes:20272, sha256:'e0697304aad0d2e8', tracks:64, adefFrames:237, adefValue:0.0, adefFile:'40944_30_0_0.json', role:'unverified', decoded:false },
      { clipHash:'45139b030', file:'Clip #40944 [40944b030].clip', bytes:17200, sha256:'92fb5e1f5c209225', tracks:64, adefFrames:237, adefValue:0.0, adefFile:'40944_30_1_0.json', role:'unverified', decoded:false },
      { clipHash:'45139a040', file:'Clip #40944 [40944a040].clip', bytes:15864, sha256:'74f83d62b4e405bb', tracks:26, adefFrames:227, adefValue:0.0, adefFile:'40944_40_0_0.json', role:'unverified', decoded:false, mappingNote:'payload-identical to Dexter [45139a040]' },
      { clipHash:'45139b040', file:'Clip #40944 [40944b040].clip', bytes:13408, sha256:'1f12448c58f363fa', tracks:26, adefFrames:227, adefValue:0.0, adefFile:'40944_40_1_0.json', role:'unverified', decoded:false }
    ],
    attackerCandidate: '61000a000'
  },
  standing_shooting_star_kamigoye: {
    moveId: 'standing_shooting_star_kamigoye', name: 'Standing Shooting Star Kamigoye (standing-launch Shooting Star Press variant)',
    source: 'bannon-mods/dexter-move-pack.zip', moveNumber: 55256,
    archetype: 'shooting_star', spots: ['standing'],
    moveFile: 'Standing_Shooting_Star_Press_Kamigoye.move (464 B)',
    clips: [
      { clipHash:'55144a080', file:'Clip #55256 [55144a080].clip', bytes:13064, sha256:'0c0ea76d90cb7113', tracks:73, adefFrames:null, adefValue:null, adefFile:null, role:'unverified', decoded:false, mappingNote:'orphan: no Adef references this clip' },
      { clipHash:'55144a100', file:'Clip #55256 [55144a100].clip', bytes:40016, sha256:'cdd620c6f64179f5', tracks:73, adefFrames:null, adefValue:null, adefFile:null, role:'unverified', decoded:false, mappingNote:'orphan: no Adef references this clip' },
      { clipHash:'55144b000', file:'Clip #55256 [55144b000].clip', bytes:20496, sha256:'7a2c69e351ab3cf2', tracks:73, adefFrames:272, adefValue:0.0, adefFile:'55256_0_1_0.json', role:'unverified', decoded:false },
      { clipHash:'55144b080', file:'Clip #55256 [55144b080].clip', bytes:12032, sha256:'1de051c465e05552', tracks:73, adefFrames:null, adefValue:null, adefFile:null, role:'unverified', decoded:false, mappingNote:'orphan: no Adef references this clip' },
      { clipHash:'55144b100', file:'Clip #55256 [55144b100].clip', bytes:37208, sha256:'0351d2b138371876', tracks:73, adefFrames:null, adefValue:null, adefFile:null, role:'unverified', decoded:false, mappingNote:'orphan: no Adef references this clip' },
      { clipHash:'55155a000', file:'Clip #55256 [55155a000].clip', bytes:31720, sha256:'58649b34dd8aea3f', tracks:64, adefFrames:410, adefValue:71.0, adefFile:'55256_1_0_0.json', role:'unverified', decoded:false },
      { clipHash:'55155a080', file:'Clip #55256 [55155a080].clip', bytes:15408, sha256:'86a4e5f8320bf3e2', tracks:64, adefFrames:169, adefValue:0.0, adefFile:'55256_80_0_0.json', role:'unverified', decoded:false },
      { clipHash:'55155b000', file:'Clip #55256 [55155b000].clip', bytes:30312, sha256:'9a47b04b576d0c42', tracks:64, adefFrames:410, adefValue:71.0, adefFile:'55256_1_1_0.json', role:'unverified', decoded:false },
      { clipHash:'55155b080', file:'Clip #55256 [55155b080].clip', bytes:13048, sha256:'e142730b851ec5de', tracks:64, adefFrames:169, adefValue:0.0, adefFile:'55256_80_1_0.json', role:'unverified', decoded:false }
    ],
    missingClips: [{ clipHash:'55144a000', adefFile:'55256_0_0_0.json', adefFrames:272, note:'Adef references it, no .clip file in the pack — recover from the 2K26 banks or the move ships without that segment' }],
    attackerCandidate: null
  },
  stinger_splash_butterfly_suplex: {
    moveId: 'stinger_splash_butterfly_suplex', name: 'Stinger Splash – Butterfly Suplex (corner running splash + suplex)',
    source: 'bannon-mods/dexter-move-pack.zip', moveNumber: 55257,
    archetype: 'corner_splash', spots: ['turnbuckle'],
    moveFile: 'Stinger_Splash_+_Butterfly_Suplex.move (464 B)',
    clips: [
      { clipHash:'42208a025', file:'Clip #55257 [42208a025].clip', bytes:29976, sha256:'94933611541014a2', tracks:73, adefFrames:286, adefValue:3.0, adefFile:'55257_25_0_0.json', role:'unverified', decoded:false },
      { clipHash:'42208b025', file:'Clip #55257 [42208b025].clip', bytes:26632, sha256:'c292ff0e218d64d1', tracks:73, adefFrames:286, adefValue:3.0, adefFile:'55257_25_1_0.json', role:'unverified', decoded:false },
      { clipHash:'50200a000', file:'Clip #55257 [50200a000].clip', bytes:30488, sha256:'8b4644443987437b', tracks:64, adefFrames:409, adefValue:151.0, adefFile:'55257_1_0_0.json', role:'unverified', decoded:false },
      { clipHash:'50200b000', file:'Clip #55257 [50200b000].clip', bytes:32600, sha256:'65681fc34d94de13', tracks:64, adefFrames:409, adefValue:151.0, adefFile:'55257_1_1_0.json', role:'unverified', decoded:false }
    ],
    missingClips: [{ clipHash:'42208a000', adefFile:'55257_0_0_0.json', adefFrames:374, note:'Adef references it, no .clip file in the pack — likely the Stinger Splash segment itself; recover from the 2K26 banks' }],
    attackerCandidate: null
  }
};

/* ------------------------------------------------------------------ */
/* 2. Gap registry — every remaining clip family from the task brief.  */
/*    Status is honest: nothing here is decoded or live.               */
/* ------------------------------------------------------------------ */
var GAP_REGISTRY = [
  { id:'middle_rope_bomaye', name:'Middle Rope Bomaye (Big E middle-rope dive finisher)', source:'Golden pack, Manual Install/Middle Rope Bomaye/ — .move + defs only, NO .clip files', status:'missing-clip', next:'clip-name search in the 2K26 banks (4,829 clips) for Bomaye / MiddleRope*; decode hits; do not count defs as a clip' },
  { id:'vpw2_dives', name:'VPW2 dives — Frog Splash 0x2FED, Shooting Star Press 0x2FE3, Moonsault Press 0x2FDE, Superplex 0x2C25 + 20 top-rope grapple variants, springboard set 0x30D9–0x30E2, plancha/tope set 0x308A–0x309F', source:'bannon-sdks/aki/vpw2-decomp editmoveid.s (names+IDs); clips as NPY in repo pipeline only', status:'blocked-pr', next:'PR #128 must merge first (Mars reviews); then NPY -> Bannon clip conversion for the 1,101 used clips, retarget VPW2 skeleton -> Bannon rig, use verified receiver (P2) clips. Do not start conversion before the merge lands.' },
  { id:'ladder_cage_cell_chamber_launches', name:'Ladder / cage-top / cell-top / Chamber-pod launch finisher clips (Swanton, Frog Splash, Super Stomp, RKO off ladder; any finisher through a table; Break-Out Finisher; Pod People; Coast to Coast)', source:'nowhere in hand — no such clip/name in any searched source', status:'missing-clip', next:'run the actual bank name search where the manifests live (repo/VM): grep selection-all-verified.json + clip-catalog.json + animit-clip-map.json for Ladder*, Cage*, Cell*, Chamber*, OMG*, Dive*, Superplex*, Bridge*, Swanton*, Frog*, Springboard*, Turnbuckle*, TopRope*, RKO*, Splash*, Stomp* across all 4,829 records; decode hits with pull-animit-*.sh' },
  { id:'rumble_chamber_wargames_entry', name:'Rumble / Chamber / WarGames entry clips (timed entrant walks, pod doors, cage-door entries, over-the-top eliminations)', source:'none in hand; entry timing values (EntranceInterval, TeamAdvantage) refused pending MatchCreatorTables.jsfb decode', status:'missing-clip', next:'bank name search for Rumble*, Chamber*, WarGames*, Entry*, Pod*, Elimination*; decode MatchCreatorTables.jsfb (73,280 B, Tier 0, Batch A1) for the interval values first — the comebacks brick refuses without them' },
  { id:'j_opponent_paired', name:'J_Opponent paired clips — double-teams (Double Finisher, Triple Powerbomb, Corner Stampede), paired Ladder Finisher, superplex pairs', source:'receiver variants exist inside the 4,829 bank records; paired playback aligns per frame by the attacker clip J_Opponent track', status:'missing-wiring', next:'after the Coup De Grace pair decodes: FK-assign attacker/receiver roles, align per frame by J_Opponent (J_Dock / J_anim_origin contract), engine timing from the clip impact frame; verify in the side-by-side viewer (PR #147) — Bannon side must play full-length' },
  { id:'runin_ref_clips', name:'Run-in / referee clips (run-in sprint, ref ejection, ref bump / ref down, manager distraction, ref-blind window)', source:'none in hand', status:'missing-clip', next:'bank name search for Ref*, Rumble* (run-in), Manager*, RunIn*; ref state machine (C02) is the build-first dependency — C22/C23/C39 depend on it' },
  { id:'chain_hold_sub_pin_crawl_carry_weapon', name:'Chain / lockup, working-hold, submission-hold, pin-cover, crawl-to-ropes, carry (4 positions), drag, chair/weapon-grapple clips (incl. Conchairto)', source:'none in hand as clips; gameplay-systems brick has the state machines (chainChoose, workingHoldTick, submissionTick, pinTick, crawlTick, initiateCarry, dragTick) as pure logic', status:'missing-clip', next:'bank name search for Chain*, Hold*, Sub*, Pin*, Crawl*, Carry*, Drag*, Weapon*, Chair*, Grapple*; submission-clip gap (no poseHold/poseSub) and dive-clip gap (poseDive procedural, Frog Splash data-only) still block full paired-move coverage' },
  { id:'idle_walk_run_loops', name:'Idle / walk / run locomotion loops + strike/slam library (HANDOFF_CURRENT_WORK owed (a))', source:'in the 4,829-clip bank, undecoded; locomotion today is frame 0 of the chop', status:'missing-clip', next:'first decode batch on the VM after the Coup De Grace set: idle/walk/run loops first, then strikes — those are what BANNON_K26 AUTO needs next' }
];

/* ------------------------------------------------------------------ */
/* 3. Clip resolver.                                                   */
/* ------------------------------------------------------------------ */
function findClip(moveId, clipHash){
  var move = CLIP_REGISTRY[moveId];
  if (!move) return null;
  for (var i = 0; i < move.clips.length; i++)
    if (move.clips[i].clipHash === clipHash) return move.clips[i];
  return null;
}
function createClipResolver(){
  var decoded = {}; /* clipHash -> { jsonHash, frames, tracks, role, bitConsumptionExact, fkChecked } */
  function registerDecoded(moveId, clipHash, proof){
    var clip = findClip(moveId, clipHash);
    if (!clip) return refuse('unknown clip ' + clipHash + ' for move ' + moveId);
    if (!proof || proof.bitConsumptionExact !== true)
      return refuse('decode proof required: exact bit consumption (AnimIT standard) for ' + clipHash);
    if (proof.frames !== clip.adefFrames && clip.adefFrames !== null)
      return refuse('frame mismatch for ' + clipHash + ': decoded ' + proof.frames + ' vs Adef ' + clip.adefFrames + ' — do not land until reconciled');
    if (proof.tracks !== clip.tracks)
      return refuse('track mismatch for ' + clipHash + ': decoded ' + proof.tracks + ' vs header ' + clip.tracks);
    if (proof.role !== 'attacker' && proof.role !== 'receiver')
      return refuse('role for ' + clipHash + ' must be attacker/receiver assigned by FK check, never by the a/b variant name');
    if (proof.fkChecked !== true)
      return refuse('FK role check required for ' + clipHash + ' (receiver hips lifted/inverted test)');
    if (!proof.jsonHash) return refuse('decoded JSON hash filename required for ' + clipHash);
    /* Decode state lives on THIS resolver only — the shared
       CLIP_REGISTRY holds measured facts and is never mutated, so a
       fresh resolver still refuses until it is handed proof. */
    decoded[clipHash] = { jsonHash: proof.jsonHash, frames: proof.frames, tracks: proof.tracks,
      role: proof.role, fkChecked: true, bitConsumptionExact: true,
      impactFrame: (proof.impactFrame !== undefined) ? proof.impactFrame : null,
      jsonPath: 'assets/moves/2k26/clips-animit/' + proof.jsonHash + '.json' };
    return { ok:true, clipHash:clipHash, role:proof.role, jsonPath:decoded[clipHash].jsonPath };
  }
  function resolve(moveId, opts){
    opts = opts || {};
    var move = CLIP_REGISTRY[moveId];
    if (!move) return refuse('unknown move ' + moveId);
    var clipHash = opts.clipHash || move.attackerCandidate;
    if (!clipHash) return refuse('no attacker clip candidate recorded for ' + moveId + ' — decode + FK-assign one first');
    var clip = findClip(moveId, clipHash);
    if (!clip) return refuse('clip ' + clipHash + ' not in registry for ' + moveId);
    var d = decoded[clipHash];
    if (!d)
      return refuse('clip ' + clipHash + ' (' + move.name + ') is NOT decoded yet — staged only in ~/workspace/bannon-fill-gaps/clips/, decode on the VM first; refusing, NOT playing a procedural pose or a generic dive');
    if (d.role !== 'attacker')
      return refuse('clip ' + clipHash + ' is FK-assigned as ' + d.role + ', not attacker — refusing, pick the attacker clip');
    var pair = null;
    if (opts.needReceiver) {
      var receivers = move.clips.filter(function(c){ return decoded[c.clipHash] && decoded[c.clipHash].role === 'receiver'; });
      if (!receivers.length)
        return refuse('no decoded receiver clip for ' + moveId + ' yet — paired move cannot play; refusing, NOT playing the attacker solo as a paired move');
      pair = receivers[0];
    }
    return { ok:true, live:false, moveId:moveId, clipHash:clipHash, jsonPath:d.jsonPath,
      frames:d.frames, impactFrame:d.impactFrame,
      receiver: pair ? { clipHash:pair.clipHash, jsonPath:decoded[pair.clipHash].jsonPath } : null,
      note:'decoded clip — playable via BANNON_K26.play; live match play still needs the #130 seam merged' };
  }
  function listMoves(){
    return Object.keys(CLIP_REGISTRY).map(function(id){
      var m = CLIP_REGISTRY[id];
      return { moveId:id, name:m.name, archetype:m.archetype, spots:m.spots,
        clips:m.clips.length, decoded:m.clips.filter(function(c){ return !!decoded[c.clipHash]; }).length,
        missingClips:(m.missingClips || []).map(function(x){ return x.clipHash; }) };
    });
  }
  function decodedCount(){
    return Object.keys(decoded).length;
  }
  return { registerDecoded:registerDecoded, resolve:resolve, listMoves:listMoves,
    decodedCount:decodedCount, registry:CLIP_REGISTRY, gaps:GAP_REGISTRY };
}

/* ------------------------------------------------------------------ */
/* 4. The one wired move: Coup De Grace, super_stomp, top_rope.       */
/*    The wiring RECORD is written now; the play path is gated on      */
/*    decode (resolver) + the #130 move-execution seam (open PR).      */
/* ------------------------------------------------------------------ */
function wireCoupDeGrace(resolver, diving){
  var move = CLIP_REGISTRY.coup_de_grace_2;
  var rec = { moveId:'coup_de_grace_2', name:move.name, archetype:'super_stomp',
    spots:['top_rope','turnbuckle'], finisherSlot:'coup_de_grace',
    attackerClipHash:move.attackerCandidate,
    attackerClipFile:'Clip #54889 [45139a000].clip (29,888 B, 73 tracks, Adef 345f)',
    receiverClipHashes:['45139a040','45139a030','45139b030','45139b040','45000b050','45000b140'],
    receiverNote:'candidate hashes only — roles UNVERIFIED until FK after decode; do not hard-wire any one as the receiver',
    seam:'PR #130 (M5 move-execution seam, open, stacked on #117) — the clip must cross ExecuteWiredMove (lift/struggle/exertion gates) to become a fought move; BANNON_K26.play alone is playback, not a move',
    status:'draft-gated-on-decode' };
  if (!resolver) return { ok:false, live:false, reason:'no clip resolver — cannot gate the wiring', record:rec };
  var r = resolver.resolve('coup_de_grace_2', { needReceiver:true });
  if (!r.ok) return { ok:false, live:false, reason:r.reason, gate:'decode', record:rec };
  /* Decoded: hand the archetype clip to the diving brick the way it
     expects it (applyDecodedClips takes per-archetype clipIds). The
     clipId here is the decoded JSON hash filename, assigned at decode
     time by registerDecoded — never guessed in advance. */
  if (diving && diving.applyDecodedClips)
    diving.applyDecodedClips({ super_stomp: r.clipHash });
  rec.status = 'wired-draft';
  rec.clipJsonPath = r.jsonPath; rec.receiver = r.receiver;
  return { ok:true, live:false, record:rec, resolved:r,
    note:'wired in draft only — live play still needs #130 merged + the playMatch tick hook appended + phone_play census' };
}

/* ------------------------------------------------------------------ */
/* 5. playMatch tick hook. The live engine calls tick() once per tick. */
/*    Deps are injected: { diving, comebacks, gameplay, matchtypes,    */
/*    resolver, playClip }. Any missing dep degrades to a refusal,     */
/*    never to a silent generic move.                                  */
/* ------------------------------------------------------------------ */
function createPlayMatchHook(deps){
  deps = deps || {};
  var diving = deps.diving || null, comebacks = deps.comebacks || null;
  var resolver = deps.resolver || null, playClip = deps.playClip || null;
  function tick(match, dtSec, ctx){
    ctx = ctx || {};
    var out = { ok:true, live:false, elapsedSec:null, events:[], refused:[] };
    if (!match) return refuse('no match state — tick needs the live match object');
    /* 5a. Multi-man + comeback clocks first (the comebacks brick
       already owns matchTick: clock, comeback cooldowns/payoffs,
       momentum decay, Rumble/Chamber/WarGames entry queue). */
    if (comebacks && comebacks.matchTick) {
      var mt = comebacks.matchTick(match, dtSec, ctx);
      out.elapsedSec = mt.elapsedSec; out.done = mt.done; out.winner = mt.winner;
      if (mt.done) out.events.push({ t:'match-done', winner:mt.winner });
    } else {
      out.refused.push('comebacks.matchTick missing — multi-man clock, comeback cooldowns and entry queue do NOT advance this tick');
    }
    /* 5b. Comeback beats: a fighter mid-comeback advances on input;
       any other active fighter may interrupt (the multi-man rule 2K
       never had). Inputs arrive in ctx.comebackInputs [{fighterId,
       input}]; no input = no beat, never an auto-pass. */
    if (comebacks && match.comebacks && ctx.comebackInputs) {
      ctx.comebackInputs.forEach(function(inp){
        var cb = match.comebacks[inp.fighterId];
        if (!cb) return;
        var beat = comebacks.comebackBeat(cb, inp.input, ctx.nowSec != null ? ctx.nowSec : (match.elapsedSec || 0), { match:match });
        out.events.push({ t:'comeback-beat', fighter:inp.fighterId, ok:beat.ok });
        if (beat.complete) out.events.push({ t:'comeback-complete', fighter:inp.fighterId });
      });
    }
    /* 5c. Finisher triggers from launch spots. ctx.triggers:
       [{fighterId, spotId, targetSurface}]. Order is the diving
       brick's call order: resolveFinisher -> selectTarget ->
       tableBreakCheck -> resolver -> playClip -> impact ->
       afterDiveWinCheck. ANY refusal holds the trigger — the caller
       must hold / prompt / cancel, never play a generic dive. */
    (ctx.triggers || []).forEach(function(tr){
      if (!diving || !diving.resolveFinisher) {
        out.refused.push('diving.resolveFinisher missing — finisher trigger for ' + tr.fighterId + ' from ' + tr.spotId + ' HELD, no generic dive played');
        return;
      }
      var fighter = (match.fighters || []).filter(function(f){ return f.id === tr.fighterId; })[0]
        || { id:tr.fighterId, finisherSlot:tr.finisherSlot || null, finisherClipId:tr.finisherClipId || null, finisherStocks:tr.finisherStocks };
      var resolved = diving.resolveFinisher(fighter, tr.spotId, { archetype:tr.archetype, targetSurface:tr.targetSurface || null });
      if (!resolved.ok) { out.refused.push(resolved.reason); return; }
      if (!resolver) { out.refused.push('clip resolver missing — resolved finisher for ' + tr.fighterId + ' HELD'); return; }
      var clip = resolver.resolve(tr.moveId || 'coup_de_grace_2', { clipHash:resolved.clipId, needReceiver:true });
      if (!clip.ok) { out.refused.push(clip.reason); return; }
      if (!playClip) { out.refused.push('clip player missing — decoded clip ' + clip.clipHash + ' HELD, not played'); return; }
      var target = null;
      if (diving.selectTarget) {
        var sel = diving.selectTarget(fighter, (match.fighters || []).filter(function(f){ return f.id !== fighter.id; }), tr.landingPoint || null, { archetype:resolved.archetype });
        if (!sel.ok) { out.refused.push(sel.reason); return; }
        target = sel.target;
      }
      var tableCheck = diving.tableBreakCheck ? diving.tableBreakCheck(target, ctx.tables || [], tr.spotId) : { throughTable:false };
      var played = playClip(fighter, clip, target, { spotId:tr.spotId, throughTable:tableCheck.throughTable });
      if (!played || !played.ok) { out.refused.push('clip player refused ' + clip.clipHash); return; }
      var impactRec = diving.impact ? diving.impact(resolved, { target:target }, tableCheck) : { ok:true, attacker:fighter.id };
      var win = diving.afterDiveWinCheck ? diving.afterDiveWinCheck(match.matchType || 'singles', impactRec) : { pinPrompt:true };
      out.events.push({ t:'diving-finisher', fighter:fighter.id, spot:tr.spotId,
        clipHash:clip.clipHash, receiver:clip.receiver ? clip.receiver.clipHash : null,
        throughTable:tableCheck.throughTable, win:win.win || null, pinPrompt:!!win.pinPrompt });
    });
    /* 5d. Pin breakups by any third party + run-in checks delegate to
       the comebacks brick; this hook only routes the live engine's
       events into it (ctx.pinBreakups, ctx.runInTriggers). */
    if (comebacks) {
      (ctx.pinBreakups || []).forEach(function(pb){
        var r = comebacks.pinBreakup(match, pb.pinId, pb.breakerId);
        out.events.push({ t:'pin-breakup', pin:pb.pinId, breaker:pb.breakerId, ok:r.ok });
      });
      (ctx.runInTriggers || []).forEach(function(ri){
        var pool = comebacks.createRunInPool ? comebacks.createRunInPool(ri.pool || {}) : null;
        var chk = pool ? comebacks.runInCheck(match, pool.pool || pool, ri.trigger || {}) : { ok:false };
        out.events.push({ t:'run-in-check', ok:chk.ok, runIn:!!chk.runIn });
      });
    }
    return out;
  }
  return { tick:tick, wireCoupDeGrace:function(){ return wireCoupDeGrace(resolver, diving); } };
}

function status(resolver){
  var total = 0;
  Object.keys(CLIP_REGISTRY).forEach(function(id){
    total += CLIP_REGISTRY[id].clips.length;
  });
  /* Decode count belongs to a resolver instance (per-resolver state);
     with no resolver passed the honest count is 0. */
  var decoded = (resolver && resolver.decodedCount) ? resolver.decodedCount() : 0;
  return { live:false, simOnly:true,
    clipsStaged:total, clipsDecoded:decoded, uniquePayloads:22,
    moves:listMovesShim(decoded),
    gaps:GAP_REGISTRY.map(function(g){ return { id:g.id, status:g.status }; }),
    blockers:[
      'No clip decoded yet — 0/24 .clip files decoded (decoder is repo-only, no .NET in this sandbox; VM step)',
      'PR #130 move-execution seam open (stacked on #117, Mars reviews) — decoded clips can play, not fight',
      'PR #128 VPW2 open (Mars reviews) — VPW2 dive conversion blocked on the merge',
      'MatchCreatorTables.jsfb undecoded (Batch A1, Tier 0) — entry intervals, table-break threshold, pin window all refused',
      'This brick + the two draft bricks not appended / not merged / not on the playable build',
      'Live playMatch tick hook not landed — this file IS the hook draft; landing is VM-only (branch -> PR -> append -> both deploy lists -> phone_play census)'
    ] };
  function listMovesShim(resolver){
    if (resolver && resolver.listMoves) return resolver.listMoves();
    return Object.keys(CLIP_REGISTRY).map(function(id){
      var m = CLIP_REGISTRY[id];
      return { moveId:id, clips:m.clips.length, decoded:0 };
    });
  }
}

var API = {
  CLIP_REGISTRY: CLIP_REGISTRY, GAP_REGISTRY: GAP_REGISTRY,
  createClipResolver: createClipResolver, wireCoupDeGrace: wireCoupDeGrace,
  createPlayMatchHook: createPlayMatchHook, status: status
};
if (typeof window !== 'undefined') window.BANNON_FILL_GAPS_WIRING = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
