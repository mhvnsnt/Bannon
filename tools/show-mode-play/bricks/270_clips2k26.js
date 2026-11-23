// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 270 of 274, 9059 chars, sha256 81616f024b9a1be3…
// DO NOT EDIT the body below; the harness loads it as-is.

/* BANNON_CLIPS2K26 v1.0.0 — runtime lookup over the decoded WWE 2K26 animation clips
   (PR #231: 97 clips landed, 26 motions, 71.1 MB — strikes, chokeslams, ground reversals,
   powerbombs, suplexes, clotheslines, chop, 1 entrance).
   The clips are AnimIT K26 decodes: 60 fps, per-track translation offsets (cm) + absolute
   local quaternions, in 2K26's skeleton space (166 joints; axes +X left, -Y up, -Z forward).
   A clip's tracks are keyed ONLY by the FNV-1a-64 hash of the joint name — this brick names
   them with assets/moves/2k26/clip-joint-hashes.json (175 joints, built by
   tools/decrypted-wiring/build_joint_hashes.py from PR #217's universal rig).

   What this brick does NOT do: retarget clips onto Bannon's rig. The clips are in 2K26
   skeleton space; turning one into a Bannon clip ({dur, keys:[{t, pose}]}) needs FK +
   rotation-frame retarget — the animation pipeline's job. toBannonClip() is the explicit
   seam and returns {ok:false, reason:'retarget-pending'} until that lands. This brick
   loads, validates, names and resolves clips only — it never touches loadClipFor or
   STUDIO.clips, so an unretargeted clip can never reach a match by accident.

   Landed-set knowledge comes from assets/moves/2k26/clips-animit/clips-manifest.json
   (97 entries) — one small fetch, no per-clip probing. The move->clip linkage
   (assets/moves/2k26/move-clip-linkage.json, 8,167 moves) loads lazily on first use.

   Kill switch: window.BANNON_CLIPS2K26_ENABLED = false (brick loads but stays inert). */
