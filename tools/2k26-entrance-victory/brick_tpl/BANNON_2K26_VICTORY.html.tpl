<!-- BANNON · 2K26 VICTORY — WWE 2K26 Create-A-Victory, wired from the real VictoryListData (2026-11-20, bolt-in stream 4)
     APPEND-ONLY brick: 606 per-wrestler victory rows (VictoryListData.jsfb, Aurora 2K26 schema):
     victoryFace / victoryHeel / titleFace / titleHeel / doubleTitle motion ids + nameString SDB ids.
     Victory motions overlap the 80 decoded CaeAdvanced motions (19 face / 17 heel / 13 title in
     the decoded set) — those play at their REAL durations; other victory motions play at an
     estimated 15s, marked as estimated until their .adefs are decoded. Camera cuts are procedural
     (4 cuts, marked) until .clips keyframes land. Pyro fires the winner's superstar FX group.
     Generative composer: .compose(opts) builds NEW victory scenes from real parts.
     Kill switch: BANNON_2K26_VICTORY.setEnabled(false) (localStorage 'bannon_2k26_victory').
     Full data: assets/creation/wwe2k26-victory-registry.json. Status: BANNON_2K26_VICTORY.status(). -->
<script>
(function(){
'use strict';
/* __DATA_JSON__ */
/* __COMPOSER_CORE__ */
var C = window.BANNON_2K26_COMPOSER_CORE;

var LS_STORE = 'bannon_2k26_victory';
var GEN_STORE = 'bannon_2k26_victory_generated';
var enabled = true;
try{ enabled = window.localStorage.getItem(LS_STORE) !== '0'; }catch(e){}

/* rows: [wrestlerId, victoryFace, victoryHeel, titleFace, titleHeel, doubleTitle] */
var VICT = {};
DATA.rows.forEach(function(r){ VICT[r[0]] = { wrestlerId:r[0], face:r[1], heel:r[2], titleFace:r[3], titleHeel:r[4], doubleTitle:r[5] }; });
/* decoded motion durations (the 80 CaeAdvanced motions): id -> seconds */
var DUR = {};
DATA.durations.forEach(function(d){ DUR[d[0]] = d[1]; });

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
function victoryFor(f){
  var ks = fighterKeys(f);
  for(var i = 0; i < ks.length; i++){ if(VICT[ks[i]]) return VICT[ks[i]]; }
  return null;
}
function motionFor(v, opts){
  if(!v) return null;
  opts = opts || {};
  if(opts.title && opts.heel && v.titleHeel) return v.titleHeel;
  if(opts.title && v.titleFace) return v.titleFace;
  if(opts.heel && v.heel) return v.heel;
  return v.face;
}

/* ---- player: runs a victory scene with a visible overlay ---- */
var player = null;
function ensureOverlay(){
  var ov = document.getElementById('k26-victory-player');
  if(ov) return ov;
  ov = document.createElement('div');
  ov.id = 'k26-victory-player';
  ov.style.cssText = 'position:fixed;left:0;right:0;bottom:0;z-index:9998;background:rgba(10,10,16,.92);color:#eee;font-family:system-ui,sans-serif;border-top:2px solid #c9a227;padding:10px 12px;';
  ov.innerHTML =
    '<div style="display:flex;justify-content:space-between;align-items:center"><b id="k26v-title" style="color:#ffd700">Victory</b>' +
    '<button id="k26v-stop" style="padding:4px 12px;background:#333;color:#fff;border:0;border-radius:6px">Stop</button></div>' +
    '<div id="k26v-progress" style="height:6px;background:#333;border-radius:3px;margin:8px 0"><div id="k26v-bar" style="height:6px;width:0%;background:#c9a227;border-radius:3px"></div></div>' +
    '<div id="k26v-scene" style="font-size:13px"></div>' +
    '<div id="k26v-cam" style="font-size:13px;color:#9fd8ff"></div>' +
    '<div id="k26v-pyro" style="font-size:13px;color:#ffb347;min-height:18px"></div>' +
    '<div id="k26v-crowd" style="font-size:13px;color:#b79cff"></div>';
  document.body.appendChild(ov);
  document.getElementById('k26v-stop').addEventListener('click', stopPlayer);
  return ov;
}
function stopPlayer(){
  if(player && player.timer) clearInterval(player.timer);
  player = null;
  var ov = document.getElementById('k26-victory-player');
  if(ov) ov.remove();
}
function play(winner, opts){
  opts = opts || {};
  if(!enabled) return null;
  stopPlayer();
  var v = victoryFor(winner);
  var motionId = opts.motionId || motionFor(v, opts);
  var seconds = DUR[motionId];
  var estimated = false;
  if(seconds == null){ seconds = 15; estimated = true; }
  var name = (winner && (winner.name || winner.slug)) || ('Wrestler ' + (v ? v.wrestlerId : '?'));
  var crowd = opts.crowd || (opts.heel ? 'boo' : 'cheer');
  var camera = C.cameraCuts(seconds, 4, opts.title ? 'champion' : 'hero', 'v' + (motionId || 0));
  var pyro = (opts.pyro === false) ? [] : C.pyroCues(seconds, 3, opts.title ? 'champion' : 'hero', 'v' + (motionId || 0));
  var ov = ensureOverlay();
  document.getElementById('k26v-title').textContent = 'Victory — ' + name + (opts.title ? ' (Champion)' : '');
  document.getElementById('k26v-crowd').textContent = 'Crowd: ' + crowd + ' · Music ID: ' + ((v && v.doubleTitle) || '—') + (estimated ? ' · Duration estimated 15s (motion ' + motionId + ' not decoded yet)' : ' · Real duration ' + seconds + 's (motion ' + motionId + ')');
  try{
    if(window.BANNON_JUKEBOX && typeof window.BANNON_JUKEBOX.playVictory === 'function') window.BANNON_JUKEBOX.playVictory(winner);
    if(window.BANNON_TRON && typeof window.BANNON_TRON.victory === 'function') window.BANNON_TRON.victory(winner, { motionId: motionId });
  }catch(e){}
  var t0 = Date.now();
  var camIdx = -1, pyroIdx = -1;
  var st = { winner: name, motionId: motionId, seconds: seconds, estimated: estimated, t: 0, camera: '', pyroFired: 0, crowd: crowd, playing: true };
  player = { state: st, timer: null, stop: stopPlayer };
  function tick(){
    var t = (Date.now() - t0) / 1000;
    st.t = +t.toFixed(1);
    if(t >= seconds){ document.getElementById('k26v-scene').textContent = 'Done — ' + seconds + 's'; st.playing = false; stopPlayer(); return; }
    var ci = 0;
    for(var j = 0; j < camera.length; j++){ if(t >= camera[j].t) ci = j; }
    if(ci !== camIdx){
      camIdx = ci; st.camera = camera[ci].shot;
      document.getElementById('k26v-cam').textContent = 'Camera: ' + camera[ci].shot + ' (cut ' + (ci + 1) + '/' + camera.length + ', procedural placement)';
      try{ if(window.BANNON_CAMERA && typeof window.BANNON_CAMERA.cut === 'function') window.BANNON_CAMERA.cut(camera[ci].shot); }catch(e){}
    }
    var pi = -1;
    for(var k = 0; k < pyro.length; k++){ if(t >= pyro[k].t) pi = k; }
    if(pi !== pyroIdx && pi >= 0){
      pyroIdx = pi; st.pyroFired++;
      var el = document.getElementById('k26v-pyro');
      el.textContent = 'PYRO: ' + pyro[pi].effect + ' (cue ' + (pi + 1) + '/' + pyro.length + ', procedural placement)';
      el.style.background = '#ffb347'; el.style.color = '#000';
      setTimeout(function(){ el.style.background = ''; el.style.color = '#ffb347'; }, 700);
      try{ if(window.BANNON_PYRO && typeof window.BANNON_PYRO.fire === 'function') window.BANNON_PYRO.fire(pyro[pi].effect, v ? v.wrestlerId : null); }catch(e){}
    }
    document.getElementById('k26v-scene').textContent = 'Scene: ' + (opts.sceneType || 'singles') + ' · Motion ' + motionId + ' · ' + st.t + 's / ' + seconds + 's';
    document.getElementById('k26v-bar').style.width = Math.min(100, (t / seconds) * 100) + '%';
  }
  player.timer = setInterval(tick, 100);
  tick();
  return player;
}

function compose(opts){
  var scene = C.composeVictory(opts || {}, {});
  var gen = loadJSON(GEN_STORE, []);
  gen.push(scene);
  saveJSON(GEN_STORE, gen);
  return scene;
}
function generated(){ return loadJSON(GEN_STORE, []); }

function openEditor(winner){
  if(!enabled) return null;
  var existing = document.getElementById('k26-victory-editor');
  if(existing) existing.remove();
  var v = victoryFor(winner);
  var panel = document.createElement('div');
  panel.id = 'k26-victory-editor';
  panel.style.cssText = 'position:fixed;inset:8% 6%;z-index:9999;background:#0d0d12;color:#eee;font-family:system-ui,sans-serif;border:2px solid #c9a227;border-radius:12px;padding:18px;overflow:auto;';
  panel.innerHTML =
    '<h2 style="margin:0 0 4px;color:#ffd700">Create-A-Victory — WWE 2K26</h2>' +
    '<p style="margin:0 0 12px;color:#aaa;font-size:13px">606 real per-wrestler victory rows (VictoryListData.jsfb). ' +
    (v ? ('Real victory: face ' + v.face + ' · heel ' + v.heel + ' · title face ' + v.titleFace + ' · title heel ' + v.titleHeel + '.') : 'No real victory row for this fighter — pick a motion.') +
    ' Motions in the 80 decoded set play at real durations; others are estimated 15s until decoded.</p>' +
    '<label style="display:block;margin:8px 0">Victory motion<br><input id="k26v-motion" type="number" value="' + (v ? v.face : 6229) + '" style="width:100%;padding:8px;background:#222;color:#fff"></label>' +
    '<label style="display:block;margin:8px 0"><input id="k26v-title" type="checkbox"> Title victory (champion)</label>' +
    '<label style="display:block;margin:8px 0"><input id="k26v-heel" type="checkbox"> Heel (crowd boos)</label>' +
    '<button id="k26v-play" style="padding:10px 18px;background:#c9a227;color:#000;border:0;border-radius:8px;font-weight:700">Play victory</button> ' +
    '<button id="k26v-gen" style="padding:10px 18px;background:#4a7c59;color:#fff;border:0;border-radius:8px;font-weight:700">Generate new victory</button> ' +
    '<button id="k26v-close" style="padding:10px 18px;background:#333;color:#fff;border:0;border-radius:8px">Close</button>' +
    '<div id="k26v-genout" style="margin:12px 0;font-size:13px;color:#9fd8ff"></div>';
  document.body.appendChild(panel);
  document.getElementById('k26v-close').addEventListener('click', function(){ panel.remove(); });
  document.getElementById('k26v-play').addEventListener('click', function(){
    var mid = +document.getElementById('k26v-motion').value;
    var title = document.getElementById('k26v-title').checked;
    var heel = document.getElementById('k26v-heel').checked;
    panel.remove();
    play(winner, { motionId: mid, title: title, heel: heel });
  });
  document.getElementById('k26v-gen').addEventListener('click', function(){
    var scene = compose({ victoryFace: +document.getElementById('k26v-motion').value, title: document.getElementById('k26v-title').checked, seed: 'gen-' + Date.now() });
    document.getElementById('k26v-genout').textContent = 'Generated: ' + scene.name + ' — ' + scene.seconds + 's, ' + scene.camera.length + ' camera cuts, ' + scene.pyro.length + ' pyro cues. Saved to your generated victories.';
  });
  return panel;
}

window.BANNON_2K26_VICTORY = {
  version: '1.0.0',
  rows: function(){ return DATA.rows.map(function(r){ return VICT[r[0]]; }); },
  victoryFor: victoryFor,
  motionFor: motionFor,
  durationFor: function(motionId){ return DUR[motionId] == null ? null : DUR[motionId]; },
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
    return { version:'1.0.0', enabled:enabled, rows:DATA.rows.length,
      decodedDurations:DATA.durations.length, generatedVictories:generated().length };
  }
};
try{ console.log('%c[BANNON_2K26_VICTORY] live — 606 victory rows + generative composer', 'color:#ffd700'); }catch(e){}
})();
</script>
