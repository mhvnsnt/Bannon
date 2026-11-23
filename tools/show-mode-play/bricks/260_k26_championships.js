// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 260 of 274, 11284 chars, sha256 3c996eaa10f8396e…
// DO NOT EDIT the body below; the harness loads it as-is.

(function(){
'use strict';
/* __DATA_JSON__ */
var DATA = {"belts":[[100,48,6,6],[101,43,3,3],[102,55,3,3],[103,60,6,6],[104,61,6,6],[105,54,3,3],[106,60,6,6],[107,61,6,6],[108,61,6,6],[109,49,6,6],[110,54,3,3],[111,54,6,6],[112,60,6,6],[113,54,3,3],[114,54,3,3],[115,55,3,3],[116,48,6,6],[117,60,3,3],[118,54,3,3],[119,55,3,3],[120,60,6,6],[121,54,6,6],[122,19,6,0],[123,42,3,3],[124,54,6,6],[125,60,6,6],[126,66,6,6],[127,77,6,6],[128,42,3,3],[129,51,6,6],[130,42,3,3],[131,51,3,0],[132,51,3,0],[133,48,6,6],[135,48,6,6],[136,42,3,3],[137,53,3,0],[138,42,3,3],[139,39,3,0],[140,58,6,6],[141,62,6,6],[142,53,3,0],[143,58,3,0],[146,42,3,0],[147,40,3,0],[150,42,3,3],[151,51,3,0],[152,51,3,0],[153,60,6,6],[154,42,3,3],[155,60,6,6],[156,48,6,6],[157,60,6,6],[158,42,3,3],[159,49,6,6],[160,54,3,3],[161,39,3,0],[163,39,3,0],[164,38,3,0],[165,39,3,0],[166,39,3,0],[167,40,3,0],[168,60,6,6],[169,39,3,0],[170,51,3,0],[171,51,3,0],[173,40,3,0],[174,17,3,3],[175,14,3,0],[176,14,3,0],[177,51,3,0],[178,39,3,0],[179,38,3,0],[180,38,3,0],[181,38,3,0],[182,15,3,0],[183,16,3,0],[184,14,3,0],[185,14,3,0],[186,14,3,0],[187,14,3,0],[188,14,3,0],[189,14,3,0],[190,14,3,0],[192,14,3,0],[193,14,3,0],[194,14,3,0],[195,14,3,0],[196,14,3,0],[197,14,3,0],[200,50,3,3],[201,47,6,6],[202,41,3,3],[204,59,3,3],[205,41,3,3],[206,48,3,3],["BeltsData",1,0,0],["_Global",7,0,0],["_Jtables",3,0,0]],"logoGroups":[["LBC0_CenterPlate_Logo",1424,237],["LBS0_SidePlateCommon",1138,189],["LBS1_SidePlateL_Logo",464,77],["LBS2_SidePlateR_Logo",304,50],["LGB7_Pattern_Logo",284,47],["LGB9_CSPCenterPlate_Logo",144,24],["LGB8_Material_Logo",130,21],["LGB3_DSidePlate00_Logo",80,13],["LGB4_DSidePlate01_Logo",80,13],["LGB2_DCenterPlate_Logo",72,12],["LGB5_DSidePlate02_Logo",56,9],["LGB6_DSidePlate03_Logo",56,9]]};

var LS_STORE = 'bannon_2k26_championships';
var CHAMP_STORE = 'bannon_2k26_champions';
var CUSTOM_STORE = 'bannon_2k26_custom_belts';
var enabled = true;
try{ enabled = window.localStorage.getItem(LS_STORE) !== '0'; }catch(e){}

var BELTS = {};
DATA.belts.forEach(function(b){ BELTS[b[0]] = { id:b[0], files:b[1], mcd:b[2], cacd:b[3], hasGeometry:b[2] > 0 }; });
var LOGO_GROUPS = {};
DATA.logoGroups.forEach(function(g){ LOGO_GROUPS[g[0]] = { group:g[0], files:g[1], estLogos:g[2] }; });

function loadJSON(k){ try{ return JSON.parse(window.localStorage.getItem(k) || '{}'); }catch(e){ return {}; } }
function saveJSON(k, v){ try{ window.localStorage.setItem(k, JSON.stringify(v)); }catch(e){} }
function listBelts(){ return DATA.belts.map(function(b){ return BELTS[b[0]]; }); }
function getBelt(id){ return BELTS[id] || null; }
function champion(beltId){ return loadJSON(CHAMP_STORE)[beltId] || null; }
function setChampion(beltId, fighter){
  if(!BELTS[beltId]) return false;
  var c = loadJSON(CHAMP_STORE);
  c[beltId] = (typeof fighter === 'string') ? fighter : (fighter && (fighter.slug || fighter.name || fighter.id));
  saveJSON(CHAMP_STORE, c); return true;
}
function customBelts(){ return loadJSON(CUSTOM_STORE); }
/* 2D preview spec for the editor canvas: plate layout from 2K's CAC structure
   (center plate + left/right side plates + strap). Colors are the user's pick;
   the logo art itself ships when Logo/CAC textures are extracted. */
function previewSpec(beltId, opts){
  var b = BELTS[beltId]; if(!b) return null;
  opts = opts || {};
  return { beltId:b.id, hasGeometry:b.hasGeometry,
    centerPlate: opts.centerPlate || 'LBC0_CenterPlate_Logo',
    sidePlateL: opts.sidePlateL || 'LBS1_SidePlateL_Logo',
    sidePlateR: opts.sidePlateR || 'LBS2_SidePlateR_Logo',
    strap: opts.strap || '#111111', plate: opts.plate || '#c9a227',
    name: opts.name || ('Championship ' + b.id) };
}
/* Procedural 3D belt (placeholder until .mcd geometry lands): strap box +
   center + side plate cylinders. Returns null without THREE. */
function renderBelt3D(beltId, opts){
  if(typeof THREE === 'undefined') return null;
  var spec = previewSpec(beltId, opts); if(!spec) return null;
  var group = new THREE.Group();
  var strapMat = new THREE.MeshStandardMaterial({ color: spec.strap, roughness: 0.7 });
  var plateMat = new THREE.MeshStandardMaterial({ color: spec.plate, metalness: 0.9, roughness: 0.25 });
  var strap = new THREE.Mesh(new THREE.BoxGeometry(1.5, 0.22, 0.03), strapMat);
  group.add(strap);
  var center = new THREE.Mesh(new THREE.CylinderGeometry(0.16, 0.16, 0.03, 24), plateMat);
  center.rotation.x = Math.PI / 2; center.position.z = 0.03; group.add(center);
  [-0.5, 0.5].forEach(function(x){
    var side = new THREE.Mesh(new THREE.CylinderGeometry(0.09, 0.09, 0.03, 20), plateMat);
    side.rotation.x = Math.PI / 2; side.position.set(x, 0, 0.03); group.add(side);
  });
  group.userData.beltId = beltId;
  group.userData.placeholder = 'procedural — 2K26 .mcd belt geometry pending extraction';
  return group;
}
/* Title changes from Universe results: a result object carrying beltId + winner
   updates the champion. Defensive — no-ops on results without belt info. */
function installHooks(){
  try{
    if(window.BANNON_UNIVERSE && typeof window.BANNON_UNIVERSE.applyResult === 'function' && !window.BANNON_UNIVERSE.__k26champ){
      var orig = window.BANNON_UNIVERSE.applyResult;
      window.BANNON_UNIVERSE.applyResult = function(res){
        var r = orig.apply(this, arguments);
        try{
          if(enabled && res && res.beltId && res.winner) setChampion(res.beltId, res.winner);
        }catch(e){}
        return r;
      };
      window.BANNON_UNIVERSE.__k26champ = true;
    }
  }catch(e){}
}
installHooks();
if(document.readyState === 'loading'){ document.addEventListener('DOMContentLoaded', installHooks); }
try{ setTimeout(installHooks, 1500); }catch(e){}

/* ---- Create-A-Championship editor (menu-only panel) ---- */
function openEditor(beltId){
  if(!enabled) return null;
  var existing = document.getElementById('k26-champ-editor');
  if(existing) existing.remove();
  var b = getBelt(beltId) || BELTS[DATA.belts[0][0]];
  var panel = document.createElement('div');
  panel.id = 'k26-champ-editor';
  panel.style.cssText = 'position:fixed;inset:8% 6%;z-index:9999;background:#0d0d12;color:#eee;font-family:system-ui,sans-serif;border:2px solid #c9a227;border-radius:12px;padding:18px;overflow:auto;';
  var beltOpts = DATA.belts.map(function(bb){
    return '<option value="'+bb[0]+'"'+(bb[0]===b.id?' selected':'')+'>Belt '+bb[0]+' — '+bb[1]+' files'+(bb[2]?' · geometry':'')+(bb[3]?' · .cacd':'')+'</option>';
  }).join('');
  var groupOpts = DATA.logoGroups.map(function(g){
    return '<option value="'+g[0]+'">'+g[0]+' ('+g[2]+' logos)</option>';
  }).join('');
  panel.innerHTML =
    '<h2 style="margin:0 0 4px;color:#ffd700">Create-A-Championship — WWE 2K26</h2>' +
    '<p style="margin:0 0 12px;color:#aaa;font-size:13px">99 real 2K26 belts (IDs only — display names live in Sdb/.cacd, not yet decoded) · 12 plate-logo groups. ' +
    'Belt art + geometry land with the .mcd/.dds extraction; the preview below is a procedural stand-in.</p>' +
    '<label style="display:block;margin:8px 0">Belt<br><select id="k26c-belt" style="width:100%;padding:8px;background:#222;color:#fff">'+beltOpts+'</select></label>' +
    '<label style="display:block;margin:8px 0">Custom name<br><input id="k26c-name" style="width:100%;padding:8px;background:#222;color:#fff" placeholder="e.g. Bannon World Championship"></label>' +
    '<label style="display:block;margin:8px 0">Center plate logos<br><select id="k26c-center" style="width:100%;padding:8px;background:#222;color:#fff">'+groupOpts+'</select></label>' +
    '<label style="display:block;margin:8px 0">Strap color<br><input id="k26c-strap" type="color" value="#111111" style="width:100%;height:36px;background:#222"></label>' +
    '<label style="display:block;margin:8px 0">Plate color<br><input id="k26c-plate" type="color" value="#c9a227" style="width:100%;height:36px;background:#222"></label>' +
    '<canvas id="k26c-canvas" width="640" height="140" style="width:100%;background:#181820;border-radius:8px;margin:12px 0"></canvas>' +
    '<div><button id="k26c-save" style="padding:10px 18px;background:#c9a227;color:#000;border:0;border-radius:8px;font-weight:700">Save championship</button> ' +
    '<button id="k26c-close" style="padding:10px 18px;background:#333;color:#fff;border:0;border-radius:8px">Close</button></div>';
  document.body.appendChild(panel);
  function draw(){
    var cv = document.getElementById('k26c-canvas'), ctx = cv.getContext('2d');
    var strap = document.getElementById('k26c-strap').value, plate = document.getElementById('k26c-plate').value;
    ctx.fillStyle = '#181820'; ctx.fillRect(0, 0, 640, 140);
    ctx.fillStyle = strap; ctx.fillRect(20, 45, 600, 50);
    ctx.fillStyle = plate;
    ctx.beginPath(); ctx.ellipse(320, 70, 55, 42, 0, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.ellipse(150, 70, 30, 30, 0, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.ellipse(490, 70, 30, 30, 0, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = '#000'; ctx.font = 'bold 13px system-ui';
    var nm = document.getElementById('k26c-name').value || ('BELT ' + document.getElementById('k26c-belt').value);
    ctx.textAlign = 'center'; ctx.fillText(nm.slice(0, 18).toUpperCase(), 320, 74);
    ctx.fillStyle = '#888'; ctx.font = '11px system-ui';
    ctx.fillText('PROCEDURAL PREVIEW — 2K26 belt art pending extraction', 320, 128);
  }
  ['k26c-belt','k26c-name','k26c-strap','k26c-plate'].forEach(function(id){
    document.getElementById(id).addEventListener('input', draw);
  });
  draw();
  document.getElementById('k26c-close').addEventListener('click', function(){ panel.remove(); });
  document.getElementById('k26c-save').addEventListener('click', function(){
    var customs = customBelts();
    var id = 'custom_' + Date.now();
    customs[id] = { beltId:+document.getElementById('k26c-belt').value,
      name:document.getElementById('k26c-name').value || ('Championship ' + document.getElementById('k26c-belt').value),
      centerPlate:document.getElementById('k26c-center').value,
      strap:document.getElementById('k26c-strap').value,
      plate:document.getElementById('k26c-plate').value };
    saveJSON(CUSTOM_STORE, customs);
    panel.remove();
  });
  return panel;
}

window.BANNON_2K26_CHAMPIONSHIPS = {
  listBelts: listBelts, getBelt: getBelt,
  logoGroups: function(){ return DATA.logoGroups.map(function(g){ return LOGO_GROUPS[g[0]]; }); },
  champion: champion, setChampion: setChampion,
  customBelts: customBelts,
  previewSpec: previewSpec, renderBelt3D: renderBelt3D,
  openEditor: openEditor,
  isEnabled: function(){ return enabled; },
  setEnabled: function(v){
    enabled = !!v;
    try{ window.localStorage.setItem(LS_STORE, enabled ? '1' : '0'); }catch(e){}
  },
  status: function(){
    return { enabled:enabled, belts:DATA.belts.length,
      withGeometry:DATA.belts.filter(function(b){ return b[2] > 0; }).length,
      logoGroups:DATA.logoGroups.length,
      champions:Object.keys(loadJSON(CHAMP_STORE)).length,
      customs:Object.keys(customBelts()).length,
      universeHook:!!(window.BANNON_UNIVERSE && window.BANNON_UNIVERSE.__k26champ) };
  }
};
try{ console.log('%c[BANNON_2K26_CHAMPIONSHIPS] live — 99 2K26 belts + Create-A-Championship', 'color:#ffd700'); }catch(e){}
})();