window.BANNON_CLIPS2K26 = (function(){
  'use strict';
  var VERSION = '1.0.0';
  function enabled(){ return window.BANNON_CLIPS2K26_ENABLED !== false; }

  var PATHS = {
    MANIFEST: 'assets/moves/2k26/clips-animit/clips-manifest.json',
    LINKAGE: 'assets/moves/2k26/move-clip-linkage.json',
    NONMOVE: 'assets/moves/2k26/nonmove-motion-clips.json',
    JOINT_HASHES: 'assets/moves/2k26/clip-joint-hashes.json',
    CLIP_DIR: 'assets/moves/2k26/clips-animit'
  };

  var manifest = null;        /* clips-manifest.json */
  var landedByHash = null;    /* clip_hash (upper) -> manifest entry */
  var landedByMotion = null;  /* motion_id -> manifest entries[] */
  var jointHashes = null;     /* hash (upper) -> joint name */
  var linkage = null;         /* move-clip-linkage.json */
  var nonmove = null;         /* nonmove-motion-clips.json */
  var clipCache = {};         /* clip_hash (upper) -> validated clip record */
  var loadPromise = null, linkagePromise = null;

  function fetchJson(url){
    if(typeof fetch !== 'function') return Promise.resolve(null);
    return fetch(url).then(function(r){ if(!r || !r.ok) return null; return r.json(); })
      .catch(function(){ return null; });
  }
  function normHash(h){ return String(h || '').toUpperCase().replace(/^0X/, ''); }

  /* Load the manifest + joint hashes (small). Returns Promise<boolean>. */
  function ensure(){
    if(!enabled()) return Promise.resolve(false);
    if(manifest && jointHashes) return Promise.resolve(true);
    if(loadPromise) return loadPromise;
    loadPromise = Promise.all([
      fetchJson(PATHS.MANIFEST),
      fetchJson(PATHS.JOINT_HASHES)
    ]).then(function(rs){
      if(rs[0] && rs[0].entries){
        manifest = rs[0];
        landedByHash = {}; landedByMotion = {};
        for(var i = 0; i < manifest.entries.length; i++){
          var e = manifest.entries[i];
          landedByHash[normHash(e.clip_hash)] = e;
          var m = e.motion_id;
          if(!landedByMotion[m]) landedByMotion[m] = [];
          landedByMotion[m].push(e);
        }
      }
      if(rs[1] && rs[1].hash_to_joint) jointHashes = rs[1].hash_to_joint;
      loadPromise = null;
      return !!(manifest && jointHashes);
    });
    return loadPromise;
  }
  /* Load the move->clip linkage + non-move motions (3.5 MB + 353 KB — lazy). */
  function ensureLinkage(){
    if(!enabled()) return Promise.resolve(false);
    if(linkage) return Promise.resolve(true);
    if(linkagePromise) return linkagePromise;
    linkagePromise = Promise.all([fetchJson(PATHS.LINKAGE), fetchJson(PATHS.NONMOVE)])
      .then(function(rs){
        if(rs[0]) linkage = rs[0];
        if(rs[1]) nonmove = rs[1];
        linkagePromise = null;
        return !!linkage;
      });
    return linkagePromise;
  }

  /* Landed manifest entries (sync after ensure()). */
  function landedClips(){ return (manifest && manifest.entries) ? manifest.entries.slice() : []; }
  function clipByHash(hash){
    if(!landedByHash) return null;
    return landedByHash[normHash(hash)] || null;
  }
  function clipsForMotion(motionId){
    if(!landedByMotion) return [];
    return (landedByMotion[motionId] || []).slice();
  }
  function trackName(hash){
    if(!jointHashes) return null;
    return jointHashes[normHash(hash)] || null;
  }

  /* Move -> clips, with landed flags. Async (ensures linkage + manifest). */
  function moveClips(moveId){
    return Promise.all([ensure(), ensureLinkage()]).then(function(){
      if(!linkage) return null;
      var entry = linkage[String(moveId)];
      if(!entry) return null;
      var clips = (entry.clips || []).map(function(c){
        var hash = normHash(c.clip_id);
        return {
          clip_id: c.clip_id, clip_hash: hash, file: c.file, index: c.index,
          frames: c.frames, fps: c.fps, tracks: c.tracks,
          landed: !!(landedByHash && landedByHash[hash]),
          manifest: (landedByHash && landedByHash[hash]) || null
        };
      });
      return {
        move_id: entry.move_id, names: entry.names || [],
        status: entry.status, clip_file: entry.clip_file,
        clips: clips,
        landedCount: clips.filter(function(c){ return c.landed; }).length
      };
    });
  }
  /* Non-move motions (entrance/system clips, keyed by motion id). Async. */
  function nonmoveClips(motionId){
    return ensureLinkage().then(function(){
      if(!nonmove) return null;
      return nonmove[String(motionId)] || null;
    });
  }

  /* Fetch + validate one landed clip, naming its tracks. Async. */
  function loadClipAnim(hash){
    var h = normHash(hash);
    if(clipCache[h]) return Promise.resolve(clipCache[h]);
    return ensure().then(function(){
      var entry = clipByHash(h);
      var url = PATHS.CLIP_DIR + '/' + h + '.json';
      return fetchJson(url).then(function(clip){
        var rec = { ok: false, clip_hash: h, manifest: entry || null, clip: null,
          frames: 0, fps: 0, duration_s: 0, motion_id: null, move_name: null,
          tracks: { total: 0, named: 0, unnamed: [] }, finite: false, reason: null };
        if(!clip){ rec.reason = 'fetch-failed'; clipCache[h] = rec; return rec; }
        if(!clip.ok || !clip.bones || !clip.bones.length){
          rec.reason = 'bad-shape'; clipCache[h] = rec; return rec;
        }
        var named = 0, unnamed = [];
        for(var i = 0; i < clip.bones.length; i++){
          var t = clip.bones[i];
          var name = trackName(t.hash);
          if(name){ named++; t.joint = name; }
          else { unnamed.push(t.hash); t.joint = null; }
        }
        rec.ok = true;
        rec.clip = clip;
        rec.frames = clip.frames; rec.fps = clip.fps; rec.duration_s = clip.duration_s;
        rec.motion_id = clip.motion_id; rec.move_name = clip.move_name;
        rec.finite = !!clip.finite;
        rec.tracks = { total: clip.bones.length, named: named, unnamed: unnamed };
        clipCache[h] = rec;
        return rec;
      });
    });
  }

  /* SEAM — retarget a decoded clip into a Bannon clip. NOT IMPLEMENTED: needs FK +
     rotation-frame retarget onto Bannon's rig (animation pipeline's job). */
  function toBannonClip(/* clip */){
    return { ok: false, reason: 'retarget-pending',
      detail: '2K26 skeleton-space clip (166 joints) needs FK + rotation-frame retarget before it can play in Bannon.' };
  }

  function status(){
    return {
      version: VERSION, enabled: enabled(),
      loaded: {
        manifest: !!manifest, jointHashes: !!jointHashes,
        linkage: !!linkage, nonmove: !!nonmove
      },
      landedClips: manifest ? (manifest.entries || []).length : 0,
      landedMotions: landedByMotion ? Object.keys(landedByMotion).length : 0,
      totalBytes: manifest ? (manifest.total_bytes || 0) : 0,
      jointNames: jointHashes ? Object.keys(jointHashes).length : 0,
      linkageMoves: linkage ? Object.keys(linkage).length : 0,
      cachedClips: Object.keys(clipCache).length
    };
  }

  try{ if(window.console && window.console.log) console.log('%c[BANNON_CLIPS2K26] v' + VERSION + ' — 2K26 motion clips (lazy; BANNON_CLIPS2K26.ensure())', 'color:#ffd23f'); }catch(e){}
  return {
    VERSION: VERSION, enabled: enabled, PATHS: PATHS,
    ensure: ensure, ensureLinkage: ensureLinkage,
    landedClips: landedClips, clipByHash: clipByHash, clipsForMotion: clipsForMotion,
    trackName: trackName, moveClips: moveClips, nonmoveClips: nonmoveClips,
    loadClipAnim: loadClipAnim, toBannonClip: toBannonClip,
    status: status
  };
})();
// === BANNON_CLIPS2K26 — END ===
