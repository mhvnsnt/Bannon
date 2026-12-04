/* ============================================================================
   BANNON PERF FIX P1-10 — shadow + caster cleanup + frustum-culling restore.
   449 shadow casters at the file's measurement; one 2048^2 PCFSoft pass
   re-rendered every frame before a single frame pixel is drawn (lane C §1).
   ============================================================================
   ANCHORS (verified in ~/workspace/bannon-animations-live/BANNON_v150.animlive.html):
   - Key light shadow size L13953: key.shadow.mapSize.set(2048,2048);
     shadow type PCFSoft at build L13567-13568; applyTier already drops
     PCFSoft -> plain PCF below HIGH and disables shadows at POTATO
     (L55271-55282). This patch changes the SIZE (2048 -> 1024) and the
     CASTER list; the type/disabling logic is already there and is kept.
   - applyTier caster rule L55187-55196 already restricts casters to
     fighters below FULL (casters:'fighters' / 'none'). The loader
     traverses below defeat it by stamping castShadow=true on EVERY mesh
     of EVERY loaded GLB after the tier ran / on every new load.
   - Loader traverses setting castShadow=true on every mesh:
       L18539 _bindFighterGltf (fighters — KEEP castShadow=true)
       L45879 MDickie env tiles (arena dressing — -> false)
       L45892 MDickie env tiles 2nd site (same loader — -> false)
       L46260 cage wall (prop — -> false)
       L58416 prop placement (prop — -> false)
       L58439 cell roof, procedural boxes (— -> false; receiveShadow kept)
   - frustumCulled=false sites: L18539 (bind), L45739 (model viewer),
     L45879, L45892, L46260, L58416, L58439, L53979 (model-lab rig).
   DOCUMENTED EXCEPTIONS — NOT changed, and why (do not "fix" these):
   - Procedural rope/pad InstancedMeshes L13763, L13798, L76703, L76728,
     L81813: frustumCulled=false is CORRECT for InstancedMesh in three r128
     (no per-instance bounds are computed; culling would drop visible
     ropes). The crowd brick proves the alternative: it sets
     frustumCulled=true WITH a per-bank bounding sphere (L13929, L71615).
   - Skinned meshes (fighters, L18539; model-lab rig L53979): frustumCulled
     must stay false — three r128 culls on the BIND-POSE bounding sphere,
     which does not follow the posed skeleton; true would cull visible
     fighters. Rule: skinned -> false, everything else -> true.
   - UI planes L64453/64470/64495 (castShadow already false) and the hidden
     mesh L7406 (visible=false): no change.
   - L48534 is UNCLASSIFIED in this pass (traverse context not verified) —
     NOT in the splice; the merge job must classify it before touching it
     (see PERFORMANCE_NOTES.md P1-10).

   2K26 GROUNDING — NOT IN HAND for shadow settings. No 2K26 lighting or
   shadow configuration is held (Sdb strings are commentary/UI strings;
   2K26 ≤1.8% extracted). Do NOT claim 2K26 uses 1024 PCF shadows.
   Closest verified code we DO hold: (a) the 2K26 ring GLBs ship authored
   _low variants and GI proxies (lane B §1a) — 2K pays the shadow/render
   cost only where the asset earns it; (b) Bannon's own tier table already
   restricts casters to fighters-only below FULL and disables shadows at
   POTATO — this patch makes the LOADER agree with the tier table instead
   of re-stamping every new mesh as a caster. The 1024 plain-PCF choice is
   three.js cost reasoning (PCFSoft is the most expensive filter three.js
   has — engine's own comment, L55273-55276), not a 2K26 setting.

   APPLY (merge job): TEXT EDITS (OLD/NEW below; splice applies + asserts
   x1 each). SPLICE this fragment (marker <!-- BANNON · PERF_P110 -->) for
   the caster report. TARGET: casters 449 -> fighters + ring only; shadow
   2048^2 PCFSoft -> 1024^2 plain PCF (off entirely on phones — POTATO
   already does off, kept off, never re-enabled for "quality").
   PROOF: test file (caster-rule matrix) + BANNON_PERF.report() caster
   count + fresh census.
   ========================================================================== */
