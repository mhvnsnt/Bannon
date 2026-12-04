// ============================================================================
// BANNON LANE E — CAMERA + BLOOM + ENTRANCE + ARENA ARTIFACTS
// (audit F10, D9, D10, D11, D12, D18 + playtest visuals; priority 5)
//
// WHAT THIS IS
//   The presentation brick for the match: how far the hard camera sits, where
//   the entrance camera goes, how hard the bloom pass hits, how bright the
//   ropes glow, where the ringside weapons rest, and the one-line completion
//   of the P1-6 crowd impostor (see E-CROWD below). The engine text edits in
//   splice_lane_E.py are the authoritative fix; this fragment is the single
//   source of truth for the numbers (pure functions the node tests import)
//   plus a runtime guard that keeps the tier system from re-opening the
//   bloom envelope and a verify() the headless tests call on the live page.
//
// 2K26 GROUNDING — HONEST LABELS
//   No 2K26 camera distance or bloom value is in hand. The decrypt inventory
//   (~/workspace/bannon-decrypt-all/inventory.md Q6) names the file that holds
//   them — director2_wwe.iff (1.78 MB, in bf01, NOT extracted; unlock is
//   Aurora CAK Foundry v1.7.5a) — and community guides only list toggles
//   (Camera Cuts On, Dynamic Camera On, Entrance Camera Default), no numbers.
//   Every target below is therefore [INFERRED], derived from the frame math
//   in matchDist/frameFraction, not from a 2K26 file. When director2_wwe.iff
//   is decoded, these numbers get replaced by the real ones.
//   What IS from real game files: the 2K19 bowl profiles the crowd sits on
//   (arstadium00029/00022/00011), the RAW_2K arena GLB geometry, and the
//   WWE 2K broadcast framing rule the camera retune copies (hard cam on the
//   long side, fighters ~1/3 of frame height, full bodies with visible
//   limbs and holds — the 2K broadcast default the owner plays against).
//
// SPLICE ORDER (steer 2026-11-23): playability -> performance -> AUDIT ->
//   lane E. splice_lane_E.py asserts the audit markers before applying its
//   own edits, so this brick never lands on an engine that lacks them.
//
// DO NOT RE-AUTHOR (audit fixes, already proved 187/187):
//   B3 white pixel block (soft-dot map + NormalBlending + smoke cap 0.9),
//   B6 crowd reorder (hide old crowd only after a successful 2K build),
//   B7 HUD overlap. This brick touches none of those lines.
// ============================================================================
(function(){
  'use strict';

  // --- E-CAM: match camera ---------------------------------------------------
  // BEFORE: dist = clamp(4.8 + sep*0.5, 5.2, 9.5); hardZ = 6.5 + dist*0.48
  //   -> camera ~9.3 m from the fighters' midpoint; a 1.78 m fighter is
  //      ~20-22% of frame height (FOV 50). Limbs and holds are unreadable.
  // AFTER [INFERRED]: dist = clamp(3.6 + sep*0.45, 4.0, 6.5);
  //   hardZ = 2.6 + dist*0.55 -> at sep 2 m: dist 4.5, hardZ 5.08,
  //   camera-to-mid ~5.15 m, fighter ~37% of frame height, full bodies
  //   with visible limbs. Portrait +2.6 and lowAction +0.5 are KEPT
  //   (portrait horizontal FOV is narrow; a downed fighter needs the room).
  function matchDist(sep, portrait, lowAction){
    var d = Math.min(6.5, Math.max(4.0, 3.6 + sep * 0.45));
    if (portrait) d += 2.6;
    if (lowAction) d += 0.5;
    return d;
  }
  function hardZ(dist){ return 2.6 + dist * 0.55; }
  // Fraction of frame height a 1.78 m fighter occupies at this distance
  // (vertical FOV 50 deg). Old camera: ~0.20. New camera at sep 2: ~0.37.
  function frameFraction(dist, heightM){
    var h = (heightM == null ? 1.78 : heightM);
    var vis = 2 * dist * Math.tan(25 * Math.PI / 180);
    return h / vis;
  }

  // --- E-ENT: entrance shots -------------------------------------------------
  // BEFORE: RAMP px fx+3.1 put the camera over the floor seats (floor seats
  //   start at r 5.0 m; camera at ~(3.1, 1.45, fz) -> r ~6.75 m, inside the
  //   floor-seat band) and every shot sat at y 0.85-1.5, so the blend path
  //   from the match camera dipped THROUGH the seated crowd. STAGE/RING
  //   shots were low enough to hide the ring behind crowd heads.
  // AFTER [INFERRED]: every shot at y >= 1.6 (above seated heads, whose
  //   tops are ~1.35 m), RAMP pulled inside the ramp corridor (rampHalf
  //   1.9 -> lateral +1.4), RING raised and tightened. The shot table is
  //   the same shape shotFor() returns; the splice edits the literals.
  var ENTRANCE_SHOTS = {
    STAGE: { px: 0,    py: 2.10, pz: '-(hz)+1.2', note: 'wide, from the ring back at the curtain' },
    RAMP:  { px: 1.4,  py: 2.05, pz: 'fz+1.6',    note: 'alongside, inside the ramp corridor' },
    APRON: { px: 0.4,  py: 2.05, pz: '-(hz)+2.4', note: 'over the ropes, above heads' },
    RING:  { px: 1.2,  py: 1.60, pz: 'fz+1.4',    note: 'hero angle, raised off the mat' }
  };

  // --- E-BLOOM + E-ROPE: blow-out (D11) and rope colour (D18) ---------------
  // One cause, one fix. The ropes are MeshStandardMaterial color #ff4500
  // with emissiveIntensity 2.2 (procedural ring) / 1.4 (hex ring); under
  // UnrealBloomPass(1.35, 0.52, 0.72) the red-orange ropes exceed the
  // threshold at close angles and bloom to cream/white-yellow, while at
  // distance they read red-orange — that IS the D18 inconsistency, and
  // the same blow-out whites the ring at the reproducing angles (D11).
  // AFTER [INFERRED]: bloom (0.90, 0.45, 0.85) — only true emissives
  //   (impact flashes, eyes) clear the threshold; ropes 2.2/1.4 -> 0.7.
  //   P2-15 already turns bloom OFF on phones; this retune is the
  //   angle-specific desktop envelope and does not touch the phone path.
  var BLOOM = { strength: 0.90, radius: 0.45, threshold: 0.85 };
  var ROPE_EMISSIVE = 0.7;

  // Runtime guard: the tier system calls BVISUAL.setBloom with its own
  // values. Clamp any enable into the retuned envelope (never disable:
  // null args and setBloomEnabled pass through untouched).
  function guardBloom(){
    try{
      var V = window.BVISUAL;
      if (!V || typeof V.setBloom !== 'function' || V.__laneE_guarded) return false;
      var orig = V.setBloom;
      V.setBloom = function(strength, radius, threshold){
        if (strength != null) strength = Math.min(strength, BLOOM.strength + 0.05);
        if (threshold != null) threshold = Math.max(threshold, BLOOM.threshold - 0.03);
        if (radius != null) radius = Math.min(radius, BLOOM.radius + 0.05);
        return orig.call(V, strength, radius, threshold);
      };
      V.__laneE_guarded = true;
      return true;
    }catch(e){ return false; }
  }

  // --- E-PROPS: foreground weapons (B4) --------------------------------------
  // CAUSE (settled by probe, 2026-11-23): BANNON_WEAPONS.spawnAll() runs
  //   from a per-frame setInterval with NO match-type gate and NO STIP
  //   gate, so a plain singles match spawns all 9 weapons at the SPAWNS
  //   table. TABLE (0,0,3.9) sits dead centre in the hard-cam corridor
  //   between the camera and the ring; LADDER (-5.4,0,0) leans on the
  //   ring post in frame; CHAIR (4.6,0,2.6) / BAT (-4.6,0,2.6) sit in
  //   the near foreground. The audit's B4 trace missed this caller (it
  //   traced STIP.arm/dressWeapons/BANNON_PROPS only).
  // FIX: move the four foreground items to the far side, outside the
  //   hard-cam corridor (z in [2,6] near side) and clear of the ramp
  //   corridor (|x| < 2). Nothing is removed; pickup (nearestItem 0.9 m)
  //   still works from ringside. Spacing between neighbours >= 1.0 m.
  var PROP_SPAWNS = {
    STEEL_CHAIR:  [-5.8, 0, -3.2],
    BASEBALL_BAT: [ 5.8, 0, -3.2],
    TABLE:        [-4.2, 0, -4.8],
    LADDER:       [ 4.2, 0, -4.8]
    // unchanged: BARBWIRE_BAT (-4.6,0,-2.6), SHOVEL (4.6,0,-2.6),
    // STEEL_STEPS (6.4,0,4.2), ANNOUNCE_DESK (0,0,-5.4),
    // WOOD_CRATE (5.6,0,-4.2), CARDBOARD_BOX (-6.4,0,-4.4)
  };
  function propInCameraCorridor(x, z){
    return (z >= 2 && z <= 6 && Math.abs(x) < 3);
  }

  // --- E-CROWD: P1-6 completion (B6 deeper cause, PROVEN) --------------------
  // The combined-proof engine shows NO crowd (live build: 3000 fans, 32
  // draw calls, 406,110 tris). Cause: the P1-6 performance edit added
  // 'billboard' to PARTS + geos + the far-fan branch, but NOT to the
  // per-kind spec buckets or materials. The first far fan (rWorld > 16 m)
  // calls add('billboard', ...) -> spec['billboard'].push on undefined ->
  // TypeError -> build() throws mid-loop after 280 near fans ->
  // fans 280, ims [], group null, drawCalls 0, tris 0. The pre-audit
  // onArenaBuilt had already hidden the old crowd, so nothing renders.
  // The splice adds the three missing lines (spec bucket, atlas material
  // with DoubleSide per the P1-6 NOTE, aPattern for the billboard kind).
  // With them, build() completes: 3000 fans at medium, far fans 2 tris.
  var CROWD_FIX = {
    specBucket: 'billboard: []',
    material: 'billboard: patchAtlasMaterial(new THREE.MeshBasicMaterial({ map: shirtTex, side: THREE.DoubleSide }), 4, 4)',
    aPatternKinds: ['torso', 'sign', 'billboard']
  };

  // --- E-D12: IDENTIFIED (raycast probe 5, 2026-11-23) ----------------------
  // The crumpled off-white masses over the ring are the RAW_2K arena's
  // STAGE-END STRUCTURE CLUSTER (2K19 MSG bowl, BANNON_2K_RAW_2K, 291
  // meshes) — NOT smoke (B3: BANNON_FX._pts is null at walk_end, and the
  // rays hit arena meshes, not points) and NOT a procedural object
  // (probe 4: no procedural mesh on those rays).
  //   Bright cores: 0013_sub00_yPBR (box x -4.69..6.55, y 13.61..15.89,
  //     z -32.99..-32.63; 1024x1024 map, avg [235,235,235]) and
  //     0016_sub00_yPBR (box x -13.99..-9.05, y 0.79..12.04,
  //     z -33.79..-27.98; 1024x1024 map, avg [235,235,235]).
  //   Backing walls: 000E/000F/0015/001B/0021/0022/0026_sub00 (dark maps,
  //     avg [20,21,21] / [24,25,26] when loaded) — but the audit frame's
  //     pixels on those rays are BEIGE (e.g. m2_center (204,181,160),
  //     mass-2 mean 156 vs dark-sky control 43), so at capture time
  //     their textures had NOT loaded and they rendered untextured
  //     white (#ffffff material colour) warmed by the stage lights.
  //   So D12 is two parts: (a) TRANSIENT texture-streaming lag — the
  //   arena GLB attaches at match start and its textures stream in over
  //   ~1-3 min on the VM link; (b) PERMANENT near-white maps on 0013/0016
  //   even when loaded. (a) is a preload/streaming fix (arena lane,
  //   spec'd in RECORD.md); (b) needs the 0013/0016 maps verified against
  //   the 2K19 source — if the source is dark, the converter output is
  //   wrong (arena lane). No code fix in this brick: there is no mesh to
  //   hide and no material to retune without breaking the real arena.
  var D12 = { verdict: 'IDENTIFIED-STAGE-END-CLUSTER',
    object: 'BANNON_2K_RAW_2K stage-end structures: 0013_sub00_yPBR + 0016_sub00_yPBR (near-white 1024^2 maps) backed by 000E/000F/0015/001B/0021/0022/0026_sub00',
    note: 'Transient untextured-white at capture (streaming lag) + permanent near-white maps on 0013/0016. Not smoke (B3), not procedural. Fix is arena-lane: preload + verify maps vs 2K19 source.' };

  // --- verify(): live self-check for the headless tests ----------------------
  function verify(){
    var r = { camera: null, bloom: null, ropes: null, props: null, crowd: null, d12: D12 };
    try{
      var f0 = (typeof fighters !== 'undefined' && fighters[0]) ? fighters[0] : null;
      var f1 = (typeof fighters !== 'undefined' && fighters[1]) ? fighters[1] : f0;
      if (f0 && f1 && typeof camera !== 'undefined' && camera){
        var sep = Math.hypot(f0.x - f1.x, f0.z - f1.z);
        var midX = (f0.x + f1.x) / 2, midZ = (f0.z + f1.z) / 2;
        var d = Math.hypot(camera.position.x - midX, camera.position.z - midZ);
        r.camera = { sep: +sep.toFixed(2), dist: +d.toFixed(2),
          expected: +matchDist(sep, window.innerHeight > window.innerWidth, false).toFixed(2),
          frameFraction: +frameFraction(d).toFixed(3),
          pos: [+camera.position.x.toFixed(2), +camera.position.y.toFixed(2), +camera.position.z.toFixed(2)] };
      }
    }catch(e){ r.camera = { err: String(e) }; }
    try{
      var b = window.__bloom;
      r.bloom = b ? { strength: b.strength, radius: b.radius, threshold: b.threshold, enabled: !!b.enabled } : null;
    }catch(e){ r.bloom = { err: String(e) }; }
    try{
      var rm = (window.__ropeIM && window.__ropeIM.material) ? window.__ropeIM.material : null;
      r.ropes = rm ? { color: '#' + rm.color.getHexString(), emissiveIntensity: rm.emissiveIntensity } : null;
    }catch(e){ r.ropes = { err: String(e) }; }
    try{
      var items = (window.BANNON_WEAPONS && window.BANNON_WEAPONS.items) || [];
      r.props = items.map(function(it){
        return { key: it.key, pos: [+it.g.position.x.toFixed(2), +it.g.position.y.toFixed(2), +it.g.position.z.toFixed(2)],
          inCorridor: propInCameraCorridor(it.g.position.x, it.g.position.z) };
      });
    }catch(e){ r.props = { err: String(e) }; }
    try{
      var C = window.BANNON_CROWD_2K;
      r.crowd = C ? C.status() : null;
      if (C && C._debug){
        var g = C._debug.getGroup();
        r.crowd.group = g ? { visible: g.visible, children: g.children.length } : null;
      }
    }catch(e){ r.crowd = { err: String(e) }; }
    return r;
  }

  try{
    window.BANNON_CAM_E = {
      version: '1.0.0-laneE',
      matchDist: matchDist, hardZ: hardZ, frameFraction: frameFraction,
      ENTRANCE_SHOTS: ENTRANCE_SHOTS, BLOOM: BLOOM, ROPE_EMISSIVE: ROPE_EMISSIVE,
      PROP_SPAWNS: PROP_SPAWNS, propInCameraCorridor: propInCameraCorridor,
      CROWD_FIX: CROWD_FIX, D12: D12,
      guardBloom: guardBloom, verify: verify
    };
  }catch(e){ /* node test harness: no window */ }
  try{ guardBloom(); }catch(e){}
  if (typeof module !== 'undefined' && module.exports){
    module.exports = { matchDist: matchDist, hardZ: hardZ, frameFraction: frameFraction,
      ENTRANCE_SHOTS: ENTRANCE_SHOTS, BLOOM: BLOOM, ROPE_EMISSIVE: ROPE_EMISSIVE,
      PROP_SPAWNS: PROP_SPAWNS, propInCameraCorridor: propInCameraCorridor,
      CROWD_FIX: CROWD_FIX, D12: D12 };
  }
})();
