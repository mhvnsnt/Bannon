
(function(){
'use strict';
if (window.BANNON_CUSTOMIZE) return; // idempotent — never double-install
var B = window.BANNON_CUSTOMIZE = {
  enabled: true, // KILL SWITCH
  version: '1.5.0',

  // ---- loaded data (see loadData) ----
  catalog: null,        // { parts:[...], _meta:{...} } or null
  catalogSource: null,  // 'named' | 'runtime' | 'categories' | null
  slots: null,          // slot map JSON
  donors: null,         // donor index JSON
  paintDesigns: null,   // face-paint registry JSON
  // Beard styles (PS-7): texture layers cut from CM Punk's real 2K26
  // face texture (tools/customize/extract_beard.py). Beards are NOT
  // parts — 2K26 has no beard mesh (0 beard meshes anywhere; the 122
  // facial-hair jtable entries are texture-mechanism) — so the beard is
  // a composite layer on M_Head, the 2K26 way. The UV rect is fixed per
  // style: all 2K26 M_Head meshes share one UV template (chin tip
  // (0.5,0.997), nose tip (0.5,0.456) identical on Punk/Goldust/Nash/
  // Albert), so the same rect lands on the same anatomy on every head.
  // The PNGs are grayscale strand patterns; color is a runtime tint
  // (default: Punk's natural brown, measured from the dense-beard
  // pixels — see extract_beard.py).
  beardStyles: {
    full:      { file: 'assets/creation/beards/beard_full_punk.png',
                 rect: { u0: 0.227, v0: 0.427, u1: 0.773, v1: 0.753 },
                 label: 'Full beard' },
    goatee:    { file: 'assets/creation/beards/beard_goatee_punk.png',
                 rect: { u0: 0.347, v0: 0.492, u1: 0.653, v1: 0.753 },
                 label: 'Goatee' },
    mustache:  { file: 'assets/creation/beards/beard_mustache_punk.png',
                 rect: { u0: 0.372, v0: 0.492, u1: 0.628, v1: 0.581 },
                 label: 'Mustache' },
    sideburns: { file: 'assets/creation/beards/beard_sideburns_punk.png',
                 rect: { u0: 0.222, v0: 0.422, u1: 0.778, v1: 0.643 },
                 label: 'Sideburns' },
  },
  beardNaturalTint: '#ad715f', // Punk's brown (dense-beard median)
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

  // Reverse slot lookup: mesh name -> slot key (PS-3, for the limb
  // garment profile). Built lazily from the loaded slot map, mesh-kind
  // slots only — M_Tights is also listed under the texture slot
  // UNDERWEAR_DESIGN, and among mesh slots the names are unique.
  // Cached; rebuilt if the slot map object changes. Null when the
  // slot map isn't loaded or the mesh belongs to no mesh slot.
  _meshSlotCache: null,
  _meshSlotCacheSrc: null,
  _meshSlotFor: function(meshName){
    if (!B.slots || !B.slots.slots) return null;
    if (!B._meshSlotCache || B._meshSlotCacheSrc !== B.slots){
      var m = {};
      Object.keys(B.slots.slots).forEach(function(k){
        var spec = B.slots.slots[k];
        if (!spec || spec.kind !== 'mesh') return;
        (spec.meshes || []).forEach(function(mn){ m[B._norm(mn)] = k; });
      });
      B._meshSlotCache = m; B._meshSlotCacheSrc = B.slots;
    }
    return B._meshSlotCache[B._norm(meshName)] || null;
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
    if (!f._customize) f._customize = { parts: {}, colors: {}, logos: {}, facePaint: null, beard: null, attire: null,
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
        // Head vs body vs limb comes from the SLOT MAP's fit field
        // (fit:'head' for hair, eyes, lashes, teeth, makeup, glasses,
        // mask, cap, pierce; fit:'limb' for elbow/knee pads — PS-3;
        // fit:'body' for everything else). The category-name regex
        // alone mis-fits MASK / MAKE_UP / CAP_HATS / PIERCE as body
        // parts — and _fitTo recentres on the reference mesh, so a mask
        // fitted to the body lands on the torso. Mesh-name calls (no
        // slot spec) keep the regex, extended to the head-part names
        // (PS-2, 2026-11-23) and to elbow/knee pad names (PS-3).
        var fitKind = (spec && spec.fit) ? spec.fit
          : (/elbowpad|kneepad/i.test(String(category)) ? 'limb'
            : (/hair|head|face|eye|teeth|glass|mask|cap|make|shadow|pierce|lash/i.test(String(category)) ? 'head' : 'body'));
        var headPart = fitKind === 'head';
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
            // Limb fits (PS-3) profile the DRESSED limb: the station
            // profiles must clear the target's skin-tight UNDER
            // garments — Sting's tights sit ~24mm outside the body at
            // the knee, and a pad pushed out only to the body surface
            // renders as fragments inside them. Only under-layer
            // slots count (tights, bottoms, underwear, tops, outfits,
            // socks, shoes): an outer garment like a jacket sleeve
            // hugs the arm just as tightly (<=2.5cm at the elbow) but
            // the pad belongs UNDER it — profiling it would pop the
            // pad out over the sleeve. Loose garments are filtered
            // again inside _pushOutOfLimb by the 3.5cm skin-tight
            // test. The fighter's own slot meshes are excluded (being
            // replaced); previously-swapped parts count (they are
            // part of the dressed surface now).
            var profileMeshes = null;
            if (fitKind === 'limb'){
              profileMeshes = [];
              var UNDER = { TIGHTS: 1, BOTTOMS: 1, UNDERWEAR: 1, TOPS: 1,
                            OUTFITS: 1, SOCKS: 1, SHOES: 1 };
              target.traverse(function(o){
                if (!o.isMesh || o.visible === false) return;
                if (!o.geometry || !o.geometry.attributes ||
                    !o.geometry.attributes.position) return;
                if (o === targetBody) return;
                if (ownMeshes && ownMeshes.indexOf(o) >= 0) return;
                if (!UNDER[B._meshSlotFor(o.name)]) return;
                profileMeshes.push(o);
              });
            }
            var attached = [];
            var attachedMeshes = [];
            // PS-6: chain-copy results, accumulated across donor meshes.
            var chainCopied = [];
            var chainFallback = null;
            var chainFrame = null;
            donorMeshes.forEach(function(donorMesh){
              if (!donorMesh.isSkinnedMesh) return;
              // Fit: head parts fit to the head, body parts to the body
              // (uniform scale from the two bounds heights, centred).
              // Limb parts (PS-3) fit to the body refs too, with the
              // joint-anchored z handled inside _fitTo (fitKind).
              if (headPart) B._fitTo(donorMesh, targetHead, donorHead, true);
              else B._fitTo(donorMesh, targetBody, donorBody, false, fitKind, profileMeshes);
              // PS-6: a hair mesh with a simulation chain gets the
              // donor's chain copied into the target skeleton BEFORE
              // the remap, so the remap binds the hair to the copied
              // chain instead of falling back to J_Head. Chain-less
              // hair (bob, buzz) keeps the J_Head fallback.
              if (/hair/i.test(donorMesh.name || '')){
                var chainInfo = B._copyHairChain(f, donorMesh, targetSkeleton, targetBoneByNorm);
                if (chainInfo.copied.length){
                  chainCopied = chainCopied.concat(chainInfo.copied);
                  chainFrame = chainInfo.frame;
                }
                else if (!chainFallback && chainInfo.fallback) chainFallback = chainInfo.fallback;
              }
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
            resolve({ ok:true, meshes: attached, hidden: hidden,
              chainCopied: chainCopied, chainFallback: chainFallback,
              chainFrame: chainFrame });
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
  // shoulders/neck are not). fitKind 'limb' (PS-3) anchors the part's
  // y/z centre onto the joint it hangs from and skips the push-out (see
  // _anchorLimb). When the target reference carries active morph
  // targets, the fit is against the MORPHED surface (PS-3, see
  // _refBox): the GPU morphs move the rendered body but leave the
  // positions attribute unchanged, so an unmorphed fit sinks the part
  // under the morphed body.
  _fitTo: function(donorMesh, targetRef, donorRef, isHead, fitKind, profileMeshes){
    try{
      if (!donorRef || !targetRef || typeof THREE === 'undefined') return;
      var dRef = this._refBox(donorRef, false);
      var tRef = this._refBox(targetRef, true);
      if (!dRef || !tRef) return;
      var morphed = tRef.morphed;
      var ds = dRef.size, ts = tRef.size;
      if (!(ds.x > 0) || !(ds.y > 0) || !(ds.z > 0)) return;
      if (!(ts.x > 0) || !(ts.y > 0) || !(ts.z > 0)) return;
      var sx = ts.x / ds.x, sy = ts.y / ds.y, sz = ts.z / ds.z;
      var dc = dRef.centre, tc = tRef.centre;
      var pos = donorMesh.geometry.attributes.position;
      for (var i = 0; i < pos.count; i++){
        pos.setXYZ(i,
          (pos.getX(i) - dc.x) * sx + tc.x,
          (pos.getY(i) - dc.y) * sy + tc.y,
          (pos.getZ(i) - dc.z) * sz + tc.z);
      }
      pos.needsUpdate = true;
      donorMesh.geometry.computeBoundingSphere();
      // Limb fit (PS-3): anchor y/z onto the joint, push the pad out
      // of the limb's volume station by station, then return — the
      // band push-out cannot describe limbs (two-column bands are
      // skipped anyway, and a torso ellipse would shove the pad off
      // the limb). x stays body-fit: PS-2 proved it right, and the
      // elbow pad's centre sits ~3 cm outboard of J_Elbow (it wraps
      // the outer elbow), so a full joint anchor would bury it
      // inboard. y/z anchor because the pad's centre sits ON the
      // joint in those axes (Albert's own pads: box-centre offset
      // ≤3mm) while the body fit misplaces it by proportion
      // differences (smoke: elbow pad 11mm too high, ~20mm too far
      // back). The station push-out is needed because the limb
      // slopes, tapers, and sits offset from the pad's centreline by
      // up to 14mm at the inboard end — a uniform scale + single
      // anchor cannot follow it (smoke: the arm's top broke through
      // the pad's inboard edge by 23mm even with the anchor right).
      if (fitKind === 'limb'){
        // Chains dangle from the pad — they are not pads. Keep the
        // body fit for them (PS-2: the chain rendered correctly
        // there); the joint anchor would lift the chain onto the
        // joint and the station push-out would shred it.
        if (/chain/i.test(donorMesh.name || '')){ return; }
        var jp = B._anchorLimb(donorMesh, targetRef);
        if (jp) B._pushOutOfLimb(donorMesh, targetRef, jp, morphed, profileMeshes);
        return;
      }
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
      if (!skipPush) B._pushOutOfBody(donorMesh, targetRef, isHead, morphed);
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
  // morphedPos (PS-3): when the target reference carries active morph
  // targets, the band profile is built from the CPU-evaluated morphed
  // positions (see _morphedPositions) instead of the unmorphed base —
  // otherwise the push-out clears the part past the WRONG surface.
  _pushOutOfBody: function(donorMesh, targetRef, isHead, morphedPos){
    try{
      if (!donorMesh || !donorMesh.geometry || !targetRef || !targetRef.geometry) return;
      var tpos = morphedPos || targetRef.geometry.attributes.position;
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

  // PS-3: CPU-evaluate a mesh's morph-target deformation at its live
  // influences (base + sum(influence x delta)). Returns a
  // {count, getX, getY, getZ} view, or null when the mesh has no active
  // morphs. The engine's morph targets are GPU-only — shapeMorphs and
  // Body_* blends are folded into morphTargetInfluences per frame and
  // the positions attribute NEVER changes — so the fit must evaluate
  // them itself to fit against the MORPHED surface. (Bone-scale morphs
  // need no work: the part re-skins onto the same skeleton and follows.
  // SCULPT needs no work either: it edits positions on the CPU, so the
  // fit already reads sculpted bounds, and SCULPT re-prepares on every
  // apply so newly attached donor meshes sculpt along.)
  _morphedPositions: function(mesh){
    try{
      var geo = mesh && mesh.geometry;
      if (!geo || !geo.morphAttributes || !geo.morphAttributes.position) return null;
      var infl = mesh.morphTargetInfluences;
      if (!infl || !infl.length) return null;
      var base = geo.attributes && geo.attributes.position;
      if (!base) return null;
      var active = false;
      for (var t = 0; t < infl.length; t++){
        if (Math.abs(infl[t]) > 0.001 && geo.morphAttributes.position[t]){ active = true; break; }
      }
      if (!active) return null;
      var n = base.count;
      var out = new Float32Array(n * 3);
      for (var i = 0; i < n; i++){
        out[i * 3] = base.getX(i); out[i * 3 + 1] = base.getY(i); out[i * 3 + 2] = base.getZ(i);
      }
      for (var t2 = 0; t2 < infl.length; t2++){
        var w = infl[t2];
        var delta = geo.morphAttributes.position[t2];
        if (Math.abs(w) <= 0.001 || !delta) continue;
        for (var j = 0; j < n; j++){
          out[j * 3] += w * delta.getX(j);
          out[j * 3 + 1] += w * delta.getY(j);
          out[j * 3 + 2] += w * delta.getZ(j);
        }
      }
      return {
        count: n,
        getX: function(k){ return out[k * 3]; },
        getY: function(k){ return out[k * 3 + 1]; },
        getZ: function(k){ return out[k * 3 + 2]; },
      };
    }catch(e){ return null; }
  },

  // PS-3: reference-mesh bounds for _fitTo, as { size, centre, morphed }.
  // Box3.setFromObject is WRONG on meshes with morph targets: three's
  // computeBoundingBox expands the box by the morph extremes at FULL
  // weight regardless of the live influence (Tensai M_Body: Box3 x
  // +/-0.929, y -0.055..1.755 vs the true base +/-0.86, 0.009..1.691 —
  // the full +/-0.069 / +/-0.064 delta on every side; the Box3 result
  // is identical at influence 0.5 and 1.0). So meshes WITH morph
  // targets get manual bounds from the CURRENT positions: the
  // CPU-evaluated morphed positions when morphs are active (target
  // only — the donor is fitted from its base positions, the space the
  // part's own verts live in), else the base positions. Meshes WITHOUT
  // morph targets keep Box3 (identical result, cheaper). `morphed` is
  // the morphed position view (or null) for the push-out band profile.
  _refBox: function(ref, useMorphs){
    try{
      if (!ref || typeof THREE === 'undefined') return null;
      var geo = ref.geometry;
      var hasMorphs = !!(geo && geo.morphAttributes && geo.morphAttributes.position);
      if (!hasMorphs){
        var b = new THREE.Box3().setFromObject(ref);
        return { size: b.getSize(new THREE.Vector3()),
                 centre: b.getCenter(new THREE.Vector3()), morphed: null };
      }
      var morphed = useMorphs ? this._morphedPositions(ref) : null;
      var pos = morphed || (geo.attributes && geo.attributes.position);
      if (!pos || !pos.count) return null;
      var mnx = Infinity, mny = Infinity, mnz = Infinity;
      var mxx = -Infinity, mxy = -Infinity, mxz = -Infinity;
      for (var i = 0; i < pos.count; i++){
        var x = pos.getX(i), y = pos.getY(i), z = pos.getZ(i);
        if (x < mnx) mnx = x; if (x > mxx) mxx = x;
        if (y < mny) mny = y; if (y > mxy) mxy = y;
        if (z < mnz) mnz = z; if (z > mxz) mxz = z;
      }
      return { size: new THREE.Vector3(mxx - mnx, mxy - mny, mxz - mnz),
               centre: new THREE.Vector3((mnx + mxx) / 2, (mny + mxy) / 2, (mnz + mxz) / 2),
               morphed: morphed };
    }catch(e){ return null; }
  },

  // PS-3: bind-space position of target skeleton bone `ti` — from the
  // inverse bind matrix (pose-independent), falling back to the bone's
  // world matrix (correct at bind). Returns [x, y, z] or null.
  _jointBindPos: function(skel, ti){
    try{
      var inv = skel.boneInverses && skel.boneInverses[ti];
      var T = (typeof THREE !== 'undefined') ? THREE : null;
      if (inv && T && T.Matrix4){
        var m = new T.Matrix4().copy(inv);
        if (typeof m.invert === 'function') m.invert();
        else if (typeof m.getInverse === 'function') m.getInverse(inv);
        else return null;
        var e = m.elements;
        return [e[12], e[13], e[14]];
      }
      var bone = skel.bones && skel.bones[ti];
      if (bone && bone.matrixWorld && bone.matrixWorld.elements){
        var ew = bone.matrixWorld.elements;
        return [ew[12], ew[13], ew[14]];
      }
      return null;
    }catch(err){ return null; }
  },

  // PS-6: strict bind position from a skeleton's inverse bind matrices
  // ONLY (no matrixWorld fallback — _jointBindPos's fallback reads
  // identity matrices as [0,0,0] on an unrendered donor scene, which
  // would pass a canonical check vacuously). Returns [x,y,z] or null.
  _bindPosFromInverse: function(skel, ti){
    try{
      var inv = skel && skel.boneInverses && skel.boneInverses[ti];
      var T = (typeof THREE !== 'undefined') ? THREE : null;
      if (!inv || !T || !T.Matrix4) return null;
      var m = new T.Matrix4().copy(inv);
      if (typeof m.invert === 'function') m.invert();
      else if (typeof m.getInverse === 'function') m.getInverse(inv);
      else return null;
      var e = m.elements;
      return [e[12], e[13], e[14]];
    }catch(err){ return null; }
  },

  // PS-6: copy the donor hair mesh's simulation chain into the target
  // skeleton, so long hair bends instead of riding the head rigidly.
  // The chain (J_Hair / J_Hair_b / Hair_b* — the per-attire extras the
  // universal rig appends after the 175-joint core, PLAN.md §1.1) is
  // appended after the target's core bones, the hair mesh's weights
  // rebind to it via the remap that runs right after this call, and
  // the copy is tracked on f.model.userData._psHairChain for removal.
  // Bind-pose correctness: the donor's local transforms transfer
  // verbatim (the frame map cancels in parent^-1 x child), and each
  // copied bone's inverse bind matrix is RECOMPUTED from its actual
  // world bind in the target skeleton (step 6) — so IBM x worldBind
  // is the identity at bind by construction, even for a partial copy
  // where a copied bone hangs off a target-owned chain bone whose
  // bind differs from the donor's. (An earlier revision conjugated
  // the donor IBM by the flip instead; that assumed the whole
  // ancestor chain was the donor's, and displaced the deep-segment
  // locks by metres on Astrid.) The frame check (step 4) still runs:
  // it guards the PIVOT placement — a donor in neither frame would
  // put the chain bones in the wrong place on the head. Only one
  // hair chain is active at a time; a re-swap removes the old one
  // first.
  // Returns { copied: [names], fallback: reason|null, frame:
  // 'canonical'|'flipped' } — copied is empty on every fallback, and
  // the remap then falls back to J_Head exactly as before PS-6.
  // Fallback reasons: no-donor-skeleton, no-skin-index, no-chain
  // (chain-less donor: bob, buzz), unanchored-chain (a chain root
  // hangs from an unmapped non-hair bone), no-head-bone,
  // no-bind-data, non-canonical-donor (the donor fits neither the
  // canonical frame nor the flipped frame), chain-copy-failed.
  _copyHairChain: function(f, donorMesh, targetSkeleton, targetBoneByNorm){
    try{
      var donorSkel = donorMesh.skeleton;
      var donorBones = (donorSkel && donorSkel.bones) || [];
      if (!donorBones.length) return { copied: [], fallback: 'no-donor-skeleton' };
      var skinIndex = donorMesh.geometry.attributes.skinIndex;
      var skinWeight = donorMesh.geometry.attributes.skinWeight;
      if (!skinIndex) return { copied: [], fallback: 'no-skin-index' };
      // 1. Donor bones the hair actually weights (> 0). Without a
      // skinWeight attribute every referenced index counts (real GLBs
      // always carry WEIGHTS_0; the harness stubs don't).
      var arr = skinIndex.array;
      var warr = skinWeight ? skinWeight.array : null;
      var referenced = {};
      for (var vi = 0; vi < skinIndex.count; vi++){
        for (var k = 0; k < 4; k++){
          if (warr && !(warr[vi * 4 + k] > 0)) continue;
          var di = arr[vi * 4 + k];
          if (di >= 0 && di < donorBones.length) referenced[di] = true;
        }
      }
      // 2. Chain bones = referenced + NOT in the target + hair-named.
      // Hair-named = /hair/ on the normalized name: catches J_Hair,
      // J_Hair_b, Hair_b00..Hair_b24 and their _00 segments.
      var chain = {};
      for (var ri in referenced){
        var db = donorBones[ri];
        if (!db) continue;
        var dn = B._norm(db.name);
        if (/hair/.test(dn) && !(dn in targetBoneByNorm)) chain[ri] = true;
      }
      // 3. Walk up through unmapped hair-named ancestors: J_Hair and
      // J_Hair_b carry ~zero direct weight but anchor the chain roots.
      // The walk stops at the first mapped ancestor (normally J_Head).
      // An unmapped NON-hair ancestor means the chain has no anchor:
      // fall back rather than grafting onto thin air.
      var chainIdx = Object.keys(chain).map(Number);
      for (var ci = 0; ci < chainIdx.length; ci++){
        var cur = donorBones[chainIdx[ci]];
        var guard = 0;
        while (cur && cur.parent && guard++ < 64){
          var p = cur.parent;
          if (!p || !p.name) break;
          var pn = B._norm(p.name);
          if (pn in targetBoneByNorm) break;
          if (!/hair/.test(pn)) return { copied: [], fallback: 'unanchored-chain' };
          var pi = donorBones.indexOf(p);
          if (pi < 0) return { copied: [], fallback: 'unanchored-chain' };
          if (!chain[pi]){ chain[pi] = true; chainIdx.push(pi); }
          cur = p;
        }
      }
      chainIdx = Object.keys(chain).map(Number);
      if (!chainIdx.length) return { copied: [], fallback: 'no-chain' };
      // 4. Frame check (pose-independent): the donor's chain lives in
      // the donor skeleton's frame, and the copied bones must land in
      // the target's frame. Two frames occur in the 2K26 files:
      // CANONICAL (J_Head bind y~1.78 — Albert, Astrid, Tensai) and
      // FLIPPED (J_Head bind y~0.40 — Melissa, Bret, Animal: the raw
      // converter's skeleton is the canonical one rotated 180 deg
      // about Z through the hips, y -> C-y with C~2.174). The chain's
      // LOCAL transforms transfer verbatim in either frame (the frame
      // map cancels in parent^-1 x child), and the inverse bind
      // matrices are recomputed from the actual world binds (step 6)
      // — so this check guards the PIVOT placement: a donor in
      // neither frame would put the chain bones in the wrong place
      // on the head. Flipped: F is derived from the J_Head pair (C =
      // donor_y + target_y — the chain hangs from the head, so the
      // flip is anchored at the head, absorbing body-height
      // differences there) and VERIFIED against J_Neck (a donor in
      // neither frame fails it and falls back). Verified numerically
      // 2026-11-23: F maps Melissa/Bret/Animal J_Head+J_Neck+J_Hips
      // binds onto Albert's within 0.1mm / 0.00 deg (Animal's head
      // sits 34mm high — a real body difference — inside the 50mm
      // tolerance).
      var findBone = function(bones, exact, re){
        for (var fi = 0; fi < bones.length; fi++){
          if (B._norm(bones[fi].name) === exact) return fi;
        }
        for (var fj = 0; fj < bones.length; fj++){
          if (re.test(B._norm(bones[fj].name))) return fj;
        }
        return -1;
      };
      var headDonor = findBone(donorBones, 'jhead', /head/);
      var headTarget = findBone(targetSkeleton.bones, 'jhead', /head/);
      if (headDonor < 0 || headTarget < 0) return { copied: [], fallback: 'no-head-bone' };
      var dp = B._bindPosFromInverse(donorSkel, headDonor);
      var tp = B._bindPosFromInverse(targetSkeleton, headTarget);
      if (!dp || !tp) return { copied: [], fallback: 'no-bind-data' };
      var dx = dp[0] - tp[0], dy = dp[1] - tp[1], dz = dp[2] - tp[2];
      var headDist = Math.sqrt(dx * dx + dy * dy + dz * dz);
      var flipC = null; // null = canonical (F = identity); number = flip constant C
      var frame = 'canonical';
      if (headDist > 0.05){
        var neckDonor = findBone(donorBones, 'jneck', /neck/);
        var neckTarget = findBone(targetSkeleton.bones, 'jneck', /neck/);
        if (neckDonor < 0 || neckTarget < 0) return { copied: [], fallback: 'non-canonical-donor' };
        var ndp = B._bindPosFromInverse(donorSkel, neckDonor);
        var ntp = B._bindPosFromInverse(targetSkeleton, neckTarget);
        if (!ndp || !ntp) return { copied: [], fallback: 'no-bind-data' };
        var C = dp[1] + tp[1];
        // F(x,y,z) = (-x, C-y, z). Verify on the neck (all 3 components).
        var ex = (-ndp[0]) - ntp[0], ey = (C - ndp[1]) - ntp[1], ez = ndp[2] - ntp[2];
        if (Math.sqrt(ex * ex + ey * ey + ez * ez) > 0.05)
          return { copied: [], fallback: 'non-canonical-donor' };
        flipC = C;
        frame = 'flipped';
      }
      // 5. Copy in hierarchy order (parents first): sort by chain
      // depth, so every copied parent exists before its child is
      // parented to it.
      var depth = {};
      chainIdx.forEach(function(i){
        var d = 0, c = donorBones[i], g = 0;
        while (c && c.parent && g++ < 64){
          var pp = donorBones.indexOf(c.parent);
          if (pp < 0 || !chain[pp]) break;
          d++; c = c.parent;
        }
        depth[i] = d;
      });
      chainIdx.sort(function(a, b){ return depth[a] - depth[b]; });
      // 6. A chain from a previous hair swap comes out first (a
      // re-swap through setPart already removed it via removePart, but
      // a direct _copyHairChain call must not stack chains).
      B._removeHairChain(f);
      var baseCount = targetSkeleton.bones.length;
      var copied = [];
      var copiedByDonorIdx = {};
      chainIdx.forEach(function(i){
        var src = donorBones[i];
        var nb = new THREE.Bone();
        nb.name = src.name;
        if (src.position) nb.position.copy(src.position);
        if (src.quaternion) nb.quaternion.copy(src.quaternion);
        if (src.scale) nb.scale.copy(src.scale);
        // Parent: copied parent, else the resolved target bone.
        var parentBone = null;
        if (src.parent){
          var ppi = donorBones.indexOf(src.parent);
          if (ppi >= 0 && copiedByDonorIdx[ppi]) parentBone = copiedByDonorIdx[ppi];
          else {
            var pn2 = B._norm(src.parent.name);
            if (pn2 in targetBoneByNorm) parentBone = targetSkeleton.bones[targetBoneByNorm[pn2]];
          }
        }
        if (!parentBone){
          // No anchor (the walk in step 3 proved one exists, so this
          // should not happen). Attach to the target head bone as a
          // last resort rather than leaving the bone unparented.
          parentBone = targetSkeleton.bones[headTarget];
        }
        parentBone.add(nb);
        targetSkeleton.bones.push(nb);
        // Inverse bind matrix: NOT copied from the donor — a
        // placeholder here; the real IBM is recomputed in step 6 from
        // the copied bone's actual world bind in the target skeleton.
        // (Copying/conjugating the donor IBM assumed the whole
        // ancestor chain was the donor's — wrong for a partial copy,
        // where a copied bone hangs off a target-owned chain bone.)
        if (targetSkeleton.boneInverses && typeof THREE !== 'undefined' && THREE.Matrix4)
          targetSkeleton.boneInverses.push(new THREE.Matrix4());
        targetBoneByNorm[B._norm(nb.name)] = targetSkeleton.bones.length - 1;
        copiedByDonorIdx[i] = nb;
        copied.push({ donorIdx: i, bone: nb, name: nb.name });
      });
      // 6. Recompute the copied bones' inverse bind matrices from
      // their ACTUAL world binds in the target skeleton, so IBM x
      // worldBind is the identity at bind by construction — exact
      // for a full copy AND for a partial copy (where a copied bone
      // hangs off a target-owned chain bone). updateMatrixWorld
      // first so every parent world matrix is current; the copied
      // bones are the skeleton tail [baseCount, ...), in order.
      if (targetSkeleton.boneInverses && typeof THREE !== 'undefined' && THREE.Matrix4){
        if (f.model && typeof f.model.updateMatrixWorld === 'function')
          f.model.updateMatrixWorld(true, true);
        var invTmp = new THREE.Matrix4();
        for (var ri = 0; ri < copied.length; ri++){
          invTmp.copy(copied[ri].bone.matrixWorld);
          if (typeof invTmp.invert === 'function') invTmp.invert();
          else if (typeof invTmp.getInverse === 'function')
            invTmp.getInverse(copied[ri].bone.matrixWorld);
          targetSkeleton.boneInverses[baseCount + ri].copy(invTmp);
        }
      }
      // 7. The bone texture is sized at first render from the bone
      // count — dispose it so the renderer rebuilds it at the new
      // size, and re-init the skeleton's boneMatrices array.
      if (targetSkeleton.boneTexture){
        if (typeof targetSkeleton.boneTexture.dispose === 'function')
          targetSkeleton.boneTexture.dispose();
        targetSkeleton.boneTexture = null;
      }
      if (typeof targetSkeleton.init === 'function') targetSkeleton.init();
      // 8. Track for removal: the copied bones are exactly the
      // skeleton tail [baseCount, ...).
      if (f.model) f.model.userData._psHairChain = {
        meshName: donorMesh.name, bones: copied.map(function(c){ return c.bone; }),
        baseCount: baseCount, skeleton: targetSkeleton,
      };
      return { copied: copied.map(function(c){ return c.name; }), fallback: null, frame: frame };
    }catch(e){
      return { copied: [], fallback: 'chain-copy-failed', error: String(e && e.message || e) };
    }
  },

  // PS-6: remove a previously copied hair chain (on hair re-swap or
  // removePart). Only truncates when the tracked bones are exactly the
  // skeleton tail — if anything else appended bones after the chain,
  // leave it in place (orphaned bones are harmless; truncating would
  // corrupt live skin indices). The record is kept on a tail mismatch,
  // so a later removal can still succeed.
  _removeHairChain: function(f){
    try{
      var ud = f && f.model && f.model.userData;
      var rec = ud && ud._psHairChain;
      if (!rec) return false;
      var skel = rec.skeleton;
      if (!skel || !skel.bones){ delete ud._psHairChain; return false; }
      var bones = rec.bones || [];
      var tailOk = skel.bones.length === rec.baseCount + bones.length;
      for (var i = 0; tailOk && i < bones.length; i++){
        if (skel.bones[rec.baseCount + i] !== bones[i]) tailOk = false;
      }
      if (!tailOk) return false;
      delete ud._psHairChain;
      bones.forEach(function(bn){
        if (bn.parent && typeof bn.parent.remove === 'function') bn.parent.remove(bn);
      });
      skel.bones.length = rec.baseCount;
      if (skel.boneInverses) skel.boneInverses.length = rec.baseCount;
      if (skel.boneTexture){
        if (typeof skel.boneTexture.dispose === 'function') skel.boneTexture.dispose();
        skel.boneTexture = null;
      }
      if (typeof skel.init === 'function') skel.init();
      return true;
    }catch(e){ return false; }
  },

  // PS-3: limb fit (ELBOW_PADS, KNEE_PADS). The body-centre fit gets a
  // limb part's x right (PS-2) but its y/z wrong: the limb's centre is
  // not the body's centre, and proportion differences between donor and
  // target shift it by ~1-2 cm (smoke: the elbow pad landed 11mm too
  // high and ~20mm too far back). Anchor the pad's y/z centre onto the
  // joint it hangs from (the pad's own box-centre sits within 3mm of
  // the joint in y/z on the target's own pads). x stays body-fit: the
  // elbow pad's centre sits ~3 cm outboard of J_Elbow (it wraps the
  // outer elbow), so a full joint anchor would bury it inboard. The
  // DONOR's joint positions are unusable (raw 2K26 conversions carry
  // a mirrored skeleton frame — J_Head at y=0.40, J_Knee_R at y=1.59),
  // so the anchor joint is identified by NAME (the part's dominant
  // skin weights) and positioned from the TARGET skeleton (canonical
  // frame). The anchor is the dominant-weight joint closest to the
  // fitted mesh centre — weight alone would pick hip helpers for knee
  // pads (H_Hip_R_OS1 outranks J_Knee_R). Returns the anchor joint's
  // bind position [x, y, z] (for _pushOutOfLimb), or null when no
  // joint could be resolved — in which case the part keeps the
  // body-centre fit (PS-2 behaviour) and no push-out runs.
  _anchorLimb: function(partMesh, targetRef){
    try{
      var geo = partMesh && partMesh.geometry;
      if (!geo || !geo.attributes || !geo.attributes.skinIndex) return;
      var skel = targetRef && targetRef.skeleton;
      if (!skel || !skel.bones || !skel.bones.length) return;
      var donorBones = (partMesh.skeleton && partMesh.skeleton.bones) || [];
      if (!donorBones.length) return;
      var idx = geo.attributes.skinIndex.array;
      var wgt = geo.attributes.skinWeight && geo.attributes.skinWeight.array;
      if (!idx) return;
      var pos = geo.attributes.position;
      var totals = {};
      var v, k;
      for (v = 0; v < pos.count; v++){
        for (k = 0; k < 4; k++){
          var bi = idx[v * 4 + k];
          var w = wgt ? wgt[v * 4 + k] : (k === 0 ? 1 : 0);
          if (w > 0) totals[bi] = (totals[bi] || 0) + w;
        }
      }
      // Second influence set (JOINTS_1) when present — YOBJ GLBs carry
      // eight influences per vertex, and the hidden set can dominate.
      var idx1 = geo.attributes.skinIndex1 && geo.attributes.skinIndex1.array;
      var wgt1 = geo.attributes.skinWeight1 && geo.attributes.skinWeight1.array;
      if (idx1){
        for (v = 0; v < pos.count; v++){
          for (k = 0; k < 4; k++){
            var bi1 = idx1[v * 4 + k];
            var w1 = wgt1 ? wgt1[v * 4 + k] : 0;
            if (w1 > 0) totals[bi1] = (totals[bi1] || 0) + w1;
          }
        }
      }
      var ranked = Object.keys(totals).map(function(key){
        return { bi: +key, w: totals[key] };
      }).sort(function(a, b){ return b.w - a.w; });
      if (!ranked.length) return;
      var norm = function(n){ return String(n || '').replace(/[^A-Za-z0-9]/g, '').toLowerCase(); };
      var targetByNorm = {};
      for (var i = 0; i < skel.bones.length; i++){
        var nn = norm(skel.bones[i] && skel.bones[i].name);
        if (nn && !(nn in targetByNorm)) targetByNorm[nn] = i;
      }
      // Fitted mesh centre (bounds centre, same convention as _fitTo).
      var mnx = Infinity, mny = Infinity, mnz = Infinity;
      var mxx = -Infinity, mxy = -Infinity, mxz = -Infinity;
      for (var p = 0; p < pos.count; p++){
        var px = pos.getX(p), py = pos.getY(p), pz = pos.getZ(p);
        if (px < mnx) mnx = px; if (px > mxx) mxx = px;
        if (py < mny) mny = py; if (py > mxy) mxy = py;
        if (pz < mnz) mnz = pz; if (pz > mxz) mxz = pz;
      }
      var cx = (mnx + mxx) / 2, cy = (mny + mxy) / 2, cz = (mnz + mxz) / 2;
      var best = null, bestD = Infinity;
      var TOP = Math.min(ranked.length, 8);
      for (var r = 0; r < TOP; r++){
        var dBone = donorBones[ranked[r].bi];
        if (!dBone) continue;
        var ti = targetByNorm[norm(dBone.name)];
        if (ti === undefined) continue;
        var jp = this._jointBindPos(skel, ti);
        if (!jp) continue;
        var d = (jp[0] - cx) * (jp[0] - cx) + (jp[1] - cy) * (jp[1] - cy) + (jp[2] - cz) * (jp[2] - cz);
        if (d < bestD){ bestD = d; best = jp; }
      }
      if (!best) return null;
      var dy = best[1] - cy, dz = best[2] - cz;
      if (Math.abs(dy) < 0.0005 && Math.abs(dz) < 0.0005) return best;
      for (var q = 0; q < pos.count; q++){
        pos.setXYZ(q, pos.getX(q), pos.getY(q) + dy, pos.getZ(q) + dz);
      }
      pos.needsUpdate = true;
      return best;
    }catch(e){ return null; }
  },

  // PS-3: push limb-part vertices out of the target limb's volume,
  // station by station along the limb axis. The limb is not a uniform
  // cylinder: the arm slopes (~13° in T-pose), tapers, and sits offset
  // from the pad's centreline by up to 14mm at the inboard end — a
  // uniform scale + single anchor cannot follow it (smoke: the arm's
  // top broke through the pad's inboard edge by 23mm even with the
  // anchor right). So each station along the pad's long axis gets its
  // own elliptical profile from the target body's verts there (centre
  // + radii in the perpendicular plane), and pad verts inside the
  // ellipse are pushed out to just past the surface (3% + 5mm, the
  // same clearance as _pushOutOfBody). The profile only ever moves
  // vertices OUTWARD, never inward, and only in the perpendicular
  // plane — the axial coordinate is untouched. Target verts further
  // than 0.15m from the joint in the perpendicular plane are excluded
  // (0.20m for leg-axis limbs: the same leg's thigh at the top
  // stations sits 0.15–0.16m from the knee joint, and cutting it off
  // truncates the profile exactly where the pad's top rim must clear
  // the thigh — the same-side filter already excludes the other leg,
  // so the wider cutoff cannot re-admit it; the arm keeps 0.15m
  // because the shoulder blends into the inboard stations),
  // and for leg-axis limbs (axis=y) verts must be on the SAME SIDE of
  // the midline as the joint — otherwise the other leg's inner thigh
  // (0.20-0.25m away at the top stations) contaminates the profile,
  // bloats the ellipse ~2x, and shoves pad verts across the midline
  // (limb batch: both kneepads exploded into one white mass). The
  // push is capped at 8cm (the legitimate dressed-limb pushes reach
  // ~7.6cm at the knee front — the fitted pad's front face sits deep
  // inside a bigger dressed leg; the cap still bounds a wrong
  // profile well under the first cut's 14cm shredding). The
  // clearance is 3% + 12mm (not the body push-out's 5mm): a real
  // limb cross-section is boxier than an ellipse, and the ellipse
  // undershoots the surface by up to 8mm at the diagonal bins
  // (measured per-bin on the Tensai knee), plus ~3mm of facet sag
  // between the pad's verts — 5mm left the tights poking through in
  // jagged patches at the upper stations.
  // Stations with no target verts inherit the nearest non-empty one.
  // morphedPos (PS-3): when the target reference carries active morph
  // targets, the station profiles are built from the CPU-evaluated
  // morphed positions — the base positions describe the SMALLER
  // unmorphed limb, and a pad pushed out only to the base surface is
  // swallowed by the morphed limb (morph batch: the kneepads on the
  // Tensai target rendered as white fragments inside the leg until
  // this was wired through).
  // profileMeshes (PS-3): the target's skin-tight UNDER garments
  // (collected by setPart — tights, bottoms, tops, ...; outer layers
  // like jackets are excluded there). Each station's profile expands
  // to the garments' surface: a garment vertex counts when it sits
  // outside the body ellipse but within 3.5cm of it (tights sit
  // 11-30mm off the body at the knee; the 3.5cm bound keeps a baggy
  // garment from ballooning the profile). The test is against the
  // BODY ellipse, never an already-expanded one, so a loose garment
  // cannot chain in via a tight one. Only the radii grow — the
  // centre stays the body's, so a garment's vertex density cannot
  // drag it. Without this the pad clears the nude body but renders
  // as fragments inside the tights.
  _pushOutOfLimb: function(partMesh, targetRef, jointPos, morphedPos, profileMeshes){
    try{
      if (!partMesh || !partMesh.geometry || !targetRef || !targetRef.geometry || !jointPos) return;
      var dpos = partMesh.geometry.attributes.position;
      var tpos = morphedPos || targetRef.geometry.attributes.position;
      if (!dpos || !tpos) return;
      // Long axis of the fitted pad (x for elbow pads, y for knees).
      var mn = [Infinity, Infinity, Infinity], mx = [-Infinity, -Infinity, -Infinity];
      for (var i = 0; i < dpos.count; i++){
        var x = dpos.getX(i), y = dpos.getY(i), z = dpos.getZ(i);
        if (x < mn[0]) mn[0] = x; if (x > mx[0]) mx[0] = x;
        if (y < mn[1]) mn[1] = y; if (y > mx[1]) mx[1] = y;
        if (z < mn[2]) mn[2] = z; if (z > mx[2]) mx[2] = z;
      }
      var span = [mx[0] - mn[0], mx[1] - mn[1], mx[2] - mn[2]];
      var axis = 0;
      if (span[1] > span[axis]) axis = 1;
      if (span[2] > span[axis]) axis = 2;
      var pA = (axis + 1) % 3, pB = (axis + 2) % 3;
      var a0 = mn[axis], a1 = mx[axis];
      if (!(a1 > a0)) return;
      // Radial cutoff from the joint (see the header comment): the
      // leg's own thigh needs 0.20m at the top stations; the arm
      // keeps 0.15m against the shoulder.
      var cutR = axis === 1 ? 0.20 : 0.15;
      var cut2 = cutR * cutR;
      var NS = 12;
      var stations = [];
      for (var s = 0; s < NS; s++){
        stations.push({ n: 0, sA: 0, sB: 0, minA: Infinity, maxA: -Infinity,
                        minB: Infinity, maxB: -Infinity });
      }
      function stationOf(av){
        return Math.min(NS - 1, Math.max(0, Math.floor((av - a0) / (a1 - a0) * NS)));
      }
      function getC(p, c, idx){
        return c === 0 ? p.getX(idx) : (c === 1 ? p.getY(idx) : p.getZ(idx));
      }
      for (var t = 0; t < tpos.count; t++){
        var av = getC(tpos, axis, t);
        if (av < a0 || av > a1) continue;
        var da = getC(tpos, pA, t) - jointPos[pA];
        var db = getC(tpos, pB, t) - jointPos[pB];
        if (da * da + db * db > cut2) continue;
        // Leg-axis limbs: same side of the midline as the joint, or
        // the other leg's inner thigh contaminates the profile.
        if (axis === 1){
          var vx = getC(tpos, 0, t);
          if ((vx < 0) !== (jointPos[0] < 0)) continue;
        }
        var st = stations[stationOf(av)];
        var va = getC(tpos, pA, t), vb = getC(tpos, pB, t);
        st.n++; st.sA += va; st.sB += vb;
        if (va < st.minA) st.minA = va; if (va > st.maxA) st.maxA = va;
        if (vb < st.minB) st.minB = vb; if (vb > st.maxB) st.maxB = vb;
      }
      for (var s2 = 0; s2 < NS; s2++){
        var st2 = stations[s2];
        if (!st2.n) continue;
        st2.cA = st2.sA / st2.n; st2.cB = st2.sB / st2.n;
        st2.rA = Math.max(st2.maxA - st2.cA, st2.cA - st2.minA);
        st2.rB = Math.max(st2.maxB - st2.cB, st2.cB - st2.minB);
        // Body-only radii, kept for the skin-tight test below: the
        // 3.5cm is measured from the BODY surface, never from another
        // garment, so a loose garment cannot chain in via a tight one.
        st2.bRA = st2.rA; st2.bRB = st2.rB;
      }
      // Garment pass: expand each station's profile to the skin-tight
      // under-garments' surface (see the header comment). Only the
      // radii grow; the centre stays the body's.
      if (profileMeshes && profileMeshes.length){
        for (var g = 0; g < profileMeshes.length; g++){
          var gm = profileMeshes[g];
          if (!gm || gm === targetRef || !gm.geometry) continue;
          var gpos = null;
          try { gpos = B._morphedPositions(gm); } catch (e) { gpos = null; }
          if (!gpos) gpos = gm.geometry.attributes && gm.geometry.attributes.position;
          if (!gpos) continue;
          for (var gv = 0; gv < gpos.count; gv++){
            var gav = getC(gpos, axis, gv);
            if (gav < a0 || gav > a1) continue;
            var gda = getC(gpos, pA, gv) - jointPos[pA];
            var gdb = getC(gpos, pB, gv) - jointPos[pB];
            if (gda * gda + gdb * gdb > cut2) continue;
            if (axis === 1){
              var gvx = getC(gpos, 0, gv);
              if ((gvx < 0) !== (jointPos[0] < 0)) continue;
            }
            var gst = stations[stationOf(gav)];
            if (!gst || !gst.n) continue;
            var gva = getC(gpos, pA, gv), gvb = getC(gpos, pB, gv);
            var gdx = gva - gst.cA, gdy = gvb - gst.cB;
            var gr = Math.sqrt(gdx * gdx + gdy * gdy);
            if (gr < 1e-9) continue;
            var gna = gdx / gr, gnb = gdy / gr;
            var ger = 1 / Math.sqrt((gna * gna) / (gst.bRA * gst.bRA) + (gnb * gnb) / (gst.bRB * gst.bRB));
            if (gr <= ger || gr > ger + 0.035) continue;
            if (gva < gst.minA) gst.minA = gva; if (gva > gst.maxA) gst.maxA = gva;
            if (gvb < gst.minB) gst.minB = gvb; if (gvb > gst.maxB) gst.maxB = gvb;
          }
        }
        for (var s2b = 0; s2b < NS; s2b++){
          var st2b = stations[s2b];
          if (!st2b.n) continue;
          st2b.rA = Math.max(st2b.maxA - st2b.cA, st2b.cA - st2b.minA);
          st2b.rB = Math.max(st2b.maxB - st2b.cB, st2b.cB - st2b.minB);
        }
      }
      var last = null;
      for (var s3 = 0; s3 < NS; s3++){
        if (stations[s3].n) last = stations[s3];
        else if (last) stations[s3] = last;
      }
      last = null;
      for (var s4 = NS - 1; s4 >= 0; s4--){
        if (stations[s4].n) last = stations[s4];
        else if (last) stations[s4] = last;
      }
      for (var v = 0; v < dpos.count; v++){
        var prof = stations[stationOf(getC(dpos, axis, v))];
        if (!prof || !prof.n) continue;
        if (!(prof.rA > 0) || !(prof.rB > 0)) continue;
        var da2 = getC(dpos, pA, v) - prof.cA;
        var db2 = getC(dpos, pB, v) - prof.cB;
        var r = Math.sqrt(da2 * da2 + db2 * db2);
        var na = r > 1e-9 ? da2 / r : 0;
        var nb = r > 1e-9 ? db2 / r : 1;
        var er = 1 / Math.sqrt((na * na) / (prof.rA * prof.rA) + (nb * nb) / (prof.rB * prof.rB));
        // 3% + 12mm clearance (see the header comment): the ellipse
        // undershoots a boxy limb cross-section by up to 8mm at the
        // diagonals, and the pad's facets sag ~3mm between verts.
        var target = er * 1.03 + 0.012;
        // Safety net: never push a vertex more than 8cm in one pass.
        // A correct dressed-limb profile legitimately needs up to
        // ~7.6cm at the knee front (the fitted pad's front face sits
        // deep inside a bigger dressed leg — measured 2026-11-23);
        // the cap still bounds the damage if a profile is ever wrong
        // (the first cut's bloated knee profile pushed 14cm).
        if (target - r > 0.08) target = r + 0.08;
        if (r < target){
          var coords = [dpos.getX(v), dpos.getY(v), dpos.getZ(v)];
          coords[pA] = prof.cA + na * target;
          coords[pB] = prof.cB + nb * target;
          dpos.setXYZ(v, coords[0], coords[1], coords[2]);
        }
      }
      dpos.needsUpdate = true;
      partMesh.geometry.computeBoundingSphere();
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
      // PS-6: a removed hair part takes its copied chain with it.
      if (/hair/i.test(String(category))) B._removeHairChain(f);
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
    // Beard FIRST (drawn under face paint: paint wins overlaps, and the
    // wear-off hook fading paint reveals the beard beneath).
    if (st.beard && meshName === 'M_Head' && st.beard._image){
      var br = st.beard._rect || { u0: 0.227, v0: 0.427, u1: 0.773, v1: 0.753 };
      out.push({ image: st.beard._image,
                 u: (br.u0 + br.u1) / 2, v: (br.v0 + br.v1) / 2,
                 w: br.u1 - br.u0, h: br.v1 - br.v0,
                 rotation: 0, opacity: st.beard.opacity == null ? 1 : st.beard.opacity });
    }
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

  // ================= BEARDS (PS-7) =================
  // Beards are NOT parts: 2K26 has no beard mesh — the beard is baked
  // into the head texture. So the beard is a composite layer on M_Head,
  // cut from a real bearded character's face texture (CM Punk's) and
  // tinted at runtime. Same machinery as face paint (addLogo/_composite),
  // fixed UV rect per style (shared M_Head UV template — no per-head
  // region lookup needed).
  //
  // addBeard(f, style, opts): style is a beardStyles key ('full',
  // 'goatee', 'mustache', 'sideburns') or a direct image URL (treated
  // as the 'full' rect). opts.color is a #rgb/#rrggbb tint (default
  // Punk's natural brown); opts.opacity 0..1 (default 1). Returns a
  // Promise. While a beard is on, the target's M_Combinations card
  // (if any) is hidden — the texture beard supersedes it (see below);
  // removeBeard / reset restore it.
  // NOTE: on heads whose beard is BAKED into the texture (e.g. Nash's
  // circle goatee), the new beard layers OVER the baked beard — the
  // dense core covers it; sparse edges may let the baked beard show
  // through (same caveat as setFacePaint on baked-paint heads).
  addBeard: function(f, style, opts){
    opts = opts || {};
    var def = B.beardStyles[style];
    var url = opts.url || (def && def.file) || style;
    var color = opts.color || B.beardNaturalTint;
    var opacity = opts.opacity == null ? 1 : opts.opacity;
    if (!url || !B._parseHexColor(color)) return Promise.resolve({ ok:false, reason:'bad-args', style: style });
    return B._loadImage(url).then(function(img){
      try{
        if (!B.enabled) return { ok:false, reason:'disabled' };
        if (!img) return { ok:false, reason:'beard-load-failed', style: style };
        var mesh = B._findMeshes(f, ['M_Head'])[0];
        if (!mesh) return { ok:false, reason:'no-head-mesh' };
        if (!mesh.material || !mesh.material.map) return { ok:false, reason:'no-texture', mesh: 'M_Head' };
        var rect = (def && def.rect) || { u0: 0.227, v0: 0.427, u1: 0.773, v1: 0.753 };
        var tinted = B._tintImage(img, color);
        var st = B._state(f);
        st.beard = { style: style, color: color, url: url, opacity: opacity,
                     _image: tinted, _rect: rect };
        if (!B._composite(mesh, B._layersForMesh(f, 'M_Head'))){
          st.beard = null;
          return { ok:false, reason:'composite-failed', mesh: 'M_Head' };
        }
        // The target's M_Combinations (2K26's hair-shader facial-hair
        // card) covers the same region and renders as a flat white blob
        // in our engine — no hair shader (the Hawk face v4 defect). The
        // texture beard supersedes it: hide it while the beard is on;
        // removeBeard / reset restore it. includeHidden, so a re-apply
        // over an already-hidden card still records the flag.
        var combo = B._findMeshes(f, ['M_Combinations'], true)[0];
        if (combo){ combo.visible = false; st.beard._hidCombinations = true; }
        return { ok:true, style: style, color: color, rect: rect };
      }catch(e){ return { ok:false, reason:'beard-failed', error: String(e && e.message || e) }; }
    });
  },

  // Restore a hidden M_Combinations card (see addBeard). Returns true
  // if a card was restored.
  _restoreCombinations: function(f){
    try{
      var st = B._state(f);
      if (!st || !st.beard || !st.beard._hidCombinations) return false;
      var combo = B._findMeshes(f, ['M_Combinations'], true)[0];
      if (combo) combo.visible = true;
      return true;
    }catch(e){ return false; }
  },

  removeBeard: function(f){
    try{
      var st = B._state(f);
      if (!st || !st.beard) return { ok:false, reason:'no-beard' };
      B._restoreCombinations(f);
      st.beard = null;
      B._recompositeMesh(f, 'M_Head');
      return { ok:true };
    }catch(e){ return { ok:false, reason:'clear-failed' }; }
  },

  getBeard: function(f){
    var st = B._state(f);
    if (!st || !st.beard) return null;
    return { style: st.beard.style, color: st.beard.color, url: st.beard.url,
             opacity: st.beard.opacity == null ? 1 : st.beard.opacity };
  },

  // Beard styles the engine can use (registry + any direct URL).
  listBeardStyles: function(){
    return Object.keys(B.beardStyles).map(function(k){
      return { id: k, name: B.beardStyles[k].label, file: B.beardStyles[k].file,
               rect: B.beardStyles[k].rect };
    });
  },

  // Parse a #rgb / #rrggbb color into [r,g,b] 0..1, or null if invalid.
  _parseHexColor: function(c){
    if (typeof c !== 'string') return null;
    var h = c.replace(/^#/, '');
    if (h.length === 3) h = h[0] + h[0] + h[1] + h[1] + h[2] + h[2];
    if (!/^[0-9a-fA-F]{6}$/.test(h)) return null;
    return [parseInt(h.slice(0, 2), 16) / 255,
            parseInt(h.slice(2, 4), 16) / 255,
            parseInt(h.slice(4, 6), 16) / 255];
  },

  // Tint math (pure — node-testable): the beard PNGs are grayscale
  // strand patterns, so the tint scales by relative luminance: a strand
  // at lum 0.5 comes out exactly the tint color, darker strands darker,
  // lighter gaps lighter. Alpha is untouched.
  _tintImageData: function(data, tint){
    var t = B._parseHexColor(tint);
    if (!t) return data;
    for (var i = 0; i < data.length; i += 4){
      var lum = (data[i] + data[i + 1] + data[i + 2]) / 3 / 255;
      var s = Math.min(2, lum / 0.5);
      data[i]     = Math.min(255, Math.round(t[0] * s * 255));
      data[i + 1] = Math.min(255, Math.round(t[1] * s * 255));
      data[i + 2] = Math.min(255, Math.round(t[2] * s * 255));
    }
    return data;
  },

  // Tint a beard image to the given color (offscreen canvas). Returns
  // the original image when tinting is unavailable (node) or invalid.
  _tintImage: function(img, color){
    try{
      if (typeof document === 'undefined') return img;
      var c = document.createElement('canvas');
      c.width = img.width; c.height = img.height;
      var g = c.getContext('2d');
      g.drawImage(img, 0, 0);
      var id = g.getImageData(0, 0, c.width, c.height);
      B._tintImageData(id.data, color);
      g.putImageData(id, 0, 0);
      return c;
    }catch(e){ return img; }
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
    st.beard = state.beard ? JSON.parse(JSON.stringify(state.beard)) : null;
    st.attire = state.attire || null;
    st.name = state.name || null;
    st.heightM = state.heightM || null;
    st.weightKg = state.weightKg || null;
    st.weightBaseKg = state.weightBaseKg || null;
    st.face = JSON.parse(JSON.stringify(state.face || { sculpt: {}, morphs: {} }));
    st.body = JSON.parse(JSON.stringify(state.body || { sculpt: {}, blend: null }));
    if (st.facePaint){ delete st.facePaint._image; delete st.facePaint._rect; }
    if (st.beard){ delete st.beard._image; delete st.beard._rect; delete st.beard._hidCombinations; }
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
    // Beard (async).
    if (st.beard && st.beard.style){
      var bd = st.beard;
      jobs.push(B.addBeard(f, bd.style, { color: bd.color, opacity: bd.opacity, url: bd.url }));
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
      B._restoreCombinations(f);
      st.beard = null;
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
