<!-- BANNON · 2K26 CREATION SUITE EXTENDED — everything in 2K26's creation suite beyond the CAW lane's
     54 categories (2026-11-20, 2K26-everything sweep lane). APPEND-ONLY brick: registers the
     CAS-adjacent systems the CAW lane inventoried but did not wire (archetypes/personas/appearances,
     paint brushes, materials, cameras/poses, body-type matrix, part tags, licensed items, samples,
     SuperstarDataTable, master lookup, thumbnails, NGSS) and the other creation editors
     (Create-A-MITB, Create-A-Video, Create-A-Victory, Create-A-Sign, Create-An-Image, Create-A-Prop),
     with 2K26's official creation limits (200 CAW slots, 40 body / 60 attire layers, 2,000 image
     slots, two-tone hair). Editor panels are shells with the real 2K fields; values that live inside
     unextracted .jsfb files are labeled pending, never invented. The 54 jtable categories themselves
     belong to the CAW lane (muse/2k26-caw) and are NOT duplicated here.
     Kill switch: BANNON_2K26_CREATION_EXT.setEnabled(false) (localStorage 'bannon_2k26_creation_ext').
     Full data: assets/creation/wwe2k26-creation-suite-extended.json. Status: BANNON_2K26_CREATION_EXT.status(). -->
<script>
(function(){
'use strict';
/* __DATA_JSON__ */
var DATA = __DATA_JSON__;

var LS_STORE = 'bannon_2k26_creation_ext';
var enabled = true;
try{ enabled = window.localStorage.getItem(LS_STORE) !== '0'; }catch(e){}

function systems(){ return DATA.systems.slice(); }
function editors(){ return DATA.editors.slice(); }
function limits(){ return DATA.limits; }
/* Morph sliders 2K26 has that Bannon lacks — the brick exposes them so the
   creation suite can add the sliders; values come from Body_Morph files. */
function missingSliders(){ return DATA.missingSliders.slice(); }

/* ---- Editor shells (menu-only panels) ---- */
function openPanel(editorId){
  if(!enabled) return null;
  var ed = null;
  DATA.editors.forEach(function(e){ if(e.id === editorId) ed = e; });
  if(!ed) return null;
  var existing = document.getElementById('k26-creation-ext');
  if(existing) existing.remove();
  var panel = document.createElement('div');
  panel.id = 'k26-creation-ext';
  panel.style.cssText = 'position:fixed;inset:8% 6%;z-index:9999;background:#0d0d12;color:#eee;font-family:system-ui,sans-serif;border:2px solid #c9a227;border-radius:12px;padding:18px;overflow:auto;';
  var fields = ed.fields.map(function(f){
    return '<label style="display:block;margin:8px 0">' + f.label +
      (f.pending ? ' <span style="color:#c9a227;font-size:12px">(values pending ' + f.pending + ')</span>' : '') +
      '<br><input style="width:100%;padding:8px;background:#222;color:#fff" placeholder="' + (f.placeholder || '') + '"' + (f.pending ? ' disabled' : '') + '></label>';
  }).join('');
  panel.innerHTML =
    '<h2 style="margin:0 0 4px;color:#ffd700">' + ed.name + ' — WWE 2K26</h2>' +
    '<p style="margin:0 0 12px;color:#aaa;font-size:13px">' + ed.note + '</p>' +
    fields +
    '<p style="color:#888;font-size:12px">Screens: ' + ed.screens + '</p>' +
    '<button id="k26ce-close" style="padding:10px 18px;background:#333;color:#fff;border:0;border-radius:8px">Close</button>';
  document.body.appendChild(panel);
  document.getElementById('k26ce-close').addEventListener('click', function(){ panel.remove(); });
  return panel;
}
function openHub(){
  if(!enabled) return null;
  var existing = document.getElementById('k26-creation-ext');
  if(existing) existing.remove();
  var panel = document.createElement('div');
  panel.id = 'k26-creation-ext';
  panel.style.cssText = 'position:fixed;inset:8% 6%;z-index:9999;background:#0d0d12;color:#eee;font-family:system-ui,sans-serif;border:2px solid #c9a227;border-radius:12px;padding:18px;overflow:auto;';
  var cards = DATA.editors.map(function(e){
    return '<button data-ed="'+e.id+'" style="display:block;width:100%;text-align:left;margin:6px 0;padding:12px;background:#181820;color:#eee;border:1px solid #333;border-radius:8px">' +
      '<b style="color:#ffd700">' + e.name + '</b><br><span style="color:#aaa;font-size:13px">' + e.note + '</span></button>';
  }).join('');
  panel.innerHTML =
    '<h2 style="margin:0 0 4px;color:#ffd700">Creation Suite — WWE 2K26 Extended</h2>' +
    '<p style="margin:0 0 12px;color:#aaa;font-size:13px">Beyond the 54 CAW categories: ' + DATA.systems.length + ' CAS-adjacent systems · ' +
    DATA.limits.caw_save_slots + ' CAW slots · ' + DATA.limits.body_layers + ' body / ' + DATA.limits.attire_layers_per_slot + ' attire layers · ' +
    DATA.limits.create_image_slots + ' image slots · two-tone hair.</p>' + cards +
    '<p style="color:#888;font-size:12px;margin-top:12px">Missing Bannon morph sliders (2K26 has them): ' + DATA.missingSliders.join(', ') + '.</p>' +
    '<button id="k26ce-close" style="padding:10px 18px;background:#333;color:#fff;border:0;border-radius:8px">Close</button>';
  document.body.appendChild(panel);
  panel.querySelectorAll('[data-ed]').forEach(function(btn){
    btn.addEventListener('click', function(){ openPanel(btn.getAttribute('data-ed')); });
  });
  document.getElementById('k26ce-close').addEventListener('click', function(){ panel.remove(); });
  return panel;
}

window.BANNON_2K26_CREATION_EXT = {
  systems: systems, editors: editors, limits: limits, missingSliders: missingSliders,
  openPanel: openPanel, openHub: openHub,
  isEnabled: function(){ return enabled; },
  setEnabled: function(v){
    enabled = !!v;
    try{ window.localStorage.setItem(LS_STORE, enabled ? '1' : '0'); }catch(e){}
  },
  status: function(){
    return { enabled:enabled, systems:DATA.systems.length, editors:DATA.editors.length,
      limits:DATA.limits, missingSliders:DATA.missingSliders };
  }
};
try{ console.log('%c[BANNON_2K26_CREATION_EXT] live — 2K26 creation suite beyond the 54 CAW categories', 'color:#ffd700'); }catch(e){}
})();
</script>
