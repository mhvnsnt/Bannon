
(function(){
'use strict';
if (window.BANNON_CUSTOMIZE) return; // idempotent — never double-install
var B = window.BANNON_CUSTOMIZE = {
  enabled: true, // KILL SWITCH
  version: '1.2.0',

  // ---- loaded data (see loadData) ----
  catalog: null,        // { parts:[...], _meta:{...} } or null
  catalogSource: null,  // 'named' | 'runtime' | 'categories' | null
  slots: null,          // slot map JSON
  donors: null,         // donor index JSON
  paintDesigns: null,   // face-paint registry JSON
  _dataPromise: null,
  _dataAttempted: false,

  // ---- internal caches (per-model, never serialized) ----
  _pristine: new WeakMap(),   // mesh -> { canvas, width, height }
  _canvasTex: new WeakMap(),  // mesh -> CanvasTexture
  _origColor: new WeakMap(),  // mesh -> original hex (keyed by MESH, not
                              // material: setColor clones the material, so
                              // a material-keyed record would capture the
                              // already-tinted color on the second call)
  _reapplying: new WeakSet(), // fighters mid re-apply (re-entrancy guard)
  _donors: new WeakMap(),     // fighter -> { category: [donor mesh objects] }
  _heightOverrides: new WeakMap(), // fighter -> edited target height (m)
  _origName: new WeakMap(),   // fighter -> name before the first setName
  _origHeight: new WeakMap(), // fighter -> measured height before first setHeight
  _providers: {},             // kind -> [provider, ...] (pull-in lane)
  _layerSeq: 0,

  _norm: function(s){ return String(s || '').toLowerCase().replace(/[^a-z0-9]/g, ''); },

  // ================= DATA =================
  _fetchJson: function(url){
    if (typeof fetch === 'undefined') return Promise.resolve(null);
    return fetch(url).then(function(r){
      if (!r || !r.ok) return null;
      return r.json().catch(function(){ return null; });
    }).catch(function(){ return null; });
  },

  // Load every data file the engine can use. Each is optional: a missing
  // file degrades the engine (fewer browsable parts, no donor index) but
  // never breaks the operations that don't need it. Returns a Promise
  // resolving to the status object.
  loadData: function(){
    if (B._dataPromise) return B._dataPromise;
    B._dataPromise = Promise.all([
      B._fetchJson('assets/creation/wwe2k26-customize-slots.json'),
      B._fetchJson('assets/creation/wwe2k26-part-donors.json'),
      B._fetchJson('assets/creation/face-paint/registry.json'),
      B._fetchJson('assets/creation/wwe2k26-caw-parts.named.json'),
      B._fetchJson('assets/creation/wwe2k26-caw-parts.json')
    ]).then(function(res){
      B.slots = res[0];
      B.donors = res[1];
      B.paintDesigns = res[2];
      if (res[3] && res[3].parts) { B.catalog = res[3]; B.catalogSource = 'named'; }
      else if (res[4] && res[4].parts) { B.catalog = res[4]; B.catalogSource = 'runtime'; }
      else if (window.BANNON_2K26_CREATION && window.BANNON_2K26_CREATION.categories) {
        B.catalogSource = 'categories';
      }
      B._dataAttempted = true;
      return B.status();
    });
    return B._dataPromise;
  },

  // ================= CATALOG QUERIES (for the EDIT screens) =================
  // Categories with their slot info + part counts. Works from the loaded
  // catalog, the slot map, or (last resort) PR #210's category list.
  listCategories: function(){
    var counts = {};
    var cats = [];
    var i, c;
    if (B.catalog && B.catalog.parts){
      for (i = 0; i < B.catalog.parts.length; i++){
        c = B.catalog.parts[i].cat;
        if (c) counts[c] = (counts[c] || 0) + 1;
      }
    }
    var names = {};
    if (B.slots && B.slots.slots){
      for (c in B.slots.slots) names[c] = true;
    }
    for (c in counts) names[c] = true;
    if (Object.keys(names).length === 0 &&
        window.BANNON_2K26_CREATION && window.BANNON_2K26_CREATION.categories){
      window.BANNON_2K26_CREATION.categories().forEach(function(cc){ names[cc.c] = true; });
    }
    for (c in names){
      var slot = B.slotFor(c);
      cats.push({
        cat: c,
        section: slot ? slot.s : null,
        view: slot ? slot.v : null,
        target: slot ? slot.t : null,
        kind: slot ? slot.kind : 'unknown',
        status: slot ? slot.status : 'unknown',
        partCount: counts[c] || 0
      });
    }
    cats.sort(function(a, b){ return a.cat < b.cat ? -1 : 1; });
    return cats;
  },

  // Paged part list for one category. opts: { offset, limit, search,
  // verifiedOnly }. Names come from the catalog (the game's own
  // "Category NNN" scheme — per-part descriptive names don't exist in the
  // SDB, proven by PR #255).
  listParts: function(category, opts){
    opts = opts || {};
    var out = { category: category, parts: [], total: 0,
                offset: opts.offset || 0, limit: opts.limit || 50 };
    var q = B._norm(opts.search || '');
    var all = [];
    if (B.catalog && B.catalog.parts){
      for (var i = 0; i < B.catalog.parts.length; i++){
        var p = B.catalog.parts[i];
        if (p.cat !== category) continue;
        if (opts.verifiedOnly && !p.cas_id_verified) continue;
        if (q && B._norm(p.name || '').indexOf(q) < 0 &&
            B._norm(p.cas_id || '').indexOf(q) < 0) continue;
        all.push(p);
      }
    }
    // Provider parts list alongside the catalog's (and even without a
    // catalog — providers are independent of it). An item lists when
    // its cat/category matches, or when it carries no category.
    B._providerList('parts', null).forEach(function(it){
      var icat = it.cat || it.category;
      if (icat && icat !== category) return;
      if (q && B._norm(it.label || '').indexOf(q) < 0 &&
          B._norm(it.id || '').indexOf(q) < 0) return;
      all.push(it);
    });
    out.total = all.length;
    out.parts = all.slice(out.offset, out.offset + out.limit);
    return out;
  },

  getPart: function(casId){
    if (!B.catalog || !B.catalog.parts || !casId) return null;
    for (var i = 0; i < B.catalog.parts.length; i++){
      if (B.catalog.parts[i].cas_id === casId) return B.catalog.parts[i];
    }
    return null;
  },

  searchParts: function(q, limit){
    var out = [];
    if (!B.catalog || !B.catalog.parts || !q) return out;
    var nq = B._norm(q);
    for (var i = 0; i < B.catalog.parts.length; i++){
      var p = B.catalog.parts[i];
      if (B._norm(p.name || '').indexOf(nq) >= 0 ||
          B._norm(p.cas_id || '').indexOf(nq) >= 0){
        out.push(p);
        if (out.length >= (limit || 50)) break;
      }
    }
    return out;
  },

  // ================= SLOTS & DONORS =================
  slotFor: function(category){
    if (B.slots && B.slots.slots && B.slots.slots[category]) return B.slots.slots[category];
    return null;
  },

  // Donor GLBs carrying a mesh name, verified-first. opts.verifiedOnly
  // restricts to GLBs confirmed on muse/web-upgrade at index build time.
  donorsFor: function(meshName, opts){
    if (!B.donors || !B.donors.donors || !B.donors.donors[meshName]) return [];
    var list = B.donors.donors[meshName];
    if (opts && opts.verifiedOnly) list = list.filter(function(d){ return d.verified_on_web_upgrade; });
    return list.slice();
  },

  // Mesh names present on the fighter's loaded model (what CAN change).
  meshesOn: function(f){
    var names = [];
    if (!f || !f.model) return names;
    try{
      f.model.traverse(function(o){
        if (o.isMesh && o.name) names.push(o.name);
      });
    }catch(e){}
    return names;
  },

  // Resolve a slot argument (mesh name or CAS category) to mesh names on
  // this fighter. Returns { meshes:[names], category } or null.
  _resolveSlot: function(f, slot){
    if (!f || !f.model || !slot) return null;
    var names = B.meshesOn(f);
    var byNorm = {};
    names.forEach(function(n){ byNorm[B._norm(n)] = n; });
    // Direct mesh name?
    if (byNorm[B._norm(slot)]) return { meshes: [byNorm[B._norm(slot)]], category: null };
    // CAS category -> slot map meshes present on this model.
    var spec = B.slotFor(slot);
    if (spec && spec.meshes){
      var found = [];
      spec.meshes.forEach(function(m){
        if (byNorm[B._norm(m)]) found.push(byNorm[B._norm(m)]);
      });
      if (found.length) return { meshes: found, category: slot };
      return { meshes: [], category: slot, reason: 'no-such-mesh-on-model' };
    }
    return null;
  },

  // Mesh lookup by name. A swapped-out own mesh keeps its name but is
  // hidden (visible = false) — the donor mesh shares the name and is the
  // live one. Every op (color, logo, paint, uvAtPoint) must hit the
  // VISIBLE mesh, so hidden meshes are skipped unless the caller asks
  // for them (resetColor restores a pre-swap tint on the hidden original
  // too). Without this, a logo landed on the hidden singlet's texture
  // after an outfit swap — ok:true, nothing visible (caught by the proof
  // re-run 2026-11-22).
  _findMeshes: function(f, meshNames, includeHidden){
    var out = [];
    if (!f || !f.model) return out;
    var want = {};
    meshNames.forEach(function(n){ want[B._norm(n)] = true; });
    try{
      f.model.traverse(function(o){
        if (o.isMesh && want[B._norm(o.name)] &&
            (includeHidden || o.visible !== false)) out.push(o);
      });
    }catch(e){}
    return out;
  },

  // ================= STATE =================
  _state: function(f){
    if (!f) return null;
    if (!f._customize) f._customize = { parts: {}, colors: {}, logos: {}, facePaint: null, attire: null,
      name: null, heightM: null, weightKg: null, weightBaseKg: null,
      face: { sculpt: {}, morphs: {} }, body: { sculpt: {}, blend: null } };
    // Older states (v1.0.0) lack the identity/sculpt fields — fill them.
    if (!f._customize.face) f._customize.face = { sculpt: {}, morphs: {} };
    if (!f._customize.body) f._customize.body = { sculpt: {}, blend: null };
    if (!f._customize.face.sculpt) f._customize.face.sculpt = {};
    if (!f._customize.face.morphs) f._customize.face.morphs = {};
    if (!f._customize.body.sculpt) f._customize.body.sculpt = {};
    return f._customize;
  },

  getCustomization: function(f){
    var st = B._state(f);
    if (!st) return null;
    return JSON.parse(JSON.stringify(st)); // deep copy — safe to save/export
  },

  // Save/load per character key (localStorage). The arcade EDIT screens
  // own the save UX; these are the persistence primitives.
  saveCustomization: function(charKey, f){
    try{
      var st = B.getCustomization(f);
      if (!st || !charKey) return false;
      window.localStorage.setItem('bannon.customize.' + String(charKey).toUpperCase(), JSON.stringify(st));
      return true;
    }catch(e){ return false; }
  },
  loadCustomization: function(charKey){
    try{
      var raw = window.localStorage.getItem('bannon.customize.' + String(charKey).toUpperCase());
      return raw ? JSON.parse(raw) : null;
    }catch(e){ return null; }
  },

  // ================= PART SWAP =================
  // Swap a part mesh (or mesh set) from a donor GLB onto the fighter.
  // category: a CAS category (e.g. 'TIGHTS') or a mesh name ('M_Tights').
  // donorGlb: repo path / URL of the donor GLB. meshName: override the
  // donor mesh to take (default: the slot's meshes). Returns a Promise
  // resolving to { ok, meshes:[...] } or { ok:false, reason }.
  setPart: function(f, category, donorGlb, meshName){
    return new Promise(function(resolve){
      try{
        if (!B.enabled){ resolve({ ok:false, reason:'disabled' }); return; }
        if (!f || !f.model || !category || !donorGlb){ resolve({ ok:false, reason:'bad-args' }); return; }
        // The kind check comes first (it needs no THREE): the EDIT screens
        // get the precise "not a mesh part" answer even in a degraded env.
        var spec = B.slotFor(category);
        if (spec && spec.kind !== 'mesh'){ resolve({ ok:false, reason:'not-a-mesh-category', kind: spec.kind }); return; }
        if (typeof THREE === 'undefined' || !THREE.GLTFLoader){ resolve({ ok:false, reason:'no-loader' }); return; }
        var target = f.model;
        var targetSkinned = null;
        target.traverse(function(o){ if (!targetSkinned && o.isSkinnedMesh) targetSkinned = o; });
        if (!targetSkinned || !targetSkinned.skeleton){ resolve({ ok:false, reason:'no-skeleton' }); return; }
        // Idempotency: a previous swap for this category (e.g. from a
        // rebind re-apply, or a re-pick) is removed first, so donor
        // meshes never stack. On a fresh rebind there is nothing to
        // remove and this is a harmless no-op.
        var st0 = f._customize;
        if (st0 && st0.parts && st0.parts[category]) B.removePart(f, category);
        // The fighter's OWN slot meshes — captured by OBJECT IDENTITY
        // before the donor attaches, because the donor meshes share the
        // same names and a name-based hide cannot tell them apart.
        var slotMeshesPre = meshName ? [meshName] : (spec && spec.meshes ? spec.meshes : [category]);
        var ownMeshes = B._findMeshes(f, slotMeshesPre);
        // Provider fall-through: when the built-in donor path yields
        // nothing for this part, the pull-in lane's systems get their
        // chance (hair providers first for hair categories, then parts
        // providers). The id is `category:donorGlb` — stable across
        // save/apply round-trips.
        var providerKinds = /hair/i.test(String(category)) ? ['hair', 'parts'] : ['parts'];
        function tryProviders(){
          for (var ki = 0; ki < providerKinds.length; ki++){
            var pr = B._applyViaProvider(f, category, providerKinds[ki],
              category + ':' + donorGlb,
              { category: category, donorGlb: donorGlb, meshName: meshName || null },
              ownMeshes);
            if (pr) return pr;
          }
          return null;
        }
        var targetSkeleton = targetSkinned.skeleton;
        var targetBoneByNorm = {};
        targetSkeleton.bones.forEach(function(bn, i){ targetBoneByNorm[B._norm(bn.name)] = i; });
        // Fallback joint for donor bones with no same-named target bone:
        // head parts fall back to the head bone, body parts to the hips/
        // root (a body part falling back to the head would be wrong).
        // Head vs body comes from the SLOT MAP's fit field (fit:'head'
        // for hair, eyes, lashes, teeth, makeup, glasses, mask, cap,
        // pierce; fit:'body' for everything else). The category-name
        // regex alone mis-fits MASK / MAKE_UP / CAP_HATS / PIERCE as
        // body parts — and _fitTo recentres on the reference mesh, so a
        // mask fitted to the body lands on the torso. Mesh-name calls
        // (no slot spec) keep the regex, extended to the head-part
        // names (PS-2, 2026-11-23).
        var headPart = (spec && spec.fit) ? (spec.fit === 'head')
          : /hair|head|face|eye|teeth|glass|mask|cap|make|shadow|pierce|lash/i.test(String(category));
        var fallbackIdx = 0;
        (function(){
          var want = headPart ? [/head/] : [/hips|pelvis/, /root|spine/];
          for (var wi = 0; wi < want.length; wi++){
            for (var i = 0; i < targetSkeleton.bones.length; i++){
              if (want[wi].test(B._norm(targetSkeleton.bones[i].name))){ fallbackIdx = i; return; }
            }
          }
          if (headPart){
            for (var j = 0; j < targetSkeleton.bones.length; j++){
              if (/head/.test(B._norm(targetSkeleton.bones[j].name))){ fallbackIdx = j; return; }
            }
          }
        })();
        // The slot's own meshes on the fighter (hidden after the swap).
        var slotMeshes = meshName ? [meshName] : (spec && spec.meshes ? spec.meshes : [category]);
        new THREE.GLTFLoader().load(donorGlb, function(gltf){
          try{
            var donorMeshes = [];
            var donorHead = null, donorBody = null;
            gltf.scene.traverse(function(o){
              if (!o.isMesh) return;
              if (o.name === 'M_Head' && !donorHead) donorHead = o;
              if (o.name === 'M_Body' && !donorBody) donorBody = o;
              for (var si = 0; si < slotMeshes.length; si++){
                if (o.name === slotMeshes[si]) donorMeshes.push(o);
              }
            });
            if (!donorMeshes.length){
              var prNoMesh = tryProviders();
              if (prNoMesh){ resolve(prNoMesh); return; }
              resolve({ ok:false, reason:'donor-has-no-such-mesh', donor: donorGlb }); return;
            }
            var targetHead = null, targetBody = null;
            target.traverse(function(o){
              if (!o.isMesh) return;
              if (o.name === 'M_Head' && !targetHead) targetHead = o;
              if (o.name === 'M_Body' && !targetBody) targetBody = o;
            });
            var attached = [];
            var attachedMeshes = [];
            donorMeshes.forEach(function(donorMesh){
              if (!donorMesh.isSkinnedMesh) return;
              // Fit: head parts fit to the head, body parts to the body
              // (uniform scale from the two bounds heights, centred).
              if (headPart) B._fitTo(donorMesh, targetHead, donorHead, true);
              else B._fitTo(donorMesh, targetBody, donorBody, false);
              var donorBones = (donorMesh.skeleton && donorMesh.skeleton.bones) || [];
              var skinIndex = donorMesh.geometry.attributes.skinIndex;
              if (skinIndex){
                // Direct array access, NOT getComponent/setComponent:
                // those BufferAttribute methods don't exist in three r128
                // (added in r131) — the proof run crashed on them. (PR
                // #268's swapPart uses them too — it only works on newer
                // three.) Array access works on every version.
                var arr = skinIndex.array;
                // TWO PASSES, in this order: the first pass finds the
                // highest remapped target index WITHOUT writing, so the
                // Uint16 upgrade below happens BEFORE any write —
                // writing 276 into a Uint8 array wraps it to 20 at
                // write time, and upgrading afterwards only copies the
                // wrapped values (caught by the PS-2 Uint16 test
                // 2026-11-23: the original ordering upgraded after the
                // write, so it never actually saved a wrapped index).
                var maxTi = 0;
                for (var vi = 0; vi < skinIndex.count; vi++){
                  for (var k = 0; k < 4; k++){
                    var di0 = arr[vi * 4 + k];
                    var dn0 = donorBones[di0] ? B._norm(donorBones[di0].name) : '';
                    var ti0 = (dn0 in targetBoneByNorm) ? targetBoneByNorm[dn0] : fallbackIdx;
                    if (ti0 > maxTi) maxTi = ti0;
                  }
                }
                // A Uint8 JOINTS_0 array can't hold a target joint index
                // >= 256 — it would wrap. Upgrade the attribute to
                // Uint16 when the remap needs it.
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
                    arr[vi2 * 4 + k2] = (dn in targetBoneByNorm) ? targetBoneByNorm[dn] : fallbackIdx;
                  }
                }
                skinIndex.needsUpdate = true;
              }
              donorMesh.skeleton = targetSkeleton;
              donorMesh.bindMatrix.copy(targetSkinned.bindMatrix);
              donorMesh.bindMatrixInverse.copy(targetSkinned.bindMatrixInverse);
              donorMesh.castShadow = targetSkinned.castShadow;
              donorMesh.receiveShadow = targetSkinned.receiveShadow;
              target.add(donorMesh);
              attached.push(donorMesh.name);
              attachedMeshes.push(donorMesh);
            });
            if (!attached.length){
              var prNotSkinned = tryProviders();
              if (prNotSkinned){ resolve(prNotSkinned); return; }
              resolve({ ok:false, reason:'donor-mesh-not-skinned' }); return;
            }
            // Record the donor mesh OBJECTS (runtime-only — the
            // serializable state keeps names only). removePart removes
            // exactly these objects, never the fighter's own meshes.
            var donorRec = B._donors.get(f) || {};
            donorRec[category] = attachedMeshes;
            B._donors.set(f, donorRec);
            // Hide the fighter's own slot meshes by OBJECT IDENTITY
            // (captured before the donor attached — the donor meshes
            // share the same names). Recorded for restore on removePart.
            var hidden = [];
            ownMeshes.forEach(function(own){
              if (own.visible !== false){ own.visible = false; hidden.push(own.name); }
            });
            var st = B._state(f);
            st.parts[category] = { donorGlb: donorGlb, meshes: attached, hidden: hidden };
            resolve({ ok:true, meshes: attached, hidden: hidden });
          }catch(e){ resolve({ ok:false, reason:'swap-failed', error: String(e && e.message || e) }); }
        }, undefined, function(err){
          var prLoadFailed = tryProviders();
          if (prLoadFailed){ resolve(prLoadFailed); return; }
          resolve({ ok:false, reason:'donor-load-failed', donor: donorGlb,
            error: String((err && (err.message || err.type)) || err || 'unknown') });
        });
      }catch(e){ resolve({ ok:false, reason:'swap-failed', error: String(e && e.message || e) }); }
    });
  },

  // Per-axis fit of a donor part onto the target's reference mesh (head
  // or body): scale each axis from the two reference bounds (width /
  // height / depth), centred on the two bounds centres. Per-axis, NOT
  // uniform: a uniform height-based fit leaves a broad target's body
  // poking through a narrow donor's part (proven: Bret's tights on
  // Albert tore at the thighs — Albert is much wider than Bret, so the
  // height-scaled tights were too narrow). The texture stretches
  // slightly on wide fits; that is the right trade (2K's CAS fits parts
  // to the body the same way).
  // Fit a donor part mesh onto the target fighter: (1) a uniform
  // per-axis scale + translate from the donor reference mesh's bounds
  // to the target's, then (2) a per-height-band push-out that keeps the
  // donor OUTSIDE the target body's surface. Step 2 exists because one
  // scale cannot fit a body whose proportions differ by height: Bret's
  // tights fitted to Albert by step 1 alone left the waistband INSIDE
  // Albert's gut (his waist is proportionally far wider than his
  // thighs), so the waistband — and any logo on it — was hidden under
  // the body's painted briefs (caught by the 2026-11-22 proof: the
  // donor mesh alone renders perfectly, the waistband is the body's
  // own briefs showing through). The push-out only ever moves vertices
  // OUTWARD, never inward, and only in height bands where the body is
  // a single solid column (waist, hips, lower torso); two-column bands
  // (thighs, calves) are left to step 1, which fits them. isHead skips
  // the shoulder cutoff (a head is one clean ellipsoid; a body's
  // shoulders/neck are not).
  _fitTo: function(donorMesh, targetRef, donorRef, isHead){
    try{
      if (!donorRef || !targetRef || typeof THREE === 'undefined') return;
      var db = new THREE.Box3().setFromObject(donorRef);
      var tb = new THREE.Box3().setFromObject(targetRef);
      var ds = db.getSize(new THREE.Vector3());
      var ts = tb.getSize(new THREE.Vector3());
      if (!(ds.x > 0) || !(ds.y > 0) || !(ds.z > 0)) return;
      if (!(ts.x > 0) || !(ts.y > 0) || !(ts.z > 0)) return;
      var sx = ts.x / ds.x, sy = ts.y / ds.y, sz = ts.z / ds.z;
      var dc = db.getCenter(new THREE.Vector3());
      var tc = tb.getCenter(new THREE.Vector3());
      var pos = donorMesh.geometry.attributes.position;
      for (var i = 0; i < pos.count; i++){
        pos.setXYZ(i,
          (pos.getX(i) - dc.x) * sx + tc.x,
          (pos.getY(i) - dc.y) * sy + tc.y,
          (pos.getZ(i) - dc.z) * sz + tc.z);
      }
      pos.needsUpdate = true;
      donorMesh.geometry.computeBoundingSphere();
      // Push-out skip for SMALL head parts (PS-2, 2026-11-23): the band
      // push-out is a garment-clearance mechanism, and its elliptical
      // profile is built from the head's cross-section INCLUDING the
      // nose — so a surface detail (lash, eyeshadow, teeth, eyeball)
      // sitting on the face plane reads as deep inside the ellipse and
      // gets shoved centimetres outward: a 2-4x distortion on a 1cm
      // part (PS-2 diag: lash x +-0.053 -> +-0.098, eyes +-0.047 ->
      // +-0.112, with the step-1 scale ~1.0 and the skinning identity —
      // the push-out is the only remaining transform). Parts smaller
      // than 40% of the head's largest dimension skip the push-out;
      // the step-1 fit already places them on the surface. Hair, mask
      // and cap are large and keep the push-out (ratios 0.76-1.0+;
      // face details are 0.20-0.38, so 0.4 sits in a wide gap). Body
      // parts are unaffected (all garment-scale, and the belt NEEDS
      // the push-out to clear the gut).
      var skipPush = false;
      if (isHead){
        donorMesh.geometry.computeBoundingBox();
        var pb = donorMesh.geometry.boundingBox;
        var ps = new THREE.Vector3();
        pb.getSize(ps);
        var pMax = Math.max(ps.x, ps.y, ps.z);
        var tMax = Math.max(ts.x, ts.y, ts.z);
        if (tMax > 0 && pMax / tMax < 0.4) skipPush = true;
      }
      if (!skipPush) B._pushOutOfBody(donorMesh, targetRef, isHead);
    }catch(e){}
  },

  // Push donor vertices out of the target body's volume, band by band.
  // Builds a per-height-band elliptical profile of the target mesh
  // (centre + x/z radii from its bind-pose vertices) and pushes any
  // donor vertex inside the body's ellipse at its height out to just
  // past the surface (3% + 5mm clearance). Bands where the body is two
  // columns (no vertices near the centre axis — thighs, calves) are
  // skipped: a single ellipse cannot describe them, and the uniform
  // fit already fits those regions. On a body (not a head), bands
  // above 70% of the body's height are also skipped: the shoulders and
  // neck are not an elliptical column (the shoulder blends into the
  // arms with no gap to separate them), and pushing there flared the
  // singlet top into a trapezoid (2026-11-22 diag). The waist, hips,
  // and lower torso — the proven failure — are all below 70%.
  _pushOutOfBody: function(donorMesh, targetRef, isHead){
    try{
      if (!donorMesh || !donorMesh.geometry || !targetRef || !targetRef.geometry) return;
      var tpos = targetRef.geometry.attributes.position;
      var dpos = donorMesh.geometry.attributes.position;
      if (!tpos || !dpos) return;
      var minY = Infinity, maxY = -Infinity;
      var i, y;
      for (i = 0; i < tpos.count; i++){
        y = tpos.getY(i);
        if (y < minY) minY = y;
        if (y > maxY) maxY = y;
      }
      if (!(maxY > minY)) return;
      var NB = 48;
      var bands = [];
      for (i = 0; i < NB; i++){
        bands.push({ n: 0, sx: 0, sz: 0, minX: Infinity, maxX: -Infinity,
                     minZ: Infinity, maxZ: -Infinity, nearAxis: false });
      }
      function bandOf(yy){
        return Math.min(NB - 1, Math.max(0, Math.floor((yy - minY) / (maxY - minY) * NB)));
      }
      for (i = 0; i < tpos.count; i++){
        y = tpos.getY(i);
        var bd = bands[bandOf(y)];
        var x = tpos.getX(i), z = tpos.getZ(i);
        bd.n++; bd.sx += x; bd.sz += z;
        if (x < bd.minX) bd.minX = x;
        if (x > bd.maxX) bd.maxX = x;
        if (z < bd.minZ) bd.minZ = z;
        if (z > bd.maxZ) bd.maxZ = z;
      }
      for (i = 0; i < NB; i++){
        if (!bands[i].n) continue;
        var cxm = bands[i].sx / bands[i].n;
        bands[i].cx = cxm;
        bands[i].cz = bands[i].sz / bands[i].n;
        bands[i].rzF = bands[i].maxZ - bands[i].cz;
        bands[i].rzB = bands[i].cz - bands[i].minZ;
      }
      // The x radius must describe the TORSO, not the arms: at chest
      // height the body's vertices span the outstretched arms
      // (|x| to 0.89), and a max-based rx blew the singlet top out into
      // a banner (2026-11-22 diag). So rx is the torso cluster's edge:
      // the |x| value below the first real gap (>3cm) that splits off
      // a minority (<25%) of the band's vertices — the armpit gap.
      // Bands with no such gap (waist, head) keep the plain max. A
      // too-small rx fails safe (less push-out); a too-large one
      // explodes the garment, so the gap rule errs small.
      for (i = 0; i < NB; i++){
        if (!bands[i].n) continue;
        bands[i].rx = Math.max(bands[i].maxX - bands[i].cx, bands[i].cx - bands[i].minX);
      }
      var axAbs = [];
      for (i = 0; i < NB; i++) axAbs.push([]);
      for (i = 0; i < tpos.count; i++){
        var bb = bandOf(tpos.getY(i));
        if (bands[bb].n) axAbs[bb].push(Math.abs(tpos.getX(i) - bands[bb].cx));
      }
      for (i = 0; i < NB; i++){
        var arr = axAbs[i];
        if (arr.length < 8) continue;
        arr.sort(function (a, b){ return a - b; });
        for (var j = 0; j < arr.length - 1; j++){
          var gap = arr[j + 1] - arr[j];
          var aboveFrac = (arr.length - 1 - j) / arr.length;
          if (gap > 0.03 && aboveFrac < 0.25){ bands[i].rx = arr[j]; break; }
        }
      }
      // A band is a single column if it has vertices near its centre
      // axis (within 2cm of the band's mean x). Two-column bands
      // (legs) have a gap at the centre.
      for (i = 0; i < tpos.count; i++){
        var b2 = bands[bandOf(tpos.getY(i))];
        if (b2.n && Math.abs(tpos.getX(i) - b2.cx) < 0.02) b2.nearAxis = true;
      }
      // Fill empty bands from the nearest non-empty band.
      var last = null;
      for (i = 0; i < NB; i++){
        if (bands[i].n) last = bands[i];
        else if (last) bands[i] = last;
      }
      last = null;
      for (i = NB - 1; i >= 0; i--){
        if (bands[i].n) last = bands[i];
        else if (last) bands[i] = last;
      }
      for (i = 0; i < dpos.count; i++){
        y = dpos.getY(i);
        // Shoulder cutoff (bodies only): above 70% of the body's
        // height the cross-section is shoulders/neck, not a column.
        if (!isHead && y > minY + 0.70 * (maxY - minY)) continue;
        var prof = bands[bandOf(y)];
        if (!prof || !prof.n || !prof.nearAxis) continue;
        if (!(prof.rx > 0) || !(prof.rzF > 0) || !(prof.rzB > 0)) continue;
        var dx = dpos.getX(i) - prof.cx;
        var dz = dpos.getZ(i) - prof.cz;
        var r = Math.sqrt(dx * dx + dz * dz);
        var rz = dz >= 0 ? prof.rzF : prof.rzB;
        var nx = r > 1e-9 ? dx / r : 0;
        var nz = r > 1e-9 ? dz / r : 1;
        var er = 1 / Math.sqrt((nx * nx) / (prof.rx * prof.rx) + (nz * nz) / (rz * rz));
        var target = er * 1.03 + 0.005;
        // Safety net: never push a vertex more than 15cm in one pass.
        // A correct profile never needs more (the waistband fix needed
        // ~9cm); the cap bounds the damage if a profile is ever wrong.
        if (target - r > 0.15) target = r + 0.15;
        if (r < target){
          dpos.setXYZ(i, prof.cx + nx * target, y, prof.cz + nz * target);
        }
      }
      dpos.needsUpdate = true;
      donorMesh.geometry.computeBoundingSphere();
    }catch(e){}
  },

  // Remove a swapped part: detach the donor meshes, restore the fighter's
  // own slot meshes. Returns { ok, restored:[...] }.
  removePart: function(f, category){
    try{
      if (!B.enabled) return { ok:false, reason:'disabled' };
      var st = B._state(f);
      if (!st || !st.parts[category]) return { ok:false, reason:'no-such-part' };
      var rec = st.parts[category];
      var removed = [];
      // Remove exactly the donor mesh OBJECTS recorded at swap time.
      // (Never by name: after a rebind the only mesh with that name IS
      // the fighter's own — removing it by name would delete his part.)
      var donorRec = B._donors.get(f) || {};
      (donorRec[category] || []).forEach(function(donor){
        if (donor && donor.parent){ donor.parent.remove(donor); removed.push(donor.name); }
      });
      delete donorRec[category];
      if (f && f.model){
        f.model.traverse(function(o){
          if (o.isMesh && rec.hidden.indexOf(o.name) >= 0) o.visible = true;
        });
      }
      delete st.parts[category];
      return { ok:true, removed: removed, restored: rec.hidden };
    }catch(e){ return { ok:false, reason:'remove-failed', error: String(e && e.message || e) }; }
  },

  // Convenience: swap the fighter's hair for the hair of the model at
  // donorUrl (same operation PR #268's swapHair performs, routed through
  // this engine's state so it persists across rebinds).
  setHair: function(f, donorUrl){ return B.setPart(f, 'HAIR', donorUrl); },

  // ================= COLORS =================
  // Tint a slot's meshes. slot is a mesh name ('M_Tights') or a CAS
  // category ('TIGHTS'). hex is 0xrrggbb or '#rrggbb'. The material is
  // cloned per mesh first (GLB materials are often shared across meshes —
  // tinting a shared material would recolor parts that weren't picked).
  setColor: function(f, slot, hex){
    try{
      if (!B.enabled) return { ok:false, reason:'disabled' };
      var res = B._resolveSlot(f, slot);
      if (!res) return { ok:false, reason:'no-such-slot', slot: slot };
      if (!res.meshes.length) return { ok:false, reason: res.reason || 'no-such-mesh-on-model', slot: slot };
      var h = B._parseHex(hex);
      if (h === null) return { ok:false, reason:'bad-color', color: hex };
      var meshes = B._findMeshes(f, res.meshes);
      var changed = [];
      meshes.forEach(function(m){
        if (!m.material) return;
        // Record the ORIGINAL color once, keyed by mesh, BEFORE cloning.
        if (!B._origColor.has(m)){
          B._origColor.set(m, m.material.color ? m.material.color.getHex() : 0xffffff);
        }
        // Clone shared materials so only this mesh changes color.
        if (!m.userData._customizeCloned){
          m.material = m.material.clone();
          m.userData._customizeCloned = true;
        }
        m.material.color.setHex(h);
        changed.push(m.name);
      });
      if (!changed.length) return { ok:false, reason:'no-material', slot: slot };
      var st = B._state(f);
      st.colors[slot] = h;
      return { ok:true, meshes: changed, color: h };
    }catch(e){ return { ok:false, reason:'color-failed', error: String(e && e.message || e) }; }
  },

  resetColor: function(f, slot){
    try{
      var res = B._resolveSlot(f, slot);
      if (!res) return { ok:false, reason:'no-such-slot', slot: slot };
      // includeHidden: a pre-swap tint lives on the hidden original's
      // cloned material — it must be restored there too, or the tint
      // reappears when the part is removed.
      var meshes = B._findMeshes(f, res.meshes, true);
      meshes.forEach(function(m){
        if (m.material && B._origColor.has(m)){
          m.material.color.setHex(B._origColor.get(m));
        }
      });
      var st = B._state(f);
      if (st) delete st.colors[slot];
      return { ok:true };
    }catch(e){ return { ok:false, reason:'reset-failed' }; }
  },

  _parseHex: function(hex){
    if (typeof hex === 'number' && isFinite(hex)) return hex & 0xffffff;
    if (typeof hex === 'string'){
      var s = hex.replace(/^#/, '').replace(/^0x/i, '');
      if (/^[0-9a-fA-F]{6}$/.test(s)) return parseInt(s, 16);
    }
    return null;
  },

  // ================= TEXTURE COMPOSITING (logos + paint) =================
  // The pristine texture image of a mesh, drawn once to a canvas. Every
  // re-composite starts from this canvas, so layers never stack on top of
  // themselves when state re-applies.
  _pristineCanvas: function(mesh){
    if (!mesh || !mesh.material || !mesh.material.map) return null;
    var cached = B._pristine.get(mesh);
    if (cached) return cached;
    var tex = mesh.material.map;
    var img = tex.image;
    if (!img || !img.width || !img.height) return null;
    try{
      var c = document.createElement('canvas');
      c.width = img.width;
      c.height = img.height;
      var g = c.getContext('2d');
      g.drawImage(img, 0, 0);
      var rec = { canvas: c, width: c.width, height: c.height, flipY: !!tex.flipY };
      B._pristine.set(mesh, rec);
      return rec;
    }catch(e){ return null; }
  },

  // Draw all layers of one mesh onto a fresh canvas from the pristine copy
  // and push it live as the mesh's map. layers: [{ image, u, v, w, h,
  // rotation, opacity }] in UV space (u,v = centre, w/h = size in UV
  // units). Returns true on success.
  _composite: function(mesh, layers){
    try{
      var pris = B._pristineCanvas(mesh);
      if (!pris) return false;
      var c = document.createElement('canvas');
      c.width = pris.width;
      c.height = pris.height;
      var g = c.getContext('2d');
      g.drawImage(pris.canvas, 0, 0);
      layers.forEach(function(L){
        if (!L.image) return;
        var w = (L.w || 0.25) * c.width;
        var h = (L.h || 0.25) * c.height;
        var cx = (L.u == null ? 0.5 : L.u) * c.width;
        // UV origin: with flipY the v axis is flipped on upload, so the
        // canvas row for v is (1-v)*H; without flipY it is v*H.
        var cy = pris.flipY ? (1 - (L.v == null ? 0.5 : L.v)) * c.height
                            : (L.v == null ? 0.5 : L.v) * c.height;
        g.save();
        g.globalAlpha = (L.opacity == null ? 1 : L.opacity);
        // Seam wrap: a layer centred near a texture edge must be drawn
        // on BOTH sides, or the part past the edge is clipped and the
        // logo reads cut off at the seam. Bret's tights put the whole
        // waistband front ON the u seam (vertices at u≈0.02 and u≈0.97
        // on the same surface — the 2026-11-22 proof's raycast lands at
        // u≈0.97), so a 25%-wide logo there crosses the edge by ~12%.
        var shifts = [[0, 0]];
        var sx = 0, sy = 0;
        if (cx - w / 2 < 0) sx = c.width;
        else if (cx + w / 2 > c.width) sx = -c.width;
        if (cy - h / 2 < 0) sy = c.height;
        else if (cy + h / 2 > c.height) sy = -c.height;
        if (sx) shifts.push([sx, 0]);
        if (sy) shifts.push([0, sy]);
        if (sx && sy) shifts.push([sx, sy]);
        shifts.forEach(function (sh){
          g.save();
          g.translate(cx + sh[0], cy + sh[1]);
          if (L.rotation) g.rotate(L.rotation);
          g.drawImage(L.image, -w / 2, -h / 2, w, h);
          g.restore();
        });
        g.restore();
      });
      var tex = B._canvasTex.get(mesh);
      var orig = mesh.material.map;
      if (!tex){
        tex = new THREE.CanvasTexture(c);
        tex.flipY = pris.flipY;
        if (orig){
          tex.encoding = orig.encoding;
          tex.wrapS = orig.wrapS; tex.wrapT = orig.wrapT;
          tex.anisotropy = orig.anisotropy;
        }
        if (!mesh.userData._customizeCloned){
          mesh.material = mesh.material.clone();
          mesh.userData._customizeCloned = true;
        }
        mesh.material.map = tex;
        B._canvasTex.set(mesh, tex);
      } else {
        tex.image = c;
      }
      tex.needsUpdate = true;
      return true;
    }catch(e){ return false; }
  },

  _loadImage: function(url){
    return new Promise(function(resolve){
      if (!url || typeof Image === 'undefined'){ resolve(null); return; }
      var img = new Image();
      img.onload = function(){ resolve(img); };
      img.onerror = function(){ resolve(null); };
      img.src = url;
    });
  },

  // The image registry path for a BANNON_IMAGES slot number.
  _imagePathForSlot: function(imageSlot){
    try{
      if (window.BANNON_IMAGES && window.BANNON_IMAGES.get){
        var s = window.BANNON_IMAGES.get(imageSlot);
        if (s) return s.path;
      }
    }catch(e){}
    return null;
  },

  // UV region of a mesh for a paint region ('face' | 'front' | 'back' |
  // 'arm' | 'leg' | 'scalp'). Computed from the geometry: the face region
  // is the UV bounds of the head vertices on the front half toward the eye
  // line (eyes sit on the face, so the eye-mesh centroid gives the forward
  // direction robustly across models). Returns { u0, v0, u1, v1 } or null.
  _uvRegionFor: function(f, mesh, region){
    try{
      if (!mesh || !mesh.geometry) return null;
      var pos = mesh.geometry.attributes.position;
      var uv = mesh.geometry.attributes.uv;
      if (!pos || !uv) return null;
      var i, n = pos.count;
      // Forward direction: head center -> eye centroid (eyes are on the face).
      var headC = { x: 0, y: 0, z: 0 };
      for (i = 0; i < n; i++){ headC.x += pos.getX(i); headC.y += pos.getY(i); headC.z += pos.getZ(i); }
      headC.x /= n; headC.y /= n; headC.z /= n;
      var eyeC = null;
      if (f && f.model){
        var eyes = [];
        f.model.traverse(function(o){
          if (o.isMesh && (o.name === 'M_EYE')) eyes.push(o);
        });
        if (eyes.length && typeof THREE !== 'undefined'){
          var box = new THREE.Box3();
          eyes.forEach(function(e){ box.expandByObject(e); });
          var ctr = box.getCenter(new THREE.Vector3());
          // Eye centers are in world space; the head mesh is bound in the
          // same model space, so convert via the head mesh's world matrix.
          mesh.updateWorldMatrix(true, false);
          var inv = mesh.matrixWorld.clone().invert();
          eyeC = ctr.applyMatrix4(inv);
        }
      }
      var fx = 0, fz = 1; // default forward +Z
      if (eyeC){
        var dx = eyeC.x - headC.x, dz = eyeC.z - headC.z;
        var len = Math.sqrt(dx * dx + dz * dz);
        if (len > 1e-6){ fx = dx / len; fz = dz / len; }
      }
      var minX = Infinity, maxX = -Infinity, minY = Infinity, maxY = -Infinity;
      var u0 = Infinity, v0 = Infinity, u1 = -Infinity, v1 = -Infinity;
      for (i = 0; i < n; i++){
        var x = pos.getX(i), y = pos.getY(i), z = pos.getZ(i);
        if (x < minX) minX = x; if (x > maxX) maxX = x;
        if (y < minY) minY = y; if (y > maxY) maxY = y;
      }
      // UV WRAPPING: some meshes (e.g. M_Outfit) carry UVs outside [0,1]
      // (Albert's outfit spans v 1.004–1.992 — a +1 offset). Clamping
      // those bounds to [0,1] collapses the region to a thin strip (the
      // first proof run's logo landed squashed on the shorts hem). Wrap
      // relative to the median instead: shift every UV by the whole
      // number of tiles the median sits in, so the cluster lands in
      // [0,1) without splitting across the wrap boundary.
      var uMed = 0, vMed = 0;
      (function(){
        var us = [], vs = [];
        for (var mi = 0; mi < n; mi++){ us.push(uv.getX(mi)); vs.push(uv.getY(mi)); }
        us.sort(function(a, b){ return a - b; });
        vs.sort(function(a, b){ return a - b; });
        uMed = us[Math.floor(n / 2)] || 0;
        vMed = vs[Math.floor(n / 2)] || 0;
      })();
      var uShift = Math.floor(uMed), vShift = Math.floor(vMed);
      function wrapU(u){ var w = u - uShift; return w - Math.floor(w); }
      function wrapV(v){ var w = v - vShift; return w - Math.floor(w); }
      var depth = Math.max(maxX - minX, 0.001);
      var height = Math.max(maxY - minY, 0.001);
      var cx = (minX + maxX) / 2, cy = (minY + maxY) / 2;
      function keep(x, y, z){
        var fwd = (x - headC.x) * fx + (z - headC.z) * fz;
        if (region === 'face' || region === 'scalp') return fwd > 0.15 * depth;
        if (region === 'front') return fwd > 0;
        if (region === 'back') return fwd < 0;
        if (region === 'arm') return Math.abs(x - cx) > 0.35 * depth;
        if (region === 'leg') return y < cy - 0.2 * height;
        return true;
      }
      for (i = 0; i < n; i++){
        var px = pos.getX(i), py = pos.getY(i), pz = pos.getZ(i);
        if (!keep(px, py, pz)) continue;
        var u = wrapU(uv.getX(i)), v = wrapV(uv.getY(i));
        if (u < u0) u0 = u; if (u > u1) u1 = u;
        if (v < v0) v0 = v; if (v > v1) v1 = v;
      }
      if (!isFinite(u0)) return null;
      // Pad 10% so paint reaches the region's edges.
      var pu = (u1 - u0) * 0.1, pv = (v1 - v0) * 0.1;
      return { u0: Math.max(0, u0 - pu), v0: Math.max(0, v0 - pv),
               u1: Math.min(1, u1 + pu), v1: Math.min(1, v1 + pv) };
    }catch(e){ return null; }
  },

  // The UV under a WORLD-space aim point — the tap-to-place primitive
  // for logos ("put the logo HERE"). slot is a mesh name or CAS
  // category; point is { x, y, z } (or a Vector3) in world space, on or
  // in front of the surface; dir is an optional ray direction { x, y,
  // z } (the EDIT screen passes the camera ray through the tap point;
  // without it the ray aims at the mesh's bounding-box centre).
  // Returns { u, v, mesh } or null. Prefer this over the region centre
  // for logo placement: on meshes whose front region spans the whole
  // texture (Bret's tights: u0:0,v0:0,u1:1,v1:1), the region centre
  // maps to an arbitrary texel.
  //
  // Method: RAYCAST from the aim point, first hit's UV. The
  // nearest-vertex method this replaces was WRONG in two proof runs
  // (2026-11-22): a point pushed out the front of Bret's tights kept
  // resolving to a vertex on a DIFFERENT part of the mesh — first an
  // inner-thigh vertex (UV u=0.014, on the texture seam), then a chest
  // strap (UV u=0.327) — because nearest-in-3D does not respect which
  // surface the aim is pointing at. The raycast returns the UV of the
  // surface the aim actually faces. Falls back to nearest-vertex when
  // the ray misses or Raycaster is unavailable.
  //
  // Bind-pose semantics: three.js raycasts skinned meshes against
  // their bind-pose triangles, so call this with the fighter in a
  // neutral pose (as the EDIT screen shows it), not mid-match.
  uvAtPoint: function(f, slot, point, dir){
    try{
      if (!f || !f.model || !point || typeof THREE === 'undefined') return null;
      var res = B._resolveSlot(f, slot);
      if (!res || !res.meshes.length) return null;
      var mesh = B._findMeshes(f, [res.meshes[0]])[0];
      if (!mesh || !mesh.geometry) return null;
      var pos = mesh.geometry.attributes.position;
      var uv = mesh.geometry.attributes.uv;
      if (!pos || !uv) return null;
      // Plain mod-1 wrap: for a single point this is the right texel
      // (textures tile); the median-relative wrap is for region bounds.
      function wrap(t){ var w = t % 1; return w < 0 ? w + 1 : w; }
      // Raycast first: from the aim point along dir (or toward the
      // mesh's bounding-box centre when no direction is given).
      if (THREE.Raycaster && THREE.Vector3 && THREE.Box3 && mesh.raycast){
        try{
          mesh.updateWorldMatrix(true, false);
          var origin = new THREE.Vector3(point.x || 0, point.y || 0, point.z || 0);
          var rayDir;
          if (dir && (dir.x || dir.y || dir.z)){
            rayDir = new THREE.Vector3(dir.x || 0, dir.y || 0, dir.z || 0);
          } else {
            var box = new THREE.Box3().setFromObject(mesh);
            rayDir = box.getCenter(new THREE.Vector3()).sub(origin);
          }
          if (rayDir.lengthSq() > 1e-12){
            rayDir.normalize();
            var ray = new THREE.Raycaster(origin, rayDir);
            ray.far = 10;
            var hits = ray.intersectObject(mesh, false);
            if (hits && hits.length && hits[0].uv){
              return { u: wrap(hits[0].uv.x), v: wrap(hits[0].uv.y), mesh: mesh.name };
            }
          }
        }catch(e){ /* fall through to nearest-vertex */ }
      }
      // Fallback: nearest vertex.
      if (!THREE.Vector3) return null;
      mesh.updateWorldMatrix(true, false);
      var local = new THREE.Vector3(point.x || 0, point.y || 0, point.z || 0);
      if (mesh.worldToLocal) mesh.worldToLocal(local);
      var best = -1, bestD = Infinity;
      for (var i = 0; i < pos.count; i++){
        var dx = pos.getX(i) - local.x;
        var dy = pos.getY(i) - local.y;
        var dz = pos.getZ(i) - local.z;
        var d = dx * dx + dy * dy + dz * dz;
        if (d < bestD){ bestD = d; best = i; }
      }
      if (best < 0) return null;
      return { u: wrap(uv.getX(best)), v: wrap(uv.getY(best)), mesh: mesh.name };
    }catch(e){ return null; }
  },

  // All texture layers currently on a mesh (logos + paint), as composite
  // layer objects. Paint is drawn FIRST (underneath logos).
  _layersForMesh: function(f, meshName){
    var st = B._state(f);
    var out = [];
    if (!st) return out;
    if (st.facePaint && meshName === 'M_Head' && st.facePaint._image){
      var r = st.facePaint._rect || { u0: 0.25, v0: 0.25, u1: 0.75, v1: 0.75 };
      out.push({ image: st.facePaint._image,
                 u: (r.u0 + r.u1) / 2, v: (r.v0 + r.v1) / 2,
                 w: r.u1 - r.u0, h: r.v1 - r.v0,
                 rotation: 0, opacity: st.facePaint.opacity == null ? 1 : st.facePaint.opacity });
    }
    var layers = (st.logos[meshName] || []);
    layers.forEach(function(L){
      if (L._image) out.push({ image: L._image, u: L.u, v: L.v, w: L.w, h: L.h,
                               rotation: L.rotation || 0, opacity: L.opacity == null ? 1 : L.opacity });
    });
    return out;
  },

  _recompositeMesh: function(f, meshName){
    var meshes = B._findMeshes(f, [meshName]);
    if (!meshes.length) return false;
    return B._composite(meshes[0], B._layersForMesh(f, meshName));
  },

  // ================= LOGOS =================
  // Add an image from the BANNON_IMAGES registry (slot number, e.g. 20513)
  // — or a direct image URL — onto a slot's texture. place: { u, v, w, h,
  // rotation, opacity } in UV space (u,v = centre, default 0.5,0.5;
  // w/h = size in UV units, default 0.25). Layers are uncapped (PR #268
  // lifted the caps). Returns a Promise resolving to { ok, layerId }.
  addLogo: function(f, slot, imageSlotOrUrl, place){
    place = place || {};
    return B._loadImage(typeof imageSlotOrUrl === 'number'
        ? B._imagePathForSlot(imageSlotOrUrl) : imageSlotOrUrl).then(function(img){
      try{
        if (!B.enabled) return { ok:false, reason:'disabled' };
        if (!img) return { ok:false, reason:'image-load-failed', image: imageSlotOrUrl };
        var res = B._resolveSlot(f, slot);
        if (!res || !res.meshes.length) return { ok:false, reason:'no-such-slot', slot: slot };
        var meshName = res.meshes[0];
        var mesh = B._findMeshes(f, [meshName])[0];
        if (!mesh || !mesh.material || !mesh.material.map) return { ok:false, reason:'no-texture', mesh: meshName };
        var st = B._state(f);
        var layer = { id: 'L' + (++B._layerSeq),
                      imageSlot: (typeof imageSlotOrUrl === 'number') ? imageSlotOrUrl : null,
                      url: (typeof imageSlotOrUrl === 'number') ? B._imagePathForSlot(imageSlotOrUrl) : imageSlotOrUrl,
                      u: place.u == null ? 0.5 : place.u,
                      v: place.v == null ? 0.5 : place.v,
                      w: place.w == null ? 0.25 : place.w,
                      h: place.h == null ? 0.25 : place.h,
                      rotation: place.rotation || 0,
                      opacity: place.opacity == null ? 1 : place.opacity,
                      _image: img };
        (st.logos[meshName] = st.logos[meshName] || []).push(layer);
        if (!B._composite(mesh, B._layersForMesh(f, meshName))){
          st.logos[meshName].pop();
          return { ok:false, reason:'composite-failed', mesh: meshName };
        }
        return { ok:true, layerId: layer.id, mesh: meshName };
      }catch(e){ return { ok:false, reason:'logo-failed', error: String(e && e.message || e) }; }
    });
  },

  removeLogo: function(f, slot, layerId){
    try{
      var res = B._resolveSlot(f, slot);
      if (!res || !res.meshes.length) return { ok:false, reason:'no-such-slot', slot: slot };
      var st = B._state(f);
      var removed = false;
      res.meshes.forEach(function(meshName){
        var layers = st.logos[meshName] || [];
        var before = layers.length;
        st.logos[meshName] = layers.filter(function(L){ return L.id !== layerId; });
        if (st.logos[meshName].length !== before){
          removed = true;
          B._recompositeMesh(f, meshName);
        }
      });
      return removed ? { ok:true } : { ok:false, reason:'no-such-layer', layerId: layerId };
    }catch(e){ return { ok:false, reason:'remove-failed' }; }
  },

  listLogos: function(f, slot){
    var st = B._state(f);
    if (!st) return [];
    var res = B._resolveSlot(f, slot);
    if (!res) return [];
    var out = [];
    res.meshes.forEach(function(meshName){
      (st.logos[meshName] || []).forEach(function(L){
        out.push({ id: L.id, mesh: meshName, imageSlot: L.imageSlot, url: L.url,
                   u: L.u, v: L.v, w: L.w, h: L.h,
                   rotation: L.rotation, opacity: L.opacity });
      });
    });
    return out;
  },

  // ================= FACE PAINT =================
  // Change the face paint. paintId is a registry design id ('vpw2_02') or
  // a direct image URL. The design composites onto the head texture over
  // the face UV region. opts.opacity (0..1, default 1). Returns a Promise.
  // NOTE: on heads whose paint is BAKED into the texture (e.g. Sting's),
  // the new paint layers OVER the baked paint — a clean head texture is
  // needed to truly replace it (follow-up: clean head textures).
  setFacePaint: function(f, paintId, opts){
    opts = opts || {};
    var url = paintId;
    if (B.paintDesigns && B.paintDesigns.designs){
      for (var i = 0; i < B.paintDesigns.designs.length; i++){
        if (B.paintDesigns.designs[i].id === paintId){ url = B.paintDesigns.designs[i].file; break; }
      }
    }
    return B._loadImage(url).then(function(img){
      try{
        if (!B.enabled) return { ok:false, reason:'disabled' };
        if (!img) return { ok:false, reason:'paint-load-failed', paint: paintId };
        var mesh = B._findMeshes(f, ['M_Head'])[0];
        if (!mesh) return { ok:false, reason:'no-head-mesh' };
        if (!mesh.material || !mesh.material.map) return { ok:false, reason:'no-texture', mesh: 'M_Head' };
        var rect = B._uvRegionFor(f, mesh, 'face') || { u0: 0.25, v0: 0.25, u1: 0.75, v1: 0.75 };
        var st = B._state(f);
        st.facePaint = { paintId: paintId, url: url,
                         opacity: opts.opacity == null ? 1 : opts.opacity,
                         _image: img, _rect: rect };
        if (!B._composite(mesh, B._layersForMesh(f, 'M_Head'))){
          st.facePaint = null;
          return { ok:false, reason:'composite-failed', mesh: 'M_Head' };
        }
        return { ok:true, paintId: paintId, rect: rect };
      }catch(e){ return { ok:false, reason:'paint-failed', error: String(e && e.message || e) }; }
    });
  },

  clearFacePaint: function(f){
    try{
      var st = B._state(f);
      if (!st || !st.facePaint) return { ok:false, reason:'no-paint' };
      st.facePaint = null;
      B._recompositeMesh(f, 'M_Head');
      return { ok:true };
    }catch(e){ return { ok:false, reason:'clear-failed' }; }
  },

  getFacePaint: function(f){
    var st = B._state(f);
    if (!st || !st.facePaint) return null;
    return { paintId: st.facePaint.paintId, url: st.facePaint.url,
             opacity: st.facePaint.opacity == null ? 1 : st.facePaint.opacity };
  },

  // THE WEAR-OFF HOOK (for the showcase match lane): fade the current
  // paint layer 1 -> 0 as the match wears it off. The match lane owns the
  // damage model + timing; this is the opacity primitive it calls.
  setPaintOpacity: function(f, opacity){
    try{
      var st = B._state(f);
      if (!st || !st.facePaint) return { ok:false, reason:'no-paint' };
      st.facePaint.opacity = Math.max(0, Math.min(1, +opacity));
      B._recompositeMesh(f, 'M_Head');
      return { ok:true, opacity: st.facePaint.opacity };
    }catch(e){ return { ok:false, reason:'opacity-failed' }; }
  },

  // Paint designs the engine can use (registry + any direct URL).
  listPaintDesigns: function(){
    if (!B.paintDesigns || !B.paintDesigns.designs) return [];
    return B.paintDesigns.designs.map(function(d){
      return { id: d.id, name: d.name, file: d.file, source_game: d.source_game };
    });
  },

  // ================= ATTIRES =================
  // The character's attires from BANNON_MODEL_SOURCES (model_sources.json).
  listAttires: function(charKey){
    try{
      var ms = window.BANNON_MODEL_SOURCES;
      if (!ms || !ms.characters || !charKey) return [];
      var key = String(charKey).toUpperCase();
      for (var i = 0; i < ms.characters.length; i++){
        if (ms.characters[i].key === key){
          var at = ms.characters[i].attires || {};
          var out = [];
          for (var slot in at) out.push({ slot: slot, glb: at[slot].glb, label: at[slot].label || slot });
          return out;
        }
      }
    }catch(e){}
    return [];
  },

  // Resolve an attire to its GLB URL and record it in the state. In the
  // engine (loadFighterModel + a resolvable side) it also triggers the
  // load; standalone it returns the URL for the caller to load. The state
  // re-application on rebind restores the rest of the customization onto
  // the new attire.
  setAttire: function(f, charKey, slotOrUrl){
    try{
      if (!B.enabled) return { ok:false, reason:'disabled' };
      var url = slotOrUrl;
      if (slotOrUrl && slotOrUrl.indexOf('/') < 0 && slotOrUrl.indexOf('.glb') < 0){
        var atts = B.listAttires(charKey);
        for (var i = 0; i < atts.length; i++){
          if (atts[i].slot === slotOrUrl) url = atts[i].glb;
        }
      }
      if (!url) return { ok:false, reason:'no-such-attire', attire: slotOrUrl };
      var st = B._state(f);
      if (st) st.attire = { charKey: charKey, slot: slotOrUrl, glb: url };
      var loaded = false;
      try{
        if (typeof window.loadFighterModel === 'function' && typeof fighterFor === 'function'){
          var side = null;
          if (fighterFor('p1') === f) side = 'p1';
          else if (fighterFor('p2') === f) side = 'p2';
          if (side){ window.loadFighterModel(side, url, charKey); loaded = true; }
        }
      }catch(e){}
      return { ok:true, glb: url, loaded: loaded };
    }catch(e){ return { ok:false, reason:'attire-failed', error: String(e && e.message || e) }; }
  },

  // ================= PROVIDERS (pull-in lane plug-in point) =================
  // External creation/editing systems register here instead of patching
  // this brick. kind: 'face' | 'body' | 'parts' | 'hair'.
  // provider: { name, list?(f)=>[{...}], apply?(f, id, value)=>result }.
  // list() items must carry at least { id, label }; apply() returns
  // { ok:true, ... } when it handled the id, { ok:false } otherwise.
  // The engine consults providers when its built-in path yields nothing;
  // first provider to return ok:true wins.
  registerProvider: function(kind, provider){
    if (!kind || !provider) return false;
    (B._providers[kind] = B._providers[kind] || []).push(provider);
    return true;
  },

  _providerList: function(kind, f){
    var out = [];
    (B._providers[kind] || []).forEach(function(p){
      try{
        if (typeof p.list === 'function'){
          var items = p.list(f) || [];
          items.forEach(function(it){ it.source = it.source || ('provider:' + (p.name || kind)); out.push(it); });
        }
      }catch(e){}
    });
    return out;
  },

  _providerApply: function(kind, f, id, value){
    var providers = B._providers[kind] || [];
    for (var i = 0; i < providers.length; i++){
      try{
        if (typeof providers[i].apply === 'function'){
          var r = providers[i].apply(f, id, value);
          if (r && r.ok){ r._provider = providers[i].name || kind; return r; }
        }
      }catch(e){}
    }
    return null;
  },

  // Try the part providers for a part the built-in path could not supply
  // (donor GLB missing / no such mesh / not skinned). kinds are tried in
  // order ('hair' before 'parts' for hair categories). The provider does
  // the work (loads its own data, attaches its meshes); the engine
  // snapshots the model's meshes around the call, so it knows exactly
  // which meshes the provider attached (recorded for removePart) and
  // which of the fighter's own meshes got hidden — no provider
  // cooperation needed beyond attaching to f.model. The fighter's own
  // slot meshes (ownMeshes) are hidden here too, so a provider part
  // replaces the slot exactly like a donor part does. Returns the
  // provider result (with via:'provider') or null when no provider
  // handled the id.
  _applyViaProvider: function(f, category, kind, id, value, ownMeshes){
    try{
      if (!f || !f.model) return null;
      var before = [];
      var beforeSet = {};
      var wasVisible = {};
      var bi = 0;
      f.model.traverse(function(o){
        if (!o.isMesh) return;
        before.push(o);
        beforeSet[bi] = o;
        wasVisible[bi] = o.visible !== false;
        o.__provIdx = bi;
        bi++;
      });
      var r = B._providerApply(kind, f, id, value);
      if (!r){
        before.forEach(function(o){ delete o.__provIdx; });
        return null;
      }
      var attached = [];
      var attachedMeshes = [];
      var hidden = [];
      f.model.traverse(function(o){
        if (!o.isMesh) return;
        if (o.__provIdx == null || beforeSet[o.__provIdx] !== o){
          attached.push(o.name);
          attachedMeshes.push(o);
        }
      });
      before.forEach(function(o, idx){
        if (wasVisible[idx] && o.visible === false) hidden.push(o.name);
        delete o.__provIdx;
      });
      // The fighter's own slot meshes hide, exactly as for a donor part
      // (a no-op when the provider already hid them, or when the slot
      // has no own mesh — e.g. an additive hat).
      (ownMeshes || []).forEach(function(own){
        if (own.visible !== false){ own.visible = false; hidden.push(own.name); }
      });
      var donorRec = B._donors.get(f) || {};
      donorRec[category] = attachedMeshes;
      B._donors.set(f, donorRec);
      var st = B._state(f);
      st.parts[category] = { provider: r._provider, kind: kind, id: id,
                             meshes: attached, hidden: hidden };
      return { ok: true, meshes: attached, hidden: hidden,
               via: 'provider', provider: r._provider, kind: kind };
    }catch(e){ return null; }
  },

  // ================= NAME =================
  // Rename the fighter. f.name is the display name the HUD, state dumps
  // and callouts read. The pre-edit name is remembered (runtime-only) so
  // reset() can restore it. 1..40 chars.
  setName: function(f, name){
    try{
      if (!B.enabled) return { ok:false, reason:'disabled' };
      if (!f) return { ok:false, reason:'bad-args' };
      var n = String(name == null ? '' : name).replace(/[\x00-\x1f\x7f]/g, '').trim().slice(0, 40);
      if (!n) return { ok:false, reason:'bad-name', name: name };
      if (!B._origName.has(f)) B._origName.set(f, f.name || null);
      f.name = n;
      B._state(f).name = n;
      return { ok:true, name: n };
    }catch(e){ return { ok:false, reason:'name-failed', error: String(e && e.message || e) }; }
  },

  getName: function(f){
    if (!f) return null;
    var st = f._customize;
    return (st && st.name) || f.name || null;
  },

  // ================= HEIGHT =================
  // Visible height of the loaded model in metres (world-space bounding
  // box). In the engine this is the container's scaled height; standalone
  // it is the GLB's own height. Returns 0 when nothing is loaded.
  _measureHeight: function(f){
    try{
      if (!f || !f.model || typeof THREE === 'undefined') return 0;
      var box = new THREE.Box3().setFromObject(f.model);
      var h = box.max.y - box.min.y;
      return (isFinite(h) && h > 0) ? h : 0;
    }catch(e){ return 0; }
  },

  // The fighter's current target height: the edited override, else the
  // engine's target for him (CHAR_TARGET_HEIGHT), else the measured
  // height. { heightM, source: 'override'|'engine'|'measured'|null }.
  getHeight: function(f){
    if (B._heightOverrides.has(f)) return { heightM: B._heightOverrides.get(f), source: 'override' };
    try{
      if (typeof fighterFor === 'function' && typeof window.__targetHeightFor === 'function'){
        var side = null;
        if (fighterFor('p1') === f) side = 'p1';
        else if (fighterFor('p2') === f) side = 'p2';
        if (side){
          var t = window.__targetHeightFor(side);
          if (t && isFinite(t) && t > 0) return { heightM: t, source: 'engine' };
        }
      }
    }catch(e){}
    var m = B._measureHeight(f);
    return m ? { heightM: m, source: 'measured' } : { heightM: null, source: null };
  },

  // Install the __targetHeightFor wrap (idempotent): rebinds scale the
  // model to the edited height. Called at brick load and lazily from
  // setHeight, in case the engine function lands after this brick.
  _installHeightHook: function(){
    try{
      if (typeof window.__targetHeightFor === 'function' && !window.__targetHeightFor.__customize){
        var _orig = window.__targetHeightFor;
        var _wrapped = function(side){
          try{
            if (typeof fighterFor === 'function'){
              var f = fighterFor(side);
              if (f && B._heightOverrides.has(f)) return B._heightOverrides.get(f);
            }
          }catch(e){}
          return _orig(side);
        };
        _wrapped.__customize = true;
        window.__targetHeightFor = _wrapped;
        return true;
      }
    }catch(e){}
    return false;
  },

  // Overall size in metres (1.2..2.5). The override is registered for
  // future rebinds (via the __targetHeightFor wrap) AND applied to the
  // loaded model now (uniform container rescale, keeping fitScale/yBase
  // in sync so the feet stay on the floor).
  setHeight: function(f, heightM){
    try{
      if (!B.enabled) return { ok:false, reason:'disabled' };
      if (!f) return { ok:false, reason:'bad-args' };
      var h = Math.max(1.2, Math.min(2.5, +heightM));
      if (!isFinite(h)) return { ok:false, reason:'bad-height', height: heightM };
      var cur = B.getHeight(f);
      if (!B._origHeight.has(f) && cur.heightM) B._origHeight.set(f, cur.heightM);
      B._heightOverrides.set(f, h);
      B._installHeightHook();
      B._state(f).heightM = h;
      var scaled = false, ratio = 1;
      if (f.model){
        var m = B._measureHeight(f);
        if (m > 0){
          ratio = h / m;
          f.model.scale.multiplyScalar(ratio);
          var ud = f.model.userData || {};
          if (ud.fitScale) ud.fitScale *= ratio;
          if (ud.yBase) ud.yBase *= ratio;
          scaled = true;
        }
      }
      return { ok:true, heightM: h, previous: cur.heightM, scaled: scaled, ratio: ratio };
    }catch(e){ return { ok:false, reason:'height-failed', error: String(e && e.message || e) }; }
  },

  // Back to the height the model shipped at (the pre-edit target).
  resetHeight: function(f){
    try{
      if (!f) return { ok:false, reason:'bad-args' };
      var orig = B._origHeight.has(f) ? B._origHeight.get(f) : null;
      B._heightOverrides.delete(f);
      B._origHeight.delete(f);
      var st = B._state(f);
      if (st) st.heightM = null;
      if (orig && f.model){
        var m = B._measureHeight(f);
        if (m > 0){
          var ratio = orig / m;
          f.model.scale.multiplyScalar(ratio);
          var ud = f.model.userData || {};
          if (ud.fitScale) ud.fitScale *= ratio;
          if (ud.yBase) ud.yBase *= ratio;
        }
      }
      return { ok:true, heightM: orig };
    }catch(e){ return { ok:false, reason:'height-reset-failed' }; }
  },

  // ================= WEIGHT =================
  // The hips bone ONLY (2K26 J_Hips, else the first /hip|pelvis/
  // match). The scale flows down the skeleton chain, so one bone
  // widens the whole body uniformly — measured on Albert at 1.342x:
  // chest/belly/hips/thigh/head all 1.342x. Scaling a second bone in
  // the same chain COMPOUNDS (chest+hips measured 1.80x on the chest,
  // all four spine bones 3.24x — see proof/weighttest.cjs). The head
  // and neck widen with the body (a uniform bigger person); exempting
  // the skull is a future refinement. Bone SCALE does not depend on
  // pivot positions, so the converter's Y-mirrored skeleton (see
  // docs/2K26-CUSTOMIZE.md) does not affect weight.
  _weightBones: function(f){
    var out = [];
    if (!f || !f.model) return out;
    var bones = [];
    try{
      f.model.traverse(function(o){ if (o.isBone) bones.push(o); });
    }catch(e){}
    var res = [/^jhips$/, /hips/, /pelvis/];
    for (var i = 0; i < res.length; i++){
      for (var j = 0; j < bones.length; j++){
        if (res[i].test(B._norm(bones[j].name))){ out.push(bones[j]); return out; }
      }
    }
    return out;
  },

  // ORIENTATION-AWARE width scale for one bone: which of the bone's
  // local axes point horizontally in world space? The 2K26 spine
  // bones' local X points straight DOWN (world -Y) — scaling local x
  // stretches the torso taller, not wider (measured: chest y-extent
  // 0.249 -> 0.334, x-extent unchanged 1.0x). Local Y maps to world
  // width and local Z to world depth on those bones, so they take the
  // factor. On a Mixamo-style rig (local Y along the limb) the same
  // rule yields (F, 1, F). A local axis counts as horizontal when its
  // world direction has |y| < 0.5. Returns { sx, sy, sz }.
  _axisScaleFor: function(bone, factor){
    try{
      if (bone.updateWorldMatrix) bone.updateWorldMatrix(true, false);
      var e = bone.matrixWorld && bone.matrixWorld.elements;
      if (!e) return { sx: factor, sy: 1, sz: factor };
      var out = {};
      var keys = ['sx', 'sy', 'sz'];
      for (var a = 0; a < 3; a++){
        // COLUMN a of the rotation part = local axis a in world space
        // (three.js stores matrices column-major: column a is elements
        // [4a, 4a+1, 4a+2]). Normalized: the bone's own current scale is
        // in the matrix too, but only the direction matters here.
        var wx = e[a * 4], wy = e[a * 4 + 1], wz = e[a * 4 + 2];
        var len = Math.sqrt(wx * wx + wy * wy + wz * wz) || 1;
        out[keys[a]] = (Math.abs(wy / len) < 0.5) ? factor : 1;
      }
      return out;
    }catch(err){ return { sx: factor, sy: 1, sz: factor }; }
  },

  // Apply a width scale both directly (works standalone, in the proof)
  // and through the engine's boneOverrides (the per-frame apply re-sets
  // the same values from restScale each frame, so the two never fight).
  // Scales are always computed from the bone's REST scale, never
  // compounded: repeated setWeight calls re-derive from rest. Each
  // bone's axes come from _axisScaleFor (orientation-aware).
  _applyBoneScale: function(f, bones, factor){
    var names = [];
    var ud = (f.model && f.model.userData) || {};
    if (!ud.boneOverrides) ud.boneOverrides = {};
    bones.forEach(function(b){
      try{
        if (!b.userData._czRestScale) b.userData._czRestScale = b.scale.clone();
        var rs = b.userData._czRestScale;
        var s = B._axisScaleFor(b, factor);
        b.scale.set(rs.x * s.sx, rs.y * s.sy, rs.z * s.sz);
        // boneOverrides keys are normalized bone names (the engine's
        // boneByName is keyed lowercased-and-colon-stripped).
        ud.boneOverrides[B._norm(b.name)] = { sx: s.sx, sy: s.sy, sz: s.sz };
        names.push(b.name);
      }catch(e){}
    });
    return names;
  },

  // Body width in kg (40..250). factor = sqrt(kg/baseKg): at a fixed
  // height, body area scales with weight, so linear width scales with
  // its square root. baseKg defaults to 100 when the roster carries no
  // weight for this character — the EDIT screen should pass the real
  // weight when it knows it. The kg value is recorded in the state for
  // the physics lane; this brick does not retune physics.
  setWeight: function(f, kg, baseKg){
    try{
      if (!B.enabled) return { ok:false, reason:'disabled' };
      if (!f || !f.model) return { ok:false, reason:'bad-args' };
      var k = Math.max(40, Math.min(250, +kg));
      var base = Math.max(40, Math.min(250, +(baseKg || 100)));
      if (!isFinite(k) || !isFinite(base)) return { ok:false, reason:'bad-weight', kg: kg };
      var factor = Math.max(0.7, Math.min(1.5, Math.sqrt(k / base)));
      var bones = B._weightBones(f);
      if (!bones.length) return { ok:false, reason:'no-width-bones' };
      var names = B._applyBoneScale(f, bones, factor);
      var st = B._state(f);
      st.weightKg = k;
      st.weightBaseKg = base;
      return { ok:true, kg: k, baseKg: base, factor: factor, bones: names };
    }catch(e){ return { ok:false, reason:'weight-failed', error: String(e && e.message || e) }; }
  },

  getWeight: function(f){
    var st = f && f._customize;
    if (!st || st.weightKg == null) return null;
    return { kg: st.weightKg, baseKg: st.weightBaseKg || 100,
             factor: Math.sqrt(st.weightKg / (st.weightBaseKg || 100)) };
  },

  resetWeight: function(f){
    try{
      if (!f || !f.model) return { ok:false, reason:'bad-args' };
      var bones = B._weightBones(f);
      var ud = f.model.userData || {};
      bones.forEach(function(b){
        try{
          if (b.userData._czRestScale) b.scale.copy(b.userData._czRestScale);
          if (ud.boneOverrides) delete ud.boneOverrides[B._norm(b.name)];
        }catch(e){}
      });
      var st = B._state(f);
      if (st){ st.weightKg = null; st.weightBaseKg = null; }
      return { ok:true };
    }catch(e){ return { ok:false, reason:'weight-reset-failed' }; }
  },

  // ================= FACE + BODY SCULPT =================
  // The engine's DNA -> morph map (window.DNA_TO_MORPH), with a fallback
  // copy of the canonical names for standalone use (same strings as the
  // engine's contract, docs/GLB_shapekey_spec.md).
  _DNA_FALLBACK: {
    muscularity:'Body_Muscular', bodyFat:'Body_Gut', fem:'Body_Feminine',
    chest:'Chest_Size', bust:'Bust_Size', arms:'Arms_Size', forearms:'Forearms_Size',
    shoulders:'Shoulders_Size', traps:'Traps_Size', waist:'Waist_Size', hips:'Hips_Size',
    glutes:'Glutes_Size', thighs:'Thighs_Size', calves:'Calves_Size', neck:'Neck_Size',
    hands:'Hands_Size', feet:'Feet_Size', head:'Head_Size',
    faceJawW:'Jaw_Width', faceJawL:'Jaw_Length', faceSkullW:'Skull_Width', faceSkullL:'Skull_Length',
    faceCheek:'Cheek_Size', faceChin:'Chin_Projection', faceBrow:'Brow_Ridge', faceBrowW:'Brow_Width',
    faceNose:'Nose_Size', faceNoseL:'Nose_Length', faceEye:'Eye_Size', faceEyeSpread:'Eye_Spread',
    faceEyeH:'Eye_Height', faceMouthW:'Mouth_Width', faceMouthH:'Mouth_Height', faceLips:'Lip_Fullness',
    faceEars:'Ear_Size', faceEarH:'Ear_Height'
  },
  _PROP_KEYS: ['height', 'armLen', 'legLen', 'torsoLen'], // bone-scale, not morphs

  _dnaMap: function(){
    return (typeof window.DNA_TO_MORPH === 'object' && window.DNA_TO_MORPH) || B._DNA_FALLBACK;
  },

  // Face sculpt keys: { key, morph, min, max, neutral }. Values are
  // size-style: 1.0 = neutral, up to 2.0 = full morph influence. The
  // engine bridge cannot drive a morph BELOW neutral (influence floors
  // at 0) — narrower-than-shipped shaping needs negative-influence
  // morph support, which is follow-up work.
  listFaceKeys: function(){
    var map = B._dnaMap();
    var out = [];
    for (var k in map){
      if (k.indexOf('face') === 0) out.push({ key: k, morph: map[k], min: 0.4, max: 2.3, neutral: 1 });
    }
    out.sort(function(a, b){ return a.key < b.key ? -1 : 1; });
    return out;
  },

  // Body sculpt keys (physique morphs + bone-scale proportions).
  // 0..1 sliders: muscularity, bodyFat, fem. Size sliders: the rest.
  listBodyKeys: function(){
    var map = B._dnaMap();
    var out = [];
    for (var k in map){
      if (k.indexOf('face') === 0) continue;
      var slider = (k === 'muscularity' || k === 'bodyFat' || k === 'fem');
      out.push({ key: k, morph: map[k], min: slider ? 0 : 0.4, max: slider ? 1 : 2.3,
                 neutral: slider ? 0 : 1, slider01: slider });
    }
    B._PROP_KEYS.forEach(function(k){
      out.push({ key: k, morph: null, min: 0.7, max: 1.4, neutral: 1, proportion: true });
    });
    out.sort(function(a, b){ return a.key < b.key ? -1 : 1; });
    return out;
  },

  // Shared sculpt setter. Writes f.shape[key], records the state, runs
  // the engine bridge, and reports which morph targets actually moved
  // (diff of shapeMorphs before/after). On a GLB with no morph targets
  // (every 2K26 .mcd model) matched is empty and applied is false — the
  // state is still recorded, so the sculpt lands if the character is
  // ever rebound to a morph-capable model.
  _setSculpt: function(f, group, key, value){
    try{
      if (!B.enabled) return { ok:false, reason:'disabled' };
      if (!f) return { ok:false, reason:'bad-args' };
      var keys = (group === 'face') ? B.listFaceKeys() : B.listBodyKeys();
      var spec = null;
      for (var i = 0; i < keys.length; i++){ if (keys[i].key === key){ spec = keys[i]; break; } }
      if (!spec) return { ok:false, reason:'no-such-key', key: key, group: group };
      var v = Math.max(spec.min, Math.min(spec.max, +value));
      if (!isFinite(v)) return { ok:false, reason:'bad-value', value: value };
      if (!f.shape) f.shape = {};
      var before = {};
      try{
        var sh0 = (f.model && f.model.userData && f.model.userData.shapeMorphs) || {};
        for (var b in sh0) before[b] = sh0[b];
      }catch(e){}
      f.shape[key] = v;
      var st = B._state(f);
      st[group].sculpt[key] = v;
      var bridged = false;
      try{
        if (typeof window.applyShapeMorphs === 'function'){ window.applyShapeMorphs(f); bridged = true; }
      }catch(e){}
      var matched = [];
      try{
        var sh1 = (f.model && f.model.userData && f.model.userData.shapeMorphs) || {};
        for (var m in sh1){ if (sh1[m] !== before[m]) matched.push(m); }
      }catch(e){}
      var hasTargets = !!(f.model && f.model.userData && f.model.userData.morphMap);
      return { ok:true, key: key, value: v, group: group, bridged: bridged,
               matched: matched, applied: matched.length > 0,
               reason: hasTargets ? (matched.length ? undefined : 'no-matching-target') : 'no-morph-targets' };
    }catch(e){ return { ok:false, reason:'sculpt-failed', error: String(e && e.message || e) }; }
  },

  setFaceSculpt: function(f, key, value){ return B._setSculpt(f, 'face', key, value); },
  setBodySculpt: function(f, key, value){ return B._setSculpt(f, 'body', key, value); },

  // Morph targets on the loaded model: [{ name, meshes:[...], source }].
  // Scans the meshes directly (robust across engine versions) and adds
  // provider 'face' entries (pulled-in face systems) on top.
  listMorphs: function(f){
    var out = [];
    var seen = {};
    try{
      if (f && f.model){
        f.model.traverse(function(o){
          if (!o.isMesh || !o.morphTargetDictionary) return;
          for (var nm in o.morphTargetDictionary){
            if (!seen[nm]){ seen[nm] = { name: nm, meshes: [], source: 'glb' }; out.push(seen[nm]); }
            if (seen[nm].meshes.indexOf(o.name) < 0) seen[nm].meshes.push(o.name);
          }
        });
      }
    }catch(e){}
    B._providerList('face', f).forEach(function(it){
      if (!seen[it.id]) out.push({ name: it.id, label: it.label, meshes: [], source: it.source });
    });
    out.sort(function(a, b){ return a.name < b.name ? -1 : 1; });
    return out;
  },

  // Drive one morph target directly (0..1), through the engine's
  // morphStore (the per-frame apply folds it into every mesh carrying
  // that target). Unknown names are rejected unless a 'face' provider
  // accepts them.
  setFaceMorph: function(f, morphName, value){
    try{
      if (!B.enabled) return { ok:false, reason:'disabled' };
      if (!f || !f.model || !morphName) return { ok:false, reason:'bad-args' };
      var v = Math.max(0, Math.min(1, +value));
      if (!isFinite(v)) return { ok:false, reason:'bad-value', value: value };
      // A morph the GLB itself carries goes to morphStore; a morph only
      // a provider lists belongs to that provider (a morphStore write
      // for it would be ignored by the per-frame apply — the GLB has no
      // such target). listMorphs dedupes GLB-first, so a name both carry
      // reads as source 'glb'.
      var entry = null;
      var morphs = B.listMorphs(f);
      for (var i = 0; i < morphs.length; i++){ if (morphs[i].name === morphName) entry = morphs[i]; }
      if (!entry || entry.source !== 'glb'){
        var pr = B._providerApply('face', f, morphName, v);
        if (pr) return { ok:true, name: morphName, value: v, via: 'provider' };
        if (entry) return { ok:false, reason:'provider-apply-failed', name: morphName };
        return { ok:false, reason:'no-such-morph', name: morphName };
      }
      var ud = f.model.userData || {};
      if (!ud.morphStore) ud.morphStore = {};
      ud.morphStore[morphName] = v;
      B._state(f).face.morphs[morphName] = v;
      return { ok:true, name: morphName, value: v };
    }catch(e){ return { ok:false, reason:'morph-failed', error: String(e && e.message || e) }; }
  },

  getFaceMorph: function(f, morphName){
    var ud = f && f.model && f.model.userData;
    if (ud && ud.morphStore && ud.morphStore[morphName] != null) return ud.morphStore[morphName];
    var st = f && f._customize;
    if (st && st.face && st.face.morphs[morphName] != null) return st.face.morphs[morphName];
    return null;
  },

  // Clear all face sculpt + morphs (shape keys deleted, morphStore
  // entries deleted, bridge re-run so the head returns to shipped).
  resetFace: function(f){
    try{
      if (!f) return { ok:false, reason:'bad-args' };
      var st = B._state(f);
      if (f.shape) B.listFaceKeys().forEach(function(k){ delete f.shape[k.key]; });
      if (st && st.face){
        var ud = (f.model && f.model.userData) || {};
        for (var m in st.face.morphs){ if (ud.morphStore) delete ud.morphStore[m]; }
        st.face = { sculpt: {}, morphs: {} };
      }
      try{ if (typeof window.applyShapeMorphs === 'function') window.applyShapeMorphs(f); }catch(e){}
      return { ok:true };
    }catch(e){ return { ok:false, reason:'face-reset-failed' }; }
  },

  // Clear all body sculpt + proportions + blend (blend returns to the
  // model's preset, or 0 when the model has no preset).
  resetBody: function(f){
    try{
      if (!f) return { ok:false, reason:'bad-args' };
      var st = B._state(f);
      if (f.shape) B.listBodyKeys().forEach(function(k){ delete f.shape[k.key]; });
      if (st && st.body && st.body.blend){
        var b = st.body.blend;
        var presetW = 0;
        try{
          var BM = window.BANNON_BODY_MORPHS;
          if (BM && BM.presetFor){
            var p = BM.presetFor(f.modelUrl || ((f.model && f.model.userData && f.model.userData.url) || ''));
            if (p && p.targets && p.targets[b.target] != null) presetW = p.targets[b.target];
          }
          if (BM && typeof BM.setBlend === 'function') BM.setBlend(f, b.target, presetW);
        }catch(e){}
        st.body.blend = null;
      }
      if (st) st.body.sculpt = {};
      try{ if (typeof window.applyShapeMorphs === 'function') window.applyShapeMorphs(f); }catch(e){}
      return { ok:true };
    }catch(e){ return { ok:false, reason:'body-reset-failed' }; }
  },

  // ================= BODY BLEND (PR #268 delegation) =================
  // The 12 2K26 Body_Morph regions. Delegates to BANNON_BODY_MORPHS
  // when loaded; the built-in copy carries the same region -> dnaKey
  // mapping (liveGeometry false until CASBodyAdjustments.jsfb is
  // decoded — the regions are drivable today through their dnaKey via
  // setBodySculpt).
  listBodyRegions: function(){
    var BM = window.BANNON_BODY_MORPHS;
    var regs = (BM && BM.regions) || {
      Arms: { dnaKey: 'arms', liveGeometry: false },
      Arms_Lower: { dnaKey: 'forearms', liveGeometry: false },
      Arms_Upper: { dnaKey: 'arms', liveGeometry: false },
      Back: { dnaKey: null, liveGeometry: false },
      Buttocks: { dnaKey: 'glutes', liveGeometry: false },
      Chest: { dnaKey: 'chest', liveGeometry: false },
      Legs: { dnaKey: 'thighs', liveGeometry: false },
      Legs_Lower: { dnaKey: 'calves', liveGeometry: false },
      Legs_Upper: { dnaKey: 'thighs', liveGeometry: false },
      Neck: { dnaKey: 'neck', liveGeometry: false },
      Shoulders: { dnaKey: 'shoulders', liveGeometry: false },
      Stomach: { dnaKey: 'waist', liveGeometry: false }
    };
    var out = [];
    for (var r in regs){
      out.push({ region: r, dnaKey: regs[r].dnaKey || null,
                 liveGeometry: !!regs[r].liveGeometry,
                 source: BM ? 'body-morphs' : 'builtin' });
    }
    out.sort(function(a, b){ return a.region < b.region ? -1 : 1; });
    return out;
  },

  // Blend targets available on this model: Body_* morph targets on the
  // GLB (donor-body morphs, e.g. Body_Chyna on the Melissa blend GLB)
  // plus any preset for this model URL. A blend only exists where the
  // GLB carries the target — blending needs a blend GLB, not just any
  // donor URL.
  listBodyBlends: function(f){
    var out = [];
    B.listMorphs(f).forEach(function(m){
      if (m.name.indexOf('Body_') === 0) out.push({ target: m.name, meshes: m.meshes, source: 'glb' });
    });
    try{
      var BM = window.BANNON_BODY_MORPHS;
      if (BM && BM.presetFor){
        var p = BM.presetFor(f.modelUrl || ((f.model && f.model.userData && f.model.userData.url) || ''));
        if (p && p.targets){
          for (var t in p.targets){
            var has = false;
            for (var i = 0; i < out.length; i++){ if (out[i].target === t) has = true; }
            if (!has) out.push({ target: t, meshes: [], source: 'preset', presetWeight: p.targets[t] });
          }
        }
      }
    }catch(e){}
    return out;
  },

  // Blend the body toward a donor body (0 = shipped body, 1 = full
  // donor). target is a morph-target name (see listBodyBlends), NOT a
  // donor URL — the blend GLB must already be the loaded model.
  // Delegates to PR #268's BANNON_BODY_MORPHS.setBlend; when that brick
  // is absent, a 'body' provider may handle it instead.
  setBodyBlend: function(f, target, weight){
    try{
      if (!B.enabled) return { ok:false, reason:'disabled' };
      if (!f || !target) return { ok:false, reason:'bad-args' };
      var w = Math.max(0, Math.min(1, +weight));
      if (!isFinite(w)) return { ok:false, reason:'bad-weight', weight: weight };
      var BM = window.BANNON_BODY_MORPHS;
      if (BM && typeof BM.setBlend === 'function'){
        if (!BM.setBlend(f, target, w)) return { ok:false, reason:'blend-failed', target: target };
        B._state(f).body.blend = { target: target, weight: w };
        return { ok:true, target: target, weight: w, via: 'body-morphs' };
      }
      var pr = B._providerApply('body', f, target, w);
      if (pr){
        B._state(f).body.blend = { target: target, weight: w };
        return { ok:true, target: target, weight: w, via: 'provider' };
      }
      return { ok:false, reason:'body-morphs-not-loaded', target: target };
    }catch(e){ return { ok:false, reason:'blend-failed', error: String(e && e.message || e) }; }
  },

  // ================= APPLY / RESET =================
  // Re-apply a saved state object onto a fighter (used by the EDIT screens
  // for load/import, and by the rebind hook). Part swaps reload their
  // donor GLBs; colors/logos/paint re-apply from the pristine textures.
  applyCustomization: function(f, state){
    if (!f || !state) return Promise.resolve({ ok:false, reason:'bad-args' });
    var st = B._state(f);
    // Merge the incoming state over the fighter's (logo/paint images are
    // re-loaded by URL below; _image/_rect are runtime-only). The
    // incoming state is authoritative: absent fields clear.
    st.parts = JSON.parse(JSON.stringify(state.parts || {}));
    st.colors = JSON.parse(JSON.stringify(state.colors || {}));
    st.logos = JSON.parse(JSON.stringify(state.logos || {}));
    st.facePaint = state.facePaint ? JSON.parse(JSON.stringify(state.facePaint)) : null;
    st.attire = state.attire || null;
    st.name = state.name || null;
    st.heightM = state.heightM || null;
    st.weightKg = state.weightKg || null;
    st.weightBaseKg = state.weightBaseKg || null;
    st.face = JSON.parse(JSON.stringify(state.face || { sculpt: {}, morphs: {} }));
    st.body = JSON.parse(JSON.stringify(state.body || { sculpt: {}, blend: null }));
    if (st.facePaint){ delete st.facePaint._image; delete st.facePaint._rect; }
    for (var slot in st.logos){
      st.logos[slot].forEach(function(L){ delete L._image; });
    }
    var jobs = [];
    // Identity first (name/height/weight), then sculpt, then the rest:
    // part fits measure the body, so size changes land before parts.
    if (st.name != null) B.setName(f, st.name);
    if (st.heightM != null) B.setHeight(f, st.heightM);
    if (st.weightKg != null) B.setWeight(f, st.weightKg, st.weightBaseKg);
    if (st.face){
      for (var fs in (st.face.sculpt || {})) B.setFaceSculpt(f, fs, st.face.sculpt[fs]);
      for (var fm in (st.face.morphs || {})) B.setFaceMorph(f, fm, st.face.morphs[fm]);
    }
    if (st.body){
      for (var bs in (st.body.sculpt || {})) B.setBodySculpt(f, bs, st.body.sculpt[bs]);
      if (st.body.blend) B.setBodyBlend(f, st.body.blend.target, st.body.blend.weight);
    }
    // Colors (sync).
    for (var cslot in st.colors){
      B.setColor(f, cslot, st.colors[cslot]);
    }
    // Logos (async image loads, then one composite per mesh).
    for (var lslot in st.logos){
      (function(meshName, layers){
        jobs.push(Promise.all(layers.map(function(L){
          return B._loadImage(L.url).then(function(img){ L._image = img; });
        })).then(function(){
          B._recompositeMesh(f, meshName);
        }));
      })(lslot, st.logos[lslot]);
    }
    // Face paint (async).
    if (st.facePaint && st.facePaint.paintId){
      var fp = st.facePaint;
      jobs.push(B.setFacePaint(f, fp.paintId, { opacity: fp.opacity }));
    }
    // Parts (async GLB loads). Provider parts re-apply through the
    // recorded provider kind + id (the provider must be registered by
    // the time the state is applied — providers register at load).
    for (var cat in st.parts){
      (function(c, rec){
        if (rec.provider && rec.kind && rec.id){
          // Idempotency, as setPart does internally: clear any
          // already-attached part for this slot first, or re-applies
          // stack provider meshes.
          B.removePart(f, c);
          var ci = rec.id.indexOf(':');
          var dg = ci >= 0 ? rec.id.slice(ci + 1) : rec.id;
          jobs.push(Promise.resolve(
            B._applyViaProvider(f, c, rec.kind, rec.id,
              { category: c, donorGlb: dg, meshName: null },
              B._findMeshes(f, [c])) || { ok:false }).catch(function(){ return { ok:false }; }));
        } else {
          jobs.push(B.setPart(f, c, rec.donorGlb).catch(function(){ return { ok:false }; }));
        }
      })(cat, st.parts[cat]);
    }
    return Promise.all(jobs).then(function(){ return { ok:true }; });
  },

  // Back to the model's shipped state: remove swapped parts, reset colors,
  // clear logos + paint, restore the shipped name/height/weight/face/body.
  // (The pristine textures are never modified, so re-compositing with
  // zero layers restores the original look exactly.)
  reset: function(f){
    try{
      var st = B._state(f);
      if (!st) return { ok:true };
      var cats = Object.keys(st.parts || {});
      cats.forEach(function(c){ B.removePart(f, c); });
      Object.keys(st.colors || {}).forEach(function(s){ B.resetColor(f, s); });
      st.logos = {};
      st.facePaint = null;
      st.attire = null;
      // Name: restore the pre-edit name (recorded on the first setName).
      if (B._origName.has(f)){ f.name = B._origName.get(f); B._origName.delete(f); }
      st.name = null;
      B.resetHeight(f);
      B.resetWeight(f);
      B.resetFace(f);
      B.resetBody(f);
      var meshes = B.meshesOn(f);
      meshes.forEach(function(m){ B._recompositeMesh(f, m); });
      return { ok:true };
    }catch(e){ return { ok:false, reason:'reset-failed' }; }
  },

  // Re-apply the fighter's stored state after a (re)bind. Called from the
  // applyShapeMorphs wrap. Fire-and-forget: failures are swallowed so a
  // customization problem can never break the fighter.
  _reapply: function(f){
    try{
      if (!B.enabled || !f || B._reapplying.has(f)) return;
      var st = f._customize;
      if (!st) return;
      // Nothing to re-apply?
      var hasWork = (st.facePaint || st.name || st.heightM || st.weightKg ||
                     Object.keys(st.parts || {}).length ||
                     Object.keys(st.colors || {}).length ||
                     Object.keys(st.logos || {}).length ||
                     Object.keys((st.face && st.face.sculpt) || {}).length ||
                     Object.keys((st.face && st.face.morphs) || {}).length ||
                     Object.keys((st.body && st.body.sculpt) || {}).length ||
                     (st.body && st.body.blend));
      if (!hasWork) return;
      B._reapplying.add(f);
      var snapshot = JSON.parse(JSON.stringify({
        parts: st.parts, colors: st.colors, logos: st.logos,
        facePaint: st.facePaint ? { paintId: st.facePaint.paintId, opacity: st.facePaint.opacity } : null,
        name: st.name, heightM: st.heightM, weightKg: st.weightKg, weightBaseKg: st.weightBaseKg,
        face: st.face, body: st.body
      }));
      // Rebuild image refs from URLs (the snapshot drops _image/_rect).
      if (snapshot.facePaint && st.facePaint) snapshot.facePaint.url = st.facePaint.url;
      for (var s in snapshot.logos){
        snapshot.logos[s].forEach(function(L, i){
          if (st.logos[s] && st.logos[s][i]) L.url = st.logos[s][i].url;
        });
      }
      B.applyCustomization(f, snapshot).then(function(){
        try{ B._reapplying.delete(f); }catch(e){}
      }).catch(function(){ try{ B._reapplying.delete(f); }catch(e){} });
      // MATCH_SETUP decals: the engine stores tattoo/shirt picks on the
      // match setup (BANNON_IMAGES.applyTattoo/applyShirt) — apply them
      // onto the GLB body now that the engine CAN (its own TODO).
      try{
        if (typeof fighterFor === 'function' && window.MATCH_SETUP){
          var side = null;
          if (fighterFor('p1') === f) side = 'p1';
          else if (fighterFor('p2') === f) side = 'p2';
          if (side){
            var tat = window.MATCH_SETUP.tattooDecal && window.MATCH_SETUP.tattooDecal[side];
            var shirt = window.MATCH_SETUP.shirtDecal && window.MATCH_SETUP.shirtDecal[side];
            // Guarded: _reapply runs on every applyShapeMorphs call, so
            // never add a decal layer that is already on the mesh.
            function hasDecal(meshName, imageSlot){
              var layers = B.listLogos(f, meshName);
              for (var li = 0; li < layers.length; li++){
                if (layers[li].imageSlot === imageSlot) return true;
              }
              return false;
            }
            if (tat && !hasDecal('M_Body', tat)) B.addLogo(f, 'M_Body', tat, { u: 0.5, v: 0.6, w: 0.3, h: 0.3 });
            if (shirt && !hasDecal('M_Tops', shirt)) B.addLogo(f, 'M_Tops', shirt, { u: 0.5, v: 0.5, w: 0.4, h: 0.4 });
          }
        }
      }catch(e){}
    }catch(e){}
  },

  // ================= STATUS =================
  status: function(){
    return {
      enabled: B.enabled, version: B.version,
      dataAttempted: B._dataAttempted,
      catalog: B.catalogSource,
      catalogParts: (B.catalog && B.catalog.parts) ? B.catalog.parts.length : 0,
      slots: !!(B.slots && B.slots.slots),
      slotCategories: (B.slots && B.slots.slots) ? Object.keys(B.slots.slots).length : 0,
      donors: !!(B.donors && B.donors.donors),
      donorMeshes: (B.donors && B.donors.donors) ? Object.keys(B.donors.donors).length : 0,
      paintDesigns: (B.paintDesigns && B.paintDesigns.designs) ? B.paintDesigns.designs.length : 0,
      hooks: {
        three: typeof THREE !== 'undefined',
        gltfLoader: typeof THREE !== 'undefined' && !!THREE.GLTFLoader,
        bodyMorphs: !!window.BANNON_BODY_MORPHS,
        creation210: !!window.BANNON_2K26_CREATION,
        images: !!window.BANNON_IMAGES,
        applyShapeMorphs: typeof window.applyShapeMorphs === 'function',
        targetHeight: typeof window.__targetHeightFor === 'function',
        heightHookInstalled: !!(typeof window.__targetHeightFor === 'function' &&
                               window.__targetHeightFor.__customize),
        dnaMap: typeof window.DNA_TO_MORPH === 'object' && !!window.DNA_TO_MORPH,
        loadFighterModel: typeof window.loadFighterModel === 'function',
        modelSources: !!(window.BANNON_MODEL_SOURCES && window.BANNON_MODEL_SOURCES.characters)
      },
      providers: (function(){
        var p = {};
        for (var k in B._providers) p[k] = B._providers[k].length;
        return p;
      })()
    };
  }
};

// Hook the re-apply pass onto the engine's shape path: applyShapeMorphs
// runs at model load and on every slider/restyle, so wrapping it keeps the
// customization live across rebinds without touching the per-frame apply.
// The sculpt module and the body-morphs brick already wrap it the same
// way — this wrap goes on last and preserves their markers.
try{
  if (typeof window.applyShapeMorphs === 'function' && !window.applyShapeMorphs.__customize){
    var _origApplyShapeMorphs = window.applyShapeMorphs;
    var _wrapped = function(f){ _origApplyShapeMorphs(f); B._reapply(f); };
    _wrapped.__customize = true;
    _wrapped.__sculpt = _origApplyShapeMorphs.__sculpt;
    _wrapped.__bodyMorphs = _origApplyShapeMorphs.__bodyMorphs;
    window.applyShapeMorphs = _wrapped;
  }
}catch(e){}
// Height hook: rebinds scale to the edited height (installed lazily too,
// from setHeight, in case the engine function lands after this brick).
try{ B._installHeightHook(); }catch(e){}
try{ console.log('[BANNON_CUSTOMIZE] engine loaded v' + B.version + ' (kill switch: BANNON_CUSTOMIZE.enabled)'); }catch(e){}
})();