(function(){
'use strict';
/* Pure decision logic (headless-testable). */
function casterRule(mesh){
  /* mesh: { isSkinned, isFighter, isRing, isProceduralInstanced } */
  mesh = mesh || {};
  var castShadow = !!(mesh.isFighter || mesh.isRing);
  var frustumCulled;
  if (mesh.isSkinned) frustumCulled = false; /* bind-pose bounds — see header */
  else if (mesh.isProceduralInstanced) frustumCulled = false; /* r128: no instance bounds */
  else frustumCulled = true;
  return { castShadow:castShadow, frustumCulled:frustumCulled };
}
function shadowConfig(isPhone){
  if (isPhone) return { size:1024, type:'PCF', enabled:false }; /* POTATO: off, kept off */
  return { size:1024, type:'PCF', enabled:true };
}
/* Runtime report: count casters + frustumCulled=false meshes by class. */
function report(){
  var out = { casters:0, frustumOff:0, frustumOffSkinned:0, frustumOffOther:0, meshes:0 };
  try{
    var s = (typeof scene !== 'undefined') ? scene : (typeof window !== 'undefined' ? window.scene : null);
    if (!s || !s.traverse) return { ok:false, reason:'scene not reachable' };
    s.traverse(function(n){
      if (!n || !n.isMesh) return;
      out.meshes++;
      if (n.castShadow) out.casters++;
      if (n.frustumCulled === false){ out.frustumOff++; if (n.isSkinnedMesh) out.frustumOffSkinned++; else out.frustumOffOther++; }
    });
    var r = (typeof renderer !== 'undefined') ? renderer : (typeof window !== 'undefined' ? window.renderer : null);
    if (r && r.shadowMap) out.shadow = { enabled: !!r.shadowMap.enabled, type: r.shadowMap.type };
    out.ok = true;
  }catch(e){ out.ok = false; out.reason = String(e && e.message); }
  return out;
}
var API = { version:'1.0.0', casterRule:casterRule, shadowConfig:shadowConfig, report:report,
  TEXT_EDITS:[
    { id:'shadow-size', old:'key.shadow.mapSize.set(2048,2048);', now:'key.shadow.mapSize.set(1024,1024); // PERF P1-10: 2048 PCFSoft -> 1024 plain PCF (type already drops below HIGH)' },
    { id:'bind-frustum', old:'obj.traverse(o=>{ if(o.isBone){ var _k=(o.name||\'bone\').toLowerCase(), _u=_k, _i=2; while(bones[_u]){ _u=_k+\'~\'+_i; _i++; } bones[_u]=o; o.userData.boneKey=_u; }\n      if(o.isMesh){ o.castShadow=true; o.frustumCulled=false;', now:'obj.traverse(o=>{ if(o.isBone){ var _k=(o.name||\'bone\').toLowerCase(), _u=_k, _i=2; while(bones[_u]){ _u=_k+\'~\'+_i; _i++; } bones[_u]=o; o.userData.boneKey=_u; }\n      if(o.isMesh){ o.castShadow=true; o.frustumCulled=!!o.isSkinnedMesh; // PERF P1-10: fighters cast; skinned keeps false (bind-pose bounds), rest cullable' },
    { id:'viewer-frustum', old:'obj.traverse(o=>{ if(o.isMesh){ o.frustumCulled=false; } });', now:'obj.traverse(o=>{ if(o.isMesh){ o.frustumCulled=true; } }); // PERF P1-10' },
    { id:'mdickie-env-1', old:'g.traverse(o=>{ if(o.isMesh){ o.castShadow=true; o.receiveShadow=true; o.frustumCulled=false; } });', now:'g.traverse(o=>{ if(o.isMesh){ o.castShadow=false; o.receiveShadow=true; o.frustumCulled=true; } }); // PERF P1-10: arena dressing never casts' },
    { id:'mdickie-env-2', old:'g.traverse(o=>{ if(o.isMesh){ o.castShadow=true; o.frustumCulled=false; } }); arenaGroup.add(g);', now:'g.traverse(o=>{ if(o.isMesh){ o.castShadow=false; o.frustumCulled=true; } }); arenaGroup.add(g); // PERF P1-10' },
    { id:'cage-wall', old:'var hx=halfX(), hz=halfZ(), margin=0.42;\n    obj.traverse(function(o){ if(o.isMesh){ o.castShadow=true; o.frustumCulled=false; } });', now:'var hx=halfX(), hz=halfZ(), margin=0.42;\n    obj.traverse(function(o){ if(o.isMesh){ o.castShadow=false; o.frustumCulled=true; } }); // PERF P1-10: cage wall never casts' },
    { id:'prop-place', old:'obj.position.set(x - (b2.min.x+b2.max.x)/2, y - b2.min.y, z - (b2.min.z+b2.max.z)/2);\n    obj.traverse(function(o){ if(o.isMesh){ o.castShadow=true; o.frustumCulled=false; } });\n    return obj;', now:'obj.position.set(x - (b2.min.x+b2.max.x)/2, y - b2.min.y, z - (b2.min.z+b2.max.z)/2);\n    obj.traverse(function(o){ if(o.isMesh){ o.castShadow=false; o.frustumCulled=true; } }); // PERF P1-10: props never cast\n    return obj;' },
    { id:'cell-roof', old:'g.traverse(function(o){ if(o.isMesh){ o.castShadow=true; o.receiveShadow=true; o.frustumCulled=false; } });', now:'g.traverse(function(o){ if(o.isMesh){ o.castShadow=false; o.receiveShadow=true; o.frustumCulled=true; } }); // PERF P1-10: roof never casts' }
  ]};
if (typeof window !== 'undefined') window.BANNON_PERF_FIX_P110 = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
