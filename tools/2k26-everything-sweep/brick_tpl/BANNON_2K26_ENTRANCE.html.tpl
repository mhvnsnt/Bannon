<!-- BANNON · 2K26 ENTRANCE — WWE 2K26 Create-An-Entrance data + editor (2026-11-20, 2K26-everything sweep lane)
     APPEND-ONLY brick: registers 2K26's real entrance motions (80 CaeAdvanced motions, decoded from
     155 .adefs files — body/facial/camera/object clips + durations, Bannon PR #169), the 225-superstar
     titantron map (Movies/SS), the 1,179-chase LightShow library (1,202 files, Chase0000–Chase9999
     numbered with gaps), and the superstar pyro/particle FX index. Extends BANNON_ENTRANCE / BANNON_ENTRANCE_EDITOR / BANNON_TRON / BANNON_JUKEBOX — wraps,
     never replaces. Entrance-motion assignment per wrestler is NOT in the extracted files (it lives
     in CharProfileTable fields / entrance tables not yet decoded), so assignments are user picks
     stored in localStorage until the real assignments land. Music names need MusicList.jsfb extracted.
     Presentation standard: nothing announces during entrances; the editor opens from menus only.
     Kill switch: BANNON_2K26_ENTRANCE.setEnabled(false) (localStorage 'bannon_2k26_entrance').
     Full data: assets/creation/wwe2k26-entrance-registry.json. Status: BANNON_2K26_ENTRANCE.status(). -->
