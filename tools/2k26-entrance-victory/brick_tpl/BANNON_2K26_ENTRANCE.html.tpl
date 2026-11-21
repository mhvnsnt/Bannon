<!-- BANNON · 2K26 ENTRANCE v2 — WWE 2K26 Create-An-Entrance, wired 100% of what's decoded (2026-11-20, bolt-in stream 4)
     APPEND-ONLY brick: replaces the v1 brick's data (same window.BANNON_2K26_ENTRANCE API, extended).
     Real data: 80 CaeAdvanced motions (clips/durations/event counts, PR #169) with full timelines
     (beats + camera cuts + pyro cues from the real event counts); 631 per-wrestler entrance
     assignments + 304 team entrances (EntranceListData.jsfb, Aurora schema); 302 superstar tron
     setups (ent_XXXX movie keys); 225 titantrons; 1,179 real light-chase numbers; 331 superstar
     pyro FX groups (375 FX files incl. variants); 899 community entrance names (SmackDown Hotel — menu order, NO id join yet).
     Honest marks: camera-cut TIMES + pyro-cue TIMES are procedural placement from real counts
     (marked per cue) until .clips keyframes + event frames are extracted; only motion 6291 is
     named (Bianca Belair, from its clip name) until SDB text lands (nameString ids recorded).
     Player: BANNON_2K26_ENTRANCE.play(fighter) runs the timeline with a visible stage overlay
     (beat, camera shot, pyro flash, lighting chase) and calls BANNON_TRON / BANNON_JUKEBOX /
     BANNON_ENTRANCE hooks when present. Generative composer: .compose(opts) builds NEW entrances
     from real parts (see tools/2k26-entrance-victory/composer-core.js). Kill switch:
     BANNON_2K26_ENTRANCE.setEnabled(false) (localStorage 'bannon_2k26_entrance').
     Full data: assets/creation/wwe2k26-entrance-*.json. Status: BANNON_2K26_ENTRANCE.status(). -->
<script>
(function(){
'use strict';
/* __DATA_JSON__ */
/* __COMPOSER_CORE__ */
var C = window.BANNON_2K26_COMPOSER_CORE;

var LS_STORE = 'bannon_2k26_entrance';
var ASSIGN_STORE = 'bannon_2k26_entrance_assign';
var GEN_STORE = 'bannon_2k26_entrance_generated';
var enabled = true;
try{ enabled = window.localStorage.getItem(LS_STORE) !== '0'; }catch(e){}

var MOTIONS = {};
DATA.motions.forEach(function(m){ MOTIONS[m[0]] = { id:m[0], seconds:m[1], body:m[2], named:m[3]||null, camCuts:m[4], rEvents:m[5] }; });
var TITAN = {};
DATA.titantrons.forEach(function(t){ TITAN[t[0]] = { charId:t[0], name:t[1], years:t[2] }; });
/* assignments: [id, motion, title, mitb, doubleTitle, music, gfx] keyed by entrance id */
var ASSIGN = {};
DATA.assignments.forEach(function(a){ ASSIGN[a[0]] = { id:a[0], motion:a[1], title:a[2], mitb:a[3], doubleTitle:a[4], music:a[5], gfx:a[6] }; });
/* victory link: wrestlerId -> [victoryFace, victoryHeel, titleFace, titleHeel] (compact; full file in assets) */
var VICT = {};
DATA.victory.forEach(function(v){ VICT[v[0]] = { face:v[1], heel:v[2], titleFace:v[3], titleHeel:v[4] }; });
var TRONSETUP = {};
var TRONTAG = {};
DATA.tronSetup.forEach(function(t){
  if(t[2] === 'tag') TRONTAG[t[0]] = { teamId:t[0], key:t[1] };
  else TRONSETUP[t[0]] = { charId:t[0], key:t[1] };
});

function loadJSON(k, dflt){ try{ var v = JSON.parse(window.localStorage.getItem(k) || 'null'); return v == null ? dflt : v; }catch(e){ return dflt; } }
function saveJSON(k, v){ try{ window.localStorage.setItem(k, JSON.stringify(v)); }catch(e){} }
function fighterKeys(f){
  if(!f) return [];
  if(typeof f === 'string') return [f];
  var keys = [];
  ['charId2k26','charId','wrestlerId','id','slug','name'].forEach(function(k){
    if(f[k] !== undefined && f[k] !== null && keys.indexOf(f[k]) < 0) keys.push(f[k]);
  });
  return keys;
}
function fighterKey(f){ var ks = fighterKeys(f); return ks.length ? ks[0] : null; }

/* Real per-wrestler entrance assignment (EntranceListData section 8), else user pick, else null. */
function assignmentFor(f){
  var ks = fighterKeys(f);
  for(var i = 0; i < ks.length; i++){
    var a = ASSIGN[ks[i]];
    if(a) return a;
  }
  return null;
}
function motionFor(f){
  var picks = loadJSON(ASSIGN_STORE, {});
  var ks = fighterKeys(f);
  for(var i = 0; i < ks.length; i++){
    if(picks[ks[i]] && MOTIONS[picks[ks[i]]]) return MOTIONS[picks[ks[i]]];
  }
  var a = assignmentFor(f);
  if(a && a.motion && MOTIONS[a.motion]) return MOTIONS[a.motion];
  return null;
}
function timeline(motionId){
  var m = MOTIONS[motionId]; if(!m) return null;
  var total = m.seconds;
  return { motionId:m.id, body:m.body, named:m.named, seconds:total,
    beats: C.beats(total),
    camera: C.cameraCuts(total, Math.max(1, m.camCuts || 4), 'hero', 'm' + m.id),
    pyro: C.pyroCues(total, Math.max(1, m.rEvents || 2), 'hero', 'm' + m.id),
    lighting: { chase: null, note: 'pick a chase (0-9999, gaps) or let the composer pick one' } };
}

/* ---- player: runs a timeline with a visible stage overlay ---- */
var player = null;
function ensureOverlay(){
  var ov = document.getElementById('k26-player');
  if(ov) return ov;
  ov = document.createElement('div');
  ov.id = 'k26-player';
  ov.style.cssText = 'position:fixed;left:0;right:0;bottom:0;z-index:9998;background:rgba(10,10,16,.92);color:#eee;font-family:system-ui,sans-serif;border-top:2px solid #c9a227;padding:10px 12px;';
  ov.innerHTML =
    '<div style="display:flex;justify-content:space-between;align-items:center"><b id="k26p-title" style="color:#ffd700">Entrance</b>' +
    '<button id="k26p-stop" style="padding:4px 12px;background:#333;color:#fff;border:0;border-radius:6px">Stop</button></div>' +
    '<div id="k26p-progress" style="height:6px;background:#333;border-radius:3px;margin:8px 0"><div id="k26p-bar" style="height:6px;width:0%;background:#c9a227;border-radius:3px"></div></div>' +
    '<div id="k26p-beat" style="font-size:13px"></div>' +
    '<div id="k26p-cam" style="font-size:13px;color:#9fd8ff"></div>' +
    '<div id="k26p-pyro" style="font-size:13px;color:#ffb347;min-height:18px"></div>' +
    '<div id="k26p-light" style="font-size:13px;color:#b79cff"></div>' +
    '<div id="k26p-tron" style="font-size:12px;color:#aaa"></div>';
  document.body.appendChild(ov);
  document.getElementById('k26p-stop').addEventListener('click', stopPlayer);
  return ov;
}
function stopPlayer(){
  if(player && player.timer) clearInterval(player.timer);
  player = null;
  var ov = document.getElementById('k26-player');
  if(ov) ov.remove();
}
function play(fighter, opts){
  opts = opts || {};
  if(!enabled) return null;
  stopPlayer();
  var m = opts.motionId ? MOTIONS[opts.motionId] : motionFor(fighter);
  if(!m) m = MOTIONS[6291] || MOTIONS[Object.keys(MOTIONS)[0]];
  var tl = timeline(m.id);
  var a = assignmentFor(fighter);
  var cid = (fighter && (fighter.charId2k26 || fighter.charId || fighter.wrestlerId)) || null;
  var tron = (cid && TRONSETUP[cid]) ? TRONSETUP[cid].key : null;
  var titan = (cid && TITAN[cid]) ? TITAN[cid].name : null;
  var chase = (opts.chase != null) ? opts.chase : (DATA.chases[Math.floor(Math.random() * DATA.chases.length)]);
  var name = (fighter && (fighter.name || fighter.slug)) || ('Motion ' + m.id);
  var ov = ensureOverlay();
  document.getElementById('k26p-title').textContent = 'Entrance — ' + name + (m.named ? ' (' + m.named.replace(/_/g, ' ') + ')' : ' (Motion ' + m.id + ')');
  document.getElementById('k26p-tron').textContent = 'Titantron: ' + (titan || tron || '—') + (tron ? ' · movie ' + tron : '') + ' · Music ID: ' + ((a && a.music) || '—') + ' · GFX: ' + ((a && a.gfx) || '—');
  /* drive the real game hooks when present */
  try{
    if(window.BANNON_TRON && typeof window.BANNON_TRON.entrance === 'function') window.BANNON_TRON.entrance(fighter, { motionId:m.id, seconds:m.seconds, body:m.body });
    if(titan && window.BANNON_TRON && typeof window.BANNON_TRON.set === 'function') window.BANNON_TRON.set(titan, { titantron: titan });
    if(window.BANNON_JUKEBOX && typeof window.BANNON_JUKEBOX.playEntrance === 'function') window.BANNON_JUKEBOX.playEntrance(fighter);
  }catch(e){}
  var t0 = Date.now();
  var camIdx = -1, pyroIdx = -1;
  var st = { fighter: name, motionId: m.id, seconds: tl.seconds, t: 0, beat: 'walkout', camera: '', pyroFired: 0, chase: chase, playing: true };
  player = { state: st, timer: null, stop: stopPlayer };
  function tick(){
    var t = (Date.now() - t0) / 1000;
    st.t = +t.toFixed(1);
    if(t >= tl.seconds){ document.getElementById('k26p-beat').textContent = 'Done — ' + tl.seconds + 's'; st.playing = false; stopPlayer(); return; }
    var beat = tl.beats[0].name;
    for(var i = 0; i < tl.beats.length; i++){ if(t >= tl.beats[i].start && t < tl.beats[i].end) beat = tl.beats[i].name; }
    st.beat = beat;
    var ci = 0;
    for(var j = 0; j < tl.camera.length; j++){ if(t >= tl.camera[j].t) ci = j; }
    if(ci !== camIdx){
      camIdx = ci; st.camera = tl.camera[ci].shot;
      document.getElementById('k26p-cam').textContent = 'Camera: ' + tl.camera[ci].shot + ' (cut ' + (ci + 1) + '/' + tl.camera.length + ', procedural placement)';
      try{ if(window.BANNON_CAMERA && typeof window.BANNON_CAMERA.cut === 'function') window.BANNON_CAMERA.cut(tl.camera[ci].shot); }catch(e){}
    }
    var pi = -1;
    for(var k = 0; k < tl.pyro.length; k++){ if(t >= tl.pyro[k].t) pi = k; }
    if(pi !== pyroIdx && pi >= 0){
      pyroIdx = pi; st.pyroFired++;
      var el = document.getElementById('k26p-pyro');
      el.textContent = 'PYRO: ' + tl.pyro[pi].effect + ' — superstar FX' + (cid ? ' group ' + String(cid).padStart(4, '0') : '') + ' (cue ' + (pi + 1) + '/' + tl.pyro.length + ', procedural placement)';
      el.style.background = '#ffb347'; el.style.color = '#000';
      setTimeout(function(){ el.style.background = ''; el.style.color = '#ffb347'; }, 700);
      try{ if(window.BANNON_PYRO && typeof window.BANNON_PYRO.fire === 'function') window.BANNON_PYRO.fire(tl.pyro[pi].effect, cid); }catch(e){}
    }
    document.getElementById('k26p-beat').textContent = 'Beat: ' + beat + ' — ' + st.t + 's / ' + tl.seconds + 's';
    document.getElementById('k26p-light').textContent = 'Lighting: chase ' + chase + ' (1,179 real chases) · pattern Sweep';
    document.getElementById('k26p-bar').style.width = Math.min(100, (t / tl.seconds) * 100) + '%';
  }
  player.timer = setInterval(tick, 100);
  tick();
  return player;
}

/* ---- generative composer (new entrances from real parts) ---- */
function compose(opts){
  var parts = { motions: DATA.motions.map(function(mm){ return { id:mm[0], seconds:mm[1], body:mm[2], named:mm[3]||null, camCuts:mm[4], rEvents:mm[5] }; }),
    chases: DATA.chases, pyroGroups: DATA.pyroGroups, titantrons: TITAN };
  var ent = C.composeEntrance(opts || {}, parts);
  var gen = loadJSON(GEN_STORE, []);
  gen.push(ent);
  saveJSON(GEN_STORE, gen);
  return ent;
}
function generated(){ return loadJSON(GEN_STORE, []); }

/* ---- hooks into the existing entrance system (wrap, never replace) ---- */
function installHooks(){
  try{
    if(window.BANNON_ENTRANCE && typeof window.BANNON_ENTRANCE.play === 'function' && !window.BANNON_ENTRANCE.__k26wrapped){
      var orig = window.BANNON_ENTRANCE.play;
      window.BANNON_ENTRANCE.play = function(f){
        var r = orig.apply(this, arguments);
        try{
          if(!enabled) return r;
          var m = motionFor(f);
          if(m && window.BANNON_TRON && typeof window.BANNON_TRON.entrance === 'function'){
            window.BANNON_TRON.entrance(f, { motionId:m.id, seconds:m.seconds, body:m.body });
          }
          var cid = (f && (f.charId2k26 || f.charId)) || null;
          if(cid && TITAN[cid] && window.BANNON_TRON && typeof window.BANNON_TRON.set === 'function'){
            window.BANNON_TRON.set(TITAN[cid].name, { titantron: TITAN[cid].name });
          }
          if(window.BANNON_JUKEBOX && typeof window.BANNON_JUKEBOX.playEntrance === 'function'){
            window.BANNON_JUKEBOX.playEntrance(f);
          }
        }catch(e){}
        return r;
      };
      window.BANNON_ENTRANCE.__k26wrapped = true;
    }
  }catch(e){}
}
installHooks();
if(document.readyState === 'loading'){ document.addEventListener('DOMContentLoaded', installHooks); }
try{ setTimeout(installHooks, 1500); }catch(e){}

/* ---- editor (menu-only panel; opens on explicit user action) ---- */
function openEditor(fighter){
  if(!enabled) return null;
  var existing = document.getElementById('k26-entrance-editor');
  if(existing) existing.remove();
  var m = motionFor(fighter);
  var a = assignmentFor(fighter);
  var panel = document.createElement('div');
  panel.id = 'k26-entrance-editor';
  panel.style.cssText = 'position:fixed;inset:8% 6%;z-index:9999;background:#0d0d12;color:#eee;font-family:system-ui,sans-serif;border:2px solid #c9a227;border-radius:12px;padding:18px;overflow:auto;';
  var motionOpts = DATA.motions.map(function(mm){
    var label = 'Motion ' + mm[0] + ' — ' + mm[1] + 's' + (mm[3] ? ' — ' + mm[3].replace(/_/g,' ') : '') + ' · ' + mm[4] + ' camera cuts';
    return '<option value="'+mm[0]+'"'+((m && m.id===mm[0])?' selected':'')+'>'+label+'</option>';
  }).join('');
  panel.innerHTML =
    '<h2 style="margin:0 0 4px;color:#ffd700">Create-An-Entrance — WWE 2K26</h2>' +
    '<p style="margin:0 0 12px;color:#aaa;font-size:13px">80 real 2K26 entrance motions · 631 per-wrestler assignments · 225 titantrons · ' + DATA.chases.length + ' light chases · ' + DATA.pyroGroups.length + ' pyro FX groups · 899 community names (unjoined — SDB pending). ' +
    (a ? 'Real assignment: motion ' + a.motion + ' · title ' + a.title + ' · MITB ' + a.mitb + ' · music ' + a.music + ' · GFX ' + a.gfx + '. ' : 'No real assignment for this fighter — pick a motion.') +
    ' Camera-cut times + pyro times are procedural placement from real event counts until .clips keyframes land.</p>' +
    '<label style="display:block;margin:8px 0">Entrance motion<br><select id="k26e-motion" style="width:100%;padding:8px;background:#222;color:#fff">' + motionOpts + '</select></label>' +
    '<label style="display:block;margin:8px 0">Light show chase<br><input id="k26e-chase" type="number" min="0" max="9999" value="1" style="width:100%;padding:8px;background:#222;color:#fff"></label>' +
    '<div id="k26e-tl" style="margin:12px 0;padding:10px;background:#181820;border-radius:8px;font-size:13px"></div>' +
    '<button id="k26e-play" style="padding:10px 18px;background:#c9a227;color:#000;border:0;border-radius:8px;font-weight:700">Play entrance</button> ' +
    '<button id="k26e-gen" style="padding:10px 18px;background:#4a7c59;color:#fff;border:0;border-radius:8px;font-weight:700">Generate new entrance</button> ' +
    '<button id="k26e-save" style="padding:10px 18px;background:#c9a227;color:#000;border:0;border-radius:8px;font-weight:700">Save pick</button> ' +
    '<button id="k26e-close" style="padding:10px 18px;background:#333;color:#fff;border:0;border-radius:8px">Close</button>' +
    '<div id="k26e-genout" style="margin:12px 0;font-size:13px;color:#9fd8ff"></div>';
  document.body.appendChild(panel);
  function showTl(){
    var mm = MOTIONS[+document.getElementById('k26e-motion').value];
    var tl = mm ? timeline(mm.id) : null;
    document.getElementById('k26e-tl').textContent = tl
      ? ('Timeline: ' + tl.seconds + 's — walk-out 0–' + tl.beats[0].end + 's, ring-in ' + tl.beats[1].start + '–' + tl.beats[1].end + 's, pose ' + tl.beats[2].start + '–' + tl.beats[2].end + 's. Body: ' + tl.body + '. Camera cuts: ' + tl.camera.length + ' (real count). Pyro cues: ' + tl.pyro.length + ' (real count).')
      : 'No motion selected.';
  }
  document.getElementById('k26e-motion').addEventListener('change', showTl);
  showTl();
  document.getElementById('k26e-close').addEventListener('click', function(){ panel.remove(); });
  document.getElementById('k26e-play').addEventListener('click', function(){
    var mid = +document.getElementById('k26e-motion').value;
    var ch = +document.getElementById('k26e-chase').value;
    panel.remove();
    play(fighter, { motionId: mid, chase: ch });
  });
  document.getElementById('k26e-gen').addEventListener('click', function(){
    var ent = compose({ motionId: +document.getElementById('k26e-motion').value, seed: 'gen-' + Date.now() });
    document.getElementById('k26e-genout').textContent = 'Generated: ' + ent.name + ' — ' + ent.seconds + 's, ' + ent.camera.length + ' camera cuts, ' + ent.pyro.length + ' pyro cues, chase ' + ent.lighting.chase + '. Saved to your generated entrances.';
  });
  document.getElementById('k26e-save').addEventListener('click', function(){
    var picks = loadJSON(ASSIGN_STORE, {}), k = fighterKey(fighter);
    if(k){ picks[k] = +document.getElementById('k26e-motion').value; saveJSON(ASSIGN_STORE, picks); }
    panel.remove();
  });
  return panel;
}
try{
  if(window.BANNON_ENTRANCE_EDITOR && !window.BANNON_ENTRANCE_EDITOR.open2K26){
    window.BANNON_ENTRANCE_EDITOR.open2K26 = openEditor;
  }
}catch(e){}

window.BANNON_2K26_ENTRANCE = {
  version: '2.0.0',
  motions: function(){ return DATA.motions.map(function(mm){ return MOTIONS[mm[0]]; }); },
  getMotion: function(id){ return MOTIONS[id] || null; },
  titantronFor: function(charId){ return TITAN[charId] || null; },
  titantronCount: DATA.titantrons.length,
  assignmentFor: assignmentFor,
  victoryFor: function(wrestlerId){ return VICT[wrestlerId] || null; },
  tronSetupFor: function(charId){ return TRONSETUP[charId] || null; },
  tronTagFor: function(teamId){ return TRONTAG[teamId] || null; },
  chaseCount: DATA.chases.length,
  chases: function(){ return DATA.chases.slice(); },
  pyroGroups: function(){ return DATA.pyroGroups.slice(); },
  motionFor: motionFor,
  assign: function(fighter, motionId){
    var picks = loadJSON(ASSIGN_STORE, {}), k = fighterKey(fighter);
    if(!k || !MOTIONS[motionId]) return false;
    picks[k] = motionId; saveJSON(ASSIGN_STORE, picks); return true;
  },
  timeline: timeline,
  play: play,
  stop: stopPlayer,
  playerState: function(){ return player ? player.state : null; },
  compose: compose,
  generated: generated,
  openEditor: openEditor,
  isEnabled: function(){ return enabled; },
  setEnabled: function(v){
    enabled = !!v;
    try{ window.localStorage.setItem(LS_STORE, enabled ? '1' : '0'); }catch(e){}
    if(!enabled) stopPlayer();
  },
  status: function(){
    return { version:'2.0.0', enabled:enabled, motions:DATA.motions.length,
      namedMotions:DATA.motions.filter(function(mm){ return !!mm[3]; }).length,
      assignments:DATA.assignments.length, teamEntrances:DATA.teamEntrances,
      victoryRows:DATA.victory.length, tronSetups:DATA.tronSetup.length,
      titantrons:DATA.titantrons.length, chases:DATA.chases.length,
      pyroGroups:DATA.pyroGroups.length, communityNames:DATA.communityNames,
      generatedEntrances:generated().length,
      hooks:{ entrance:!!(window.BANNON_ENTRANCE && window.BANNON_ENTRANCE.__k26wrapped),
              tron:!!window.BANNON_TRON, jukebox:!!window.BANNON_JUKEBOX,
              editor:!!(window.BANNON_ENTRANCE_EDITOR && window.BANNON_ENTRANCE_EDITOR.open2K26) } };
  }
};
try{ console.log('%c[BANNON_2K26_ENTRANCE v2] live — 80 motions + 631 assignments + 606 victories + 302 tron setups + 1,179 chases', 'color:#ffd700'); }catch(e){}
})();
</script>
