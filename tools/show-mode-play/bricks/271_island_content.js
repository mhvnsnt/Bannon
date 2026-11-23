// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 271 of 274, 9501 chars, sha256 c629a165a62664b7…
// DO NOT EDIT the body below; the harness loads it as-is.

/* BANNON_ISLAND_CONTENT v1.0.0 — runtime content over the decoded WWE 2K26 Island files
   (PR #226: 408 Orion files decoded — island.json + island/*.json: 16 story quests,
   40 named characters (32 via Play_ speaker slots + 7 referees via catalog + the
   player), 5,199 DCS nodes, 3,021 dialogue lines as slots, registries, rewards).
   Call ensure() first; getters return null/[] until loaded. A missing file is a clean
   false, never a throw.

   DIALOGUE WORDS: the DCS scene graphs name speakers and audio events (Play_ strings)
   but carry NO dialogue text — the words live in ENG_Orion.sdb (PR #227). dialogue(id)
   delegates to the SDB brick (BANNON_SDB2K26) when it is present and loaded; the
   DCS-node -> Orion-string-ID join itself is the SDB name-pass lane's follow-up, not
   this brick's. This brick never invents dialogue text.

   PATCHES: the God Within Island brick (PR #196) ships compact tables compiled from
   the pre-decode island.json — including Bannon stand-in quest objectives and one
   wrong faction (story 101A was assigned Anarchy by numeric order; the decoded DCS
   speakers — Cody Rhodes 87, Odette Beaumont 45, Stephanie McMahon 9 — prove
   Tradition). applyPatches() corrects the #196 brick's LIVE tables when it is
   present: 101A's faction, DCS metadata on matching quests, and decoded characters
   appended to its NPC list. It patches only what the decoded data proves, and it
   never touches save data. Idempotent: re-running reports 0 new patches.

   Kill switch: window.BANNON_ISLAND_CONTENT_ENABLED = false (brick loads but stays inert). */
