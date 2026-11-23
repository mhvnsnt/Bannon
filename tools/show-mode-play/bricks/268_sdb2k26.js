// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 268 of 274, 9363 chars, sha256 54862423d89697cb…
// DO NOT EDIT the body below; the harness loads it as-is.

/* BANNON_SDB2K26 v1.0.0 — runtime lookup over the decoded WWE 2K26 string tables (PR #227).
   The tables live at assets/data/wwe2k26-sdb/*.strings.json (flat { "<u32 id>": "<text>" },
   714,104 strings across 12 files: 6 languages x (main + Orion)). This brick loads NOTHING
   at boot — ENG.strings.json alone is 8.5 MB. Call ensure() first; getters return null
   until their table is loaded. A missing table is a clean false, never a throw.

   What resolves here (all verified 2026-11-21):
   - Base move names: Spear 1347023978, Suplex 315326906, Sharpshooter 978258772,
     Sweet Chin Music 3973874651. NUMBERED move names ("Spear 16") are NOT in the SDB —
     only base names exist; the movesets lane owns that join. Do not assume move_id
     maps to an SDB id (move records carry small-int move_id + u64 hashes, not SDB u32s).
   - StarPhrases: 63 [charId, sdbHash] rows (PR #197's wwe2k26-mygm-stars.json,
     star_phrases) resolve 63/63 to in-character phrases in ENG, e.g. charId 100
     (The Rock) -> "Finally The Rock has come back to your phone." The brick reads
     PR #197's file when present and falls back to the embedded verified table below.
   - Island dialogue: the *_Orion DBs hold The Island's dialogue/quest text
     (ENG_Orion: 6,679 strings). getOrion(id) reads them; the DCS scene graphs
     (PR #226) name speakers but carry no dialogue text — the words live here.

   Kill switch: window.BANNON_SDB2K26_ENABLED = false (brick loads but stays inert). */
