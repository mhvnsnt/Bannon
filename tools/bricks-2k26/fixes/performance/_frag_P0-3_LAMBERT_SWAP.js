/* ============================================================================
   BANNON PERF FIX P0-3 — Lambert-swap exemption: the FPS killer.
   applyMaterialTier() refuses the LOW/POTATO Lambert swap for any material
   carrying metalness/roughness/normal/AO/env maps — nearly every arena and
   ring material. Measured: POTATO still 1.4 FPS, 853 meshes, 815
   MeshStandardMaterial, 176k drawn tris (lane B §2 / lane C headline).
   ============================================================================
   ANCHORS (verified in ~/workspace/bannon-animations-live/BANNON_v150.animlive.html):
   - applyMaterialTier(T)          L55109-55144. Refusal L55121-55122:
         if (m.metalnessMap || m.roughnessMap || m.normalMap || m.aoMap || m.envMap) return;
     Lambert construction L55125-55137 already carries map + emissiveMap.
   - isPrincipalMesh(n)            L55103-55108: skinned meshes + fighters
     are principal — NEVER swapped. Fighters stay PBR (kept).
   - Multi-material meshes skipped L55117 (kept — not worth the risk).
   - TIERS L55004-55014: cheapMaterials only at LOW (id 3) and POTATO (id 4).
   - applyTier() calls applyMaterialTier(T) L55284 and logs down/up counts.

   2K26 GROUNDING — NOT IN HAND for a shader-swap behavior. No 2K26 shader,
   material, or graphics-settings code is held; the decrypted Sdb strings
   (bannon-cas-sdb-eng.json) are commentary/UI strings. Do NOT claim 2K26
   swaps shaders this way.
   Closest verified 2K evidence we DO hold:
   (a) the extracted 2K26 GLBs ship AUTHORED low variants of the same asset:
       rope.glb carries _rope (4,064 tris) AND _rope_low (81 tris); other
       ring GLBs carry _low meshes and GI proxies that the loader strips
       (lane B §1a). 2K ships a cheaper variant of the asset and selects it
       where the full one is not needed — this fix is the runtime equivalent
       of selecting the cheaper variant (per-vertex Lambert instead of
       per-fragment PBR) for non-fighter surfaces at LOW/POTATO;
   (b) 2K26 GLBs embed real colour textures (2K quality bar,
       bannon-2k-quality-phone-pwa.md) — hence the swap KEEPS map (and
       emissiveMap): the look that matters on these surfaces is the texture,
       not the PBR maps. Dropping normal/roughness/metalness/AO/env at phone
       size is the same trade the authored _low variants already make.
   The Lambert swap itself is three.js (MeshLambertMaterial, per-vertex
   lighting) — engine-side, not a 2K26 behavior. Stated as such.

   APPLY (merge job, before the engine rebuild):
   TEXT EDIT — delete the refusal, keep map, drop the PBR maps (OLD/NEW
   below; splice_performance_fixes.py applies + asserts x1):
      OLD:
        // a material carrying PBR maps is carrying them for a reason — swapping it changes the look
        if (m.metalnessMap || m.roughnessMap || m.normalMap || m.aoMap || m.envMap) return;
      NEW:
        // PERF P0-3: a material carrying PBR maps is NOT exempt. At LOW/POTATO
        // the swap keeps `map` (and emissiveMap — the texture IS the look on
        // these surfaces) and DROPS normal/roughness/metalness/AO/env maps
        // instead of refusing the swap. Refusing left 815 Standard materials
        // running full per-fragment PBR at POTATO = 1.4 FPS. Fighters are
        // still exempt (isPrincipalMesh, skinned) and stay PBR.
        if (m.metalnessMap || m.roughnessMap || m.normalMap || m.aoMap || m.envMap){
          try{ n.userData.__pbrDroppedMaps = ['metalnessMap','roughnessMap','normalMap','aoMap','envMap'].filter(function(k){ return !!m[k]; }); }catch(e){}
        }
   NOTHING ELSE in the function changes: the Lambert constructor already
   carries map/emissiveMap/color/emissive/transparent/opacity/side, and the
   restore path (L55139-55141, __pbrMat) is untouched — the swap stays fully
   reversible, a strong device never sees it.
   THIS FRAGMENT ITSELF does not mutate live materials (the engine's own
   applyMaterialTier owns the swap/restore cycle; a second mutator would race
   its restore path). It carries the decision logic + a verifier the merge
   job / phone check runs after the text edit lands.
   TARGET: non-fighter Standard materials -> ~0 at settled POTATO; FPS at
   POTATO before/after via BANNON_PERF.report(). PROOF: test file
   (swap-decision matrix) + report() on the phone.
   ========================================================================== */
(function(){
'use strict';
var PBR_MAPS = ['metalnessMap', 'roughnessMap', 'normalMap', 'aoMap', 'envMap'];

/* Pure decision logic (headless-testable). Material descriptors only. */
function shouldSwapToLambert(mat, isFighterMesh){
  if (!mat || isFighterMesh) return false;
  if (mat.isMultiMaterial) return false;
  if (mat.type !== 'MeshStandardMaterial') return false; /* Basic already cheap */
  return true; /* map-carrying or not — the swap keeps map, drops PBR maps */
}
function droppedMaps(mat){
  if (!mat) return [];
  return PBR_MAPS.filter(function(k){ return !!mat[k]; });
}
function keptMaps(mat){
  if (!mat) return [];
  var kept = [];
  if (mat.map) kept.push('map');
  if (mat.emissiveMap) kept.push('emissiveMap');
  return kept;
}

/* Runtime verifier: counts live materials by class. Never mutates. */
function report(){
  var out = { standardNonFighter:0, lambertNonFighter:0, standardFighter:0, swapped:0, total:0 };
  try{
    var s = (typeof scene !== 'undefined') ? scene : (typeof window !== 'undefined' ? window.scene : null);
    if (!s || !s.traverse) return { ok:false, reason:'scene not reachable' };
    s.traverse(function(n){
      if (!n || !n.isMesh || !n.material || Array.isArray(n.material)) return;
      var m = n.material;
      var fighter = false;
      try{
        if (n.isSkinnedMesh) fighter = true;
        var p = n; while (p){ if (p.userData && p.userData.__isFighter){ fighter = true; break; } p = p.parent; }
      }catch(e){}
      out.total++;
      if (m.type === 'MeshStandardMaterial'){ if (fighter) out.standardFighter++; else out.standardNonFighter++; }
      else if (m.type === 'MeshLambertMaterial'){ if (!fighter){ out.lambertNonFighter++; if (n.userData && n.userData.__pbrMat) out.swapped++; } }
    });
    out.ok = true;
  }catch(e){ out.ok = false; out.reason = String(e && e.message); }
  return out;
}

var API = { version:'1.0.0', PBR_MAPS:PBR_MAPS, shouldSwapToLambert:shouldSwapToLambert,
  droppedMaps:droppedMaps, keptMaps:keptMaps, report:report,
  note:'Text edit only for the swap itself — see header. This fragment verifies.' };
if (typeof window !== 'undefined') window.BANNON_PERF_FIX_P03 = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
