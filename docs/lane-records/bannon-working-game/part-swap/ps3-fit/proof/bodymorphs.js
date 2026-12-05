
(function(){
'use strict';
if (window.BANNON_BODY_MORPHS) return; // idempotent — never double-install
var B = window.BANNON_BODY_MORPHS = {
  enabled: true, // KILL SWITCH
  version: '1.2.0',

  // 2K26 Body_Morph regions (bakedfile01-CAS/Body_Morph/, 12 regions x
  // _00000/_10000 pointer files + BodyMorphTypes.jsfb). dnaKey is the
  // engine shape key the region maps to; liveGeometry is false until the
  // per-region morph geometry behind the region hashes is resolved
  // (CASBodyAdjustments.jsfb decoded 2026-11-21: a weight matrix, not
  // geometry — see docs/2K26-BODY-MORPHS-MELISSA.md).
  regions: {
    Arms:        { dnaKey: 'arms',      liveGeometry: false },
    Arms_Lower:  { dnaKey: 'forearms',  liveGeometry: false },
    Arms_Upper:  { dnaKey: 'arms',      liveGeometry: false },
    Back:        { dnaKey: null,        liveGeometry: false },
    Buttocks:    { dnaKey: 'glutes',    liveGeometry: false },
    Chest:       { dnaKey: 'chest',     liveGeometry: false },
    Legs:        { dnaKey: 'thighs',    liveGeometry: false },
    Legs_Lower:  { dnaKey: 'calves',    liveGeometry: false },
    Legs_Upper:  { dnaKey: 'thighs',    liveGeometry: false },
    Neck:        { dnaKey: 'neck',      liveGeometry: false },
    Shoulders:   { dnaKey: 'shoulders', liveGeometry: false },
    Stomach:     { dnaKey: 'waist',     liveGeometry: false }
  },

  // Donor-blend presets, keyed by model-URL substring. targets maps a
  // morph-target name to its default weight (0..1).
  presets: {
    'melissa_kennedy_blend': {
      targets: { 'Body_Chyna': 0.5 },
      note: 'Melissa Kennedy: Stephanie McMahon 2002 morphed toward Chyna. Weight 0 = pure Stephanie, 1 = full Chyna body, face stays Stephanie.'
    },
    'melissa_kennedy_chyna_build': {
      targets: { 'Body_Chyna': 0.7 },
      note: 'Melissa Kennedy NEW DEFAULT (Mars 2026-11-21): Stephanie McMahon 2002 with a Chyna-type build — broader shoulders, thicker arms/torso, 70% toward Chyna. Face stays Stephanie.'
    }
  },

  // Per-fighter live overrides, keyed by fighter object. setBlend writes
  // here; applyBlends merges them after the preset each time.
  _overrides: new WeakMap(),

  presetFor: function(url){
    if (!url) return null;
    for (var key in B.presets){
      if (url.indexOf(key) >= 0) return B.presets[key];
    }
    return null;
  },

  // Merge blend targets into f.model.userData.shapeMorphs (which the
  // per-frame morph apply folds into every mesh's morphTargetInfluences).
  // Priority: live overrides > preset > authored GLB default (Body_* only).
  applyBlends: function(f){
    try{
      if (!B.enabled || !f || !f.model || !f.model.userData) return;
      var m = f.model, ud = m.userData;
      if (!ud.morphMap) return;
      var sh = ud.shapeMorphs || {};
      // 1) Authored GLB defaults, captured once per model: three.js loads
      // mesh.weights as the initial influences, but the per-frame apply
      // overwrites them from shapeMorphs — without this capture the
      // blend GLB's 0.5 default would be wiped to 0 on the first frame.
      // Scoped to Body_* (donor-blend targets) so no other model changes.
      if (!ud._bodyMorphBaseline){
        var base = {};
        try{
          m.traverse(function(o){
            if (!o.isMesh || !o.morphTargetDictionary || !o.morphTargetInfluences) return;
            for (var nm in o.morphTargetDictionary){
              if (nm.indexOf('Body_') !== 0) continue;
              var v = o.morphTargetInfluences[o.morphTargetDictionary[nm]] || 0;
              if (v > 0.001 && ud.morphMap[nm]) base[nm] = Math.max(base[nm] || 0, v);
            }
          });
        }catch(_){}
        ud._bodyMorphBaseline = base;
      }
      var base = ud._bodyMorphBaseline || {};
      for (var bn in base){ if (ud.morphMap[bn]) sh[bn] = Math.max(sh[bn] || 0, base[bn]); }
      // 2) Preset for this model URL (wins over the baseline).
      var preset = B.presetFor(f.modelUrl || (ud && ud.url) || '');
      if (preset && preset.targets){
        for (var tn in preset.targets){
          if (ud.morphMap[tn]) sh[tn] = preset.targets[tn];
        }
      }
      // 3) Live overrides (win over everything).
      var ov = B._overrides.get(f);
      if (ov){
        for (var on in ov){
          if (ud.morphMap[on]) sh[on] = Math.max(0, Math.min(1, +ov[on]));
        }
      }
      ud.shapeMorphs = sh;
    }catch(e){ /* blends are additive — never break the fighter on failure */ }
  },

  // Live blend setter for the creation UI / console:
  // BANNON_BODY_MORPHS.setBlend(fighter, 'Body_Chyna', 0.75)
  setBlend: function(f, target, weight){
    try{
      if (!f) return false;
      var ov = B._overrides.get(f) || {};
      ov[target] = Math.max(0, Math.min(1, +weight));
      B._overrides.set(f, ov);
      if (typeof window.applyShapeMorphs === 'function') window.applyShapeMorphs(f);
      return true;
    }catch(e){ return false; }
  },

  // ---- full edit: part swap (hair) ----
  _norm: function(s){ return String(s || '').toLowerCase().replace(/[^a-z0-9]/g, ''); },

  // Fit a donor part's vertices onto the target model's head: uniform
  // scale from the two M_Head heights, centred on the two M_Head bounds
  // centres. Same math as tools/body-morphs/swap_part.py --fit-head.
  _fitToHead: function(donorMesh, targetHead, donorHead){
    try{
      if (!donorHead || !targetHead) return;
      var THREE = window.THREE;
      var db = new THREE.Box3().setFromObject(donorHead);
      var tb = new THREE.Box3().setFromObject(targetHead);
      var dh = db.max.y - db.min.y, th = tb.max.y - tb.min.y;
      if (!(dh > 0) || !(th > 0)) return;
      var s = th / dh;
      var dc = db.getCenter(new THREE.Vector3());
      var tc = tb.getCenter(new THREE.Vector3());
      var pos = donorMesh.geometry.attributes.position;
      for (var i = 0; i < pos.count; i++){
        pos.setXYZ(i,
          (pos.getX(i) - dc.x) * s + tc.x,
          (pos.getY(i) - dc.y) * s + tc.y,
          (pos.getZ(i) - dc.z) * s + tc.z);
      }
      pos.needsUpdate = true;
      donorMesh.geometry.computeBoundingSphere();
    }catch(e){}
  },

  // Swap one part mesh from a donor GLB onto a fighter's loaded model.
  // meshName: the donor mesh to take ('M_Hair'). The fighter's own mesh
  // of the same name is hidden. The donor part's skin is remapped to the
  // fighter's skeleton BY JOINT NAME (donor hair bones fall back to the
  // head bone — the hair then moves rigidly with the head instead of
  // swaying; copying the donor's hair-bone chain is a follow-up).
  // Returns a Promise resolving to the attached mesh (or null).
  swapPart: function(f, donorUrl, meshName){
    return new Promise(function(resolve){
      try{
        if (!B.enabled || !f || !f.model || !donorUrl || !meshName){ resolve(null); return; }
        if (typeof THREE === 'undefined' || !THREE.GLTFLoader){ resolve(null); return; }
        var target = f.model;
        var targetSkinned = null;
        target.traverse(function(o){ if (!targetSkinned && o.isSkinnedMesh) targetSkinned = o; });
        if (!targetSkinned || !targetSkinned.skeleton){ resolve(null); return; }
        var targetSkeleton = targetSkinned.skeleton;
        var targetBoneByNorm = {};
        targetSkeleton.bones.forEach(function(bn, i){ targetBoneByNorm[B._norm(bn.name)] = i; });
        var headIdx = -1;
        targetSkeleton.bones.forEach(function(bn, i){
          if (headIdx < 0 && /head/.test(B._norm(bn.name))) headIdx = i;
        });
        if (headIdx < 0) headIdx = 0;
        new THREE.GLTFLoader().load(donorUrl, function(gltf){
          try{
            var donorMesh = null, donorHead = null;
            gltf.scene.traverse(function(o){
              if (o.isMesh && o.name === meshName && !donorMesh) donorMesh = o;
              if (o.isMesh && o.name === 'M_Head' && !donorHead) donorHead = o;
            });
            if (!donorMesh || !donorMesh.isSkinnedMesh){ resolve(null); return; }
            var targetHead = null;
            target.traverse(function(o){ if (o.isMesh && o.name === 'M_Head' && !targetHead) targetHead = o; });
            // Fit the donor part onto the target head, then remap its skin.
            B._fitToHead(donorMesh, targetHead, donorHead);
            var donorBones = (donorMesh.skeleton && donorMesh.skeleton.bones) || [];
            var skinIndex = donorMesh.geometry.attributes.skinIndex;
            if (skinIndex){
              // Direct array access, NOT getComponent/setComponent:
              // those BufferAttribute methods don't exist in three r128
              // (added in r131) — the old code crashed the swap on the
              // engine's three version. Array access works on every
              // version (same fix as BANNON_CUSTOMIZE.setPart, PR #306).
              // TWO PASSES, in this order: the first pass finds the
              // highest remapped target index WITHOUT writing, so the
              // Uint16 upgrade below happens BEFORE any write — writing
              // 276 into a Uint8 array wraps it to 20 at write time,
              // and upgrading afterwards only copies the wrapped values
              // (caught by the PS-2 Uint16 test: the PR #306 ordering
              // upgraded after the write, so it never actually saved a
              // wrapped index).
              var arr = skinIndex.array;
              var maxTi = 0;
              for (var vi = 0; vi < skinIndex.count; vi++){
                for (var k = 0; k < 4; k++){
                  var di0 = arr[vi * 4 + k];
                  var dn0 = donorBones[di0] ? B._norm(donorBones[di0].name) : '';
                  var ti0 = (dn0 in targetBoneByNorm) ? targetBoneByNorm[dn0] : headIdx;
                  if (ti0 > maxTi) maxTi = ti0;
                }
              }
              // A Uint8 JOINTS_0 array can't hold a target joint index
              // >= 256 — it would wrap (e.g. 276 -> 20). Upgrade the
              // attribute to Uint16 when the remap needs it (same as
              // BANNON_CUSTOMIZE.setPart). Real case: Animal's hair
              // (Uint8) onto Kelly Kelly (509 joints) remaps 706
              // entries to indices >= 256 (PS-2, 2026-11-23).
              if (maxTi > 255 && arr instanceof Uint8Array){
                var wide = new Uint16Array(arr.length);
                for (var wi = 0; wi < arr.length; wi++) wide[wi] = arr[wi];
                donorMesh.geometry.setAttribute('skinIndex',
                  new THREE.BufferAttribute(wide, 4));
                skinIndex = donorMesh.geometry.attributes.skinIndex;
                arr = skinIndex.array;
              }
              for (var vi2 = 0; vi2 < skinIndex.count; vi2++){
                for (var k2 = 0; k2 < 4; k2++){
                  var di = arr[vi2 * 4 + k2];
                  var dn = donorBones[di] ? B._norm(donorBones[di].name) : '';
                  arr[vi2 * 4 + k2] = (dn in targetBoneByNorm) ? targetBoneByNorm[dn] : headIdx;
                }
              }
              skinIndex.needsUpdate = true;
            }
            // Hide the fighter's own part of the same name, attach the donor.
            target.traverse(function(o){ if (o.isMesh && o.name === meshName) o.visible = false; });
            donorMesh.skeleton = targetSkeleton;
            donorMesh.bindMatrix.copy(targetSkinned.bindMatrix);
            donorMesh.bindMatrixInverse.copy(targetSkinned.bindMatrixInverse);
            donorMesh.castShadow = targetSkinned.castShadow;
            donorMesh.receiveShadow = targetSkinned.receiveShadow;
            donorMesh.name = meshName;
            target.add(donorMesh);
            var rec = target.userData.partSwaps || (target.userData.partSwaps = {});
            rec[meshName] = donorUrl;
            resolve(donorMesh);
          }catch(e){ resolve(null); }
        }, undefined, function(){ resolve(null); });
      }catch(e){ resolve(null); }
    });
  },

  // Convenience: swap the fighter's hair for the hair of the model at donorUrl.
  swapHair: function(f, donorUrl){ return B.swapPart(f, donorUrl, 'M_Hair'); }
};

// Hook the blend pass onto the engine's shape path: applyShapeMorphs runs
// at model load and on every slider/restyle, so wrapping it keeps the
// blends live without touching the per-frame apply. The sculpt module
// already wraps applyShapeMorphs the same way — this wrap goes on last.
try{
  if (typeof window.applyShapeMorphs === 'function' && !window.applyShapeMorphs.__bodyMorphs){
    var _origApplyShapeMorphs = window.applyShapeMorphs;
    var _wrapped = function(f){ _origApplyShapeMorphs(f); B.applyBlends(f); };
    _wrapped.__bodyMorphs = true;
    _wrapped.__sculpt = _origApplyShapeMorphs.__sculpt;
    window.applyShapeMorphs = _wrapped;
  }
}catch(e){}
try{ console.log('[BANNON_BODY_MORPHS] unlock loaded v' + B.version + ' (kill switch: BANNON_BODY_MORPHS.enabled)'); }catch(e){}
})();