window.BANNON_SDB2K26 = (function(){
  'use strict';
  var VERSION = '1.0.0';
  function enabled(){ return window.BANNON_SDB2K26_ENABLED !== false; }

  var PATHS = {
    ENG: 'assets/data/wwe2k26-sdb/ENG.strings.json',
    ENG_ORION: 'assets/data/wwe2k26-sdb/ENG_Orion.strings.json',
    MANIFEST: 'assets/data/wwe2k26-sdb/_manifest.json',
    MYGM_STARS: 'assets/modes/wwe2k26-mygm-stars.json'
  };

  /* StarPhrases fallback: 63 [charId, sdbHash] pairs, verified 63/63 against ENG
     2026-11-21 (same rows as PR #197's star_phrases, minus its f1 column; several
     charIds have multiple phrases — 232 has six). Used only when PR #197's file
     is absent. Rows are normalized to [charId, sdbHash] at load either way. */
  var STAR_PHRASES_FALLBACK = [[100,1172164990],[232,1926065236],[119,4077038608],[611,3083415715],[177,3144838437],[109,2880721093],[940,969659727],[981,3884710780],[232,2439465755],[368,3874326807],[254,1624382615],[286,1308452137],[286,2719482274],[286,1349747361],[581,3373890978],[581,1789889342],[581,2562983997],[119,4072395315],[611,3060813440],[177,132135124],[232,878015926],[232,2436480736],[368,3881105204],[254,4133404063],[940,947039084],[123,3562710329],[611,277029778],[177,2827573168],[109,217990132],[232,11018280],[232,3308313888],[368,1101503014],[254,808453554],[286,610196138],[286,2168091788],[940,2659305086],[119,1610113122],[611,456391889],[177,956381227],[981,2980148814],[368,1243039077],[940,2503022909],[254,1979759888],[123,1913502408],[119,2250327463],[611,3270170900],[177,394136721],[109,3734485362],[981,1337890727],[368,2479775904],[254,984628061],[940,1290288376],[899,3742374188],[899,3742374188],[899,3742374188],[144,2798978642],[144,2808903793],[144,2798978642],[144,2798978642],[144,27202915],[374,1965996426],[374,2230189439],[420,2492021555]];

  var cache = { ENG: null, ENG_ORION: null, manifest: null, starPhrases: null, starSource: null };
  var inflight = {};

  function fetchJson(url){
    if(typeof fetch !== 'function') return Promise.resolve(null);
    return fetch(url).then(function(r){ if(!r || !r.ok) return null; return r.json(); })
      .catch(function(){ return null; });
  }
  function loadOnce(key, url){
    if(cache[key]) return Promise.resolve(true);
    if(inflight[key]) return inflight[key];
    inflight[key] = fetchJson(url).then(function(data){
      delete inflight[key];
      if(data) cache[key] = data;
      return !!data;
    });
    return inflight[key];
  }
  function ensureStarPhrases(){
    if(cache.starPhrases) return Promise.resolve(true);
    if(inflight.starPhrases) return inflight.starPhrases;
    inflight.starPhrases = fetchJson(PATHS.MYGM_STARS).then(function(mygm){
      delete inflight.starPhrases;
      var raw = null;
      if(mygm && mygm.star_phrases && mygm.star_phrases.length){
        raw = mygm.star_phrases;
        cache.starSource = 'wwe2k26-mygm-stars.json (PR #197)';
      } else {
        raw = STAR_PHRASES_FALLBACK;
        cache.starSource = 'embedded fallback (verified 63/63)';
      }
      /* Normalize: PR #197 rows are [charId, f1, sdbHash]; the fallback rows are
         [charId, sdbHash]. Everything downstream reads [charId, sdbHash]. */
      cache.starPhrases = raw.map(function(row){
        return [row[0], row.length >= 3 ? row[2] : row[1]];
      });
      return true;
    });
    return inflight.starPhrases;
  }

  /* Load a table. db: 'ENG' | 'ENG_ORION' | 'manifest' | 'starPhrases'. Returns Promise<boolean>. */
  function ensure(db){
    if(!enabled()) return Promise.resolve(false);
    if(db === 'ENG_ORION') return loadOnce('ENG_ORION', PATHS.ENG_ORION);
    if(db === 'manifest') return loadOnce('manifest', PATHS.MANIFEST);
    if(db === 'starPhrases') return ensureStarPhrases();
    return loadOnce('ENG', PATHS.ENG);
  }
  /* Load everything this brick reads (ENG + manifest + StarPhrases; Orion on demand). */
  function ensureAll(){
    return Promise.all([ensure('ENG'), ensure('manifest'), ensure('starPhrases')])
      .then(function(rs){ return rs[0]; });
  }

  /* Sync lookup. Returns the string, or null when not loaded / not found. */
  function get(id, db){
    if(!enabled()) return null;
    var table = (db === 'ENG_ORION') ? cache.ENG_ORION : cache.ENG;
    if(!table) return null;
    var v = table[String(id)];
    return (typeof v === 'string') ? v : null;
  }
  function getOrion(id){ return get(id, 'ENG_ORION'); }

  /* StarPhrases: all sdb hashes for a charId (usually one; 232 has six). */
  function phraseHashes(charId){
    if(!cache.starPhrases) return [];
    var out = [];
    for(var i = 0; i < cache.starPhrases.length; i++){
      var row = cache.starPhrases[i];
      if(row && row[0] === charId) out.push(row[1]);
    }
    return out;
  }
  /* Sync phrase lookup (null unless ENG + StarPhrases are loaded). First phrase wins. */
  function phraseSync(charId){
    var hashes = phraseHashes(charId);
    for(var i = 0; i < hashes.length; i++){
      var t = get(hashes[i], 'ENG');
      if(t) return t;
    }
    return null;
  }
  /* Async phrase lookup: ensures ENG + StarPhrases, then resolves. */
  function phrase(charId){
    return Promise.all([ensure('ENG'), ensureStarPhrases()]).then(function(){
      return phraseSync(charId);
    });
  }
  /* All phrases for a charId (async). */
  function phrases(charId){
    return Promise.all([ensure('ENG'), ensureStarPhrases()]).then(function(){
      var out = [];
      var hashes = phraseHashes(charId);
      for(var i = 0; i < hashes.length; i++){
        var t = get(hashes[i], 'ENG');
        if(t) out.push(t);
      }
      return out;
    });
  }

  /* Self-test: the four documented move-name IDs + the full 63/63 StarPhrases join. */
  function selfTest(){
    return ensureAll().then(function(){
      var checks = [];
      var known = [
        [1347023978, 'Spear'], [315326906, 'Suplex'],
        [978258772, 'Sharpshooter'], [3973874651, 'Sweet Chin Music']
      ];
      for(var i = 0; i < known.length; i++){
        var got = get(known[i][0], 'ENG');
        checks.push({ id: known[i][0], expect: known[i][1], got: got, ok: got === known[i][1] });
      }
      var resolved = 0, total = 0;
      if(cache.starPhrases){
        for(var j = 0; j < cache.starPhrases.length; j++){
          total++;
          if(get(cache.starPhrases[j][1], 'ENG')) resolved++;
        }
      }
      checks.push({ id: 'starPhrases', expect: '63/63', got: resolved + '/' + total, ok: resolved === 63 && total === 63 });
      var ok = true;
      for(var k = 0; k < checks.length; k++){ if(!checks[k].ok) ok = false; }
      return { ok: ok, checks: checks };
    });
  }

  function status(){
    var counts = null;
    if(cache.manifest && cache.manifest.files){
      counts = {};
      var files = cache.manifest.files;
      for(var lang in files){ if(files[lang]) counts[lang] = files[lang].count; }
    }
    return {
      version: VERSION, enabled: enabled(),
      loaded: {
        ENG: !!cache.ENG, ENG_ORION: !!cache.ENG_ORION,
        manifest: !!cache.manifest, starPhrases: !!cache.starPhrases
      },
      counts: counts,
      engStrings: cache.ENG ? Object.keys(cache.ENG).length : 0,
      orionStrings: cache.ENG_ORION ? Object.keys(cache.ENG_ORION).length : 0,
      starPhrases: cache.starPhrases ? cache.starPhrases.length : 0,
      starSource: cache.starSource
    };
  }

  try{ if(window.console && window.console.log) console.log('%c[BANNON_SDB2K26] v' + VERSION + ' — 2K26 string tables (lazy; BANNON_SDB2K26.ensureAll())', 'color:#ffd23f'); }catch(e){}
  return {
    VERSION: VERSION, enabled: enabled, PATHS: PATHS,
    ensure: ensure, ensureAll: ensureAll,
    get: get, getOrion: getOrion,
    phrase: phrase, phrases: phrases, phraseSync: phraseSync, phraseHashes: phraseHashes,
    selfTest: selfTest, status: status
  };
})();
// === BANNON_SDB2K26 — END ===