window.BANNON_ISLAND_CONTENT = (function(){
  'use strict';
  var VERSION = '1.0.0';
  function enabled(){ return window.BANNON_ISLAND_CONTENT_ENABLED !== false; }

  var PATHS = {
    ISLAND: 'assets/data/godwithin/island.json',
    DIR: 'assets/data/godwithin/island/',
    FILES: ['characters.json', 'locations.json', 'quests-dcs.json',
            'registries.json', 'rewards-matches.json', 'public-guide.json']
  };

  var island = null;          /* island.json */
  var files = {};             /* file name -> parsed JSON (best-effort each) */
  var loadPromise = null;
  var patchReport = null;

  function fetchJson(url){
    if(typeof fetch !== 'function') return Promise.resolve(null);
    return fetch(url).then(function(r){ if(!r || !r.ok) return null; return r.json(); })
      .catch(function(){ return null; });
  }

  /* Load island.json + all island/*.json files. Returns Promise<boolean>. */
  function ensure(){
    if(!enabled()) return Promise.resolve(false);
    if(island) return Promise.resolve(true);
    if(loadPromise) return loadPromise;
    loadPromise = fetchJson(PATHS.ISLAND).then(function(json){
      if(!json){ loadPromise = null; return false; }
      island = json;
      var jobs = PATHS.FILES.map(function(f){
        return fetchJson(PATHS.DIR + f).then(function(data){
          if(data) files[f] = data;
        });
      });
      return Promise.all(jobs).then(function(){ return true; });
    });
    return loadPromise;
  }

  /* --- content getters (sync after ensure()) --- */
  function stories(){
    if(!island || !island.quests || !island.quests.stories) return [];
    return island.quests.stories.slice();
  }
  function quest(id){
    var all = stories();
    for(var i = 0; i < all.length; i++){ if(String(all[i].id) === String(id)) return all[i]; }
    return null;
  }
  function characters(){
    if(!files['characters.json'] || !files['characters.json'].characters) return [];
    var chars = files['characters.json'].characters;
    return Object.keys(chars).map(function(charId){
      return { charId: charId, name: chars[charId].name, evidence: chars[charId].evidence };
    });
  }
  function character(charId){
    if(!files['characters.json'] || !files['characters.json'].characters) return null;
    var c = files['characters.json'].characters[String(charId)];
    return c ? { charId: String(charId), name: c.name, evidence: c.evidence } : null;
  }
  function locations(){
    if(!files['locations.json']) return null;
    return files['locations.json'];
  }
  function questsDcs(){
    if(!files['quests-dcs.json']) return null;
    return files['quests-dcs.json'];
  }
  function registries(){
    if(!files['registries.json']) return null;
    return files['registries.json'];
  }
  function rewards(){
    if(!files['rewards-matches.json']) return null;
    return files['rewards-matches.json'];
  }
  function guide(){
    if(!files['public-guide.json']) return null;
    return files['public-guide.json'];
  }
  function counts(){
    return (island && island.counts) ? island.counts : null;
  }

  /* Island dialogue words, via the SDB brick's Orion table (async). */
  function dialogue(id){
    try{
      var sdb = window.BANNON_SDB2K26;
      if(!sdb) return Promise.resolve({ ok: false, reason: 'sdb-brick-missing', text: null });
      return sdb.ensure('ENG_ORION').then(function(loaded){
        if(!loaded) return { ok: false, reason: 'orion-not-loaded', text: null };
        var text = sdb.getOrion(id);
        return text
          ? { ok: true, reason: null, text: text }
          : { ok: false, reason: 'id-not-found', text: null };
      });
    }catch(e){
      return Promise.resolve({ ok: false, reason: 'error', text: null });
    }
  }

  /* --- patches onto the PR #196 Island brick's live tables --- */
  function islandBrick(){
    try{ return window.BANNON_GODWITHIN_ISLAND || null; }catch(e){ return null; }
  }

  function applyPatches(){
    var applied = [], skipped = [];
    var brick = islandBrick();
    if(!brick){
      patchReport = { applied: applied, skipped: ['island-brick-missing'], at: new Date().toISOString() };
      return patchReport;
    }
    if(!island){
      patchReport = { applied: applied, skipped: ['content-not-loaded'], at: new Date().toISOString() };
      return patchReport;
    }
    var data = null;
    try{ data = brick.data || null; }catch(e){ data = null; }
    if(!data){
      patchReport = { applied: applied, skipped: ['island-brick-has-no-data'], at: new Date().toISOString() };
      return patchReport;
    }

    /* (a) Story 101A faction: Anarchy (v1 guess) -> Tradition (DCS speakers prove it). */
    var q101 = quest('101A');
    if(data.quests && q101){
      for(var i = 0; i < data.quests.length; i++){
        if(String(data.quests[i].id) === '101A'){
          if(data.quests[i].faction === 'tradition'){
            skipped.push('101A-faction-already-tradition');
          } else {
            data.quests[i].faction = 'tradition';
            data.quests[i].factionEvidence = q101.faction_evidence || 'DCS speakers (decoded)';
            applied.push('101A-faction-anarchy->tradition');
          }
          break;
        }
      }
    }

    /* (b) DCS metadata onto matching quests (counts + top speakers — no invented text). */
    if(data.quests){
      var all = stories();
      for(var j = 0; j < all.length; j++){
        var story = all[j];
        if(!story.dcs) continue;
        for(var k = 0; k < data.quests.length; k++){
          if(String(data.quests[k].id) === String(story.id)){
            if(!data.quests[k].dcs){
              data.quests[k].dcs = story.dcs;
              applied.push('quest-' + story.id + '-dcs-metadata');
            } else {
              skipped.push('quest-' + story.id + '-dcs-already-present');
            }
            break;
          }
        }
      }
    }

    /* (c) Decoded characters appended to the NPC list (new names only; the player
       charId 2000 is the player, not an NPC — excluded). */
    if(data.npcs){
      var have = {};
      for(var m = 0; m < data.npcs.length; m++){
        if(data.npcs[m] && data.npcs[m].name) have[data.npcs[m].name] = true;
      }
      var chars = characters();
      var added = 0;
      for(var n = 0; n < chars.length; n++){
        if(chars[n].charId === '2000') continue;
        if(have[chars[n].name]) continue;
        data.npcs.push({
          name: chars[n].name, charId: chars[n].charId,
          source: 'decoded-2k26', evidence: chars[n].evidence
        });
        have[chars[n].name] = true;
        added++;
      }
      if(added) applied.push('npcs-extended-+' + added);
      else skipped.push('npcs-already-extended');
    }

    patchReport = { applied: applied, skipped: skipped, at: new Date().toISOString() };
    return patchReport;
  }
  function patches(){ return patchReport; }

  function status(){
    return {
      version: VERSION, enabled: enabled(),
      loaded: !!island,
      filesLoaded: Object.keys(files),
      filesMissing: PATHS.FILES.filter(function(f){ return !files[f]; }),
      stories: stories().length,
      characters: characters().length,
      counts: counts(),
      islandBrick: !!islandBrick(),
      patches: patchReport
    };
  }

  try{ if(window.console && window.console.log) console.log('%c[BANNON_ISLAND_CONTENT] v' + VERSION + ' — decoded Island content (lazy; BANNON_ISLAND_CONTENT.ensure())', 'color:#ffd23f'); }catch(e){}
  return {
    VERSION: VERSION, enabled: enabled, PATHS: PATHS,
    ensure: ensure,
    stories: stories, quest: quest,
    characters: characters, character: character,
    locations: locations, questsDcs: questsDcs,
    registries: registries, rewards: rewards, guide: guide, counts: counts,
    dialogue: dialogue,
    applyPatches: applyPatches, patches: patches,
    status: status
  };
})();
// === BANNON_ISLAND_CONTENT — END ===