<script>
(function(){
'use strict';
/* __DATA_JSON__ */
var DATA = __DATA_JSON__;

var LS_STORE = 'bannon_2k26_entrance';
var ASSIGN_STORE = 'bannon_2k26_entrance_assign';
var enabled = true;
try{ enabled = window.localStorage.getItem(LS_STORE) !== '0'; }catch(e){}

var MOTIONS = {};
DATA.motions.forEach(function(m){ MOTIONS[m[0]] = { id:m[0], seconds:m[1], body:m[2], named:m[3] || null }; });
var TITAN = {};
DATA.titantrons.forEach(function(t){ TITAN[t[0]] = { charId:t[0], name:t[1], years:t[2] }; });

function loadAssign(){ try{ return JSON.parse(window.localStorage.getItem(ASSIGN_STORE) || '{}'); }catch(e){ return {}; } }
function saveAssign(a){ try{ window.localStorage.setItem(ASSIGN_STORE, JSON.stringify(a)); }catch(e){} }
function fighterKeys(f){
  if(!f) return [];
  if(typeof f === 'string') return [f];
  var keys = [];
  ['charId2k26','charId','id','slug','name'].forEach(function(k){
    if(f[k] !== undefined && f[k] !== null && keys.indexOf(f[k]) < 0) keys.push(f[k]);
  });
  return keys;
}
function fighterKey(f){
  var ks = fighterKeys(f);
  return ks.length ? ks[0] : null;
}
function motionFor(f){
  var a = loadAssign(), ks = fighterKeys(f);
  for(var i = 0; i < ks.length; i++){
    if(a[ks[i]] && MOTIONS[a[ks[i]]]) return MOTIONS[a[ks[i]]];
  }
  return null;
}
/* Entrance timeline: 2K entrances run walk-out -> ramp -> ring-in -> pose.
   We split the real duration into those beats (60/25/15) — the beats are
   Bannon staging; the duration + clip refs are 2K's. */
function timeline(motionId){
  var m = MOTIONS[motionId]; if(!m) return null;
  var total = m.seconds;
  return { motionId:m.id, body:m.body, named:m.named, seconds:total,
    beats:[ {name:'walkout', start:0, end:+(total*0.60).toFixed(1)},
            {name:'ringin', start:+(total*0.60).toFixed(1), end:+(total*0.85).toFixed(1)},
            {name:'pose', start:+(total*0.85).toFixed(1), end:total} ] };
}

/* ---- hooks into the existing entrance system (wrap, never replace) ---- */
var basePlay = null;
function installHooks(){
  try{
    if(window.BANNON_ENTRANCE && typeof window.BANNON_ENTRANCE.play === 'function' && !window.BANNON_ENTRANCE.__k26wrapped){
      basePlay = window.BANNON_ENTRANCE.play;
      var orig = basePlay;
      window.BANNON_ENTRANCE.play = function(f){
        var r = orig.apply(this, arguments);
        try{
          if(!enabled) return r;
          var m = motionFor(f);
          if(m && window.BANNON_TRON && typeof window.BANNON_TRON.entrance === 'function'){
            window.BANNON_TRON.entrance(f, { motionId:m.id, seconds:m.seconds, body:m.body });
          }
          var k = fighterKey(f), cid = (f && (f.charId2k26 || f.charId)) || null;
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
  var panel = document.createElement('div');
  panel.id = 'k26-entrance-editor';
  panel.style.cssText = 'position:fixed;inset:8% 6%;z-index:9999;background:#0d0d12;color:#eee;font-family:system-ui,sans-serif;border:2px solid #c9a227;border-radius:12px;padding:18px;overflow:auto;';
  var motionOpts = DATA.motions.map(function(mm){
    var label = 'Motion ' + mm[0] + ' — ' + mm[1] + 's' + (mm[3] ? ' — ' + mm[3].replace(/_/g,' ') : '');
    return '<option value="'+mm[0]+'"'+((m && m.id===mm[0])?' selected':'')+'>'+label+'</option>';
  }).join('');
  var titanOpts = DATA.titantrons.map(function(t){
    return '<option value="'+t[0]+'">'+t[1].replace(/_/g,' ')+' ('+t[2].join('/')+')</option>';
  }).join('');
  panel.innerHTML =
    '<h2 style="margin:0 0 4px;color:#ffd700">Create-An-Entrance — WWE 2K26</h2>' +
    '<p style="margin:0 0 12px;color:#aaa;font-size:13px">80 real 2K26 entrance motions (CaeAdvanced .adefs) · 225 titantrons · ' + DATA.chaseCount + ' light chases (Chase0000–Chase9999, numbered with gaps) · pyro FX index. ' +
    'Music names need MusicList.jsfb extracted; per-wrestler motion assignments are user picks until the real tables land.</p>' +
    '<label style="display:block;margin:8px 0">Entrance motion<br><select id="k26e-motion" style="width:100%;padding:8px;background:#222;color:#fff">'+motionOpts+'</select></label>' +
    '<label style="display:block;margin:8px 0">Titantron (superstar video)<br><select id="k26e-titan" style="width:100%;padding:8px;background:#222;color:#fff">'+titanOpts+'</select></label>' +
    '<label style="display:block;margin:8px 0">Light show chase (0–'+DATA.chases[1]+', gaps in numbering)<br><input id="k26e-chase" type="number" min="'+DATA.chases[0]+'" max="'+DATA.chases[1]+'" value="1" style="width:100%;padding:8px;background:#222;color:#fff"></label>' +
    '<label style="display:block;margin:8px 0">Pyro / superstar FX<br><select id="k26e-pyro" style="width:100%;padding:8px;background:#222;color:#fff">' +
      '<option value="">None</option>' + DATA.pyroSample.map(function(p){ return '<option>'+p+'</option>'; }).join('') + '</select></label>' +
    '<div id="k26e-tl" style="margin:12px 0;padding:10px;background:#181820;border-radius:8px;font-size:13px"></div>' +
    '<button id="k26e-save" style="padding:10px 18px;background:#c9a227;color:#000;border:0;border-radius:8px;font-weight:700">Save entrance</button> ' +
    '<button id="k26e-close" style="padding:10px 18px;background:#333;color:#fff;border:0;border-radius:8px">Close</button>';
  document.body.appendChild(panel);
  function showTl(){
    var mm = MOTIONS[+document.getElementById('k26e-motion').value];
    var tl = mm ? timeline(mm.id) : null;
    document.getElementById('k26e-tl').textContent = tl
      ? ('Timeline: ' + tl.seconds + 's total — walk-out 0–' + tl.beats[0].end + 's, ring-in ' + tl.beats[1].start + '–' + tl.beats[1].end + 's, pose ' + tl.beats[2].start + '–' + tl.beats[2].end + 's. Body clip: ' + tl.body)
      : 'No motion selected.';
  }
  document.getElementById('k26e-motion').addEventListener('change', showTl);
  showTl();
  document.getElementById('k26e-close').addEventListener('click', function(){ panel.remove(); });
  document.getElementById('k26e-save').addEventListener('click', function(){
    var a = loadAssign(), k = fighterKey(fighter);
    if(k){
      a[k] = +document.getElementById('k26e-motion').value;
      a[k+'__titan'] = +document.getElementById('k26e-titan').value;
      a[k+'__chase'] = +document.getElementById('k26e-chase').value;
      a[k+'__pyro'] = document.getElementById('k26e-pyro').value;
      saveAssign(a);
    }
    panel.remove();
  });
  return panel;
}
/* Extend the existing entrance editor when present. */
try{
  if(window.BANNON_ENTRANCE_EDITOR && !window.BANNON_ENTRANCE_EDITOR.open2K26){
    window.BANNON_ENTRANCE_EDITOR.open2K26 = openEditor;
  }
}catch(e){}

window.BANNON_2K26_ENTRANCE = {
  motions: function(){ return DATA.motions.map(function(mm){ return MOTIONS[mm[0]]; }); },
  getMotion: function(id){ return MOTIONS[id] || null; },
  titantronFor: function(charId){ return TITAN[charId] || null; },
  titantronCount: DATA.titantrons.length,
  chaseRange: DATA.chases,
  chaseCount: DATA.chaseCount,
  chaseFiles: DATA.chaseFiles,
  pyroSample: DATA.pyroSample,
  motionFor: motionFor,
  assign: function(fighter, motionId){
    var a = loadAssign(), k = fighterKey(fighter);
    if(!k || !MOTIONS[motionId]) return false;
    a[k] = motionId; saveAssign(a); return true;
  },
  timeline: timeline,
  openEditor: openEditor,
  isEnabled: function(){ return enabled; },
  setEnabled: function(v){
    enabled = !!v;
    try{ window.localStorage.setItem(LS_STORE, enabled ? '1' : '0'); }catch(e){}
  },
  status: function(){
    return { enabled:enabled, motions:DATA.motions.length, namedMotions:DATA.motions.filter(function(mm){ return !!mm[3]; }).length,
      titantrons:DATA.titantrons.length, chases:DATA.chases, chaseCount:DATA.chaseCount, chaseFiles:DATA.chaseFiles, pyroGroups:DATA.pyroGroups,
      assigned:Object.keys(loadAssign()).filter(function(k){ return k.indexOf('__')<0; }).length,
      hooks:{ entrance:!!(window.BANNON_ENTRANCE && window.BANNON_ENTRANCE.__k26wrapped),
              tron:!!window.BANNON_TRON, jukebox:!!window.BANNON_JUKEBOX,
              editor:!!(window.BANNON_ENTRANCE_EDITOR && window.BANNON_ENTRANCE_EDITOR.open2K26) } };
  }
};
try{ console.log('%c[BANNON_2K26_ENTRANCE] live — 80 2K26 entrance motions + 225 titantrons + 1,179 light chases', 'color:#ffd700'); }catch(e){}
})();
</script>
